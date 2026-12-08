package dev.cubism.cube;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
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
    private static final int SECTION_SIZE = 16;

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
     * <p>Only non-empty sections are visited. The previous whole-chunk scan
     * examined every block position across the full 640-block dimension height
     * for every intersecting chunk, even though most sections contain only air.
     * That made initial world creation spend an unreasonable amount of time in
     * synchronous chunk generation. Section-level convexity checks also avoid
     * scanning sections wholly inside the planet.
     *
     * @return number of non-air blocks replaced with air
     */
    public static int prune(ChunkAccess chunk, CubeWorldBounds bounds) {
        if (!intersects(chunk, bounds)) {
            return 0;
        }

        ChunkPos chunkPos = chunk.getPos();
        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();
        int minBuildY = chunk.getMinBuildHeight();
        LevelChunkSection[] sections = chunk.getSections();
        int removed = 0;

        for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
            LevelChunkSection section = sections[sectionIndex];
            if (section.hasOnlyAir()) {
                continue;
            }

            int sectionMinY = minBuildY + sectionIndex * SECTION_SIZE;
            if (isSectionFullyInside(minX, minZ, sectionMinY, bounds)) {
                continue;
            }

            for (int localY = 0; localY < SECTION_SIZE; localY++) {
                int y = sectionMinY + localY;
                for (int localZ = 0; localZ < CHUNK_SIZE; localZ++) {
                    int z = minZ + localZ;
                    for (int localX = 0; localX < CHUNK_SIZE; localX++) {
                        int x = minX + localX;
                        if (bounds.contains(x + 0.5, y + 0.5, z + 0.5)) {
                            continue;
                        }

                        int localX = x - minX;
                        int localY = y - sectionMinY;
                        int localZ = z - minZ;
                        if (!section.getBlockState(localX, localY, localZ).isAir()) {
                            // fillFromNoise locks every section before invoking doFill.
                            // Use the section's unlocked write path rather than
                            // ChunkAccess.setBlockState, which tries to acquire the
                            // already-held palette lock and blocks this worker forever.
                            section.setBlockState(
                                localX,
                                localY,
                                localZ,
                                Blocks.AIR.defaultBlockState(),
                                false
                            );
                            removed++;
                        }
                    }
                }
            }
        }

        return removed;
    }

    /**
     * A rounded cube is convex, so if all eight corners of a section's
     * block-center bounding box are inside it, every block center is inside.
     */
    private static boolean isSectionFullyInside(
        int minChunkX,
        int minChunkZ,
        int minSectionY,
        CubeWorldBounds bounds
    ) {
        double minX = minChunkX + 0.5;
        double maxX = minChunkX + CHUNK_SIZE - 0.5;
        double minY = minSectionY + 0.5;
        double maxY = minSectionY + SECTION_SIZE - 0.5;
        double minZ = minChunkZ + 0.5;
        double maxZ = minChunkZ + CHUNK_SIZE - 0.5;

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
