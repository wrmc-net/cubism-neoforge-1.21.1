package dev.cubism.worldgen;

import net.minecraft.world.level.levelgen.DensityFunction;

public interface ShiftNoiseAccess {
    DensityFunction.NoiseHolder cubism$offsetNoise();
}
