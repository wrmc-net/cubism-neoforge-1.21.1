package dev.cubism.worldgen;

import net.minecraft.world.level.levelgen.DensityFunction;

public interface WeirdScaledAccess {
    DensityFunction cubism$input();
    double cubism$transform(DensityFunction.FunctionContext context, double value);
}
