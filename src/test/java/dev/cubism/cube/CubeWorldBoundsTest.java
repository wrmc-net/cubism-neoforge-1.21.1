package dev.cubism.cube;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CubeWorldBoundsTest {
    @Test
    void pointsInsideOnAndOutsideRoundedCubeAreClassified() {
        CubeWorldBounds bounds = new CubeWorldBounds(10, 2, 0);

        assertTrue(bounds.contains(0, 0, 0));
        assertTrue(bounds.contains(10, 0, 0));
        assertFalse(bounds.contains(10.01, 0, 0));
        assertFalse(bounds.contains(10, 10, 10));
    }

    @Test
    void centerYIsAppliedToWorldCoordinates() {
        CubeWorldBounds bounds = new CubeWorldBounds(10, 2, -64);

        assertTrue(bounds.contains(0, -64, 0));
        assertTrue(bounds.contains(0, -54, 0));
        assertFalse(bounds.contains(0, -53.99, 0));
    }

    @Test
    void chunkIntersectionKeepsTouchingChunksAndRejectsDistantChunks() {
        CubeWorldBounds bounds = new CubeWorldBounds(16, 4, 0);

        assertTrue(bounds.chunkIntersects(0, 0, 16, 0));
        assertTrue(bounds.chunkIntersects(1, 0, 16, 0));
        assertFalse(bounds.chunkIntersects(2, 2, 16, 0));
    }

    @Test
    void verticalChunkIntersectionRejectsChunksOutsideThePlanet() {
        CubeWorldBounds bounds = new CubeWorldBounds(16, 4, 0);

        assertTrue(bounds.chunkIntersects(0, 0, 16, -15, 16));
        assertFalse(bounds.chunkIntersects(0, 0, 16, 32, 48));
        assertFalse(bounds.chunkIntersects(3, 3, 16, -15, 16));
        assertThrows(IllegalArgumentException.class,
            () -> bounds.chunkIntersects(0, 0, 16, 16, 16));
    }

    @Test
    void settingsFactoryUsesPlanetDimensions() {
        CubeWorldBounds bounds = CubeWorldBounds.fromSettings(24, 16);

        assertEquals(192.0, bounds.radius());
        assertEquals(CubePlanetMath.getCenterY(24), bounds.centerY());
        assertEquals(16, bounds.rounding());
    }

    @Test
    void invalidDimensionsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new CubeWorldBounds(0, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new CubeWorldBounds(10, 11, 0));
        assertThrows(IllegalArgumentException.class, () -> new CubeWorldBounds(Double.NaN, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new CubeWorldBounds(10, 1, Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> new CubeWorldBounds(10, 1, 0).chunkIntersects(0, 0, 0, 0));
    }
}
