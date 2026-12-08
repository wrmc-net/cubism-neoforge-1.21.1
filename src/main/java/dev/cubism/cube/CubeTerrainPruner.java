package dev.cubism.cube;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.ChunkPos;

/**
 * Applies the rounded-cube boundary to the base noise terrain of a chunk.
 *
 * <p>This runs during NoiseBasedChunkGenerator's synchronous doFill operation,
 * before carvers, surface rules, structures, and biome decoration. Those later
 * generation stages need their own boundary guards; this class deliberately
 * does not claim to make the complete world-generation pipeline finite.
 */
public final class CubeTerrainPruner {
    private static final int CHUNK_SIZE = 16;

    private CubeTerrainPruner() {
    }

    /**
     * Returns whether at least one block-cell center in this chunk can lie
     * inside the rounded cube. This lets fully external chunks skip expensive
     * vanilla noise filling entirely.
     */
    public static boolean intersects(ChunkAccess chunk, CubeWorldBounds bounds) {
        ChunkPos chunkPos = chunk.getPos();
        int minY = chunk.getMinBuildHeight();
        int maxY = minY + chunk.getHeight();
        return bounds.chunkIntersects(
            chunkPos.getMinBlockX(),
            chunkPos.getMinBlockZ(),
            CHUNK_SIZE,
            minY,
            maxY
        );
    }

    /**
     * Removes base-noise blocks whose centers fall outside the rounded cube.
     *
     * <p>Chunks wholly inside the convex rounded cube are left untouched. Only
     * boundary chunks need the per-block check.
     *
     * @return number of non-air blocks replaced with air
     */
    public static int prune(ChunkAccess chunk, CubeWorldBounds bounds) {
        if (!intersects(chunk, bounds) || isFullyInside(chunk, bounds)) {
            return 0;
        }

        ChunkPos chunkPos = chunk.getPos();
        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();
        int minY = chunk.getMinBuildHeight();
        int maxY = minY + chunk.getHeight();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int removed = 0;

        for (int y = minY; y < maxY; y++) {
            for (int z = minZ; z < minZ + CHUNK_SIZE; z++) {
                for (int x = minX; x < minX + CHUNK_SIZE; x++) {
                    if (bounds.contains(x + 0.5, y + 0.5, z + 0.5)) {
                        continue;
                    }

                    cursor.set(x, y, z);
                    if (!chunk.getBlockState(cursor).isAir()) {
                        chunk.setBlockState(cursor, Blocks.AIR.defaultBlockState(), false);
                        removed++;
                    }
                }
            }
        }

        return removed;
    }

    /**
     * A rounded cube is convex, so if all eight corners of a chunk's
     * block-center bounding box are inside it, every block center is inside.
     */
    private static boolean isFullyInside(ChunkAccess chunk, CubeWorldBounds bounds) {
        ChunkPos pos = chunk.getPos();
        double minX = pos.getMinBlockX() + 0.5;
        double maxX = pos.getMinBlockX() + CHUNK_SIZE - 0.5;
        double minZ = pos.getMinBlockZ() + 0.5;
        double maxZ = pos.getMinBlockZ() + CHUNK_SIZE - 0.5;
        double minY = chunk.getMinBuildHeight() + 0.5;
        double maxY = chunk.getMinBuildHeight() + chunk.getHeight() - 0.5;

        return bounds.contains(minX, minY, minZ)
            && bounds.contains(minX, minY, maxZ)
            && bounds.contains(minX, maxY, minZ)
            && bounds.contains(minX, maxY, maxZ)
            && bounds.contains(maxX, minY, minZ)
            && bounds.contains(maxX, minY, maxZ)
            && bounds.contains(maxX, maxY, minZ)
            && bounds.contains(maxX, maxY, maxZ);
    }
}
