package dev.cubism.cube;

/**
 * Spatial queries for the rounded cube planet.
 *
 * <p>Coordinates are expressed in the planet's cube frame, with the planet
 * centre at (0, centerY, 0). This class deliberately contains no Minecraft
 * dependencies so chunk-generation hooks and unit tests use identical rules.
 */
public final class CubeWorldBounds {
    private final double radius;
    private final int rounding;
    private final double centerY;

    public CubeWorldBounds(double radius, int rounding, double centerY) {
        if (!Double.isFinite(radius) || radius <= 0.0) {
            throw new IllegalArgumentException("radius must be finite and positive");
        }
        if (rounding < 0 || rounding > radius) {
            throw new IllegalArgumentException("rounding must be between zero and radius");
        }
        if (!Double.isFinite(centerY)) {
            throw new IllegalArgumentException("centerY must be finite");
        }
        this.radius = radius;
        this.rounding = rounding;
        this.centerY = centerY;
    }

    public static CubeWorldBounds fromSettings(int diameterChunks, int rounding) {
        return new CubeWorldBounds(
            CubePlanetMath.getRadiusBlocks(diameterChunks),
            rounding,
            CubePlanetMath.getCenterY(diameterChunks)
        );
    }

    /** True when a point lies on or inside the rounded cube surface. */
    public boolean contains(double x, double y, double z) {
        return signedDistance(x, y, z) <= 0.0;
    }

    /** Signed distance to the planet surface; negative is inside, positive is outside. */
    public double signedDistance(double x, double y, double z) {
        return CubePlanetMath.roundedCubeDistance(x, y - this.centerY, z, this.radius, this.rounding);
    }

    /**
     * Tests whether an axis-aligned X/Z chunk column intersects the planet at
     * the supplied Y coordinate. The closest point on the rectangle is used,
     * so chunks touching the rounded boundary are retained rather than
     * accidentally discarded.
     */
    public boolean chunkIntersects(int chunkX, int chunkZ, int chunkSize, double y) {
        if (chunkSize <= 0) {
            throw new IllegalArgumentException("chunkSize must be positive");
        }
        double minX = (double) chunkX * chunkSize;
        double minZ = (double) chunkZ * chunkSize;
        double maxX = minX + chunkSize;
        double maxZ = minZ + chunkSize;
        double closestX = clamp(0.0, minX, maxX);
        double closestZ = clamp(0.0, minZ, maxZ);
        return contains(closestX, y, closestZ);
    }

    public double radius() {
        return this.radius;
    }

    public int rounding() {
        return this.rounding;
    }

    public double centerY() {
        return this.centerY;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
