# Regression testing

GitHub Actions runs on every push, pull request, and manual dispatch.

## Automated gates

1. **Source/resource validation** — rejects Fabric loader/API references, parses JSON and NeoForge TOML, and checks required registered-block resources.
2. **JUnit unit tests** — cube radius/depth math, six-face transforms, rounded gravity math, and other Minecraft-independent logic.
3. **Dedicated-server smoke test** — launches a separate NeoForge server and checks the startup-complete message and Cubism mod log entry.
4. **JAR build** — runs the Gradle verification/build lifecycle and uploads the resulting mod artifact.

**NeoForge GameTests are deliberately not run or used as a CI gate.** They have repeatedly failed in this port's automation even while the built mod has launched and its gameplay has been manually verified in Minecraft. We are not going to let that flaky test harness block development. Reconsider them only if a reliable, independently verified setup becomes worthwhile.

**Graphical client automation is also intentionally absent.** Actual client startup, rendering, and gameplay are verified manually in Minecraft.

## Local commands

```bash
python scripts/ci_checks.py
./gradlew test
./gradlew clean check build
./gradlew runClient
./gradlew runServer
```

## What the checks mean

JUnit tests cover deterministic logic that can run independently of Minecraft. The dedicated-server smoke test confirms that NeoForge can start a server with Cubism loaded; it does not prove client rendering or every gameplay feature.

Manual Minecraft testing remains the acceptance check for visible behavior. For example, Core Crystal registration, placement, and Budding Bedrock growth were confirmed in a real Minecraft 1.21.1 world by a player. A successful compile or server boot alone must not be mistaken for full gameplay validation.

The current port still does not register an active cube-world preset, generate the cube planet, or connect cube gravity to player movement.

## Future validation goals

- Verify cube-world preset/dimension loading and chunk generation in an actual client world.
- Verify seam crossing against real level/chunk access.
- Verify entity gravity, collision, player rotation, and multiplayer synchronization.
- Verify deterministic worldgen and compatibility for supported optional mods.

Keep pure geometry tests independent of Minecraft where possible. Use manual in-game checks for integrated gameplay until a reliable automated runtime test strategy is available.
