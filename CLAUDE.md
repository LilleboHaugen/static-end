# Static End

Fabric mod for Minecraft 26.3 (Java 25, Fabric API, Mojang names): the Static gear tier after netherite, found in the
End. Mod id `staticend`, package `com.staticend`. Standalone; JEI is an optional compile-only dependency.

## Rules
- Our own mod: never name or depend on another mod (no other mods' IDs in data or code). Stay mod-agnostic.
- Textures are recolors of vanilla textures made by `tools/gen_textures.py`; don't hand-draw new art.
- Data (recipes, tags, loot, models, lang, advancements) comes from `tools/gen_data.py`: edit the script, then rerun it.
- No back-compat shims yet: test worlds are throwaway.
- Propose before building large or visual features. Don't commit unless asked.

## Layout
- `src/main/java/com/staticend/`: `StaticEnd` (init), `registry/`, `item/` (EndBound live/dead, VoidFloat),
  `block/`, `ability/` (gear abilities; `Gear` has the equipment checks), `world/` (debris feature, loot), `mixin/`.
- `src/client/java/com/staticend/client/`: client init, `ability/` (Antenna, tooltips), `scene/` (3D GUI scenes),
  `jei/` (JEI plugin).
- README.md describes every mechanic; keep it current. TODO.md holds open work.

## Releasing
Bump `version`, add a CHANGELOG.md section, publish a GitHub release; `.github/workflows/publish.yml` uploads to
Modrinth (`static-end`) and syncs MODRINTH.md.
