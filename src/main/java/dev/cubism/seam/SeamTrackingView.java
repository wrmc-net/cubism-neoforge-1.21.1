package dev.cubism.seam;

import dev.cubism.CubismMod;
import dev.cubism.cube.SeamLayout;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * The vanilla square clipped to the player's upright face, plus chunks on
 * neighboring face wedges that are visible across cube edges.
 */
public record SeamTrackingView(
    ChunkTrackingView.Positioned base,
    int regionMinX,
    int regionMaxX,
    int regionMinZ,
    int regionMaxZ,
    Set<Long> seamChunks
) implements ChunkTrackingView {

    public record TicketKey(UUID playerId, long chunkPos) { }

    public void addTickets(ServerLevel level, ServerPlayer player) {
        for (long packed : this.seamChunks) {
            ChunkPos pos = new ChunkPos(packed);
            if (!this.inBase(pos.x, pos.z, true)) {
                level.getChunkSource().addRegionTicket(CubismMod.SEAM_TICKET, pos, 1, new TicketKey(player.getUUID(), packed));
            }
        }
    }

    public void removeTicketsNotIn(ServerLevel level, ServerPlayer player, SeamTrackingView next) {
        for (long packed : this.seamChunks) {
            ChunkPos pos = new ChunkPos(packed);
            if (next == null || !next.isSeamChunk(pos.x, pos.z)) {
                level.getChunkSource().removeRegionTicket(CubismMod.SEAM_TICKET, pos, 1, new TicketKey(player.getUUID(), packed));
            }
        }
    }

    public boolean isSeamChunk(int chunkX, int chunkZ) {
        return this.seamChunks.contains(ChunkPos.asLong(chunkX, chunkZ)) && !this.inBase(chunkX, chunkZ, true);
    }

    @Override
    public boolean contains(int chunkX, int chunkZ, boolean includeNeighbors) {
        return this.inBase(chunkX, chunkZ, includeNeighbors)
            || this.seamChunks.contains(ChunkPos.asLong(chunkX, chunkZ));
    }

    private boolean inBase(int chunkX, int chunkZ, boolean includeNeighbors) {
        return chunkX >= this.regionMinX && chunkX < this.regionMaxX
            && chunkZ >= this.regionMinZ && chunkZ < this.regionMaxZ
            && this.base.contains(chunkX, chunkZ, includeNeighbors);
    }

    @Override
    public void forEach(Consumer<ChunkPos> consumer) {
        this.base.forEach(pos -> {
            if (this.inBase(pos.x, pos.z, true)) {
                consumer.accept(pos);
            }
        });
        for (long packed : this.seamChunks) {
            ChunkPos pos = new ChunkPos(packed);
            if (!this.inBase(pos.x, pos.z, true)) {
                consumer.accept(pos);
            }
        }
    }

    public static void difference(
        ChunkTrackingView from,
        ChunkTrackingView to,
        Consumer<ChunkPos> onEnter,
        Consumer<ChunkPos> onLeave
    ) {
        from.forEach(pos -> {
            if (!to.contains(pos)) {
                onLeave.accept(pos);
            }
        });
        to.forEach(pos -> {
            if (!from.contains(pos)) {
                onEnter.accept(pos);
            }
        });
    }

    public static Set<Long> collect(ServerLevel level, net.minecraft.server.level.ServerPlayer player, int viewDistance) {
        SeamLayout layout = SeamLayout.of(level);
        if (layout == null) {
            return Set.of();
        }
        Set<Long> chunks = new LongOpenHashSet();
        layout.geometry().collectNeighborChunks(
            player.getBlockX(), player.getBlockY(), player.getBlockZ(), viewDistance + 1, chunks
        );
        return chunks;
    }
}
