package dev.cubism.cube;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CubePlanetMathTest {
    @Test void radiusAndCenterRespectMinimumDiameter() {
        assertEquals(56, CubePlanetMath.getRadiusBlocks(1));
        assertEquals(8, CubePlanetMath.getCenterY(1));
        assertEquals(192, CubePlanetMath.getRadiusBlocks(24));
    }
    @Test void depthMappingRoundTripsAcrossAllRegions() {
        for (float depth : new float[] {0, 4, 16, 32, 64, 96, 128, 160, 256}) {
            float mapped = CubePlanetMath.vanillaDepth(depth, 64, 128);
            assertEquals(depth, CubePlanetMath.crustDepth(mapped, 64, 128), 1.0e-4,
                "depth round trip at " + depth);
        }
    }
    @Test void roundedCubeDistanceHasExpectedSign() {
        assertTrue(CubePlanetMath.roundedCubeDistance(0, 0, 0, 10, 2) < 0);
        assertEquals(0.0, CubePlanetMath.roundedCubeDistance(10, 0, 0, 10, 2), 1.0e-9);
        assertTrue(CubePlanetMath.roundedCubeDistance(12, 0, 0, 10, 2) > 0);
    }
    @Test void edgeRoundingIsClampedToSupportedRange() {
        CubePlanetMath.setEdgeRounding(Integer.MIN_VALUE);
        assertEquals(CubePlanetMath.MIN_EDGE_ROUNDING, CubePlanetMath.edgeRounding());
        CubePlanetMath.setEdgeRounding(Integer.MAX_VALUE);
        assertEquals(CubePlanetMath.MAX_EDGE_ROUNDING, CubePlanetMath.edgeRounding());
        CubePlanetMath.setEdgeRounding(CubePlanetMath.DEFAULT_EDGE_ROUNDING);
    }
}
