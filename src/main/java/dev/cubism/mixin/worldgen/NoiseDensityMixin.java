package dev.cubism.mixin.worldgen;

import dev.cubism.worldgen.NoiseDensityAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.world.level.levelgen.DensityFunctions$Noise")
public interface NoiseDensityMixin extends NoiseDensityAccess {
    @Override
    @Accessor("xzScale")
    double cubism$xzScale();

    @Override
    @Accessor("yScale")
    double cubism$yScale();
}
