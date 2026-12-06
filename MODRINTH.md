Static End adds a new gear tier after netherite. You get it from the End, mostly from the bottom of the End islands.

Static only works in the End. If you bring it to another dimension it turns into a dead version, kind of like coral
outside water. Take it back to the End and it comes back to life. Your gear doesn't die, only the materials.

Only needs Fabric API.

![Full Static armor and a Static Sword in front of an End city](https://raw.githubusercontent.com/LilleboHaugen/static-end/main/docs/gallery/static-gear-end-city.jpg)

## How to get it
Everything happens in the End.

1. Find Static Debris on the bottom side of End islands, facing the void. You need a netherite pickaxe to mine it, and
   it drops a Static Shard. There's about one small patch every four chunks.

   ![Static Debris on the bottom of an End island](https://raw.githubusercontent.com/LilleboHaugen/static-end/main/docs/gallery/static-debris-under-island.jpg)
2. Throw the shards into an End Gateway. They go through like any other item and come out charged on the other side.
   Throw an ender pearl after them to go pick them up.

   ![The JEI page for charging shards in an End Gateway](https://raw.githubusercontent.com/LilleboHaugen/static-end/main/docs/gallery/jei-gateway-charging.png)
3. Craft 4 Charged Static Shards and 1 Dragon's Breath into a Static Ingot.
4. Upgrade netherite gear on a smithing table with a Static Upgrade template and a Static Ingot. The template is in
   chests in the End, around as often as the netherite template is in bastions. You can copy it with diamonds and End
   stone.

## The gear
Static is a step up from netherite, about the same jump as diamond to netherite. There's armor, a sword, pickaxe,
axe, shovel, hoe and spear.

![Static armor on an armor stand](https://raw.githubusercontent.com/LilleboHaugen/static-end/main/docs/gallery/static-armor.jpg)

Static items don't burn, and they don't get lost in the void either. If one falls off the edge it floats back up to
around island height and stays there glowing until you get it. If an island is in the way it stops under it.

![A Static Sword floating in the void](https://raw.githubusercontent.com/LilleboHaugen/static-end/main/docs/gallery/floating-sword.jpg)

Endermen also won't get angry when you look at them, as long as you wear at least one piece of the armor.

## Abilities
Every piece has an ability, and the tooltip tells you which. You don't need any keybinds for them.

| Gear | Ability | What it does |
|---|---|---|
| Helmet | Antenna | You hear a quiet crackle when Static Debris is close. It gets faster the closer you get. |
| Chestplate | Glitch Dodge | 1 in 5 projectiles go straight through you. |
| Leggings | Lag | You get a short Speed boost when you get hit. |
| Boots | Steady Signal | Hold sneak while levitating to sink slowly. You also don't take fall damage after levitation runs out. |
| Full set | Ghost Signal | You can't die in the void. You float back up instead, and every rescue costs some durability. |
| Sword | Jammed | Endermen and shulkers you hit can't teleport for 5 seconds. |
| Shovel | Placeholder | Right click the air to make a block of static that lasts 10 seconds. You can build more onto it, which is great for bridging over the void. |
| Pickaxe | Frequency | Mines End stone and purpur a lot faster. |
| Axe | Chorus Cutter | Breaks the whole chorus plant at once. |
| Hoe | Fast Forward | Right click a chorus flower to make it grow. |
| Spear | Long Wave | Lunge pushes you 50% further. |

![A bridge made with the Static Shovel](https://raw.githubusercontent.com/LilleboHaugen/static-end/main/docs/gallery/placeholder-bridge.jpg)

## Other stuff
- There are six new advancements in the End tab.
- If you have JEI, the steps that aren't normal crafting get their own animated 3D pages, like the debris under an
  island and the shard going through a gateway. JEI isn't required.

  ![The JEI page for Static Debris](https://raw.githubusercontent.com/LilleboHaugen/static-end/main/docs/gallery/jei-static-debris.png)

- It works with modded End biomes and structures too. Debris can spawn on any End island and templates can show up
  in any End chest.

## For modpack makers
- The `staticend:void_floating` item component makes any item float out of the void.
- Tags you can change are `staticend:calms_endermen` (items), `staticend:frequency_mineable` (blocks) and
  `staticend:static_debris_cannot_replace` (blocks).
- The mod uses the `c:` tags for ingots, ores and storage blocks.
