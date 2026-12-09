#!/usr/bin/env python3
"""Fast CI checks for source hygiene and packaged resource inputs."""

from pathlib import Path
import json
import re
import sys
import tomllib

ROOT = Path(__file__).resolve().parents[1]
ERRORS = []


def fail(message: str) -> None:
    ERRORS.append(message)


# Catch accidental Fabric API imports in the NeoForge port.
for source_root in (ROOT / "src/main/java", ROOT / "src/client/java"):
    if not source_root.exists():
        continue
    for path in source_root.rglob("*.java"):
        text = path.read_text(encoding="utf-8")
        if "net.fabricmc" in text or "FabricLoader" in text:
            fail(f"Fabric dependency reference remains in {path.relative_to(ROOT)}")

# Every checked-in JSON resource must parse before Gradle packages it.
resource_root = ROOT / "src/main/resources"
for path in resource_root.rglob("*.json"):
    try:
        json.loads(path.read_text(encoding="utf-8"))
    except (json.JSONDecodeError, UnicodeDecodeError) as exc:
        fail(f"Invalid JSON in {path.relative_to(ROOT)}: {exc}")

# Verify the NeoForge mod descriptor is valid TOML and identifies this mod.
mods_toml = resource_root / "META-INF/neoforge.mods.toml"
if not mods_toml.exists():
    fail("Missing META-INF/neoforge.mods.toml")
else:
    try:
        raw_toml = mods_toml.read_text(encoding="utf-8")
        substitutions = {
            "loader_version_range": "[1,)",
            "mod_license": "MIT",
            "mod_id": "cubism",
            "mod_version": "0.4.0-ci",
            "mod_name": "Cubism",
            "neo_version": "21.1.268",
            "minecraft_version_range": "[1.21.1]",
        }
        expanded_toml = re.sub(
            r"\$\{([^}]+)\}",
            lambda match: substitutions.get(match.group(1), match.group(0)),
            raw_toml,
        )
        descriptor = tomllib.loads(expanded_toml)
        mods = descriptor.get("mods", [])
        if not any(mod.get("modId") == "cubism" for mod in mods):
            fail("NeoForge metadata does not declare modId = cubism")
    except (tomllib.TOMLDecodeError, UnicodeDecodeError) as exc:
        fail(f"Invalid NeoForge TOML metadata: {exc}")

# These are required inputs for the currently registered budding bedrock content.
required_resources = [
    "assets/cubism/blockstates/budding_bedrock.json",
    "assets/cubism/models/block/budding_bedrock.json",
    "assets/cubism/models/item/budding_bedrock.json",
    "assets/cubism/lang/en_us.json",
    "assets/cubism/textures/block/budding_bedrock.png",
    "assets/cubism/blockstates/core_crystal.json",
    "assets/cubism/models/block/core_crystal.json",
    "assets/cubism/models/item/core_crystal.json",
    "data/cubism/dimension_type/cube_overworld.json",
    "data/cubism/worldgen/noise_settings/cube_overworld.json",
    "data/cubism/worldgen/world_preset/cube.json",
    "data/minecraft/tags/worldgen/world_preset/normal.json",
]
for relative in required_resources:
    if not (resource_root / relative).is_file():
        fail(f"Missing required mod resource: {relative}")

# Verify that the selectable world preset, generator codec payload, and vertical
# dimension/noise ranges agree. This catches accidental resource drift before packaging.
try:
    cube_preset = json.loads((resource_root / "data/cubism/worldgen/world_preset/cube.json").read_text(encoding="utf-8"))
    dimensions = cube_preset["dimensions"]
    overworld = dimensions["minecraft:overworld"]
    generator = overworld["generator"]
    if overworld["type"] != "cubism:cube_overworld":
        fail("Cubism world preset does not use cubism:cube_overworld dimension type")
    if generator.get("type") != "minecraft:noise":
        fail("Cubism world preset overworld is not a noise generator")
    if generator.get("settings") != "cubism:cube_overworld":
        fail("Cubism world preset does not use cubism:cube_overworld noise settings")
    cube_settings = generator.get("cubism", {})
    if cube_settings != {"diameter_chunks": 24, "edge_rounding": 16, "spawn_face": "up"}:
        fail("Cubism world preset is missing its expected default generator settings")

    dimension_type = json.loads((resource_root / "data/cubism/dimension_type/cube_overworld.json").read_text(encoding="utf-8"))
    noise_settings = json.loads((resource_root / "data/cubism/worldgen/noise_settings/cube_overworld.json").read_text(encoding="utf-8"))
    dimension_min = dimension_type["min_y"]
    dimension_height = dimension_type["height"]
    noise_min = noise_settings["noise"]["min_y"]
    noise_height = noise_settings["noise"]["height"]
    if (dimension_min, dimension_height) != (-320, 640):
        fail("Cubism dimension type must span Y=-320..319 for the initial cube size")
    if (noise_min, noise_height) != (dimension_min, dimension_height):
        fail("Cubism noise settings vertical range does not match its dimension type")

    preset_tag = json.loads((resource_root / "data/minecraft/tags/worldgen/world_preset/normal.json").read_text(encoding="utf-8"))
    if "cubism:cube" not in preset_tag.get("values", []):
        fail("Cubism world preset is not included in minecraft:normal world-preset tag")

    language = json.loads((resource_root / "assets/cubism/lang/en_us.json").read_text(encoding="utf-8"))
    if "generator.cubism.cube" not in language:
        fail("Missing world-preset display name generator.cubism.cube")
except (KeyError, TypeError, json.JSONDecodeError, UnicodeDecodeError) as exc:
    fail(f"Invalid or incomplete Cubism world preset resources: {exc}")

if ERRORS:
    print("CI source/resource validation FAILED:")
    for error in ERRORS:
        print(f" - {error}")
    sys.exit(1)

print("CI source/resource validation passed.")
