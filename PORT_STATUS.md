# Cubism NeoForge 1.21.1 port status

## Current state

This is an **in-progress partial port**. The NeoForge mod builds and has been launched in Minecraft 1.21.1. A player has entered a world, placed Budding Bedrock and Core Crystal, and manually confirmed that Budding Bedrock grows Core Crystal into adjacent air when random ticks are accelerated. This is the first manually verified gameplay feature; it does **not** mean the cube-planet world is playable yet.

The branch now contains the first data-driven `cubism:cube` world preset, registered in the vanilla normal world-preset tag. It includes a custom dimension type and a copy of the vanilla Overworld noise settings expanded to Y=-320..319, plus the custom `cubism` generator settings payload. This code has not yet been manually tested through the client world-creation screen or by creating a new Cubism world.

## Completed and verified

- NeoForge ModDevGradle target: Minecraft 1.21.1, NeoForge 21.1.268, Java 21.
- NeoForge mod entry point, metadata, registry keys, optional-mod mixin plugin, and isolated client source set.
- JUnit coverage for portable cube geometry, face layout, gravity math, and rounded cube bounds.
- Core Crystal registered as a block and item with blockstate, model, localization, creative-tab entry, and light level 9.
- Budding Bedrock registered as a block and item; random ticks select an adjacent air block, place Core Crystal, and emit growth particles.
- Core Crystal and Budding Bedrock both visually confirmed in a real Minecraft 1.21.1 world.
- Budding Bedrock growth manually confirmed in a real world using accelerated random ticks.
- CI covers source/resource validation, JUnit unit tests, dedicated-server startup, and JAR packaging. NeoForge GameTest execution and graphical GUI automation were intentionally removed from CI; client rendering and gameplay are checked manually.

## Implemented foundations, not yet wired into complete cube gameplay

- `CubeFaceLayout` now also contains upstream-derived wedge-storage helpers: a section-aligned generation floor for face chunks and detection of chunks outside all six face strips. These are pure geometry primitives with JUnit coverage; they are not yet connected to chunk generation or chunk storage.

- CubePlanetMath: radius/center, crust depth mapping, rounded-cube signed distance, and surface-point math.
- CubeWorldBounds: rounded-cube containment and chunk-column intersection queries.
- CubeFaceLayout: six-face transforms, rotations, storage offsets, seam adjacency, and crossing math.
- CubeGravityMath: rounded-cube gravity field calculations.
- CubeSettings: per-noise-generator codec for cube diameter, edge rounding, and spawn face.
- NoiseBasedChunkGeneratorMixin and SeamLayout: settings/layout holder plus a base-noise generation hook. The `doFill` hook skips fully external chunks and clips boundary-chunk noise output against the rounded-cube bounds. Later generation stages are not yet bounded.
- Data-driven `cubism:cube` world preset, `cubism:cube_overworld` dimension type, and `cubism:cube_overworld` noise settings. The world preset tag makes it appear alongside normal world types. The preset serializes `diameter_chunks=24`, `edge_rounding=16`, and `spawn_face=up` into the extended noise-generator codec.

## Not completed

- The new Cubism world preset has not yet been verified in the actual world-creation UI or used to create a world. Do not treat it as playable until that manual check passes.
- The base noise-fill stage is bounded for generators carrying `cubism` settings. This is only the first terrain-generation stage: carvers, surface rules, structures, and biome decoration are not yet integrated.
- Budding Bedrock is not naturally placed because core-cavern worldgen is not ported.
- Seam-aware storage, block/fluid/redstone updates, lighting, chunk tracking, and space-region handling are incomplete.
- Gravity math is not connected to player/entity movement or camera rotation.
- Structures, full worldgen, networking, client planet/sky rendering, UI, remaining items/effects, and most upstream mixins remain unported.
- No claim is made that the full upstream mod or its 207 mixins have been ported.

## Next feature

**M3: port the six-face storage and world-generation architecture.** The first upstream-derived wedge-layout helpers are now in `CubeFaceLayout`, but no face strips are yet wired into the running generator. The next implementation slice is a Minecraft 1.21.1-compatible runtime layout adapter and chunk-coordinate/storage integration, followed by density-function and biome-sampler adaptation. The visible planet remains the earlier single-surface prototype until those systems are connected.

**Validate the selectable world preset, then complete the finite generation pipeline.** Confirm that the preset appears in Create World, creates a world, and starts without codec or registry errors. Then extend rounded-cube clipping to carvers, surface rules, structures, and biome decoration. Vanilla generators without `cubism` settings must continue through the original path.

## Build and test

The current branch has produced a successful JAR build through GitHub Actions before the world-preset changes. The new changes require a fresh CI build. The regression workflow runs source/resource checks, unit tests, and a dedicated server smoke test; GameTests are not run. A successful JAR build is not the same as a successful manual client validation.

See [ROADMAP.md](ROADMAP.md) for all milestones and acceptance goals, [TESTING.md](TESTING.md) for the test workflow, and [UPSTREAM_AUDIT.md](UPSTREAM_AUDIT.md) for upstream scope and migration notes.
