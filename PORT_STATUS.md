# Cubism NeoForge 1.21.1 port status

## Current state

This is an **in-progress partial port**. The NeoForge mod builds and has been launched in Minecraft 1.21.1. A player has entered a world, placed Budding Bedrock and Core Crystal, and manually confirmed that Budding Bedrock grows Core Crystal into adjacent air when random ticks are accelerated. This is the first manually verified gameplay feature; it does **not** mean the cube-planet world is playable yet.

## Completed and verified

- NeoForge ModDevGradle target: Minecraft 1.21.1, NeoForge 21.1.268, Java 21.
- NeoForge mod entry point, metadata, registry keys, optional-mod mixin plugin, and isolated client source set.
- JUnit coverage for portable cube geometry, face layout, gravity math, and rounded cube bounds.
- Core Crystal registered as a block and item with blockstate, model, localization, creative-tab entry, and light level 9.
- Budding Bedrock registered as a block and item; random ticks select an adjacent air block, place Core Crystal, and emit growth particles.
- Core Crystal and Budding Bedrock both visually confirmed in a real Minecraft 1.21.1 world.
- Budding Bedrock growth manually confirmed in a real world using accelerated random ticks.
- CI covers source/resource validation, JUnit unit tests, dedicated-server startup, and JAR packaging. NeoForge GameTest execution and graphical GUI automation were intentionally removed from CI; client rendering and gameplay are checked manually.

## Implemented foundations, not yet wired into playable cube gameplay

- CubePlanetMath: radius/center, crust depth mapping, rounded-cube signed distance, and surface-point math.
- CubeWorldBounds: rounded-cube containment and chunk-column intersection queries.
- CubeFaceLayout: six-face transforms, rotations, storage offsets, seam adjacency, and crossing math.
- CubeGravityMath: rounded-cube gravity field calculations.
- CubeSettings: per-noise-generator codec for cube diameter, edge rounding, and spawn face.
- NoiseBasedChunkGeneratorMixin and SeamLayout: settings/layout holder plus a base-noise generation hook. The `doFill` hook skips fully external chunks and clips boundary-chunk noise output against the rounded-cube bounds. Later generation stages are not yet bounded.

## Not completed

- No selectable Cubism world preset/dimension is active.
- The base noise-fill stage is now bounded for generators carrying `cubism` settings. This is only the first terrain-generation stage: carvers, surface rules, structures, biome decoration, and world-preset selection are not yet integrated.
- Budding Bedrock is not naturally placed because core-cavern worldgen is not ported.
- Seam-aware storage, block/fluid/redstone updates, lighting, chunk tracking, and space-region handling are incomplete.
- Gravity math is not connected to player/entity movement or camera rotation.
- Structures, full worldgen, networking, client planet/sky rendering, UI, remaining items/effects, and most upstream mixins remain unported.
- No claim is made that the full upstream mod or its 207 mixins have been ported.

## Next feature

**Finite rounded cube terrain:** extend the new base-noise boundary hook to carvers, surface rules, structures, and decoration; then expose a selectable Cubism world preset and validate terrain, edges, corners, spawn, save/reload, and distant chunk requests. Vanilla generators without `cubism` settings continue through the original path.

## Build and test

The current branch has produced a successful JAR build through GitHub Actions. The regression workflow runs source/resource checks, unit tests, and a dedicated server smoke test; GameTests are not run. A successful JAR build is not the same as a successful GameTest run or manual client validation.

See [ROADMAP.md](ROADMAP.md) for all milestones and acceptance goals, [TESTING.md](TESTING.md) for the test workflow, and [UPSTREAM_AUDIT.md](UPSTREAM_AUDIT.md) for upstream scope and migration notes.
