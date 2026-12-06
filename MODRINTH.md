The tier after netherite, found where nobody looks: the underside of the End islands.

**Static** is a glitchy, half-broken material that only stays alive in the End. Take it anywhere else and it dies,
the way coral dies out of water. Bring it back, and it comes back to life. Standalone: needs only Fabric API.

## Getting it
Everything happens in the End.

1. **Static Debris** sits on the very bottom of End islands, facing the void. Mine it with a netherite pickaxe for a
   **Static Shard**. It's rare: one small patch every few chunks.
2. Throw shards into an **End Gateway**. They travel through like any item and come out the other side as **Charged
   Static Shards**. Follow them with an ender pearl to pick them up.
3. Craft 4 Charged Static Shards and a bottle of **Dragon's Breath** into a **Static Ingot**.
4. On a smithing table: **Static Upgrade** template + netherite gear + Static Ingot. The template turns up in End
   chests (about as often as netherite templates in bastions), and copies like the netherite one, with End stone.

Shards, ingots and Blocks of Static turn into **Dead** versions outside the End, and revive when you return.

## The gear
A step up from netherite, the same size as diamond to netherite: tougher armor, sharper and longer-lasting tools.
Sword, axe, pickaxe, shovel, hoe, spear and four armor pieces.

- Every Static item is fire-proof, and **floats back up out of the void** instead of being lost. It rises to the
  level of the islands and hovers there, glowing, or stops under an island in the way.
- Wear **any piece** of Static armor and endermen don't mind being looked at.

## Abilities
Every piece has its own ability, named in its tooltip. No keybinds: they just work.

| Gear | Ability |
|---|---|
| Helmet | **Antenna**: a faint radio crackle when Static Debris is near, faster the closer you get. |
| Chestplate | **Glitch Dodge**: one projectile in five passes straight through you. |
| Leggings | **Lag**: getting hit gives you a short burst of Speed. |
| Boots | **Steady Signal**: sneak while levitating to sink slowly, and land safely when it ends. |
| Full set | **Ghost Signal**: the void can't kill you. You float back up, at a cost in durability. |
| Sword | **Jammed**: endermen and shulkers you hit can't teleport for a few seconds. |
| Shovel | **Placeholder**: right-click the air for a flickering block of static that lasts 10 seconds. Build onto it to make bridges over the void. |
| Pickaxe | **Frequency**: End stone and purpur come apart much faster. |
| Axe | **Chorus Cutter**: fells a whole chorus plant at once. |
| Hoe | **Fast Forward**: right-click a chorus flower to make it grow. |
| Spear | **Long Wave**: the Lunge enchantment reaches half as far again. |

## Extras
- Six advancements in the End tab, from *Bad Reception* to *White Noise*.
- With **JEI** installed, the steps that aren't crafting get their own animated 3D pages: debris under an island,
  and a shard flying through a gateway.
- Works with modded End biomes and structures: debris generates on any End island, and templates appear in any
  chest in the End.

## For pack makers
- `staticend:void_floating` item component: make any item float out of the void.
- `staticend:calms_endermen` item tag, `staticend:frequency_mineable` and `staticend:static_debris_cannot_replace`
  block tags.
- `c:` convention tags for ingots, ores and storage blocks.
