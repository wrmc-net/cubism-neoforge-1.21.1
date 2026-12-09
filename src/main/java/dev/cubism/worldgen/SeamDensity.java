package dev.cubism.worldgen;

import dev.cubism.cube.CubeFaceLayout;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.NoiseRouter;

import java.util.Objects;

/**
 * Rewrites vanilla noise leaves so each face samples the shared cube-space
 * field. Directionally stretched noise is sampled in each face's upright
 * frame and blended near shared edges.
 *
 * <p>Only noise leaves are wrapped; density composition and interpolation
 * remain in the local storage frame.
 */
public final class SeamDensity {
    private static final int EDGE_BLEND_BLOCKS = 16;

    private SeamDensity() {
    }

    public static NoiseRouter rewrite(NoiseRouter router, CubeFaceLayout layout) {
        Objects.requireNonNull(router, "router");
        Objects.requireNonNull(layout, "layout");
        return router.mapAll(node -> {
            if (isNoiseNode(node)) {
                if (isStretchedNoise(node)) {
                    return new FaceBlend(node, layout);
                }
                return new ToCube(node, layout);
            }
            return node;
        });
    }

    private static boolean isNoiseNode(DensityFunction node) {
        return node.getClass().getName().equals(
            "net.minecraft.world.level.levelgen.DensityFunctions$Noise"
        );
    }

    private static boolean isStretchedNoise(DensityFunction node) {
        try {
            var xzMethod = node.getClass().getDeclaredMethod("xzScale");
            var yMethod = node.getClass().getDeclaredMethod("yScale");
            xzMethod.setAccessible(true);
            yMethod.setAccessible(true);
            double xzScale = (double) xzMethod.invoke(node);
            double yScale = (double) yMethod.invoke(node);
            return yScale != 0.0 && yScale != xzScale;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to inspect vanilla noise scales", exception);
        }
    }

    private static DensityFunction.FunctionContext at(
        DensityFunction.FunctionContext original, int x, int y, int z
    ) {
        return new DensityFunction.FunctionContext() {
            @Override public int blockX() { return x; }
            @Override public int blockY() { return y; }
            @Override public int blockZ() { return z; }
            @Override public net.minecraft.world.level.levelgen.blending.Blender getBlender() {
                return original.getBlender();
            }
        };
    }

    private record ToCube(DensityFunction input, CubeFaceLayout layout) implements DensityFunction {
        @Override
        public double compute(FunctionContext context) {
            int face = this.layout.faceIndexAt(context.blockX());
            CubeFaceLayout.BlockPosition cube = this.layout.toCube(
                face, context.blockX(), context.blockY(), context.blockZ()
            );
            return this.input.compute(at(context, cube.x(), cube.y(), cube.z()));
        }

        @Override
        public void fillArray(double[] values, ContextProvider provider) {
            for (int i = 0; i < values.length; i++) {
                values[i] = this.compute(provider.forIndex(i));
            }
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(new ToCube(this.input.mapAll(visitor), this.layout));
        }

        @Override public double minValue() { return this.input.minValue(); }
        @Override public double maxValue() { return this.input.maxValue(); }
        @Override public KeyDispatchDataCodec<? extends DensityFunction> codec() { return this.input.codec(); }
    }

    private record FaceBlend(DensityFunction input, CubeFaceLayout layout) implements DensityFunction {
        @Override
        public double compute(FunctionContext context) {
            int storageFace = this.layout.faceIndexAt(context.blockX());
            CubeFaceLayout.BlockPosition cube = this.layout.toCube(
                storageFace, context.blockX(), context.blockY(), context.blockZ()
            );
            int[] components = {cube.x(), cube.y() - this.layout.centerY(), cube.z()};
            int largest = Math.max(Math.abs(components[0]),
                Math.max(Math.abs(components[1]), Math.abs(components[2])));
            int[] negativeFaces = {3, 2, 5};
            int[] positiveFaces = {1, 0, 4};
            double total = 0.0;
            int totalWeight = 0;
            for (int axis = 0; axis < 3; axis++) {
                int component = components[axis];
                int weight = EDGE_BLEND_BLOCKS - (largest - Math.abs(component));
                if (weight <= 0) continue;
                int face = component >= 0 ? positiveFaces[axis] : negativeFaces[axis];
                CubeFaceLayout.BlockPosition storage = this.layout.toStorage(
                    face, cube.x(), cube.y(), cube.z()
                );
                total += weight * this.input.compute(at(
                    context, storage.x(), storage.y(), storage.z()
                ));
                totalWeight += weight;
            }
            return totalWeight == 0 ? this.input.compute(context) : total / totalWeight;
        }

        @Override
        public void fillArray(double[] values, ContextProvider provider) {
            for (int i = 0; i < values.length; i++) {
                values[i] = this.compute(provider.forIndex(i));
            }
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(new FaceBlend(this.input.mapAll(visitor), this.layout));
        }

        @Override public double minValue() { return this.input.minValue(); }
        @Override public double maxValue() { return this.input.maxValue(); }
        @Override public KeyDispatchDataCodec<? extends DensityFunction> codec() { return this.input.codec(); }
    }
}
