# Cubism NeoForge 1.21.1 port status

## Current state

This is an **in-progress, non-playable partial port**. It is no longer just an empty scaffold: the NeoForge build, mod bootstrap, registry-key declarations, optional-mod mixin plugin and the version-independent cube math are present. The gameplay systems which make Cubism a cube planet have not yet been migrated.

## Completed

- NeoForge ModDevGradle target: Minecraft 1.21.1, NeoForge 21.1.268, Java 21.
- `META-INF/neoforge.mods.toml` replaces `fabric.mod.json`.
- `CubismMod` uses NeoForge `@Mod` and 1.21.1 `ResourceLocation` / `ResourceKey` APIs for the cube world preset, dimension type, noise settings and core feature keys.
- `CompatMixinPlugin` uses NeoForge `ModList.get().isLoaded(...)` rather than Fabric Loader.
- `CoreBlocks` registers the budding bedrock block/item using NeoForge `DeferredRegister`; the block random tick can grow `minecraft:heavy_core` into adjacent air. It is inserted into the Natural Blocks tab. The blockstate, block/item models, localization key and original texture are included.
- A separate `client` source set is configured using ModDevGradle's `addModdingDependenciesTo` API.
- `CubePlanetMath` has been ported without Minecraft dependencies. It compiles with `javac --release 21`; local smoke checks passed for cube radius/center, storage minY, depth-map round trips, signed distance and rounded surface point.
- `CubeFaceLayout` now implements the version-independent face rotation matrices, block-coordinate transforms, region offsets, wedge ownership, seam motion and crossing-face calculation. It compiles with Java 21 and passed sampled round-trip/motion/adjacency/crossing checks.
- `CubeGravityMath` ports the upstream rounded cube-face gravity field as a Minecraft-independent utility: the 2.5-power rounded-box normal, smooth edge turn, straight-down fast path, minimum turn radius and wider flight radius. Entity movement, camera rotation and the space/exosphere hand-off are still not integrated.

## Not completed

No cube world preset is active yet. Budding Bedrock is available as registered content but is not naturally generated until the core cavern feature is ported. The new gravity math is not yet connected to player or entity movement. The Minecraft-facing `SeamLayout` adapter (chunk/storage access, space region, chunk tickets and game-world hooks), seam block updates, light propagation, gravity/entity integration, custom worldgen, structures, networking, client rendering, UI, custom items/effects and upstream mixins are not yet ported. No original mixin config is enabled, avoiding the unsafe use of 26.3 mixin targets on 1.21.1.

## Upstream version and scope

At upstream commit `ef46097cfe7bd984fec61b95e38cc141ebae70ed`, the mod targets Minecraft 26.3, Fabric Loader 0.20.1, Fabric API 0.165.0+26.3 and Java 25. The tree has 301 Java files, 207 mixin classes, 11 mixin configuration files, 103 data-pack files and 22 asset files. There is no 1.21.1 branch/history snapshot to reuse; the current upstream roadmap lists the 1.21.1 backport and NeoForge support as future work.

See [UPSTREAM_AUDIT.md](UPSTREAM_AUDIT.md) for the detailed scope and migration order.

## Build verification

- `CubePlanetMath.java` and `CubeFaceLayout.java`: compiled with Java 21 successfully.
- `CubePlanetMath` and `CubeFaceLayout` local smoke checks: passed (including face transforms and cross-face motion).
- TOML: expanded metadata parsed successfully.
- Gradle 9.2.1: installed in the working environment from the supplied distribution ZIP; the project also now contains Gradle Wrapper scripts and JAR. `gradle --version` succeeds.
- Full Gradle build attempted. It stops during plugin resolution because this environment cannot resolve `plugins.gradle.org` and cannot retrieve `net.neoforged.moddev:2.0.149`. Thus no NeoForge compilation has happened yet.
