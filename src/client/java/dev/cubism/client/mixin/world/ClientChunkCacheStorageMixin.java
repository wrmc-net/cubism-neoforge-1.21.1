package dev.cubism.client.mixin.world;

import dev.cubism.client.SeamChunkStorageAccess;
import dev.cubism.client.SeamClient;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.concurrent.atomic.AtomicReferenceArray;

/**
 * Lets the client move chunks out of vanilla's square cache without unloading
 * them from ClientLevel. The vanilla replace(index, old, null) path unloads
 * block entities and lighting, which is incorrect for a chunk that remains
 * active as a folded neighbor face.
 */
@Mixin(targets = "net.minecraft.client.multiplayer.ClientChunkCache$Storage", remap = false)
public abstract class ClientChunkCacheStorageMixin implements SeamChunkStorageAccess {
    @Shadow @Final private AtomicReferenceArray<@Nullable LevelChunk> chunks;
    @Shadow private int chunkCount;

    @Shadow
    private int getIndex(int chunkX, int chunkZ) {
        throw new AssertionError();
    }

    @Shadow
    protected void replace(int index, @Nullable LevelChunk chunk) {
        throw new AssertionError();
    }

    @Override
    public @Nullable LevelChunk cubism$detachIfSeam(int index, int centerX, int centerZ, int radius) {
        LevelChunk chunk = this.chunks.get(index);
        if (chunk == null || !SeamClient.isSeamChunk(chunk.getPos().x, chunk.getPos().z, centerX, centerZ, radius)) {
            return null;
        }
        if (this.chunks.compareAndSet(index, chunk, null)) {
            this.chunkCount--;
            return chunk;
        }
        return null;
    }

    @Override
    public void cubism$attach(LevelChunk chunk) {
        this.replace(this.getIndex(chunk.getPos().x, chunk.getPos().z), chunk);
    }

    @Override
    public int cubism$slotCount() {
        return this.chunks.length();
    }
}
