package dev.cubism.mixin.worldgen;

import dev.cubism.worldgen.ShiftNoiseAccess;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = {
    "net.minecraft.world.level.levelgen.DensityFunctions$Shift",
    "net.minecraft.world.level.levelgen.DensityFunctions$ShiftA",
    "net.minecraft.world.level.levelgen.DensityFunctions$ShiftB"
}, remap = false)
public interface ShiftNoiseMixin extends ShiftNoiseAccess {
    @Override @Accessor("offsetNoise") DensityFunction.NoiseHolder cubism$offsetNoise();
}
