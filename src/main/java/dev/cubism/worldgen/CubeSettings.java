package dev.cubism.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;

/**
 * Persistent, data-driven settings attached to a Cubism noise generator.
 *
 * <p>This is intentionally the small first slice of the upstream settings
 * model. The values are serialized in the generator codec, which means they
 * are saved with the world rather than being read from mutable global config.
 * More world-generation options can be added without changing this storage
 * contract.
 */
public record CubeSettings(int diameterChunks, int edgeRounding, Direction spawnFace) {
    /** Implemented by the NoiseBasedChunkGenerator mixin that owns these settings. */
    public interface Holder {
        CubeSettings cubism$getSettings();
        void cubism$setSettings(CubeSettings settings);
        dev.cubism.cube.SeamLayout cubism$getLayout();
        void cubism$setLayout(dev.cubism.cube.SeamLayout layout);
    }
    public static final int MIN_DIAMETER_CHUNKS = 7;
    public static final int MAX_DIAMETER_CHUNKS = 62_500;
    public static final int MIN_EDGE_ROUNDING = 2;
    public static final int MAX_EDGE_ROUNDING = 96;

    public static final CubeSettings DEFAULT = new CubeSettings(24, 16, Direction.UP);

    public static final Codec<CubeSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.intRange(MIN_DIAMETER_CHUNKS, MAX_DIAMETER_CHUNKS)
            .optionalFieldOf("diameter_chunks", DEFAULT.diameterChunks())
            .forGetter(CubeSettings::diameterChunks),
        Codec.intRange(MIN_EDGE_ROUNDING, MAX_EDGE_ROUNDING)
            .optionalFieldOf("edge_rounding", DEFAULT.edgeRounding())
            .forGetter(CubeSettings::edgeRounding),
        Direction.CODEC.optionalFieldOf("spawn_face", DEFAULT.spawnFace())
            .forGetter(CubeSettings::spawnFace)
    ).apply(instance, CubeSettings::new));

    public CubeSettings {
        if (diameterChunks < MIN_DIAMETER_CHUNKS || diameterChunks > MAX_DIAMETER_CHUNKS) {
            throw new IllegalArgumentException("diameterChunks out of range: " + diameterChunks);
        }
        if (edgeRounding < MIN_EDGE_ROUNDING || edgeRounding > MAX_EDGE_ROUNDING) {
            throw new IllegalArgumentException("edgeRounding out of range: " + edgeRounding);
        }
        if (spawnFace == null) {
            throw new IllegalArgumentException("spawnFace cannot be null");
        }
    }
}
