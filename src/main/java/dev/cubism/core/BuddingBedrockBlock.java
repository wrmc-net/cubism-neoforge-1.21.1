package dev.cubism.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Bedrock that slowly grows luminous Core Crystals into adjacent air.
 * The growth tick is deliberately rare, and the particles provide feedback
 * when the block successfully creates a crystal.
 */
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
        growIntoAir(level, pos, Direction.values()[random.nextInt(6)]);
    }

    /** Deterministic growth operation shared by random ticking and GameTests. */
    void growIntoAir(ServerLevel level, BlockPos pos, Direction direction) {
        BlockPos target = pos.relative(direction);
        if (!level.getBlockState(target).isAir()) {
            return;
        }

        level.setBlockAndUpdate(target, CoreBlocks.CORE_CRYSTAL.get().defaultBlockState());
        level.sendParticles(
            ParticleTypes.END_ROD,
            target.getX() + 0.5,
            target.getY() + 0.5,
            target.getZ() + 0.5,
            8,
            0.2,
            0.2,
            0.2,
            0.015
        );
    }
}