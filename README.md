<p align="center">
  <img src="src/main/resources/assets/staticend/icon.png" width="128" height="128" alt="Static End icon: a charged static shard">
</p>

# Static End

The tier after netherite, for Minecraft 26.3 (Fabric). Standalone: needs only Fabric API.

## Progression (everything happens in the End)
1. **Static Debris** is on the very bottom of End islands, facing the void. Mine it with a netherite pickaxe to get a **Static Shard**.
2. Throw shards into an **End Gateway**. They travel through like any item and come out at the exit gateway as **Charged Static Shards**. Follow them with an ender pearl (wait a couple of seconds for the gateway to cool down) to pick them up.
3. Craft 4 Charged Static Shards + 1 Dragon's Breath into a **Static Ingot**.
4. On a smithing table: **Static Upgrade** template + netherite gear + Static Ingot = Static gear.
   The template is found in chests in the End, including chests from other mods' End structures (10% per chest, like netherite templates in bastions). Copy it like the netherite one: template + 7 diamonds + End stone makes 2.

Shards, ingots and Blocks of Static only stay alive in the End. Anywhere else they turn into **Dead** versions, which come back to life when you return. Recipes using live Static only work in the End.

## Gear
A netherite-sized step up: same armor points, toughness 4 and 0.15 knockback resistance per piece, about 12% more armor durability. Tools have 2640 durability, +1 speed and +1 damage over netherite. Sword, axe, pickaxe, shovel, hoe, spear and all four armor pieces.

Every Static item is fire-proof, and **floats back up out of the void** instead of being destroyed: it rises in the same spot with normal collision and hovers (about y 50 in the End), or stops under an island if one is in the way. It glows, and its despawn timer restarts when it stops.

Wearing **any piece** of Static armor lets you look at endermen without angering them.

## Abilities

Each piece has an ability that works in every dimension, named in its tooltip. Most of them are made for the End.

| Gear | Ability | What it does |
|---|---|---|
| Helmet | Antenna | A faint radio crackle when Static Debris is within 10 blocks, faster and louder the closer it is. Only you hear it. |
| Chestplate | Glitch Dodge | 1 in 5 projectiles pass straight through you, with a flicker of static. Rolled once per projectile. Shulker bullets fizzle out instead (they would just turn around). |
| Leggings | Lag | Taking damage gives 2 seconds of Speed I. |
| Boots | Steady Signal | Hold sneak while levitating to drift down slowly. No fall damage from the drop after a levitation ends. |
| Full set | Ghost Signal | The void can't kill you: you float back up to y 50 (sea level outside the End), or until you bump into the bottom of an island, and bob there. No cooldown; each rescue costs every armor piece 10% of its max durability (Unbreaking applies). Ends when you land, glide or fly. Done with a hidden Levitation effect, since the client moves its own player. |
| Sword | Jammed | Endermen and shulkers you hit can't teleport for 5 seconds. |
| Shovel | Placeholder | Use on the air for a flickering block of static 2 blocks in front of you; it vanishes after 10 seconds. Use the shovel on a placeholder to build another onto it, like placing a block (only on placeholders; other blocks work as usual). Look down to bridge. The block is see-through. 1 durability each. |
| Pickaxe | Frequency | End stone, End stone bricks and purpur mine 3× as fast (`staticend:frequency_mineable`). With Efficiency V, End stone breaks instantly. |
| Axe | Chorus Cutter | Breaking any part of a chorus plant takes the whole plant (up to 512 blocks). |
| Hoe | Fast Forward | Use on a chorus flower to grow it one step, like bone meal. 1 durability each. |
| Spear | Long Wave | The Lunge enchantment pushes 50% further. A spear without Lunge has no lunge to stretch. |

## Advancements
Six advancements in the vanilla End tab: Bad Reception (mine debris), Turn It Off and On Again (charge a shard), Clear Signal (ingot), Interference (first Static gear), White Noise (full armor, challenge) and the hidden Dead Air (let Static die outside the End).

## JEI
With JEI installed, two recipe categories show the steps that aren't crafting, as animated 3D scenes: **Static Debris** (an island seen from below, with the debris on its underside) and **Gateway Charging** (a shard thrown into an End Gateway, coming out charged). The scenes are drawn by a small picture-in-picture renderer (`client/scene`), so they stay sharp at any GUI scale. JEI is optional.

## Compatibility hooks
- `staticend:void_floating` item component: give any item the void-floating behaviour.
- `staticend:frequency_mineable` block tag: what the Static Pickaxe mines 3× as fast.
- `staticend:calms_endermen` item tag: armor that stops enderman gaze aggro in any armor slot.
- `staticend:static_debris_cannot_replace` block tag: Static Debris replaces any natural island stone (a full, pickaxe-mined block without a block entity), except blocks in this tag.
- Uses `c:` convention tags for ingots, ores and storage blocks.

## Development
- `./gradlew build` builds `build/libs/staticend-<version>.jar`.
- `python3 tools/gen_data.py` regenerates recipes, tags, loot, worldgen, models and lang.
- `python3 tools/gen_textures.py ~/.gradle/caches/fabric-loom/26.3/minecraft-client.jar` makes every texture (and the mod icon) by recoloring vanilla netherite, ancient debris and echo shards, the way vanilla tiers share shapes.
- `./gradlew runAudit` / `./gradlew runAuditServer` start the game or a dedicated server, apply every mixin, and quit. A mixin whose target moved fails loudly.

## Releasing
1. Bump `version` in `gradle.properties` and add its section to `CHANGELOG.md`.
2. Publish a GitHub release (tag `v<version>`). The `publish` workflow builds the jar, uploads it to
   [Modrinth](https://modrinth.com/mod/static-end) with this version's changelog section, and syncs the project page
   from `MODRINTH.md`. It needs the repository secret `MODRINTH_TOKEN`; the Actions tab can also run it by hand.
