package dev.cubism.cube;

import dev.cubism.worldgen.CubeSettings;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SeamLayoutTest {
    @Test
    void derivesDimensionsFromPersistentWorldSettings() {
        SeamLayout layout = new SeamLayout(new CubeSettings(24, 16, Direction.UP));

        assertEquals(192, layout.radius);
        assertEquals(-128, layout.centerY);
        assertEquals(64, layout.surfaceY);
        assertEquals(256, layout.openHeight);
        assertTrue(layout.spacing > 2 * (layout.radius + layout.openHeight));
    }

    @Test
    void allSixStorageRegionsHaveDistinctOwners() {
        SeamLayout layout = new SeamLayout(CubeSettings.DEFAULT);

        for (int face = 0; face < SeamLayout.FACE_COUNT; face++) {
            int centerX = layout.offsetX(face);
            assertEquals(face, layout.regionAt(centerX, 0));
            assertTrue(layout.inRegion(centerX, 0));
            assertFalse(layout.inRegion(centerX, layout.spacing / 2));
        }
    }

    @Test
    void faceCoordinatesRoundTripThroughCubeSpace() {
        SeamLayout layout = new SeamLayout(CubeSettings.DEFAULT);

        for (int face = 0; face < SeamLayout.FACE_COUNT; face++) {
            int sx = layout.offsetX(face) + 13;
            int sy = layout.centerY + 29;
            int sz = -17;

            CubeFaceLayout.BlockPosition cube = layout.toCube(face, sx, sy, sz);
            CubeFaceLayout.BlockPosition storage = layout.toStorage(face, cube.x(), cube.y(), cube.z());

            assertEquals(sx, storage.x());
            assertEquals(sy, storage.y());
            assertEquals(sz, storage.z());
        }
    }

    @Test
    void everyFaceOwnsItsSurfaceNormal() {
        SeamLayout layout = new SeamLayout(CubeSettings.DEFAULT);
        int[][] normals = {
            {0, 1, 0}, {1, 0, 0}, {0, -1, 0},
            {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}
        };

        for (int face = 0; face < normals.length; face++) {
            int[] normal = normals[face];
            CubeFaceLayout.BlockPosition storage = layout.toStorage(
                face,
                normal[0] * layout.radius,
                layout.centerY + normal[1] * layout.radius,
                normal[2] * layout.radius
            );
            assertEquals(face, layout.regionAt(storage.x(), storage.z()));
        }
    }
}
