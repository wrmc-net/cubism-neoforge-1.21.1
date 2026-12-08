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
- CI has a build workflow and a gameplay regression workflow covering source/resource validation, unit tests, NeoForge GameTests, dedicated-server startup, and JAR packaging. Graphical GUI automation was intentionally removed; client rendering is checked manually.

## Implemented foundations, not yet wired into playable cube gameplay

- CubePlanetMath: radius/center, crust depth mapping, rounded-cube signed distance, and surface-point math.
- CubeWorldBounds: rounded-cube containment and chunk-column intersection queries.
- CubeFaceLayout: six-face transforms, rotations, storage offsets, seam adjacency, and crossing math.
- CubeGravityMath: rounded-cube gravity field calculations.
- CubeSettings: per-noise-generator codec for cube diameter, edge rounding, and spawn face.
- NoiseBasedChunkGeneratorMixin and SeamLayout: settings/layout holder scaffolding; SeamLayout now exposes settings-derived rounded bounds and point/chunk-column queries. These are not yet connected to terrain generation.

## Not completed

- No selectable Cubism world preset/dimension is active.
- No rounded cube terrain is currently generated; the bounds math is not yet connected to chunk generation.
- Budding Bedrock is not naturally placed because core-cavern worldgen is not ported.
- Seam-aware storage, block/fluid/redstone updates, lighting, chunk tracking, and space-region handling are incomplete.
- Gravity math is not connected to player/entity movement or camera rotation.
- Structures, full worldgen, networking, client planet/sky rendering, UI, remaining items/effects, and most upstream mixins remain unported.
- No claim is made that the full upstream mod or its 207 mixins have been ported.

## Next feature

**Finite rounded cube terrain:** connect CubeWorldBounds and the per-generator CubeSettings to the actual chunk-generation path. The first acceptance target is that a Cubism-configured generator produces terrain only inside the rounded cube while vanilla generators remain unchanged. Then expose the generator through a selectable world preset and validate terrain, edges, corners, spawn, save/reload, and distant chunk requests.

## Build and test

The current branch has produced a successful JAR build through GitHub Actions. The gameplay regression workflow also runs NeoForge GameTests and a dedicated server; check the latest Actions run for its final result. A successful JAR build is not the same as a successful GameTest run or manual client validation.

See [ROADMAP.md](ROADMAP.md) for all milestones and acceptance goals, [TESTING.md](TESTING.md) for the test workflow, and [UPSTREAM_AUDIT.md](UPSTREAM_AUDIT.md) for upstream scope and migration notes.
