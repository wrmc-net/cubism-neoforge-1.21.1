package dev.cubism.worldgen;

import dev.cubism.cube.SeamLayout;
import net.minecraft.world.level.levelgen.RandomState;

public interface SeamRandomState {
    void cubism$enableSeams(SeamLayout layout);

    static void enable(RandomState random, SeamLayout layout) {
        ((SeamRandomState) (Object) random).cubism$enableSeams(layout);
    }
}
