package dev.cubism.client;

import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/** Access to the vanilla client chunk ring without unloading chunks moved to the seam store. */
public interface SeamChunkStorageAccess {
    @Nullable LevelChunk cubism$detachIfSeam(int index, int centerX, int centerZ, int radius);

    void cubism$attach(LevelChunk chunk);

    int cubism$slotCount();
}
