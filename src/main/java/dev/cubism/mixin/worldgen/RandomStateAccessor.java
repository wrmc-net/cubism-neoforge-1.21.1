package dev.cubism.mixin.worldgen;

import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = RandomState.class, remap = false)
public interface RandomStateAccessor {
    @Accessor("router") NoiseRouter cubism$getRouter();
    @Mutable @Accessor("router") void cubism$setRouter(NoiseRouter router);
    @Accessor("sampler") Climate.Sampler cubism$getSampler();
    @Mutable @Accessor("sampler") void cubism$setSampler(Climate.Sampler sampler);
}
