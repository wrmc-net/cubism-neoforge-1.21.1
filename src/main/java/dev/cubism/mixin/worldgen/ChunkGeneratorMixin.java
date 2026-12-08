package dev.cubism.mixin.worldgen;

import dev.cubism.cube.CubeTerrainPruner;
import dev.cubism.cube.SeamLayout;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents later, shared ChunkGenerator stages from populating chunks outside
 * a Cubism planet. Noise fill alone is not enough: vanilla structures and
 * biome features run in separate stages after base terrain generation.
 */
@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
    @Unique
    private boolean cubism$isOutsidePlanet(ChunkAccess chunk) {
        if (!((Object) this instanceof NoiseBasedChunkGenerator generator)) {
            return false;
        }
        SeamLayout layout = SeamLayout.of(generator);
        return layout != null && !CubeTerrainPruner.intersects(chunk, layout.bounds());
    }

    @Inject(method = "createStructures", at = @At("HEAD"), cancellable = true)
    private void cubism$skipOutsideStructures(
        RegistryAccess registryAccess,
        ChunkGeneratorStructureState structureState,
        StructureManager structureManager,
        ChunkAccess chunk,
        StructureTemplateManager templateManager,
        CallbackInfo callback
    ) {
        if (cubism$isOutsidePlanet(chunk)) {
            callback.cancel();
        }
    }

    @Inject(method = "applyBiomeDecoration", at = @At("HEAD"), cancellable = true)
    private void cubism$skipOutsideFeatures(
        WorldGenLevel level,
        ChunkAccess chunk,
        StructureManager structureManager,
        CallbackInfo callback
    ) {
        if (cubism$isOutsidePlanet(chunk)) {
            callback.cancel();
        }
    }
}
