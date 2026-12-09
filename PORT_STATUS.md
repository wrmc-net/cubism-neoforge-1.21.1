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
- `NoiseBasedChunkGeneratorMixin` skips chunks outside all six face strips for base noise, carvers, and surface rules. The shared `ChunkGeneratorMixin` similarly guards structures and biome decoration.
- `SeamDensity` now performs a target-version 1.21.1 rewrite of vanilla `Noise`, `ShiftedNoise`, shift-noise, `WeirdScaledSampler`, and `YClampedGradient` nodes. 2D noise/shift fields are projected onto the rounded cube surface; isotropic 3D noise uses shared cube coordinates; directionally stretched 3D noise is sampled in face-local frames and blended within 16 blocks of seams; vertical gradients use rounded-cube radial depth.
- `RandomStateMixin` applies that rewrite to both the generator's `NoiseRouter` and its `Climate.Sampler` before biome creation and terrain fill. Composition nodes and NoiseChunk interpolation remain in upright face-storage coordinates.
- New `CubeFaceTerrainPruner` clears temporary non-owned wedge terrain after biome decoration, retaining surrounding terrain as neighborhood context during earlier generation stages. This is the first runtime six-face generation slice; it has not yet been confirmed in a Minecraft client.

- CubePlanetMath: radius/center, crust depth mapping, rounded-cube signed distance, and surface-point math.
- CubeWorldBounds: rounded-cube containment and chunk-column intersection queries.
- CubeFaceLayout: six-face transforms, rotations, storage offsets, seam adjacency, and crossing math.
- CubeGravityMath: rounded-cube gravity field calculations.
- CubeSettings: per-noise-generator codec for cube diameter, edge rounding, and spawn face.

- Data-driven `cubism:cube` world preset, `cubism:cube_overworld` dimension type, and `cubism:cube_overworld` noise settings. The world preset tag makes it appear alongside normal world types. The preset serializes `diameter_chunks=24`, `edge_rounding=16`, and `spawn_face=up` into the extended noise-generator codec.

## Not completed

- The new Cubism world preset has not yet been verified in the actual world-creation UI or used to create a world. Do not treat it as playable until that manual check passes.
- The user tested the density rewrite in Minecraft and reported **no visible improvement**: detached terrain slices remain. The rewrite compiles, but its runtime correctness is unproven. Source inspection found that the client-side seam chunk storage and folded renderer are entirely absent, so chunks in the six upright X strips are not being drawn in the camera face's frame. Do not treat the current build as a working six-face planet.
- Budding Bedrock is not naturally placed because core-cavern worldgen is not ported.
- Server `ChunkMapMixin` now builds a `SeamTrackingView` for Cubism levels, tickets visible neighbor-face chunks, and adds/removes them from the player's tracking view. Client `ClientChunkCacheMixin` stores those chunks outside vanilla's square ring without unloading them.
- `SeamRenderer` is the first target-version terrain renderer: it compiles nonempty neighbor-face sections through `SectionRenderDispatcher`, applies the upstream 90-degree face motion to section origins and the model-view matrix, and draws them through vanilla's `LevelRenderer.renderSectionLayer` path.
- This is only terrain rendering. Mesh handover across face crossings, block entities, entities, camera/gravity, sky, particles, seam lighting, and block/fluid/redstone interactions remain incomplete.
- Gravity math is not connected to player/entity movement or camera rotation.
- Structures, full worldgen, networking, client planet/sky rendering, UI, remaining items/effects, and most upstream mixins remain unported.
- No claim is made that the full upstream mod or its 207 mixins have been ported.

## Next feature

**M3/M6: first 1.21.1 server-tracking and folded terrain-rendering pass implemented.** `SeamTrackingView` uses the six-face neighbor-chunk geometry to extend server tracking and adds `cubism_seam` tickets. `ClientChunkCacheMixin` keeps those chunks outside vanilla's square ring. `SeamRenderer` compiles their section meshes and draws them with the 90-degree face-to-camera transform. Compile, unit tests and JAR packaging passed on commit `4587930732c794d5aaee6e465d576725a52955b1`. Dedicated-server startup and manual client rendering still need validation. This does not yet include mesh handover, entities/block entities, camera/gravity, sky, particles, lighting or seam interactions. The density rewrite is still runtime-unverified; `BlendedNoise`, `EndIslandDensityFunction`, upstream-specific terrain shaping and feature/biome seam folding remain outstanding.

**Validate the selectable world preset, then complete the finite generation pipeline.** Confirm that the preset appears in Create World, creates a world, and starts without codec or registry errors. Then extend rounded-cube clipping to carvers, surface rules, structures, and biome decoration. Vanilla generators without `cubism` settings must continue through the original path.

## Build and test

The new density rewrite passed compile, unit tests, and JAR packaging on commit `914a757fc51f746aa2cfb21dd614160d1bc4157e`. The dedicated-server check loaded Cubism but was cancelled before its final startup assertion; an earlier run on the same code before the additional WeirdScaledSampler wrapper reached Minecraft's `Done` startup message. Manual Minecraft testing is required before this is considered functional. A successful build or dedicated-server boot is not evidence that all six surfaces render or generate correctly. The regression workflow runs source/resource checks, unit tests, and a dedicated server smoke test; GameTests are not run. A successful JAR build is not the same as a successful manual client validation.

See [ROADMAP.md](ROADMAP.md) for all milestones and acceptance goals, [TESTING.md](TESTING.md) for the test workflow, and [UPSTREAM_AUDIT.md](UPSTREAM_AUDIT.md) for upstream scope and migration notes.
