# Regression testing

GitHub Actions runs on every push, pull request, and manual dispatch.

## Current automated gates

1. **Source/resource validation** (scripts/ci_checks.py)
   - Rejects Fabric loader/API references in Java source.
   - Parses every checked-in JSON resource.
   - Parses the NeoForge TOML descriptor and verifies the cubism mod ID.
   - Checks that currently registered budding bedrock resources exist.

2. **Java unit tests** (./gradlew test)
   - Cube radius, center and crust-depth mapping.
   - Rounded-cube signed distance and edge-rounding bounds.
   - Six-face coordinate round trips, face ownership and storage-strip boundaries.
   - Rounded gravity direction, straight-down fast path and flight turn radius.

3. **Gradle verification and packaging** (./gradlew clean check build)
   - Compiles common and client source sets.
   - Runs unit tests and Gradle verification tasks.
   - Produces the mod JAR.

4. **Dedicated-server runtime smoke test** (./gradlew runServer)
   - Launches a real NeoForge 1.21.1 server.
   - Requires the normal server startup-complete Done message.
   - Requires Cubism to appear in the server log.
   - Preserves logs, crash reports, test reports and the built JAR as a workflow artifact.

## Local commands

```bash
python scripts/ci_checks.py
./gradlew test
./gradlew clean check build
```

The server step is a startup smoke test, not a claim that cube-world gameplay is implemented.

## Future gates

- NeoForge GameTests for registered blocks, block behavior and worldgen features.
- Test world-preset/dimension loading and chunk generation.
- Seam-crossing tests against real level/chunk access.
- Entity gravity, collision, player rotation and network synchronization tests.
- Client launch/render smoke test, ideally on a virtual display.
- Deterministic worldgen fixtures and compatibility tests for supported optional mods.

Add a test in the same commit as each new gameplay behavior. Keep pure geometry tests independent of Minecraft where possible, and use GameTests for behavior requiring actual game registries, levels or entities.
