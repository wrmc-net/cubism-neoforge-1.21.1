# Cubism NeoForge 1.21.1 — project roadmap

Target: **Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21**

This roadmap tracks the backport from a loadable NeoForge project to a playable six-face cube planet. Checkboxes describe implemented code; manual validation is called out separately.

## M0 — Port foundation
- [x] NeoForge 1.21.1 / Java 21 project builds.
- [x] Mod entry point, metadata, registries, and isolated client source set.
- [x] CI source/resource validation, JUnit, dedicated-server startup, and JAR packaging.
- [x] Remove flaky NeoForge GameTest execution from CI; rely on unit tests, server startup, and manual Minecraft validation.
- [x] Manual Minecraft client launch and ordinary-world entry verified by a player.
- [ ] Audit every retained mixin against 1.21.1; never enable unported upstream mixins.

## M1 — First playable Cubism content slice
- [x] Register Budding Bedrock and its block item.
- [x] Register Core Crystal and its block item, model, blockstate, localization, and creative-tab entry.
- [x] Budding Bedrock random ticks grow Core Crystal into adjacent air.
- [x] Growth particles are emitted.
- [x] Player verified both blocks in a real Minecraft world and confirmed growth with accelerated random ticks.
- [ ] Validate natural placement through the future core-cavern world-generation feature.

## M2 — Finite rounded cube world
- [x] Pure cube geometry and rounded-surface distance math.
- [x] Cube-world bounds model and chunk-column intersection math.
- [x] Per-generator cube settings codec and runtime layout holder scaffold.
- [x] Expose each generator layout's rounded bounds and point/chunk-column queries.
- [x] Connect rounded-cube bounds to the base `NoiseBasedChunkGenerator` noise-fill stage; fully external chunks skip noise filling and boundary chunks are clipped.
- [x] Add a data-driven `cubism:cube` world preset, make it visible in the normal world-type list, and provide a custom vertical dimension/noise range for the initial 24-chunk preset.
- [ ] Manually verify that Cubism appears in world creation, creates a world, and loads without registry/codec errors.
- [ ] Apply the same boundary to carvers, surface rules, structures, and biome decoration.
- [ ] Validate the six faces, edges, corners, spawn, save/reload, and distant chunk requests.
- [ ] Keep vanilla world generation unchanged when Cubism settings are absent.

## M3 — Six-face storage and seams
- [x] Port upstream wedge-storage geometry primitives: section-aligned generation floor and empty-chunk detection for six upright face strips.
- [x] Route noise generation, carvers, surface rules, structures, and biome decoration through all six upright face-storage strips.
- [x] Keep neighboring wedge terrain available during generation, then clear blocks outside each chunk's owning face wedge after biome decoration.
- [x] Add a Minecraft 1.21.1 density-graph rewrite for vanilla Noise, ShiftedNoise, ShiftA/ShiftB/Shift, and YClampedGradient nodes while leaving density composition and NoiseChunk interpolation in upright face storage coordinates.
- [x] Project 2D noise and shift fields onto the rounded cube surface; use shared cube coordinates for isotropic 3D noise, face-local samples with a 16-block blend for directionally stretched 3D noise, and radial gradients for vertical terrain shaping.
- [x] Apply the rewrite to both the RandomState NoiseRouter and its Climate.Sampler before biome and terrain generation.
- [ ] Complete remaining coordinate-reading nodes (including BlendedNoise and EndIslandDensityFunction) and upstream-specific density features; manually verify terrain continuity and caves in Minecraft.
- [ ] Port seam-aware biome/climate sampling and feature placement for all six faces.
- [ ] Fold features and block access across seams; ensure trees, fluids, caves, ores, and structures can meet edges.
- [ ] Complete Minecraft-facing storage layout and chunk/region access.
- [ ] Implement seam-aware block, fluid, redstone, piston, and neighbor updates.
- [x] Add face-aware server chunk tracking views and loading tickets for visible neighbor-face chunks.
- [ ] Implement seam-aware lighting.
- [ ] Validate all 12 cube edges, all 8 corners, chunk boundaries, and reload behavior.
- [x] Version-independent six-face coordinate transforms, face rotations, seam adjacency, and crossing math.

## M4 — Gravity and entity movement
- [x] Version-independent rounded-cube gravity field math.
- [ ] Connect gravity to server-authoritative player and entity movement.
- [ ] Rotate player orientation and camera basis across face transitions.
- [ ] Handle collision, flight, fall damage, AI/navigation, and space/exosphere hand-off.
- [ ] Test multiplayer synchronization and all face transitions.

## M5 — Core world generation and gameplay
- [ ] Port core-cavern density/feature generation and natural Budding Bedrock placement.
- [ ] Port biome mapping, climate, noise settings, crust/depth mapping, and structures.
- [ ] Port remaining core content, items, effects, loot, and trades.
- [ ] Verify deterministic generation and compatibility with existing saves.

## M6 — Client experience
- [x] Add the client-side seam chunk store: detach out-of-ring/other-face chunks from vanilla's ring without unloading them, retain packet and biome updates, and reattach chunks when the camera's active face/ring changes.
- [x] Add server-side `SeamTrackingView` and loading tickets so visible neighboring-face chunks are generated and sent to the client.
- [x] Add the first 1.21.1 folded terrain renderer: compile neighbor-face section meshes with the vanilla dispatcher and draw them in the camera face's frame using the 90-degree face motions.
- [ ] Add mesh handover across camera-face changes, plus seam block-entity/entity rendering and seam-aware mesh/light invalidation.
- [ ] Port camera/gravity presentation, sky and planet rendering, particles, lighting, and sounds.
- [ ] Port world creation/customization UI and player-facing controls.
- [ ] Verify rendering and interaction on all six faces.

## M7 — Compatibility and release hardening
- [ ] Port optional integrations independently and conditionally.
- [ ] Audit and migrate required mixins one at a time for 1.21.1.
- [ ] Complete multiplayer, dedicated-server, save/reload, performance, and regression testing.
- [ ] Publish a release with install instructions, known limitations, and reproducible build artifacts.

## Validation policy

- Automated: source/resource checks, JUnit, dedicated-server startup, and JAR build. NeoForge GameTests are deliberately not run because the current harness is unreliable.
- Manual: launch the built JAR in Minecraft and exercise visible gameplay, rendering, world creation, and multiplayer behavior.
- Graphical GUI automation was deliberately removed from CI. A successful compile or dedicated-server boot is not evidence that the client rendered correctly.
- Do not mark a milestone manually verified until its acceptance checks have passed. Record the tested commit and any manual confirmation in the project status.

## Current focus

**M3/M6: first complete terrain data/render path implemented; manual validation pending.** The server now selects and tickets neighbor-face chunks, the client retains them outside vanilla's square cache, and a first 1.21.1 renderer compiles their section meshes and draws them after applying the face-to-camera 90-degree transform. Compile, unit tests and packaging pass. This is not yet a complete planet: manual client testing is outstanding, as are mesh handover, entity/block-entity rendering, camera/gravity, seam lighting, biome/feature folding and the remaining upstream density nodes.
