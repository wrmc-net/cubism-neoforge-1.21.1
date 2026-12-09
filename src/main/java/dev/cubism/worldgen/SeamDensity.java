package dev.cubism.worldgen;

import dev.cubism.cube.CubeFaceLayout;
import dev.cubism.cube.CubePlanetMath;
import dev.cubism.cube.SeamLayout;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseRouter;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Rewrites Minecraft 1.21.1 density functions from the six upright storage
 * frames into the shared rounded-cube coordinate system.
 *
 * <p>Composition nodes remain in storage coordinates. Only nodes that read
 * world coordinates are transformed: noise, shifts, and vertical gradients.
 * This is important because NoiseChunk's interpolation grid must remain
 * upright on each face.
 */
public final class SeamDensity {
    private static final int FACE_BLEND = 16;

    private final SeamLayout layout;
    private final Map<DensityFunction, DensityFunction> memo = new IdentityHashMap<>();

    public SeamDensity(SeamLayout layout) {
        this.layout = layout;
    }

    public NoiseRouter rewrite(NoiseRouter router) {
        return router.mapAll(this::rewriteNode);
    }

    private DensityFunction rewriteNode(DensityFunction function) {
        DensityFunction cached = this.memo.get(function);
        if (cached != null) {
            return cached;
        }

        DensityFunction rewritten = function;
        if (function instanceof WeirdScaledAccess weird) {
            rewritten = new WeirdScaledDensity(weird, weird.cubism$input(), this.layout, function);
        } else if (function instanceof ShiftedNoiseAccess shifted) {
            rewritten = new ShiftedNoiseDensity(
                shifted.cubism$noise(),
                shifted.cubism$shiftX(),
                shifted.cubism$shiftY(),
                shifted.cubism$shiftZ(),
                shifted.cubism$xzScale(),
                shifted.cubism$yScale(),
                this.layout
            );
        } else if (function instanceof NoiseDensityAccess noise) {
            rewritten = new NoiseDensity(
                noise.cubism$noise(),
                noise.cubism$xzScale(),
                noise.cubism$yScale(),
                this.layout,
                function.codec()
            );
        } else if (function instanceof ShiftNoiseAccess shift) {
            String name = function.getClass().getSimpleName();
            ShiftAxis axis = name.endsWith("ShiftA") ? ShiftAxis.X
                : name.endsWith("ShiftB") ? ShiftAxis.Z : ShiftAxis.CUBE;
            rewritten = new CubeShiftNoise(
                shift.cubism$offsetNoise(), axis, this.layout, function.codec()
            );
        } else if (function instanceof GradientAccess gradient) {
            rewritten = new RadialGradient(
                gradient.cubism$fromY(),
                gradient.cubism$toY(),
                gradient.cubism$fromValue(),
                gradient.cubism$toValue(),
                this.layout,
                function.codec()
            );
        }

        this.memo.put(function, rewritten);
        return rewritten;
    }

    private enum ShiftAxis { X, Z, CUBE }

    private abstract static class Wrapped implements DensityFunction.SimpleFunction {
        private final KeyDispatchDataCodec<? extends DensityFunction> codec;
        private final double min;
        private final double max;

        Wrapped(DensityFunction source) {
            this(source.codec(), source.minValue(), source.maxValue());
        }

        Wrapped(KeyDispatchDataCodec<? extends DensityFunction> codec, double min, double max) {
            this.codec = codec;
            this.min = min;
            this.max = max;
        }

        @Override public double minValue() { return this.min; }
        @Override public double maxValue() { return this.max; }
        @Override public KeyDispatchDataCodec<? extends DensityFunction> codec() { return this.codec; }
    }

    private static DensityFunction.FunctionContext context(DensityFunction.FunctionContext source, int x, int y, int z) {
        return new DensityFunction.FunctionContext() {
            @Override public int blockX() { return x; }
            @Override public int blockY() { return y; }
            @Override public int blockZ() { return z; }
            @Override public net.minecraft.world.level.levelgen.blending.Blender getBlender() {
                return source.getBlender();
            }
        };
    }

    private static CubeFaceLayout.BlockPosition cube(SeamLayout layout, DensityFunction.FunctionContext context) {
        return layout.toCube(layout.faceIndexAt(context.blockX()), context.blockX(), context.blockY(), context.blockZ());
    }

