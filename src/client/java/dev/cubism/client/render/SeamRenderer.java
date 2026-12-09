package dev.cubism.client.render;

import dev.cubism.client.SeamClient;
import dev.cubism.client.mixin.render.LevelRendererAccessor;
import dev.cubism.cube.SeamLayout;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * First 1.21.1 folded terrain renderer. Neighbor-face chunks are compiled with
 * the vanilla section dispatcher, then drawn in the camera face's frame using
 * the rigid 90-degree face transform.
 *
 * <p>Entity, block-entity, lighting-frame and mesh-handover support are
 * deliberately separate follow-up work; this class owns terrain meshes only.
 */
public final class SeamRenderer {
    private static final int COMPILES_PER_FRAME = 16;
    private static final Map<Long, SeamSection> SECTIONS = new HashMap<>();
    private static final Set<Long> CHUNKS = new HashSet<>();
    private static final Set<Long> PENDING_CHUNKS = new HashSet<>();
    private static final LinkedHashSet<Long> DIRTY_SECTIONS = new LinkedHashSet<>();
    private static SectionRenderDispatcher dispatcher;
    private static int nextSectionIndex = 1;

    private SeamRenderer() {
    }

    public static void onChunkLoaded(ChunkPos pos) {
        long key = pos.toLong();
        CHUNKS.add(key);
        PENDING_CHUNKS.add(key);
        markChunkDirty(pos.x - 1, pos.z);
        markChunkDirty(pos.x + 1, pos.z);
        markChunkDirty(pos.x, pos.z - 1);
        markChunkDirty(pos.x, pos.z + 1);
    }

