package dev.cubism.cube;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CubeGravityMathTest {
    private final CubeFaceLayout layout = new CubeFaceLayout(128, -64, 256);

    @Test void flatMiddleOfFaceUsesVanillaStraightDownGravity() {
        CubeGravityMath.Vec3 gravity = CubeGravityMath.airGravity(
            layout, 0.5, layout.centerY() + layout.radius() + 0.5, 0.5);
        assertNull(gravity);
    }

    @Test void roundedEdgeTurnsGravityBetweenFaceNormals() {
        CubeGravityMath.Vec3 gravity = CubeGravityMath.airGravity(
            layout, layout.radius() - 0.5, layout.centerY() + layout.radius(), 0.5);
        assertNotNull(gravity);
        assertTrue(gravity.x() < 0.0, "gravity should pull inward from the east edge");
        assertTrue(gravity.y() < 0.0, "gravity should still pull down toward the top face");
        assertEquals(1.0, gravity.lengthSquared(), 1.0e-9);
    }

    @Test void positionsOutsideAllFaceRegionsHaveNoFaceGravity() {
        assertNull(CubeGravityMath.airGravity(layout, -10000.5, 0.0, 0.5));
    }

    @Test void flightTurnRadiusGrowsAboveTheSurface() {
        assertEquals(12.0, CubeGravityMath.flightRadius(layout, layout.radius()));
        assertEquals(22.0, CubeGravityMath.flightRadius(layout, layout.radius() + 20.0));
    }
}
