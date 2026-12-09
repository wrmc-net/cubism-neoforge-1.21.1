package dev.cubism.mixin.worldgen;

import dev.cubism.worldgen.NoiseDensityAccess;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.world.level.levelgen.DensityFunctions$Noise", remap = false)
public interface NoiseDensityMixin extends NoiseDensityAccess {
    @Override @Accessor("noise") DensityFunction.NoiseHolder cubism$noise();
    @Override @Accessor("xzScale") double cubism$xzScale();
    @Override @Accessor("yScale") double cubism$yScale();
}
