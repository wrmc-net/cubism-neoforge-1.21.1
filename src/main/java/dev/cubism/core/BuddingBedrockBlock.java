package dev.cubism.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Bedrock that grows heavy cores into adjacent air, like budding amethyst grows buds. */
public final class BuddingBedrockBlock extends Block {
    public static final int GROWTH_CHANCE = 40;

    public BuddingBedrockBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(GROWTH_CHANCE) != 0) {
            return;
        }
        BlockPos target = pos.relative(Direction.values()[random.nextInt(6)]);
        if (level.getBlockState(target).isAir()) {
            level.setBlockAndUpdate(target, Blocks.HEAVY_CORE.defaultBlockState());
        }
    }
}
