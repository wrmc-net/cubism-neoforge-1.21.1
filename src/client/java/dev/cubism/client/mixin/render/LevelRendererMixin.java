package dev.cubism.client.mixin.render;

import dev.cubism.client.SeamClient;
import dev.cubism.client.render.SeamRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LevelRenderer.class, remap = false)
public abstract class LevelRendererMixin {
    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void cubism$prepareSeamFrame(
        net.minecraft.client.DeltaTracker deltaTracker,
        boolean renderBlockOutline,
        Camera camera,
        net.minecraft.client.renderer.GameRenderer gameRenderer,
        net.minecraft.client.renderer.LightTexture lightTexture,
        Matrix4f frustumMatrix,
        Matrix4f projectionMatrix,
        CallbackInfo ci
    ) {
        SeamRenderer.prepareFrame((LevelRenderer) (Object) this, camera);
    }

    @Redirect(
        method = "renderLevel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderSectionLayer(Lnet/minecraft/client/renderer/RenderType;DDDLorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"
        )
    )
    private void cubism$renderNeighborFaces(
        LevelRenderer renderer,
        RenderType renderType,
        double x,
        double y,
        double z,
        Matrix4f frustumMatrix,
        Matrix4f projectionMatrix
    ) {
        LevelRendererAccessor accessor = (LevelRendererAccessor) renderer;
        accessor.cubism$renderSectionLayer(renderType, x, y, z, frustumMatrix, projectionMatrix);
        SeamRenderer.renderLayer(renderer, renderType, x, y, z, frustumMatrix, projectionMatrix);
    }

    @Redirect(
        method = "renderSectionLayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/chunk/SectionRenderDispatcher$RenderSection;getOrigin()Lnet/minecraft/core/BlockPos;"
        )
    )
    private BlockPos cubism$useVirtualSectionOrigin(SectionRenderDispatcher.RenderSection section) {
        return SeamRenderer.renderOrigin(section);
    }

    @Inject(method = "setLevel", at = @At("TAIL"))
    private void cubism$resetSeamMeshes(ClientLevel level, CallbackInfo ci) {
        SeamClient.setLevel(level);
        SeamRenderer.clear();
    }

    @Inject(method = "setSectionDirty(IIIZ)V", at = @At("HEAD"))
    private void cubism$dirtySeamSection(int sectionX, int sectionY, int sectionZ, boolean important, CallbackInfo ci) {
        SeamRenderer.markDirty(sectionX, sectionY, sectionZ, important);
    }
}
