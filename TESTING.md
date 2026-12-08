# Regression testing

GitHub Actions runs on every push, pull request, and manual dispatch.

## Automated gates

1. **Source/resource validation** — rejects Fabric loader/API references, parses JSON and NeoForge TOML, and checks required registered-block resources.
2. **JUnit unit tests** — cube radius/depth math, six-face transforms, and rounded gravity math.
3. **NeoForge GameTests** — launches the real in-game test framework and exercises registered Cubism blocks in a Minecraft test level.
4. **Graphical client smoke test** — launches the Minecraft client with software OpenGL under Xvfb, checks client startup log markers, and captures the rendered desktop as an artifact.
5. **Dedicated-server smoke test** — launches a separate NeoForge server and checks the startup-complete message and Cubism mod log entry.

## Local commands

```bash
python scripts/ci_checks.py
./gradlew test
./gradlew clean check build
./gradlew runGameTestServer
./gradlew runClient
./gradlew runServer
```

## What the tests mean

The GUI test proves that the actual Minecraft client can initialize and render its graphical window in a virtual display. It does not automatically play through menus or prove the cube-world experience.

The GameTestServer checks real Minecraft-level behavior. Its first Cubism test verifies that the registered Budding Bedrock block and item exist and that the block can be placed in a live test level.

The current port still does not register an active cube-world preset, generate the cube planet, or connect cube gravity to player movement. Those gameplay tests will be added when those systems are implemented. A passing test suite must not be mistaken for those unfinished features already working.

## Future gates

- Test cube-world preset/dimension loading and chunk generation.
- Seam-crossing tests against real level/chunk access.
- Entity gravity, collision, player rotation and network synchronization tests.
- Automated client quick-play into a dedicated test world and gameplay assertions.
- Deterministic worldgen fixtures and compatibility tests for supported optional mods.

Add a test in the same commit as each new gameplay behavior. Keep pure geometry tests independent of Minecraft where possible, and use GameTests for behavior requiring registries, levels or entities.
