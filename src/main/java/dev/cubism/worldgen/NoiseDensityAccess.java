package dev.cubism.worldgen;

import net.minecraft.world.level.levelgen.DensityFunction;

public interface NoiseDensityAccess {
    DensityFunction.NoiseHolder cubism$noise();
    double cubism$xzScale();
    double cubism$yScale();
}
