package dev.cubism.client.mixin.world;

import dev.cubism.client.SeamChunkStorageAccess;
import dev.cubism.client.SeamClient;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.invoke.MethodHandles;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Retains server-sent chunks from the other five face regions. Vanilla's
 * ClientChunkCache only has a square ring around the server's view center;
 * chunks outside that ring or in another face region need separate storage.
 */
@Mixin(ClientChunkCache.class)
public abstract class ClientChunkCacheMixin {
    @Shadow @Final ClientLevel level;

    @Unique private final Map<Long, LevelChunk> cubism$seamChunks = new ConcurrentHashMap<>();
    @Unique private volatile int cubism$centerX;
    @Unique private volatile int cubism$centerZ;
    @Unique private volatile int cubism$storageRadius;

    @Unique
    private static long cubism$key(long packedPosition) {
        return it.unimi.dsi.fastutil.HashCommon.mix(packedPosition);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void cubism$initialize(ClientLevel level, int viewDistance, CallbackInfo ci) {
        SeamClient.setLevel(level);
        this.cubism$storageRadius = Math.max(2, viewDistance) + 3;
        SeamClient.serverViewRadius = viewDistance;
    }

    @Inject(method = "updateViewRadius", at = @At("TAIL"))
    private void cubism$updateRadius(int viewDistance, CallbackInfo ci) {
        this.cubism$storageRadius = Math.max(2, viewDistance) + 3;
        SeamClient.serverViewRadius = viewDistance;
        this.cubism$moveChunksBetweenStores(this.cubism$centerX, this.cubism$centerZ);
    }

    @Inject(method = "updateViewCenter", at = @At("HEAD"))
    private void cubism$updateCenter(int chunkX, int chunkZ, CallbackInfo ci) {
        this.cubism$centerX = chunkX;
        this.cubism$centerZ = chunkZ;
        SeamClient.viewCenterX = chunkX;
        SeamClient.viewCenterZ = chunkZ;
        this.cubism$moveChunksBetweenStores(chunkX, chunkZ);
    }

    @Unique
    private void cubism$moveChunksBetweenStores(int centerX, int centerZ) {
        if (SeamClient.layout == null) {
            return;
        }
        SeamChunkStorageAccess storage = this.cubism$storage();
        for (int index = 0; index < storage.cubism$slotCount(); index++) {
            LevelChunk chunk = storage.cubism$detachIfSeam(index, centerX, centerZ, this.cubism$storageRadius);
            if (chunk != null) {
                this.cubism$seamChunks.put(cubism$key(chunk.getPos().toLong()), chunk);
            }
        }

        var iterator = this.cubism$seamChunks.values().iterator();
        while (iterator.hasNext()) {
            LevelChunk chunk = iterator.next();
            ChunkPos pos = chunk.getPos();
            if (!SeamClient.isSeamChunk(pos.x, pos.z, centerX, centerZ, this.cubism$storageRadius)) {
                iterator.remove();
                storage.cubism$attach(chunk);
                this.level.onChunkLoaded(pos);
            }
        }
    }

    @Unique
    private SeamChunkStorageAccess cubism$storage() {
        try {
            Class<?> type = Class.forName("net.minecraft.client.multiplayer.ClientChunkCache$Storage");
            return (SeamChunkStorageAccess) MethodHandles.lookup()
                .findGetter(ClientChunkCache.class, "storage", type)
                .invoke((ClientChunkCache) (Object) this);
        } catch (Throwable exception) {
            throw new IllegalStateException("Could not access vanilla client chunk storage", exception);
        }
    }

    @Inject(method = "replaceWithPacketData", at = @At("HEAD"), cancellable = true)
    private void cubism$storeSeamChunk(
        int chunkX,
        int chunkZ,
        FriendlyByteBuf buffer,
        CompoundTag heightmaps,
        Consumer<ClientboundLevelChunkPacketData.BlockEntityTagOutput> blockEntities,
        CallbackInfoReturnable<@Nullable LevelChunk> cir
    ) {
        if (!SeamClient.isSeamChunk(chunkX, chunkZ, this.cubism$centerX, this.cubism$centerZ, this.cubism$storageRadius)) {
            return;
        }

        ChunkPos pos = new ChunkPos(chunkX, chunkZ);
        long key = cubism$key(pos.toLong());
        LevelChunk chunk = this.cubism$seamChunks.get(key);
        if (chunk == null) {
            chunk = new LevelChunk(this.level, pos);
            this.cubism$seamChunks.put(key, chunk);
        }
        chunk.replaceWithPacketData(buffer, heightmaps, blockEntities);
        this.level.onChunkLoaded(pos);
        cir.setReturnValue(chunk);
    }

    @Inject(method = "replaceBiomes", at = @At("HEAD"), cancellable = true)
    private void cubism$replaceSeamBiomes(int chunkX, int chunkZ, FriendlyByteBuf buffer, CallbackInfo ci) {
        if (!SeamClient.isSeamChunk(chunkX, chunkZ, this.cubism$centerX, this.cubism$centerZ, this.cubism$storageRadius)) {
            return;
        }
        LevelChunk chunk = this.cubism$seamChunks.get(cubism$key(ChunkPos.asLong(chunkX, chunkZ)));
        if (chunk != null) {
            chunk.replaceBiomes(buffer);
        }
        ci.cancel();
    }

    @Inject(method = "getChunk(IILnet/minecraft/world/level/chunk/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/LevelChunk;", at = @At("HEAD"), cancellable = true)
    private void cubism$getSeamChunk(int chunkX, int chunkZ, ChunkStatus status, boolean load, CallbackInfoReturnable<@Nullable LevelChunk> cir) {
        if (SeamClient.isSeamChunk(chunkX, chunkZ, this.cubism$centerX, this.cubism$centerZ, this.cubism$storageRadius)) {
            LevelChunk chunk = this.cubism$seamChunks.get(cubism$key(ChunkPos.asLong(chunkX, chunkZ)));
            if (chunk != null) {
                cir.setReturnValue(chunk);
            }
        }
    }

    @Inject(method = "drop", at = @At("HEAD"))
    private void cubism$dropSeamChunk(ChunkPos pos, CallbackInfo ci) {
        LevelChunk chunk = this.cubism$seamChunks.remove(cubism$key(pos.toLong()));
        if (chunk != null) {
            this.level.unload(chunk);
        }
    }
}
