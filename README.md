# Cubism — NeoForge 1.21.1 backport (in progress)

Target: Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21

This is a partial backport foundation for [CoolpickB/Cubism](https://github.com/CoolpickB/Cubism), not yet a playable port. The project currently contains the NeoForge build/bootstrap, the optional-mod mixin plugin port, version-independent `CubePlanetMath` and `CubeFaceLayout` geometry components, and a working DeferredRegister implementation for Budding Bedrock. The actual six-face storage, worldgen, seam interactions, gravity/entity movement, 207 mixin classes and client renderer remain to be migrated.

The upstream source at the audited revision targets Minecraft 26.3/Fabric/Java 25. Its roadmap identifies 1.21.1 and NeoForge support as future work. See [UPSTREAM_AUDIT.md](UPSTREAM_AUDIT.md) for repository scope, version-specific API differences, migration order and validation requirements. See [PORT_STATUS.md](PORT_STATUS.md) for the current implementation checklist.

## Build

Use a Java 21 JDK and Gradle 9.2.1. The project includes a Gradle 9.2.1 Wrapper (`gradlew` / `gradlew.bat`). On systems with internet access, use it to resolve the build plugins and dependencies. Build and launch with:

```bash
./gradlew build
./gradlew runClient
./gradlew runServer
```

The first run downloads the ModDevGradle plugin and the NeoForge/Minecraft development toolchain. Gradle 9.2.1 is installed in the current working environment, but its network cannot resolve the Gradle Plugin Portal or Maven hosts. The build therefore currently stops while resolving `net.neoforged.moddev:2.0.149`; source compilation and game launch remain unverified.

## Layout

- `src/main/java`: common/server code.
- `src/client/java`: client-only code isolated by ModDevGradle.
- `src/main/resources/META-INF/neoforge.mods.toml`: NeoForge metadata.
- `src/main/java/dev/cubism/cube/CubePlanetMath.java`: portable cube geometry and crust-depth mapping.
- `src/main/java/dev/cubism/cube/CubeFaceLayout.java`: portable face rotations, storage transforms, wedge ownership and seam crossing math.
- `src/main/java/dev/cubism/core`: ported Budding Bedrock block and registry setup (not yet wired into core-cavern worldgen).

## License

The upstream repository declares MIT. Keep the upstream `LICENSE` notice in any redistributed derivative.

## Build with GitHub Actions

This repository includes `.github/workflows/build.yml`. GitHub Actions runs the Gradle build on pushes, pull requests and manual dispatches using Java 21 and the checked-in Gradle Wrapper. Gradle dependencies are downloaded on the GitHub-hosted runner and cached between runs.

To use it:

1. Create a **new repository** in your own GitHub account for this port. Do not upload this project to the original `CoolpickB/Cubism` repository; that is the upstream Fabric project.
2. Upload or push the contents of this project directory to the new repository, keeping the `.github/workflows/build.yml` path intact. The repository root should contain `settings.gradle`, `build.gradle`, `gradlew`, `gradle/` and `src/`.
3. Open the repository's **Actions** tab. The `NeoForge build` workflow should start automatically after the first push. No secrets or paid services need to be configured for this basic build.
4. Open the latest workflow run. Its `cubism-neoforge-build-*` artifact contains any generated JARs and, even when the build fails, the captured `build.log` and available Gradle reports.

The workflow proves whether the current source compiles; it does not imply the port is feature-complete or playable. See [PORT_STATUS.md](PORT_STATUS.md) for the current migration status.
