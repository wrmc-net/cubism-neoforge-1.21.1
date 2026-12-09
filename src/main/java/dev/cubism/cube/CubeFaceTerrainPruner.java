package dev.cubism.cube;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * Clears temporary terrain outside the owning upright face wedge.
 *
 * <p>All six face strips are generated as ordinary upright terrain first.
 * Surrounding wedge terrain is retained through carvers, surface rules,
 * structures, and biome decoration so those stages can inspect neighbors.
 * This final pass removes temporary terrain belonging to other face frames.
 */
public final class CubeFaceTerrainPruner {
    private static final int CHUNK_SIZE = 16;
    private static final int SECTION_SIZE = 16;

    private CubeFaceTerrainPruner() {
    }

    /**
     * Removes blocks not owned by the face wedge containing their storage
     * coordinates. Empty chunks outside every face strip are ignored.
     *
     * @return number of non-air blocks replaced with air
     */
    public static int prune(ChunkAccess chunk, CubeFaceLayout layout) {
        if (layout.emptyChunk(
            chunk.getPos().getMinBlockX(), chunk.getPos().getMaxBlockX(),
            chunk.getPos().getMinBlockZ(), chunk.getPos().getMaxBlockZ()
        )) {
            return 0;
        }

        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int minY = chunk.getMinBuildHeight();
        LevelChunkSection[] sections = chunk.getSections();
        int removed = 0;

        for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
            LevelChunkSection section = sections[sectionIndex];
            if (section.hasOnlyAir()) {
                continue;
            }

            int sectionMinY = minY + sectionIndex * SECTION_SIZE;
            if (isSectionFullyInsideWedge(minX, minZ, sectionMinY, layout)) {
                continue;
            }

            for (int localY = 0; localY < SECTION_SIZE; localY++) {
                int y = sectionMinY + localY;
                for (int localZ = 0; localZ < CHUNK_SIZE; localZ++) {
                    int z = minZ + localZ;
                    for (int localX = 0; localX < CHUNK_SIZE; localX++) {
                        int x = minX + localX;
                        if (layout.insideWedge(x, y, z)) {
                            continue;
                        }

                        if (!section.getBlockState(localX, localY, localZ).isAir()) {
                            // Noise generation may still hold the section palette lock.
                            // Use the unlocked write path, as in CubeTerrainPruner.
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
     * Each face wedge is convex. If all eight corners of a section's
     * block-center bounds belong to its wedge, every block center does.
     */
    private static boolean isSectionFullyInsideWedge(
        int minChunkX,
        int minChunkZ,
        int minSectionY,
        CubeFaceLayout layout
    ) {
        int maxChunkX = minChunkX + CHUNK_SIZE - 1;
        int maxChunkZ = minChunkZ + CHUNK_SIZE - 1;
        int maxSectionY = minSectionY + SECTION_SIZE - 1;

        return layout.insideWedge(minChunkX, minSectionY, minChunkZ)
            && layout.insideWedge(minChunkX, minSectionY, maxChunkZ)
            && layout.insideWedge(minChunkX, maxSectionY, minChunkZ)
            && layout.insideWedge(minChunkX, maxSectionY, maxChunkZ)
            && layout.insideWedge(maxChunkX, minSectionY, minChunkZ)
            && layout.insideWedge(maxChunkX, minSectionY, maxChunkZ)
            && layout.insideWedge(maxChunkX, maxSectionY, minChunkZ)
            && layout.insideWedge(maxChunkX, maxSectionY, maxChunkZ);
    }
}
