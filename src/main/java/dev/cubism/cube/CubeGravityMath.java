package dev.cubism.cube;

/**
 * Version-independent cube-surface gravity math, adapted from Cubism's upstream
 * CubeGravity implementation.
 *
 * <p>This first port covers the continuous gravity field above a stored face.
 * The Minecraft-facing entity movement, camera basis, space-region hand-off,
 * and exosphere fade are separate integration work and are intentionally not
 * implied by this utility.
 */
public final class CubeGravityMath {
    /** The turn over an edge never gets sharper than this radius. */
    public static final int MIN_TURN_RADIUS = 12;
    private static final double FLIGHT_RADIUS_RATE = 0.5;
    private static final double STRAIGHT_DOWN_EPSILON_SQUARED = 1.0E-6;

    /** Small immutable vector so this math can be tested without Minecraft classes. */
    public record Vec3(double x, double y, double z) {
        public double lengthSquared() {
            return this.x * this.x + this.y * this.y + this.z * this.z;
        }

        public Vec3 scale(double factor) {
            return new Vec3(this.x * factor, this.y * factor, this.z * factor);
        }

        public Vec3 normalize() {
            double length = Math.sqrt(this.lengthSquared());
            if (length < 1.0E-12) {
                throw new IllegalStateException("Cannot normalize a zero-length gravity vector");
            }
            return this.scale(1.0 / length);
        }
    }

    private CubeGravityMath() {
    }

    /** The edge-turn radius used by walking and elytra gravity. */
    public static int turnRadius() {
        return Math.max(MIN_TURN_RADIUS, CubePlanetMath.edgeRounding());
    }

    /**
     * The wider turn radius used for creative/spectator flight. It grows with
     * height above the cube so the field can eventually blend into space.
     */
    public static double flightRadius(CubeFaceLayout layout, double level) {
        return turnRadius() + FLIGHT_RADIUS_RATE * Math.max(0.0, level - layout.radius());
    }

    /** Returns null when gravity is exactly straight down on this face. */
    public static Vec3 airGravity(CubeFaceLayout layout, double x, double y, double z) {
        return airGravity(layout, x, y, z, turnRadius());
    }

    /**
     * Direction of gravity at a continuous position in one of the six upright
     * face-storage wedges. A null result means vanilla straight-down gravity.
     */
    public static Vec3 airGravity(CubeFaceLayout layout, double x, double y, double z, double radius) {
        int blockX = floor(x);
        if (!layout.inRegion(blockX, floor(z))) {
            return null;
        }

        int face = layout.faceIndexAt(blockX);
        double cx = x - layout.offsetX(face) - 0.5;
        double cy = y - layout.centerY() - 0.5;
        double cz = z - 0.5;

        double core = levelCore(Math.abs(cx), Math.abs(cy), Math.abs(cz), radius);
        double dx = cx - clamp(cx, -core, core);
        double dy = cy - clamp(cy, -core, core);
        double dz = cz - clamp(cz, -core, core);

        // Most of a face needs no custom gravity at all.
        if (dy > 0.0 && dx * dx + dz * dz < STRAIGHT_DOWN_EPSILON_SQUARED * dy * dy) {
            return null;
        }
        return levelNormal(dx, dy, dz);
    }

    /** Inward normal of a rounded cube level, using the upstream 2.5-power norm. */
    private static Vec3 levelNormal(double dx, double dy, double dz) {
        double nx = dx * Math.sqrt(Math.abs(dx));
        double ny = dy * Math.sqrt(Math.abs(dy));
        double nz = dz * Math.sqrt(Math.abs(dz));
        double length = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (length < 1.0E-12) {
            return null;
        }
        return new Vec3(-nx / length, -ny / length, -nz / length);
    }

    /** Half-size of the axis-aligned core box for the rounded level through a point. */
    private static double levelCore(double ax, double ay, double az, double radius) {
        double max = Math.max(ax, Math.max(ay, az));
        if (radius <= 0.0) {
            return max - 1.0E-6;
        }

        double mid = Math.max(Math.min(ax, ay), Math.min(Math.max(ax, ay), az));
        if (mid <= max - radius) {
            return max - radius;
        }
        if (power(ax) + power(ay) + power(az) <= power(radius)) {
            return 0.0;
        }

        double low = Math.max(0.0, max - radius);
        double high = max;
        for (int i = 0; i < 40; i++) {
            double half = (low + high) * 0.5;
            if (boxPower(ax, ay, az, half) > power(radius)) {
                low = half;
            } else {
                high = half;
            }
        }
        return (low + high) * 0.5;
    }

    private static double boxPower(double ax, double ay, double az, double half) {
        return power(Math.max(ax - half, 0.0))
            + power(Math.max(ay - half, 0.0))
            + power(Math.max(az - half, 0.0));
    }

    /** value to the power 2.5, written without Math.pow for the hot gravity path. */
    private static double power(double value) {
        return value * value * Math.sqrt(value);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int floor(double value) {
        return (int) Math.floor(value);
    }
}
