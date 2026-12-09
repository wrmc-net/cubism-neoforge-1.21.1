package dev.cubism.client.mixin.world;

import dev.cubism.client.SeamChunkStorageAccess;
import net.minecraft.client.multiplayer.ClientChunkCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Typed bridge to the private ring-storage object owned by ClientChunkCache. */
@Mixin(value = ClientChunkCache.class, remap = false)
public interface ClientChunkCacheAccessor {
    @Accessor("storage")
    SeamChunkStorageAccess cubism$getStorage();
}