    private static double[] surface(SeamLayout layout, DensityFunction.FunctionContext context) {
        CubeFaceLayout.BlockPosition p = cube(layout, context);
        double[] result = new double[3];
        CubePlanetMath.roundedCubeSurfacePoint(
            p.x(), p.y() - layout.centerY, p.z(), layout.radius, layout.settings().edgeRounding(), result
        );
        return result;
    }

    private static int faceForAxis(int axis, double value) {
        return switch (axis) {
            case 0 -> value >= 0.0 ? 1 : 3; // EAST / WEST
            case 1 -> value >= 0.0 ? 0 : 2; // UP / DOWN
            default -> value >= 0.0 ? 4 : 5; // SOUTH / NORTH
        };
    }

    private static double blendStretched(
        SeamLayout layout,
        DensityFunction.FunctionContext context,
        FaceNoise noise
    ) {
        CubeFaceLayout.BlockPosition p = cube(layout, context);
        double[] relative = {p.x(), p.y() - layout.centerY, p.z()};
        double largest = Math.max(Math.abs(relative[0]), Math.max(Math.abs(relative[1]), Math.abs(relative[2])));
        double sum = 0.0;
        double total = 0.0;
        for (int axis = 0; axis < 3; axis++) {
            double weight = FACE_BLEND - (largest - Math.abs(relative[axis]));
            if (weight <= 0.0) continue;
            int face = faceForAxis(axis, relative[axis]);
            CubeFaceLayout.BlockPosition storage = layout.toStorage(face, p.x(), p.y(), p.z());
            DensityFunction.FunctionContext local = context(context, storage.x(), storage.y(), storage.z());
            sum += weight * noise.sample(local);
            total += weight;
        }
        if (total <= 0.0) {
            int face = layout.faceIndexAt(context.blockX());
            CubeFaceLayout.BlockPosition storage = layout.toStorage(face, p.x(), p.y(), p.z());
            return noise.sample(context(context, storage.x(), storage.y(), storage.z()));
        }
        return sum / total;
    }

    @FunctionalInterface
    private interface FaceNoise {
        double sample(DensityFunction.FunctionContext context);
    }


    private static final class WeirdScaledDensity extends Wrapped {
        private final WeirdScaledAccess original;
        private final DensityFunction input;
        private final SeamLayout layout;

        WeirdScaledDensity(WeirdScaledAccess original, DensityFunction input, SeamLayout layout, DensityFunction source) {
            super(source);
            this.original = original;
            this.input = input;
            this.layout = layout;
        }

        @Override
        public double compute(DensityFunction.FunctionContext context) {
            CubeFaceLayout.BlockPosition p = SeamDensity.cube(this.layout, context);
            DensityFunction.FunctionContext cubeContext = context(context, p.x(), p.y(), p.z());
            return this.original.cubism$transform(cubeContext, this.input.compute(context));
        }
    }

    private static final class NoiseDensity extends Wrapped {
        private final DensityFunction.NoiseHolder noise;
        private final double xzScale;
        private final double yScale;
        private final SeamLayout layout;

        NoiseDensity(DensityFunction.NoiseHolder noise, double xzScale, double yScale,
                     SeamLayout layout, KeyDispatchDataCodec<? extends DensityFunction> codec) {
            super(codec, -noise.maxValue(), noise.maxValue());
            this.noise = noise;
            this.xzScale = xzScale;
            this.yScale = yScale;
            this.layout = layout;
        }

        @Override
        public double compute(DensityFunction.FunctionContext context) {
            if (this.yScale == 0.0) {
                double[] point = surface(this.layout, context);
                return this.noise.getValue(point[0] * this.xzScale, point[1] * this.xzScale, point[2] * this.xzScale);
            }
            if (this.yScale != this.xzScale) {
                return blendStretched(this.layout, context, local ->
                    this.noise.getValue(local.blockX() * this.xzScale, local.blockY() * this.yScale, local.blockZ() * this.xzScale)
                );
            }
            CubeFaceLayout.BlockPosition p = SeamDensity.cube(this.layout, context);
            return this.noise.getValue(p.x() * this.xzScale, p.y() * this.yScale, p.z() * this.xzScale);
        }
    }

    private static final class ShiftedNoiseDensity extends Wrapped {
        private final DensityFunction.NoiseHolder noise;
        private final DensityFunction shiftX;
        private final DensityFunction shiftY;
        private final DensityFunction shiftZ;
        private final double xzScale;
        private final double yScale;
        private final SeamLayout layout;

