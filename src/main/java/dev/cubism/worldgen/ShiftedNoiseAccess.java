package dev.cubism.worldgen;

import net.minecraft.world.level.levelgen.DensityFunction;

public interface ShiftedNoiseAccess {
    DensityFunction.NoiseHolder cubism$noise();
    DensityFunction cubism$shiftX();
    DensityFunction cubism$shiftY();
    DensityFunction cubism$shiftZ();
    double cubism$xzScale();
    double cubism$yScale();
}
