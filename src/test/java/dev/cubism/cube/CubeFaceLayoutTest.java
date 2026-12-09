package dev.cubism.cube;

import org.junit.jupiter.api.Test;
import net.minecraft.world.level.ChunkPos;
import static org.junit.jupiter.api.Assertions.*;

class CubeFaceLayoutTest {
    private final CubeFaceLayout layout = new CubeFaceLayout(128, -64, 256);

    @Test void allSixFacesRoundTripBlockCoordinates() {
        for (int face = 0; face < 6; face++) {
            for (int[] point : new int[][] {{0, 64, 0}, {17, -20, -31}, {-127, 200, 91}}) {
                CubeFaceLayout.BlockPosition cube =
                    layout.toCube(face, point[0] + layout.offsetX(face), point[1], point[2]);
                CubeFaceLayout.BlockPosition storage =
                    layout.toStorage(face, cube.x(), cube.y(), cube.z());
                assertEquals(point[0] + layout.offsetX(face), storage.x(), "face " + face);
                assertEquals(point[1], storage.y(), "face " + face);
                assertEquals(point[2], storage.z(), "face " + face);
            }
        }
    }

    @Test void eachFaceOwnsItsOutwardNormal() {
        int[][] normals = {{0, 1, 0}, {1, 0, 0}, {0, -1, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}};
        for (int face = 0; face < normals.length; face++) {
            int[] n = normals[face];
            assertEquals(face, layout.ownerFace(n[0] * 10, -64 + n[1] * 10, n[2] * 10));
        }
    }

    @Test void faceStorageStripsDoNotOverlap() {
        for (int face = 0; face < 6; face++) {
            int x = layout.offsetX(face);
            assertEquals(face, layout.regionAt(x, 0));
            assertEquals(-1, layout.regionAt(x, layout.spacing() / 2));
        }
    }

    @Test void wedgeGenerationFloorTracksTheLowestUsefulFaceSection() {
        // Face UP occupies the first strip. Near its center, the wedge floor is
        // lower than it is near the diagonal edge.
        int centerFloor = layout.generationFloor(0, 15, 0, 15);
        int edgeFloor = layout.generationFloor(112, 127, 0, 15);
        assertTrue(centerFloor < edgeFloor);
        assertEquals(0, Math.floorMod(centerFloor, 16));
        assertEquals(0, Math.floorMod(edgeFloor, 16));
    }

    @Test void chunksOutsideEveryFaceStripAreMarkedEmpty() {
        assertTrue(layout.emptyChunk(-32, -17, -32, -17));
        assertFalse(layout.emptyChunk(0, 15, 0, 15));
        assertEquals(Integer.MIN_VALUE, layout.generationFloor(-32, -17, -32, -17));
    }

    @Test void chunkPositionOverloadsMatchTheUpstreamInclusiveBoundsRule() {
        ChunkPos center = new ChunkPos(0, 0);
        ChunkPos edge = new ChunkPos(7, 0);
        assertEquals(
            layout.generationFloor(center.getMinBlockX(), center.getMaxBlockX(), center.getMinBlockZ(), center.getMaxBlockZ()),
            layout.generationFloor(center)
        );
        assertEquals(
            layout.generationFloor(edge.getMinBlockX(), edge.getMaxBlockX(), edge.getMinBlockZ(), edge.getMaxBlockZ()),
            layout.generationFloor(edge)
        );
    }

    @Test void chunkPositionEmptyDetectionMatchesFourCornerRegionTest() {
        ChunkPos outside = new ChunkPos(-2, -2);
        ChunkPos face = new ChunkPos(0, 0);
        assertEquals(
            layout.emptyChunk(outside.getMinBlockX(), outside.getMaxBlockX(), outside.getMinBlockZ(), outside.getMaxBlockZ()),
            layout.emptyChunk(outside)
        );
        assertFalse(layout.emptyChunk(face));
    }

    @Test void invalidFaceIndicesAreRejected() {
        assertThrows(IndexOutOfBoundsException.class, () -> layout.offsetX(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> layout.rotation(6));
    }
}
