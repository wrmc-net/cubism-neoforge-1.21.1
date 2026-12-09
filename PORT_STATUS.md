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

- `CubeFaceLayout` contains upstream-derived six-face transforms, wedge ownership, section-aligned generation floors, and empty-strip chunk detection.
- `NoiseBasedChunkGeneratorMixin` skips chunks outside all six face strips for base noise, carvers, and surface rules. Before terrain fill, it enables `SeamDensity` on the generator's `RandomState`: isotropic vanilla noise leaves are sampled in cube coordinates, while 2D and directionally stretched noise leaves are sampled in upright face-local frames and blended within 16 blocks of an edge. The shared `ChunkGeneratorMixin` similarly guards structures and biome decoration.
- New `CubeFaceTerrainPruner` clears temporary non-owned wedge terrain after biome decoration, retaining surrounding terrain as neighborhood context during earlier generation stages. This is the first runtime six-face generation slice; it has not yet been confirmed in a Minecraft client.

- CubePlanetMath: radius/center, crust depth mapping, rounded-cube signed distance, and surface-point math.
- CubeWorldBounds: rounded-cube containment and chunk-column intersection queries.
- CubeFaceLayout: six-face transforms, rotations, storage offsets, seam adjacency, and crossing math.
- CubeGravityMath: rounded-cube gravity field calculations.
- CubeSettings: per-noise-generator codec for cube diameter, edge rounding, and spawn face.

- Data-driven `cubism:cube` world preset, `cubism:cube_overworld` dimension type, and `cubism:cube_overworld` noise settings. The world preset tag makes it appear alongside normal world types. The preset serializes `diameter_chunks=24`, `edge_rounding=16`, and `spawn_face=up` into the extended noise-generator codec.

## Not completed

- The new Cubism world preset has not yet been verified in the actual world-creation UI or used to create a world. Do not treat it as playable until that manual check passes.
- The first face-aware density rewrite is now connected to terrain filling and the compile/unit-test/package workflow passes. It is still incomplete: radial rounded-surface gradients, the climate sampler used for biome selection, full surface-noise projection, and seam-folded features/block access are not implemented. No manual Minecraft verification of this density change has been performed yet.
- Budding Bedrock is not naturally placed because core-cavern worldgen is not ported.
- Seam-aware storage, block/fluid/redstone updates, lighting, chunk tracking, and space-region handling are incomplete.
- Gravity math is not connected to player/entity movement or camera rotation.
- Structures, full worldgen, networking, client planet/sky rendering, UI, remaining items/effects, and most upstream mixins remain unported.
- No claim is made that the full upstream mod or its 207 mixins have been ported.

## Next feature

**M3: first face-aware density sampling integrated; client verification pending.** The terrain `RandomState` now receives a 1.21.1-compatible rewrite for vanilla noise leaves. Isotropic noise uses shared cube coordinates; 2D and directionally stretched noise uses each face's upright frame with a seam blend. The build and unit-test/package workflow passed for this code. Next: test the JAR in a fresh Cubism world, then port radial surface gradients, biome climate sampling, and seam-aware feature folding.

**Validate the selectable world preset, then complete the finite generation pipeline.** Confirm that the preset appears in Create World, creates a world, and starts without codec or registry errors. Then extend rounded-cube clipping to carvers, surface rules, structures, and biome decoration. Vanilla generators without `cubism` settings must continue through the original path.

## Build and test

The current density-sampling implementation has passed the compile, unit-test, and JAR-package workflow. Manual Minecraft client/world testing is still required before calling the six-face terrain functional. A successful build or dedicated-server boot is not evidence that all six surfaces render or generate correctly. The regression workflow runs source/resource checks, unit tests, and a dedicated server smoke test; GameTests are not run. A successful JAR build is not the same as a successful manual client validation.

See [ROADMAP.md](ROADMAP.md) for all milestones and acceptance goals, [TESTING.md](TESTING.md) for the test workflow, and [UPSTREAM_AUDIT.md](UPSTREAM_AUDIT.md) for upstream scope and migration notes.
