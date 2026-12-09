package dev.cubism.client.mixin.accessor;

import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientChunkCache$Storage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Accesses ClientChunkCache.storage without adding a class to Minecraft's package. */
@Mixin(value = ClientChunkCache.class, remap = false)
public interface ClientChunkCacheAccessor {
    @Accessor("storage")
    ClientChunkCache$Storage cubism$getStorage();
}