        ShiftedNoiseDensity(DensityFunction.NoiseHolder noise, DensityFunction shiftX, DensityFunction shiftY,
                            DensityFunction shiftZ, double xzScale, double yScale, SeamLayout layout) {
            super(DensityFunctions.noise(noise.noiseData(), xzScale, yScale));
            this.noise = noise;
            this.shiftX = shiftX;
            this.shiftY = shiftY;
            this.shiftZ = shiftZ;
            this.xzScale = xzScale;
            this.yScale = yScale;
            this.layout = layout;
        }

        private double sample(DensityFunction.FunctionContext context, double x, double y, double z) {
            double sx = this.shiftX.compute(context);
            double sy = this.shiftY.compute(context);
            double sz = this.shiftZ.compute(context);
            return this.noise.getValue(x * this.xzScale + sx, y * this.yScale + sy, z * this.xzScale + sz);
        }

        @Override
        public double compute(DensityFunction.FunctionContext context) {
            if (this.yScale != 0.0 && this.yScale != this.xzScale) {
                return blendStretched(this.layout, context, local ->
                    this.sample(local, local.blockX(), local.blockY(), local.blockZ())
                );
            }
            CubeFaceLayout.BlockPosition p = SeamDensity.cube(this.layout, context);
            if (this.yScale == 0.0) {
                double[] point = surface(this.layout, context);
                return this.sample(context, point[0], point[1], point[2]);
            }
            return this.sample(context, p.x(), p.y(), p.z());
        }
    }

    private static final class CubeShiftNoise extends Wrapped {
        private final DensityFunction.NoiseHolder noise;
        private final ShiftAxis axis;
        private final SeamLayout layout;

        CubeShiftNoise(DensityFunction.NoiseHolder noise, ShiftAxis axis, SeamLayout layout,
                       KeyDispatchDataCodec<? extends DensityFunction> codec) {
            super(codec, -noise.maxValue() * 4.0, noise.maxValue() * 4.0);
            this.noise = noise;
            this.axis = axis;
            this.layout = layout;
        }

        @Override
        public double compute(DensityFunction.FunctionContext context) {
            if (this.axis == ShiftAxis.CUBE) {
                CubeFaceLayout.BlockPosition p = SeamDensity.cube(this.layout, context);
                return this.noise.getValue(p.x() * 0.25, p.y() * 0.25, p.z() * 0.25) * 4.0;
            }
            double[] p = surface(this.layout, context);
            double x = p[0] * 0.25, y = p[1] * 0.25, z = p[2] * 0.25;
            return (this.axis == ShiftAxis.X
                ? this.noise.getValue(x, y, z)
                : this.noise.getValue(z, x, y)) * 4.0;
        }
    }

    private static final class RadialGradient extends Wrapped {
        private final int fromY;
        private final int toY;
        private final double fromValue;
        private final double toValue;
        private final SeamLayout layout;

        RadialGradient(int fromY, int toY, double fromValue, double toValue, SeamLayout layout,
                       KeyDispatchDataCodec<? extends DensityFunction> codec) {
            super(codec, Math.min(fromValue, toValue), Math.max(fromValue, toValue));
            this.fromY = fromY;
            this.toY = toY;
            this.fromValue = fromValue;
            this.toValue = toValue;
            this.layout = layout;
        }

        @Override
        public double compute(DensityFunction.FunctionContext context) {
            CubeFaceLayout.BlockPosition p = SeamDensity.cube(this.layout, context);
            double height = CubePlanetMath.roundedCubeDistance(
                p.x(), p.y() - this.layout.centerY, p.z(), this.layout.radius, this.layout.settings().edgeRounding()
            );
            double virtualY = height >= 0.0 ? this.layout.surfaceY + height
                : this.layout.surfaceY - CubePlanetMath.vanillaDepth(
                    (float) -height, CubePlanetMath.DEFAULT_DEEPSLATE_DEPTH, CubePlanetMath.DEFAULT_CORE_DEPTH
                );
            double t = Math.max(0.0, Math.min(1.0, (virtualY - this.fromY) / (double) (this.toY - this.fromY)));
            return this.fromValue + t * (this.toValue - this.fromValue);
        }
    }
}
