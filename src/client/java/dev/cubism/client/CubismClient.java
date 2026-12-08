package dev.cubism.client;

/**
 * Client-only source-set marker.
 *
 * Move the client renderer, key mappings, client commands, payload receivers,
 * level lifecycle hooks and debug tools here as they are ported. Keeping these
 * classes out of src/main/java prevents dedicated-server classloading errors.
 */
public final class CubismClient {
    private CubismClient() {
    }
}
