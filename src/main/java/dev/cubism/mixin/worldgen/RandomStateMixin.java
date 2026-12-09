package dev.cubism.mixin.worldgen;

import dev.cubism.cube.CubeFaceLayout;
import dev.cubism.worldgen.SeamDensity;
import dev.cubism.worldgen.SeamRandomState;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(RandomState.class)
public abstract class RandomStateMixin implements SeamRandomState {
    @Shadow @Final @Mutable private NoiseRouter router;

    @Unique
    private CubeFaceLayout cubism$layout;

    @Override
    public synchronized void cubism$enableSeams(CubeFaceLayout layout) {
        if (this.cubism$layout == layout) {
            return;
        }
        this.router = SeamDensity.rewrite(this.router, layout);
        this.cubism$layout = layout;
    }
}
