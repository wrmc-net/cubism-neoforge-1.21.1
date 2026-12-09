package dev.cubism.mixin.worldgen;

import dev.cubism.worldgen.ShiftedNoiseAccess;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.world.level.levelgen.DensityFunctions$ShiftedNoise", remap = false)
public interface ShiftedNoiseMixin extends ShiftedNoiseAccess {
    @Override @Accessor("noise") DensityFunction.NoiseHolder cubism$noise();
    @Override @Accessor("shiftX") DensityFunction cubism$shiftX();
    @Override @Accessor("shiftY") DensityFunction cubism$shiftY();
    @Override @Accessor("shiftZ") DensityFunction cubism$shiftZ();
    @Override @Accessor("xzScale") double cubism$xzScale();
    @Override @Accessor("yScale") double cubism$yScale();
}
