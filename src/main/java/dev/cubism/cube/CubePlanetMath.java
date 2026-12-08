package dev.cubism.cube;

/**
 * Version-independent geometry and crust-depth math for a Cubism planet.
 * Ported from the upstream implementation; this class deliberately has no
 * Minecraft or loader dependencies so it can be checked independently.
 */
public final class CubePlanetMath {
    /** Pocket Edition: 112 blocks across, about the surface of an old Pocket Edition world of 256 by 256 blocks. */
    public static final int MIN_DIAMETER_CHUNKS = 7;
    /** Tiny, the smallest cube with the full vanilla crust under its surface. */
    public static final int TINY_DIAMETER_CHUNKS = 24;
    /** About 1,000,000 blocks across. */
    public static final int MAX_DIAMETER_CHUNKS = 62500;
    public static final int TOP_SURFACE_Y = 64;
    public static final int CRUST_THICKNESS = 128;
    public static final int COLUMN_MIN_Y = -64;
    public static final int COLUMN_STEP = 64;
    public static final int MAX_CRUST_DEPTH = 512;
    public static final int DEFAULT_DEEPSLATE_DEPTH = 64;
    public static final int DEFAULT_CORE_DEPTH = 128;
    public static final int BUILD_TOP_Y = 320;

    private CubePlanetMath() {
    }

    public static int getRadiusBlocks(int diameterChunks) {
        return Math.max(MIN_DIAMETER_CHUNKS, diameterChunks) * 8;
    }

    public static int getCenterY(int diameterChunks) {
        return TOP_SURFACE_Y - getRadiusBlocks(diameterChunks);
    }

    public static int columnMinY(int coreDepth) {
        int extra = coreDepth - CRUST_THICKNESS;
        return extra <= 0 ? COLUMN_MIN_Y : COLUMN_MIN_Y - COLUMN_STEP * ceilDiv(extra, COLUMN_STEP);
    }

    private static int ceilDiv(int value, int divisor) {
        return -Math.floorDiv(-value, divisor);
    }

    public static int getInnerBedrockRadius(int diameterChunks, int coreDepth) {
        int radius = getRadiusBlocks(diameterChunks);
        return Math.max(1, radius - coreDepth);
    }

    private static final float KEPT_DEPTH = 16.0F;

    private static float keptDepth(int deepslateDepth) {
        return Math.min(KEPT_DEPTH, deepslateDepth / 2.0F);
    }

    /** Maps vanilla depth below the surface into the stretched crust of this cube. */
    public static float vanillaDepth(float depth, int deepslateDepth, int coreDepth) {
        float kept = keptDepth(deepslateDepth);
        if (depth <= kept) {
            return depth;
        }
        if (depth <= deepslateDepth) {
            return kept + (depth - kept) * (64.0F - kept) / (deepslateDepth - kept);
        }
        if (depth <= coreDepth) {
            return 64.0F + (depth - deepslateDepth) * 64.0F / (coreDepth - deepslateDepth);
        }
        return 128.0F + depth - coreDepth;
    }

    /** Inverse of {@link #vanillaDepth(float, int, int)}. */
    public static float crustDepth(float vanillaDepth, int deepslateDepth, int coreDepth) {
        float kept = keptDepth(deepslateDepth);
        if (vanillaDepth <= kept) {
            return vanillaDepth;
        }
        if (vanillaDepth <= 64.0F) {
            return kept + (vanillaDepth - kept) * (deepslateDepth - kept) / (64.0F - kept);
        }
        if (vanillaDepth <= 128.0F) {
            return deepslateDepth + (vanillaDepth - 64.0F) * (coreDepth - deepslateDepth) / 64.0F;
        }
        return coreDepth + vanillaDepth - 128.0F;
    }

    public static final int MIN_EDGE_ROUNDING = 2;
    public static final int MAX_EDGE_ROUNDING = 96;
    public static final int DEFAULT_EDGE_ROUNDING = 16;
    private static volatile int edgeRounding = DEFAULT_EDGE_ROUNDING;

    public static int edgeRounding() {
        return edgeRounding;
    }

    public static void setEdgeRounding(int rounding) {
        edgeRounding = clamp(rounding, MIN_EDGE_ROUNDING, MAX_EDGE_ROUNDING);
    }

    /** Signed distance from a cube with rounded edges and corners; negative values are inside. */
    public static double roundedCubeDistance(double dx, double dy, double dz, double radius, int rounding) {
        double core = radius - rounding;
        double qx = Math.abs(dx) - core;
        double qy = Math.abs(dy) - core;
        double qz = Math.abs(dz) - core;
        double ox = Math.max(qx, 0.0);
        double oy = Math.max(qy, 0.0);
        double oz = Math.max(qz, 0.0);
        return Math.sqrt(ox * ox + oy * oy + oz * oz)
            + Math.min(Math.max(qx, Math.max(qy, qz)), 0.0) - rounding;
    }

    /** Writes the nearest point on the rounded cube surface into {@code out}. */
    public static void roundedCubeSurfacePoint(double dx, double dy, double dz, double radius, int rounding, double[] out) {
        if (out == null || out.length < 3) {
            throw new IllegalArgumentException("out must contain at least three doubles");
        }
        double core = radius - rounding;
        double cx = clamp(dx, -core, core);
        double cy = clamp(dy, -core, core);
        double cz = clamp(dz, -core, core);
        double ex = dx - cx;
        double ey = dy - cy;
        double ez = dz - cz;
        double length = Math.sqrt(ex * ex + ey * ey + ez * ez);
        if (length > 1.0e-6) {
            double scale = rounding / length;
            out[0] = cx + ex * scale;
            out[1] = cy + ey * scale;
            out[2] = cz + ez * scale;
            return;
        }
        out[0] = dx;
        out[1] = dy;
        out[2] = dz;
        double ax = Math.abs(dx);
        double ay = Math.abs(dy);
        double az = Math.abs(dz);
        if (ay >= ax && ay >= az) {
            out[1] = Math.copySign(radius, dy);
        } else if (ax >= az) {
            out[0] = Math.copySign(radius, dx);
        } else {
            out[2] = Math.copySign(radius, dz);
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
