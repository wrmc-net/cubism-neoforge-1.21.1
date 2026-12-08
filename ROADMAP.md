# Cubism NeoForge 1.21.1 — project roadmap

Target: **Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21**

This roadmap tracks the backport from a loadable NeoForge project to a playable six-face cube planet. Checkboxes describe verified implementation state, not intended behavior.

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

## M2 — Finite rounded cube world (next)
- [x] Pure cube geometry and rounded-surface distance math.
- [x] Cube-world bounds model and chunk-column intersection math.
- [x] Per-generator cube settings codec and runtime layout holder scaffold.
- [x] Expose each generator layout's rounded bounds and point/chunk-column queries.
- [x] Connect rounded-cube bounds to the base `NoiseBasedChunkGenerator` noise-fill stage; fully external chunks skip noise filling and boundary chunks are clipped.
- [ ] Apply the same boundary to carvers, surface rules, structures, and biome decoration.
- [ ] Register and expose a selectable Cubism world preset/dimension.
- [ ] Generate terrain and validate the six faces, edges, corners, world border, spawn, save/reload, and distant chunk requests.
- [ ] Keep vanilla world generation unchanged when Cubism settings are absent.

## M3 — Six-face storage and seams
- [x] Version-independent six-face coordinate transforms, face rotations, seam adjacency, and crossing math.
- [ ] Complete Minecraft-facing storage layout and chunk/region access.
- [ ] Implement seam-aware block, fluid, redstone, piston, and neighbor updates.
- [ ] Implement seam-aware lighting and chunk tracking/tickets.
- [ ] Validate all 12 cube edges, all 8 corners, chunk boundaries, and reload behavior.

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
- Do not mark a milestone complete until its acceptance checks have passed. Record the tested commit and any manual confirmation in the project status.

## Current focus

**M2: finish the finite rounded cube world.** The per-generator settings now gate the base noise-fill stage: chunks outside the cube skip noise generation, and boundary chunks are clipped. This is not yet a fully finite generation pipeline: carvers, surface rules, structures, decoration, and world-preset selection remain outstanding.
