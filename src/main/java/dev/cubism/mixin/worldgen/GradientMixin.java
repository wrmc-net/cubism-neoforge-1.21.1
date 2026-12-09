package dev.cubism.mixin.worldgen;

import dev.cubism.worldgen.GradientAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.world.level.levelgen.DensityFunctions$YClampedGradient", remap = false)
public interface GradientMixin extends GradientAccess {
    @Override @Accessor("fromY") int cubism$fromY();
    @Override @Accessor("toY") int cubism$toY();
    @Override @Accessor("fromValue") double cubism$fromValue();
    @Override @Accessor("toValue") double cubism$toValue();
}
