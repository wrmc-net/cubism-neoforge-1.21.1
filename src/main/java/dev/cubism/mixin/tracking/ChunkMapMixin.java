package dev.cubism.mixin.tracking;

import dev.cubism.cube.SeamLayout;
import dev.cubism.seam.SeamTrackingView;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheCenterPacket;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

/**
 * Extends the player's normal square chunk view with the neighbor-face chunks
 * that are close enough to appear across the cube's edges.
 */
@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin {
    @Shadow @Final private ServerLevel level;

    @Shadow
    private int getPlayerViewDistance(ServerPlayer player) {
        throw new AssertionError();
    }

    @Shadow
    private void applyChunkTrackingView(ServerPlayer player, ChunkTrackingView next) {
        throw new AssertionError();
    }

    @Shadow
    private void markChunkPendingToSend(ServerPlayer player, ChunkPos pos) {
        throw new AssertionError();
    }

    @Shadow
    private static void dropChunk(ServerPlayer player, ChunkPos pos) {
        throw new AssertionError();
    }

    @Inject(method = "updateChunkTracking", at = @At("HEAD"), cancellable = true)
    private void cubism$updateSeamTracking(ServerPlayer player, CallbackInfo ci) {
        SeamLayout layout = SeamLayout.of(this.level);
        if (layout == null) {
            return;
        }

        ci.cancel();
        int viewDistance = this.getPlayerViewDistance(player);
        int region = layout.regionAt(player.getBlockX(), player.getBlockZ());
        int face = region < 0 ? layout.faceIndexAt(player.getBlockX()) : region;
        int offset = layout.offsetX(face);
        int half = layout.spacing / 2;

        int minX = SectionPos.blockToSectionCoord(offset - half);
        int maxX = SectionPos.blockToSectionCoord(offset + half - 1) + 1;
        int minZ = SectionPos.blockToSectionCoord(-half);
        int maxZ = SectionPos.blockToSectionCoord(half - 1) + 1;

        Set<Long> seamChunks = SeamTrackingView.collect(this.level, player, viewDistance);
        SeamTrackingView next = new SeamTrackingView(
            new ChunkTrackingView.Positioned(player.chunkPosition(), viewDistance),
            minX, maxX, minZ, maxZ, seamChunks
        );

        if (!next.equals(player.getChunkTrackingView())) {
            this.applyChunkTrackingView(player, next);
        }
    }

    @Inject(method = "applyChunkTrackingView", at = @At("HEAD"), cancellable = true)
    private void cubism$applySeamTrackingView(ServerPlayer player, ChunkTrackingView next, CallbackInfo ci) {
        ChunkTrackingView previous = player.getChunkTrackingView();
        if (!(next instanceof SeamTrackingView) && !(previous instanceof SeamTrackingView)) {
            return;
        }

        ci.cancel();
        if (player.level() != this.level) {
            return;
        }

        SeamTrackingView from = previous instanceof SeamTrackingView view ? view : null;
        SeamTrackingView to = next instanceof SeamTrackingView view ? view : null;

        if (from != null) {
            from.removeTicketsNotIn(this.level, to);
        }
        if (to != null) {
            to.addTickets(this.level);
            if (from == null || !from.base().center().equals(to.base().center())) {
                player.connection.send(new ClientboundSetChunkCacheCenterPacket(
                    to.base().center().x, to.base().center().z
                ));
            }
        }

        SeamTrackingView.difference(
            previous,
            next,
            pos -> this.markChunkPendingToSend(player, pos),
            pos -> dropChunk(player, pos)
        );
        player.setChunkTrackingView(next);
    }

    @Inject(method = "updatePlayerStatus", at = @At("HEAD"))
    private void cubism$releaseSeamTicketsOnLeave(ServerPlayer player, boolean added, CallbackInfo ci) {
        if (added || !(player.getChunkTrackingView() instanceof SeamTrackingView view)) {
            return;
        }
        view.removeTicketsNotIn(this.level, null);
    }
}
