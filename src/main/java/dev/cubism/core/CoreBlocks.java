package dev.cubism.core;

import dev.cubism.CubismMod;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registered blocks and items used by the core cavern. */
public final class CoreBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CubismMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CubismMod.MOD_ID);

    public static final DeferredBlock<BuddingBedrockBlock> BUDDING_BEDROCK = BLOCKS.register(
        "budding_bedrock",
        () -> new BuddingBedrockBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).randomTicks())
    );

    public static final DeferredItem<BlockItem> BUDDING_BEDROCK_ITEM = ITEMS.registerSimpleBlockItem(
        "budding_bedrock", BUDDING_BEDROCK
    );

    /** A luminous crystal grown by Budding Bedrock. */
    public static final DeferredBlock<Block> CORE_CRYSTAL = BLOCKS.register(
        "core_crystal",
        () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK)
            .strength(3.0F, 6.0F)
            .lightLevel(state -> 9))
    );

    public static final DeferredItem<BlockItem> CORE_CRYSTAL_ITEM = ITEMS.registerSimpleBlockItem(
        "core_crystal", CORE_CRYSTAL
    );

    private CoreBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(CoreBlocks::addCreativeTabContents);
    }

    private static void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(BUDDING_BEDROCK_ITEM.get());
            event.accept(CORE_CRYSTAL_ITEM.get());
        }
    }
}