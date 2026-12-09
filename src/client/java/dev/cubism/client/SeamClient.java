package dev.cubism.client;

import dev.cubism.CubismMod;
import dev.cubism.cube.SeamLayout;
import dev.cubism.worldgen.CubeSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Client-side state shared by the folded-face chunk cache and renderer.
 *
 * <p>The current preset stores the six face regions with the default cube
 * settings. The server-to-client settings payload will replace this bootstrap
 * when non-default world settings are exposed to multiplayer clients.
 */
public final class SeamClient {
    public static volatile @Nullable SeamLayout layout;
    public static volatile int viewCenterX;
    public static volatile int viewCenterZ;
    public static volatile int serverViewRadius;

    private SeamClient() {
    }

    public static void setLevel(@Nullable Level level) {
        if (level != null && CubismMod.isCubeOverworld(level.dimensionTypeRegistration())) {
            layout = new SeamLayout(CubeSettings.DEFAULT);
        } else {
            layout = null;
        }
    }

    /**
     * A chunk belongs in the seam store when it is outside vanilla's square
     * storage ring or belongs to a face other than the camera's current face.
     * Chunks outside every face strip are not seam chunks; they are empty space.
     */
    public static boolean isSeamChunk(int chunkX, int chunkZ, int centerX, int centerZ, int radius) {
        SeamLayout current = layout;
        if (current == null) {
            return false;
        }
        if (Math.abs(chunkX - centerX) > radius || Math.abs(chunkZ - centerZ) > radius) {
            return true;
        }
        int chunkMiddleX = SectionPos.sectionToBlockCoord(chunkX, 8);
        int chunkMiddleZ = SectionPos.sectionToBlockCoord(chunkZ, 8);
        int centerMiddleX = SectionPos.sectionToBlockCoord(centerX, 8);
        int centerMiddleZ = SectionPos.sectionToBlockCoord(centerZ, 8);
        int chunkFace = region(current, chunkMiddleX, chunkMiddleZ);
        int centerFace = region(current, centerMiddleX, centerMiddleZ);
        return chunkFace != centerFace;
    }

    private static int region(SeamLayout layout, int x, int z) {
        int region = layout.regionAt(x, z);
        return region < 0 ? layout.faceIndexAt(x) : region;
    }

    public static void clear() {
        layout = null;
        viewCenterX = 0;
        viewCenterZ = 0;
        serverViewRadius = 0;
    }
}
