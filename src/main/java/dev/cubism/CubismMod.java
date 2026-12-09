package dev.cubism;

import dev.cubism.cube.CubePlanetMath;
import dev.cubism.core.CoreBlocks;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import java.util.Comparator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** NeoForge entry point and registry keys shared by the ported subsystems. */
@Mod(CubismMod.MOD_ID)
public final class CubismMod {
    public static final String MOD_ID = "cubism";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Keeps visible neighbor-face chunks loaded while a player can see across a cube seam. */
    public static final TicketType<dev.cubism.seam.SeamTrackingView.TicketKey> SEAM_TICKET = TicketType.create(
        "cubism_seam", Comparator.comparing(dev.cubism.seam.SeamTrackingView.TicketKey::playerId)
            .thenComparingLong(dev.cubism.seam.SeamTrackingView.TicketKey::chunkPos)
    );

    public static final ResourceKey<WorldPreset> CUBE_PRESET = ResourceKey.create(
        Registries.WORLD_PRESET, id("cube")
    );

    public static final ResourceKey<DimensionType> CUBE_OVERWORLD_TYPE = ResourceKey.create(
        Registries.DIMENSION_TYPE, id("cube_overworld")
    );

    public static final ResourceKey<NoiseGeneratorSettings> SEAM_SETTINGS = ResourceKey.create(
        Registries.NOISE_SETTINGS, id("seam")
    );

    public static final ResourceKey<NoiseGeneratorSettings> NETHER_SEAM_SETTINGS = ResourceKey.create(
        Registries.NOISE_SETTINGS, id("seam_nether")
    );

    public static final ResourceKey<PlacedFeature> CORE_CAVERN = ResourceKey.create(
        Registries.PLACED_FEATURE, id("core_cavern")
    );

    public CubismMod(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Cubism NeoForge 1.21.1 bootstrap loaded");

        CoreBlocks.register(modEventBus);

        // Remaining registries and event adapters are added as their gameplay
        // modules are converted and target-version mixins are audited.
    }

    /** Dimension type key for the selected bottom of the stored cube column. */
    public static ResourceKey<DimensionType> cubeOverworldType(int minY) {
        return minY == CubePlanetMath.COLUMN_MIN_Y ? CUBE_OVERWORLD_TYPE : ResourceKey.create(
            Registries.DIMENSION_TYPE, id("cube_overworld_" + -minY)
        );
    }

    public static boolean isCubeOverworld(Holder<DimensionType> type) {
        return type.unwrapKey().filter(key -> key.location().getNamespace().equals(MOD_ID)
            && key.location().getPath().startsWith("cube_overworld")).isPresent();
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
