# Upstream audit for the Minecraft 1.21.1 / NeoForge backport

Audited upstream: `CoolpickB/Cubism`, branch `main`, tree `ef46097cfe7bd984fec61b95e38cc141ebae70ed`.

## Version mismatch

The upstream `main` build declares Minecraft `26.3`, Fabric Loader `0.20.1`, Fabric API `0.165.0+26.3`, and Java `25`. Its mod metadata has a dependency on Minecraft `~26.3` and Java `>=25`. The public release listing also identifies the release as Fabric for 26.3 only. The upstream roadmap states that a 1.21.1 backport and NeoForge support are planned; there is no 1.21.1 source branch or versioned source baseline in the repository history available for reuse.

This means this task is both a **Minecraft-version backport** and a **loader port**. The source cannot be ported just by replacing Fabric imports.

## Repository scale at the audited commit

| Area | Count |
|---|---:|
| Total tracked files | 454 |
| Java source files | 301 |
| Common Java files | 163 |
| Client Java files | 138 |
| Mixin Java classes | 207 |
| Mixin configuration files | 11 |
| Data-pack files under `data/` | 103 |
| Asset files under `assets/` | 22 |

The mixins cover block updates, fluids, redstone, pistons, block/entity collision, entity movement and gravity, AI/navigation, worldgen, structures, chunk storage/tracking, networking, camera, sky/weather, lighting, particles and renderer internals. Optional integrations additionally target Sodium, Iris, Voxy, Entity Culling, Xaero, Chunky and Lithostitched.

## Implemented in this partial port

- NeoForge ModDevGradle project configured for Minecraft 1.21.1, NeoForge 21.1.268 and Java 21.
- NeoForge `@Mod` entry point and target-version `ResourceLocation`/`ResourceKey` declarations for the cube preset, dimension types, noise settings and core feature.
- NeoForge `ModList` implementation of the optional-integration mixin plugin.
- Budding Bedrock block and block item registration via NeoForge `DeferredRegister`, its random-tick heavy-core growth behavior, creative-tab insertion, blockstate/model, English name and upstream 16×16 texture.
- Separate `client` source set with ModDevGradle modding dependencies, as required for physically isolating client-only classes.
- `CubePlanetMath`, ported as a loader-independent utility. Its depth mapping, dimensions, rounded-cube distance and surface point routines compile with Java 21 and passed local smoke checks.
- `CubeFaceLayout`, an isolated port of the six face rotations, upright wedge storage transforms, owner-face tie breaks, seam motion matrices and entity crossing-face calculation. It compiles with Java 21 and passed exhaustive sampled face/storage round trips, pairwise face-motion inverses, cube-to-storage motion equivalence, edge adjacency and crossing smoke checks.

## Why the rest is not copied yet

The audited upstream `main` branch currently targets Minecraft 26.3, Fabric Loader 0.20.1, Fabric API 0.165.0+26.3, and Java 25. It does not provide a 1.21.1 source baseline. Its modern density-function API (for example `DfRewriteRule`, `DensitySampler`, `SamplerContext`, `DensityBuffer`, and generator/op function classes) is not the 1.21.1 density-function API. Therefore, copying the current `CubeDensityFunctions` or mixins verbatim would not compile and would risk invalid injection points. We are porting stable algorithms and data-layout rules into the 1.21.1/NeoForge implementation, then adapting each Minecraft-facing integration against the target mappings.

The runtime six-face slice routes base noise, carvers, surface rules, structures, and biome decoration through six upright face strips, and a 1.21.1 density rewrite is connected through `RandomState`. However, the user tested the latest JAR and reported no visible improvement: detached terrain slices remain. The first server/client terrain data path is now ported to 1.21.1. `ChunkMapMixin` creates `SeamTrackingView` instances and adds/removes chunk-loading tickets for visible neighbor-face chunks. `ClientChunkCacheMixin`, `ClientChunkCacheStorageMixin`, `ClientChunkCacheAccessor`, `SeamChunkStorageAccess`, and `SeamClient` retain packet/biome data outside vanilla's square ring without unloading it. `SeamRenderer` creates `SectionRenderDispatcher.RenderSection` meshes for those chunks and draws them through `LevelRenderer.renderSectionLayer` with the upstream 90-degree face-to-camera motion applied to section origins and the model-view matrix. This compiles and passes unit tests/package checks, but no manual client test has confirmed the rendered result yet. Mesh handover, block entities, entities, camera/gravity, sky, particles, lighting, and seam interactions remain absent. The current code is an initial terrain-rendering pass, not a completed planet port.

