package net.minecraft.client.multiplayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accessor declared in Minecraft's package so it can use the package-private
 * ClientChunkCache.Storage type in the field's exact descriptor.
 */
@Mixin(value = ClientChunkCache.class, remap = false)
public interface ClientChunkCacheAccessor {
    @Accessor("storage")
    ClientChunkCache.Storage cubism$getStorage();

    /** Exposes the package-private storage object without leaking its type. */
    default Object cubism$getStorageObject() {
        return this.cubism$getStorage();
    }
}
