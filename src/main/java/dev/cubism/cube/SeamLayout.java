package dev.cubism.cube;

import dev.cubism.worldgen.CubeSettings;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;

/**
 * Minecraft-facing runtime owner of the six-face storage layout.
 *
 * <p>The mathematical transforms live in {@link CubeFaceLayout}; this class
 * supplies the dimensions and obtains the persistent settings from the
 * generator instance. Chunk IO, worldgen hooks, seam block access, and the
 * dedicated space region will be layered onto this adapter in subsequent
 * migration steps.
 */
public final class SeamLayout {
    public static final int FACE_COUNT = 6;

    public final int radius;
    public final int centerY;
    public final int surfaceY;
    public final int openHeight;
    public final int spacing;

    private final CubeSettings settings;
    private final CubeFaceLayout geometry;
    private final CubeWorldBounds bounds;

    public SeamLayout(CubeSettings settings) {
        if (settings == null) {
            throw new IllegalArgumentException("settings cannot be null");
        }
        this.settings = settings;
        this.radius = CubePlanetMath.getRadiusBlocks(settings.diameterChunks());
        this.surfaceY = CubePlanetMath.TOP_SURFACE_Y;
        this.centerY = CubePlanetMath.getCenterY(settings.diameterChunks());
        this.openHeight = CubePlanetMath.BUILD_TOP_Y - CubePlanetMath.TOP_SURFACE_Y;
        this.geometry = new CubeFaceLayout(this.radius, this.centerY, this.openHeight);
        this.bounds = CubeWorldBounds.fromSettings(settings.diameterChunks(), settings.edgeRounding());
        this.spacing = this.geometry.spacing();
    }

    /** Returns the cached cube layout for a Cubism generator, or null for vanilla generators. */
    public static SeamLayout of(NoiseBasedChunkGenerator generator) {
        if (!(generator instanceof CubeSettings.Holder holder) || holder.cubism$getSettings() == null) {
            return null;
        }
        return holder.cubism$getLayout();
    }

    /** Returns the seam layout for a server level backed by a Cubism noise generator. */
    public static SeamLayout of(ServerLevel level) {
        return level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator generator
            ? of(generator)
            : null;
    }

    public CubeSettings settings() {
        return this.settings;
    }

    public CubeFaceLayout geometry() {
        return this.geometry;
    }

    /** Rounded-cube world bounds derived from this generator's saved settings. */
    public CubeWorldBounds bounds() {
        return this.bounds;
    }

    /** Tests a world-space point against this planet's rounded surface. */
    public boolean containsPlanetPoint(double x, double y, double z) {
        return this.bounds.contains(x, y, z);
    }

    /** Tests whether an X/Z chunk column intersects the planet at the given world Y. */
    public boolean chunkColumnIntersectsPlanet(int chunkX, int chunkZ, int chunkSize, double y) {
        return this.bounds.chunkIntersects(chunkX, chunkZ, chunkSize, y);
    }

    public int offsetX(int faceIndex) {
        return this.geometry.offsetX(faceIndex);
    }

    public int faceIndexAt(int storageX) {
        return this.geometry.faceIndexAt(storageX);
    }

    public boolean inRegion(int storageX, int storageZ) {
        return this.geometry.inRegion(storageX, storageZ);
    }

    public int regionAt(int storageX, int storageZ) {
        return this.geometry.regionAt(storageX, storageZ);
    }

    public int generationFloor(net.minecraft.world.level.ChunkPos pos) {
        return this.geometry.generationFloor(pos.getMinBlockX(), pos.getMaxBlockX(), pos.getMinBlockZ(), pos.getMaxBlockZ());
    }

    public boolean emptyChunk(net.minecraft.world.level.ChunkPos pos) {
        return this.geometry.emptyChunk(pos.getMinBlockX(), pos.getMaxBlockX(), pos.getMinBlockZ(), pos.getMaxBlockZ());
    }

    public boolean insideWedge(int storageX, int storageY, int storageZ) {
        return this.geometry.insideWedge(storageX, storageY, storageZ);
    }

    public CubeFaceLayout.BlockPosition toCube(int faceIndex, int storageX, int storageY, int storageZ) {
        return this.geometry.toCube(faceIndex, storageX, storageY, storageZ);
    }

    public CubeFaceLayout.BlockPosition toStorage(int faceIndex, int cubeX, int cubeY, int cubeZ) {
        return this.geometry.toStorage(faceIndex, cubeX, cubeY, cubeZ);
    }

    public int crossingFace(double storageX, double storageY, double storageZ, double margin) {
        return this.geometry.crossingFace(storageX, storageY, storageZ, margin);
    }

    public int[] motion(int fromFace, int toFace) {
        return this.geometry.motion(fromFace, toFace);
    }

    public CubeFaceLayout.Position move(int fromFace, int toFace, double x, double y, double z) {
        return this.geometry.move(fromFace, toFace, x, y, z);
    }

    public boolean sharesSeam(int face, int other) {
        return this.geometry.sharesSeam(face, other);
    }
}
