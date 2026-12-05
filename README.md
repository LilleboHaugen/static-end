# End Static

The tier after netherite, for Minecraft 26.3 (Fabric). Standalone: needs only Fabric API.

## Progression (everything happens in the End)
1. **Static Debris** is on the very bottom of outer End islands, facing the void. Mine it with a netherite pickaxe to get a **Static Shard**.
2. Throw shards through an **End Gateway**. They come out as **Charged Static Shards**.
3. Craft 4 Charged Static Shards + 1 Dragon's Breath into a **Static Ingot**.
4. On a smithing table: **Static Upgrade** template + netherite gear + Static Ingot = Static gear.
   The template is found in chests in the End, including chests from other mods' End structures (25% per chest).

Shards, ingots and Blocks of Static only stay alive in the End. Anywhere else they turn into **Dead** versions, which come back to life when you return. Recipes using live Static only work in the End.

## Gear
A netherite-sized step up: same armor points, toughness 4 and 0.15 knockback resistance per piece, about 12% more armor durability. Tools have 2640 durability, +1 speed and +1 damage over netherite. Sword, axe, pickaxe, shovel, hoe, spear and all four armor pieces.

Every Static item is fire-proof, and **floats back up out of the void** instead of being destroyed: it rises in the same spot with normal collision and hovers (about y 50 in the End), or stops under an island if one is in the way. It glows, and its despawn timer restarts when it stops.

Wearing **any piece** of Static armor lets you look at endermen without angering them.

## Compatibility hooks
- `endstatic:void_floating` item component: give any item the void-floating behaviour.
- `endstatic:calms_endermen` item tag: armor that stops enderman gaze aggro in any armor slot.
- `endstatic:static_debris_replaceable` block tag: stone Static Debris can generate in (End stone and `#c:end_stones`).
- Uses `c:` convention tags for ingots, ores and storage blocks.

## Development
- `./gradlew build` builds `build/libs/endstatic-<version>.jar`.
- `python3 tools/gen_data.py` regenerates recipes, tags, loot, worldgen, models and lang.
- `python3 tools/gen_custom_textures.py` draws the original art: Static Debris, the shards, Block of Static and the mod icon (needs Pillow).
- `python3 tools/gen_textures.py ~/.gradle/caches/fabric-loom/26.3/minecraft-client.jar` makes the gear, ingot and template textures by recoloring vanilla netherite, the way vanilla tiers share shapes. Repaint these by hand before publishing.
