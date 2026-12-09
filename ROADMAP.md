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
- [x] Add the first 1.21.1 density-router rewrite: isotropic noise samples cube coordinates, while 2D and directionally stretched noise samples face-local frames with a 16-block seam blend; apply it to the terrain RandomState before noise filling.
- [ ] Complete rounded-surface/radial density sampling and face-aware climate sampling; the current rewrite does not yet adapt the biome climate sampler.
- [ ] Port seam-aware biome/climate sampling and feature placement for all six faces.
- [ ] Fold features and block access across seams; ensure trees, fluids, caves, ores, and structures can meet edges.
- [ ] Complete Minecraft-facing storage layout and chunk/region access.
- [ ] Implement seam-aware block, fluid, redstone, piston, and neighbor updates.
- [ ] Implement seam-aware lighting and chunk tracking/tickets.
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

**M3: port the upstream six-face storage and generation pipeline.** The runtime now has an initial 1.21.1 density-router rewrite connected to terrain filling: isotropic noise leaves sample cube-space coordinates, while 2D and directionally stretched noise leaves sample in upright face frames and blend across the 16-block seam band. The build and unit-test workflow passes. This is not yet the complete upstream density pipeline: rounded-surface/radial gradients, the biome climate sampler, seam-aware feature folding, and full block/chunk seam access remain outstanding. Manual Minecraft verification of the new terrain sampling is still required.
