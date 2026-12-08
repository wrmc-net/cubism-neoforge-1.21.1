package dev.cubism.core;

import dev.cubism.CubismMod;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;

/** In-game registry and block-placement checks run by NeoForge GameTestServer. */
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
}
