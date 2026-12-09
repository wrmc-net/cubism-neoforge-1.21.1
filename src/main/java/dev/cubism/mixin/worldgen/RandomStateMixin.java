package dev.cubism.mixin.worldgen;

import dev.cubism.cube.SeamLayout;
import dev.cubism.worldgen.SeamDensity;
import dev.cubism.worldgen.SeamRandomState;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = RandomState.class, remap = false)
public abstract class RandomStateMixin implements SeamRandomState {
    @Shadow @Final private NoiseRouter router;
    @Shadow @Final private Climate.Sampler sampler;

    @Unique private NoiseRouter cubism$originalRouter;
    @Unique private Climate.Sampler cubism$originalSampler;
    @Unique private SeamLayout cubism$activeLayout;

    @Override
    public synchronized void cubism$enableSeams(SeamLayout layout) {
        if (layout == null || this.cubism$activeLayout == layout) {
            return;
        }
        RandomStateAccessor access = (RandomStateAccessor) this;
        if (this.cubism$originalRouter == null) {
            this.cubism$originalRouter = access.cubism$getRouter();
            this.cubism$originalSampler = access.cubism$getSampler();
        }

        NoiseRouter rewritten = new SeamDensity(layout).rewrite(this.cubism$originalRouter);
        Climate.Sampler climate = new Climate.Sampler(
            rewritten.temperature(),
            rewritten.vegetation(),
            rewritten.continents(),
            rewritten.erosion(),
            rewritten.depth(),
            rewritten.ridges(),
            this.cubism$originalSampler.spawnTarget()
        );
        access.cubism$setRouter(rewritten);
        access.cubism$setSampler(climate);
        this.cubism$activeLayout = layout;
    }
}
