package dev.cubism.mixin.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cubism.worldgen.CubeSettings;
import dev.cubism.cube.SeamLayout;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;\nimport org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/**
 * Adds the persistent {@code cubism} object to the vanilla noise-generator
 * codec. This is the bridge that lets a world preset carry its cube size and
 * face settings into the actual generator instance.
 */
@Mixin(NoiseBasedChunkGenerator.class)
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
