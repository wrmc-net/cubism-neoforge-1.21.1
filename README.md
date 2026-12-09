# Cubism — NeoForge 1.21.1 backport (in progress)

Target: **Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21**

This is an in-progress backport of [CoolpickB/Cubism](https://github.com/CoolpickB/Cubism) from the upstream Fabric/Minecraft 26.3 codebase to NeoForge 1.21.1. The project builds and has been launched in Minecraft. Budding Bedrock and Core Crystal are registered, and Core Crystal growth has been manually confirmed in-game.

**The cube-planet gameplay is not yet complete or manually verified.** A data-driven Cubism world preset is now being added to the world-type list, with per-generator cube settings and a matching vertical world/noise range. Six-face seam-aware storage, gravity-driven movement, full world-generation boundaries, and client presentation remain outstanding.

## Progress

- [x] NeoForge project foundation and automated build.
- [x] Portable cube geometry, six-face layout math, gravity math, and rounded-cube bounds foundations.
- [x] Budding Bedrock and Core Crystal content registration.
- [x] In-game Core Crystal growth manually verified.
- [x] Base noise-fill clipping for generators carrying Cubism settings.
- [x] Data-driven Cubism world preset, custom vertical dimension/noise settings, and world-type tag added (client selection and world creation still require manual verification).
- [ ] Apply the rounded-cube boundary to carvers, surface rules, structures, and biome decoration.
- [ ] Complete seam interactions, gravity/entity movement, client rendering, worldgen content, and compatibility.

See **[ROADMAP.md](ROADMAP.md)** for the full milestone plan and acceptance criteria, **[PORT_STATUS.md](PORT_STATUS.md)** for exact implementation status, **[TESTING.md](TESTING.md)** for validation, and **[UPSTREAM_AUDIT.md](UPSTREAM_AUDIT.md)** for the migration scope.

## Build

Use a Java 21 JDK and the checked-in Gradle 9.2.1 Wrapper:

```bash
./gradlew clean check build
```

To launch development instances:

```bash
./gradlew runClient
./gradlew runServer
```

The first build downloads ModDevGradle and the NeoForge/Minecraft development dependencies. GitHub Actions also builds the JAR and runs the automated regression checks.

## Test philosophy

CI runs source/resource validation, JUnit, dedicated-server startup, and JAR packaging. NeoForge GameTests and graphical GUI automation are deliberately not run in CI. Client rendering, world-type selection, and actual gameplay are verified manually in Minecraft. A successful compile is not evidence that every gameplay system works.

## License

The upstream repository declares MIT. Keep the upstream license notice in redistributed derivatives.
