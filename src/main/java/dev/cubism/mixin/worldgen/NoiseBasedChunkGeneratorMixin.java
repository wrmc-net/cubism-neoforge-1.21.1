package dev.cubism.mixin.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.cubism.cube.SeamLayout;
import dev.cubism.worldgen.CubeSettings;
import dev.cubism.worldgen.SeamRandomState;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.StructureManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * Adds persistent cube settings to the vanilla noise-generator codec and
 * applies those settings to the base noise terrain fill.
 */
@Mixin(value = NoiseBasedChunkGenerator.class, remap = false)
public abstract class NoiseBasedChunkGeneratorMixin implements CubeSettings.Holder {
    @Shadow
    @Final
    @Mutable
    public static MapCodec<NoiseBasedChunkGenerator> CODEC;

    @Unique
    private CubeSettings cubism$settings;

    @Unique
    private volatile SeamLayout cubism$layout;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void cubism$extendCodec(CallbackInfo callback) {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource),
            NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(NoiseBasedChunkGenerator::generatorSettings),
            CubeSettings.CODEC.optionalFieldOf("cubism").forGetter(generator ->
                Optional.ofNullable(((CubeSettings.Holder) (Object) generator).cubism$getSettings())
            )
        ).apply(instance, instance.stable((biomes, settings, cube) -> {
            NoiseBasedChunkGenerator generator = new NoiseBasedChunkGenerator(biomes, settings);
            ((CubeSettings.Holder) (Object) generator).cubism$setSettings(cube.orElse(null));
            return generator;
        })));
    }

    /**
     * Avoid running the vanilla noise sampler for chunks outside all six
     * upright face-storage strips.
     */
    @Inject(method = "doFill", at = @At("HEAD"), cancellable = true)
    private void cubism$skipOutsideChunks(
        Blender blender,
        StructureManager structureManager,
        RandomState random,
        ChunkAccess chunk,
        int minCellY,
        int cellCountY,
        CallbackInfoReturnable<ChunkAccess> callback
    ) {
        SeamLayout layout = SeamLayout.of((NoiseBasedChunkGenerator) (Object) this);
        if (layout != null) {
            if (layout.emptyChunk(chunk.getPos())) {
                callback.setReturnValue(chunk);
                return;
            }
            SeamRandomState.enable(random, layout);
        }
    }

    @Inject(method = "doCreateBiomes", at = @At("HEAD"))
    private void cubism$enableSeamBiomes(
        Blender blender,
        RandomState random,
        StructureManager structureManager,
        ChunkAccess chunk,
        CallbackInfo callback
    ) {
        SeamLayout layout = SeamLayout.of((NoiseBasedChunkGenerator) (Object) this);
        if (layout != null && !layout.emptyChunk(chunk.getPos())) {
            SeamRandomState.enable(random, layout);
        }
    }

    /**
     * Chunks outside all six face-storage strips must not be populated by later
     * terrain stages either. The base-noise skip alone is insufficient:
     * carvers and surface rules can still write into a skipped chunk.
     */
    @Inject(method = "applyCarvers", at = @At("HEAD"), cancellable = true)
    private void cubism$skipOutsideCarvers(
        net.minecraft.server.level.WorldGenRegion level,
        long seed,
        RandomState random,
        net.minecraft.world.level.biome.BiomeManager biomeManager,
        StructureManager structureManager,
        ChunkAccess chunk,
        net.minecraft.world.level.levelgen.GenerationStep.Carving step,
        CallbackInfo callback
    ) {
        SeamLayout layout = SeamLayout.of((NoiseBasedChunkGenerator) (Object) this);
        if (layout != null && layout.emptyChunk(chunk.getPos())) {
            callback.cancel();
        }
    }

    @Inject(method = "buildSurface", at = @At("HEAD"), cancellable = true)
    private void cubism$skipOutsideSurface(
        net.minecraft.server.level.WorldGenRegion level,
        StructureManager structureManager,
        RandomState random,
        ChunkAccess chunk,
        CallbackInfo callback
    ) {
        SeamLayout layout = SeamLayout.of((NoiseBasedChunkGenerator) (Object) this);
        if (layout != null && layout.emptyChunk(chunk.getPos())) {
            callback.cancel();
        }
    }

    @Override
    public CubeSettings cubism$getSettings() {
        return this.cubism$settings;
    }

    @Override
    public void cubism$setSettings(CubeSettings settings) {
        this.cubism$settings = settings;
        this.cubism$layout = null;
    }

    @Override
    public SeamLayout cubism$getLayout() {
        SeamLayout layout = this.cubism$layout;
        if (layout == null && this.cubism$settings != null) {
            synchronized (this) {
                layout = this.cubism$layout;
                if (layout == null) {
                    layout = new SeamLayout(this.cubism$settings);
                    this.cubism$layout = layout;
                }
            }
        }
        return layout;
    }

    @Override
    public void cubism$setLayout(SeamLayout layout) {
        this.cubism$layout = layout;
    }
}
