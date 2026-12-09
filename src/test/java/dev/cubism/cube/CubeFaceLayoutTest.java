package dev.cubism.cube;

import org.junit.jupiter.api.Test;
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

    @Test void allSixFaceStripsHaveAnUprightWedge() {
        for (int face = 0; face < CubeFaceLayout.Face.values().length; face++) {
            int offset = layout.offsetX(face);
            assertTrue(layout.insideWedge(offset, layout.centerY() + 32, 0), "face " + face + " center");
            assertFalse(layout.insideWedge(offset + 64, layout.centerY() + 32, 0), "face " + face + " beyond diagonal");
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
        // The first face strip is centered on X=0 and extends from -400 to 399.
        // This chunk is genuinely outside that strip, unlike the old -32..-17 case.
        assertTrue(layout.emptyChunk(-416, -401, -32, -17));
        assertFalse(layout.emptyChunk(0, 15, 0, 15));
        assertEquals(Integer.MIN_VALUE, layout.generationFloor(-416, -401, -32, -17));
    }

    @Test void neighborChunkCollectionFindsTheFaceAcrossAnApproachingEdge() {
        java.util.Set<Long> chunks = new java.util.HashSet<>();
        // The viewer is eight blocks from the +X edge of the UP face. The
        // EAST face should be prefetched even before the player crosses.
        layout.collectNeighborChunks(120, 64, 0, 1, chunks);
        assertFalse(chunks.isEmpty());
        assertTrue(chunks.stream().anyMatch(key -> {
            int chunkX = (int) key.longValue();
            int chunkZ = (int) (key.longValue() >>> 32);
            return layout.regionAt(chunkX * 16 + 8, chunkZ * 16 + 8) == 1;
        }));
        assertFalse(chunks.stream().anyMatch(key -> {
            int chunkX = (int) key.longValue();
            int chunkZ = (int) (key.longValue() >>> 32);
            return layout.regionAt(chunkX * 16 + 8, chunkZ * 16 + 8) == 2;
        }), "the opposite DOWN face is not within one chunk of the viewer");
    }

    @Test void invalidFaceIndicesAreRejected() {
        assertThrows(IndexOutOfBoundsException.class, () -> layout.offsetX(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> layout.rotation(6));
    }
}