The current source uses Minecraft APIs that do not exist in 1.21.1. Examples include the `Identifier` name in place of 1.21.1's `ResourceLocation`, `ResourceKey#identifier()` in place of `ResourceKey#location()`, the newer environment-attribute/timeline/clock system in `CubeTime`, and newer item/equipment data APIs in `GravityLock`. Core features also use newer worldgen feature codec shapes. Every mixin injection point must be matched to the 1.21.1 target bytecode; retaining the 26.3 targets would make the mod fail during mixin application or crash at startup.

## Required migration order

1. **Base geometry and layout:** adapt the Minecraft-facing remainder of `SeamLayout`, `SeamFold`, `CubeGravity`, space-region handling, block rotations and chunk-region management. `CubePlanetMath` and the pure six-face coordinate/rotation core (`CubeFaceLayout`) are carried over; the full runtime layout adapter is not.
2. **Worldgen model:** port `CubeSettings`, `CubeDensityFunctions`, `SeamDensity`, `SeamRandomState`, `CubeBiomeMap`, `CubeClimate`, `FlatLayers`, `CubePregen` and the structure fold/search classes. Revalidate all codecs, registry bootstrap and dimension/world-preset JSON against 1.21.1.
3. **Core content and gravity lock:** port the core cavern worldgen feature and natural placement, then the steadfast effect, heavy boots, loot and trades, using 1.21.1's `DeferredRegister` and item/equipment APIs. Budding Bedrock itself is now registered, but it is not yet placed in generated worlds.
4. **Seams, server movement and networking:** port block/fluid/redstone neighbor behavior, collision/contact, entity transforms, server-authoritative crossings, tracking tickets, payload codecs and chunk storage rules.
5. **Client:** migrate client lifecycle, camera and gravity basis, sky/planet rendering, GUI/world customization, particles, lighting and sounds.
6. **Mixin set:** migrate each common/client mixin to 1.21.1 mappings and descriptors. Test target method existence and require counts individually. Do not enable unported mixin configs.
7. **Optional integrations:** port each integration separately and keep its mixins conditional on the dependency being loaded. The upstream compile-only Modrinth versions are 26.3 Fabric versions and cannot be reused for NeoForge 1.21.1.
8. **Resource data:** validate dimension types, noise settings, world presets, feature/placement codec, recipes, loot tables, tags, villager trades, equipment definitions, translations and item/block models.
9. **Runtime validation:** boot client and dedicated server; create a new cube world; test all six faces, seam block interactions, fluids, redstone, collision, gravity, chunk reloads, saving/reopening, structures, portals, worldgen determinism and optional integrations.

## Reference material

- [Upstream Cubism repository](https://github.com/CoolpickB/Cubism)
- [Upstream design document](https://github.com/CoolpickB/Cubism/blob/main/DESIGN.md)
- [Official NeoForge 1.21.1 ModDevGradle MDK](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle)
- [NeoForge 1.21.1 registry documentation](https://docs.neoforged.net/docs/1.21.1/concepts/registries/)
- [NeoForge 1.21.1 block registration documentation](https://docs.neoforged.net/docs/1.21.1/blocks/)
- [ModDevGradle isolated source-set documentation](https://github.com/neoforged/ModDevGradle#isolated-source-sets)

## API mapping notes

| Fabric / current upstream pattern | NeoForge 1.21.1 target direction |
|---|---|
| `ModInitializer` / `ClientModInitializer` | `@Mod` constructor plus client-only source-set classes |
| `FabricLoader.getInstance().isModLoaded` | `ModList.get().isLoaded` |
| `Identifier` | `ResourceLocation` |
| `ResourceKey#identifier()` | `ResourceKey#location()` |
| Fabric server tick / chunk lifecycle events | `LevelTickEvent.Post`, `ChunkEvent.Load` on the appropriate NeoForge event bus |
| Fabric biome modification | 1.21.1 biome modifier datapack/registry support or a NeoForge biome-loading event where appropriate |
| Fabric custom play payloads | `RegisterPayloadHandlersEvent`, `PayloadRegistrar`, `PacketDistributor` |
| Fabric client command callback | `RegisterClientCommandsEvent` |
| Fabric content registration | `DeferredRegister` / `RegisterEvent` |
| Fabric creative-tab callbacks | `BuildCreativeModeTabContentsEvent` |
| Fabric mod metadata | `META-INF/neoforge.mods.toml` |

The API mapping table is a migration guide, not a claim that all corresponding gameplay hooks have already been implemented.
