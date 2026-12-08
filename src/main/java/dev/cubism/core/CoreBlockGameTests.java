package dev.cubism.core;

import dev.cubism.CubismMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;

/** In-game registry and block-behavior checks run by NeoForge GameTestServer. */
@GameTestHolder(CubismMod.MOD_ID)
public final class CoreBlockGameTests {
    private CoreBlockGameTests() {
    }

    // Explicitly use the vanilla empty template instead of implicitly looking
    // for cubism:coreblockgametests/empty.nbt in the mod's resources.
    @net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void buddingBedrockCanBePlaced(GameTestHelper helper) {
        var block = CoreBlocks.BUDDING_BEDROCK.get();
        var item = CoreBlocks.BUDDING_BEDROCK_ITEM.get();

        if (block == null || item == null) {
            throw new AssertionError("Budding Bedrock block or item was not registered");
        }

        helper.setBlock(1, 1, 1, block);
        helper.assertBlockPresent(block, 1, 1, 1);
        helper.succeed();
    }

    @net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void buddingBedrockGrowsCoreCrystal(GameTestHelper helper) {
        var buddingBedrock = CoreBlocks.BUDDING_BEDROCK.get();
        var coreCrystal = CoreBlocks.CORE_CRYSTAL.get();
        var origin = new BlockPos(1, 1, 1);

        helper.setBlock(origin, buddingBedrock);
        buddingBedrock.growIntoAir(helper.getLevel(), origin, Direction.EAST);
        helper.assertBlockPresent(coreCrystal, 2, 1, 1);
        helper.succeed();
    }

    @net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void coreCrystalEmitsLight(GameTestHelper helper) {
        var coreCrystal = CoreBlocks.CORE_CRYSTAL.get();
        helper.setBlock(1, 1, 1, coreCrystal);
        helper.assertBlockPresent(coreCrystal, 1, 1, 1);
        if (coreCrystal.defaultBlockState().getLightEmission() != 9) {
            throw new AssertionError("Core Crystal should emit light level 9");
        }
        helper.succeed();
    }
}