    public static void onChunkDropped(ChunkPos pos) {
        long key = pos.toLong();
        CHUNKS.remove(key);
        PENDING_CHUNKS.remove(key);
        Iterator<Map.Entry<Long, SeamSection>> iterator = SECTIONS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Long, SeamSection> entry = iterator.next();
            long node = entry.getKey();
            if (SectionPos.x(node) == pos.x && SectionPos.z(node) == pos.z) {
                DIRTY_SECTIONS.remove(node);
                entry.getValue().cancelRebuild();
                entry.getValue().releaseBuffers();
                iterator.remove();
            }
        }
        markChunkDirty(pos.x - 1, pos.z);
        markChunkDirty(pos.x + 1, pos.z);
        markChunkDirty(pos.x, pos.z - 1);
        markChunkDirty(pos.x, pos.z + 1);
    }

    public static void markDirty(int sectionX, int sectionY, int sectionZ, boolean important) {
        long node = SectionPos.asLong(sectionX, sectionY, sectionZ);
        if (SECTIONS.containsKey(node)) {
            if (important) {
                DIRTY_SECTIONS.remove(node);
                LinkedHashSet<Long> prioritized = new LinkedHashSet<>();
                prioritized.add(node);
                prioritized.addAll(DIRTY_SECTIONS);
                DIRTY_SECTIONS.clear();
                DIRTY_SECTIONS.addAll(prioritized);
            } else {
                DIRTY_SECTIONS.add(node);
            }
        } else if (CHUNKS.contains(ChunkPos.asLong(sectionX, sectionZ))) {
            PENDING_CHUNKS.add(ChunkPos.asLong(sectionX, sectionZ));
        }
    }

    private static void markChunkDirty(int chunkX, int chunkZ) {
        long key = ChunkPos.asLong(chunkX, chunkZ);
        if (CHUNKS.contains(key)) {
            for (long node : sectionNodes(chunkX, chunkZ)) {
                if (SECTIONS.containsKey(node)) {
                    DIRTY_SECTIONS.add(node);
                }
            }
        }
    }

    private static List<Long> sectionNodes(int chunkX, int chunkZ) {
        List<Long> nodes = new ArrayList<>();
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return nodes;
        }
        int minSection = SectionPos.blockToSectionCoord(level.getMinBuildHeight());
        int maxSection = SectionPos.blockToSectionCoord(level.getMaxBuildHeight() - 1);
        for (int y = minSection; y <= maxSection; y++) {
            nodes.add(SectionPos.asLong(chunkX, y, chunkZ));
        }
        return nodes;
    }

    public static void reset() {
        for (SeamSection section : SECTIONS.values()) {
            section.cancelRebuild();
            section.releaseBuffers();
        }
        SECTIONS.clear();
        DIRTY_SECTIONS.clear();
        PENDING_CHUNKS.clear();
        PENDING_CHUNKS.addAll(CHUNKS);
        dispatcher = null;
        nextSectionIndex = 1;
    }

    public static void clear() {
        reset();
        CHUNKS.clear();
        PENDING_CHUNKS.clear();
    }

    public static void prepareFrame(LevelRenderer renderer, Camera camera) {
        SeamLayout layout = SeamClient.layout;
        ClientLevel level = Minecraft.getInstance().level;
        SectionRenderDispatcher current = ((LevelRendererAccessor) renderer).cubism$getSectionRenderDispatcher();
        if (layout == null || level == null || current == null) {
            return;
        }
        if (current != dispatcher) {
            reset();
            dispatcher = current;
        }
        createPendingSections(level, current);
        compileDirtySections(level, current);
    }

    private static void createPendingSections(ClientLevel level, SectionRenderDispatcher current) {
        if (PENDING_CHUNKS.isEmpty()) {
            return;
        }
        List<Long> pending = new ArrayList<>(PENDING_CHUNKS);
        PENDING_CHUNKS.clear();
        for (long key : pending) {
            int chunkX = ChunkPos.getX(key);
            int chunkZ = ChunkPos.getZ(key);
            LevelChunk chunk = level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
            if (chunk == null) {
                continue;
            }
            LevelChunkSection[] chunkSections = chunk.getSections();
            for (int index = 0; index < chunkSections.length; index++) {
                if (chunkSections[index].hasOnlyAir()) {
                    continue;
                }
                int sectionY = chunk.getSectionYFromSectionIndex(index);
                long node = SectionPos.asLong(chunkX, sectionY, chunkZ);
                if (!SECTIONS.containsKey(node)) {
                    BlockPos origin = SectionPos.of(node).origin();
                    SECTIONS.put(node, new SeamSection(current, nextSectionIndex++, origin));
                }
                DIRTY_SECTIONS.add(node);
            }
        }
    }

    private static void compileDirtySections(ClientLevel level, SectionRenderDispatcher current) {
        if (DIRTY_SECTIONS.isEmpty()) {
            return;
        }
        RenderRegionCache cache = new RenderRegionCache();
        for (int i = 0; i < COMPILES_PER_FRAME && !DIRTY_SECTIONS.isEmpty(); i++) {
            Iterator<Long> iterator = DIRTY_SECTIONS.iterator();
            long node = iterator.next();
            iterator.remove();
            SeamSection section = SECTIONS.get(node);
            if (section != null) {
                section.rebuildSectionAsync(current, cache);
            }
        }
    }

    public static void renderLayer(
        LevelRenderer renderer,
        RenderType renderType,
        double cameraX,
        double cameraY,
        double cameraZ,
        Matrix4f frustumMatrix,
        Matrix4f projectionMatrix
    ) {
        SeamLayout layout = SeamClient.layout;
        ClientLevel level = Minecraft.getInstance().level;
        if (layout == null || level == null || SECTIONS.isEmpty()) {
            return;
        }

        Vec3 cameraPos = new Vec3(cameraX, cameraY, cameraZ);
        BlockPos cameraBlock = BlockPos.containing(cameraX, cameraY, cameraZ);
        int cameraRegion = layout.regionAt(cameraBlock.getX(), cameraBlock.getZ());
        int cameraFace = cameraRegion < 0 ? layout.faceIndexAt(cameraBlock.getX()) : cameraRegion;

        LevelRendererAccessor accessor = (LevelRendererAccessor) renderer;
        ObjectArrayList<SectionRenderDispatcher.RenderSection> visible = accessor.cubism$getVisibleSections();
        List<SectionRenderDispatcher.RenderSection> original = new ArrayList<>(visible);
        try {
            for (int face = 0; face < SeamLayout.FACE_COUNT; face++) {
                if (face == cameraFace) {
                    continue;
                }
                FaceTransform transform = FaceTransform.of(layout, cameraFace, face, cameraBlock, cameraPos);
                visible.clear();
                for (SeamSection section : SECTIONS.values()) {
                    int sectionFace = layout.regionAt(section.storageOrigin.getX(), section.storageOrigin.getZ());
                    if (sectionFace != face || section.getCompiled().hasNoRenderableLayers()) {
                        continue;
                    }
                    BlockPos virtual = section.storageOrigin.subtract(transform.cameraInFace).offset(cameraBlock);
                    AABB bounds = new AABB(Vec3.atLowerCornerOf(virtual), Vec3.atLowerCornerOf(virtual.offset(16, 16, 16)));
                    if (!renderer.getFrustum().isVisible(bounds)) {
                        continue;
                    }
                    section.virtualOrigin = virtual;
                    visible.add(section);
                }
                if (!visible.isEmpty()) {
                    Matrix4f transformed = new Matrix4f(frustumMatrix).mul(transform.matrix);
                    accessor.cubism$renderSectionLayer(renderType, cameraX, cameraY, cameraZ, transformed, projectionMatrix);
                }
            }
        } finally {
            for (SeamSection section : SECTIONS.values()) {
                section.virtualOrigin = null;
            }
            visible.clear();
            visible.addAll(original);
        }
    }

    /** Called by LevelRenderer's renderSectionLayer redirect for the mesh origin. */
    public static BlockPos renderOrigin(SectionRenderDispatcher.RenderSection section) {
        if (section instanceof SeamSection seam && seam.virtualOrigin != null) {
            return seam.virtualOrigin;
        }
        return section.getOrigin();
    }

    private static final class SeamSection extends SectionRenderDispatcher.RenderSection {
        private final BlockPos storageOrigin;
        private volatile BlockPos virtualOrigin;

        SeamSection(SectionRenderDispatcher dispatcher, int index, BlockPos origin) {
            dispatcher.super(index, origin.getX(), origin.getY(), origin.getZ());
            this.storageOrigin = origin;
        }
    }

    private record FaceTransform(BlockPos cameraInFace, Matrix4f matrix) {
        static FaceTransform of(SeamLayout layout, int cameraFace, int face, BlockPos cameraBlock, Vec3 cameraPos) {
            int[] motion = layout.motion(face, cameraFace);
            int[] translation = {motion[9], motion[10], motion[11]};
            int[] relative = {
                cameraBlock.getX() - translation[0],
                cameraBlock.getY() - translation[1],
                cameraBlock.getZ() - translation[2]
            };
            int[] camera = new int[3];
            for (int j = 0; j < 3; j++) {
                for (int i = 0; i < 3; i++) {
                    camera[j] += motion[i * 3 + j] * relative[i];
                }
            }

            Matrix4f rotation = new Matrix4f(
                motion[0], motion[3], motion[6], 0,
                motion[1], motion[4], motion[7], 0,
                motion[2], motion[5], motion[8], 0,
                0, 0, 0, 1
            );
            float fx = (float) (cameraPos.x - cameraBlock.getX());
            float fy = (float) (cameraPos.y - cameraBlock.getY());
            float fz = (float) (cameraPos.z - cameraBlock.getZ());
            float rx = motion[0] * fx + motion[1] * fy + motion[2] * fz;
            float ry = motion[3] * fx + motion[4] * fy + motion[5] * fz;
            float rz = motion[6] * fx + motion[7] * fy + motion[8] * fz;
            Matrix4f matrix = new Matrix4f().translation(rx - fx, ry - fy, rz - fz).mul(rotation);
            return new FaceTransform(new BlockPos(camera[0], camera[1], camera[2]), matrix);
        }
    }
}
