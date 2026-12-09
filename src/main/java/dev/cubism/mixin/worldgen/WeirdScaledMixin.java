package dev.cubism.mixin.worldgen;

import dev.cubism.worldgen.WeirdScaledAccess;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "net.minecraft.world.level.levelgen.DensityFunctions$WeirdScaledSampler", remap = false)
public interface WeirdScaledMixin extends WeirdScaledAccess {
    @Override @Accessor("input") DensityFunction cubism$input();
    @Override @Invoker("transform") double cubism$transform(DensityFunction.FunctionContext context, double value);
}
