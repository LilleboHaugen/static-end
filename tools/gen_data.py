"""Writes the mod's JSON data and asset files (recipes, tags, loot, worldgen, models, lang).

Run from the project root:  python3 tools/gen_data.py
"""
import json
import os

NS = "endstatic"
RES = "src/main/resources"
DATA = f"{RES}/data"
ASSETS = f"{RES}/assets/{NS}"

ARMOR = ["helmet", "chestplate", "leggings", "boots"]
TOOLS = ["sword", "shovel", "pickaxe", "axe", "hoe", "spear"]
GEAR = TOOLS + ARMOR
TRIMS = ["quartz", "iron", "netherite", "redstone", "copper", "gold", "emerald", "diamond", "lapis", "amethyst", "resin"]
FLAT_ITEMS = ["static_shard", "charged_static_shard", "static_ingot", "dead_static_shard", "dead_static_ingot",
              "static_upgrade_smithing_template"]
BLOCKS = ["static_debris", "static_block", "dead_static_block"]


def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def tag(kind, ns, name, values):
    write(f"{DATA}/{ns}/tags/{kind}/{name}.json", {"replace": False, "values": values})


def i(name):
    return f"{NS}:{name}"


# ---------- Recipes ----------
write(f"{DATA}/{NS}/recipe/static_ingot.json", {
    "type": "minecraft:crafting_shapeless",
    "category": "misc",
    "ingredients": [i("charged_static_shard")] * 4 + ["minecraft:dragon_breath"],
    "result": {"id": i("static_ingot")},
})
write(f"{DATA}/{NS}/recipe/static_block.json", {
    "type": "minecraft:crafting_shaped",
    "category": "building",
    "key": {"#": i("static_ingot")},
    "pattern": ["###", "###", "###"],
    "result": {"id": i("static_block")},
})
write(f"{DATA}/{NS}/recipe/static_ingot_from_static_block.json", {
    "type": "minecraft:crafting_shapeless",
    "category": "misc",
    "group": "static_ingot",
    "ingredients": [i("static_block")],
    "result": {"id": i("static_ingot"), "count": 9},
})
for g in GEAR:
    write(f"{DATA}/{NS}/recipe/static_{g}_smithing.json", {
        "type": "minecraft:smithing_transform",
        "template": i("static_upgrade_smithing_template"),
        "base": f"minecraft:netherite_{g}",
        "addition": f"#{NS}:static_tool_materials",
        "result": {"id": i(f"static_{g}")},
    })

# ---------- Loot tables ----------
write(f"{DATA}/{NS}/loot_table/blocks/static_debris.json", {
    "type": "minecraft:block",
    "pools": [{
        "rolls": 1,
        "entries": [{
            "type": "minecraft:alternatives",
            "children": [
                {"type": "minecraft:item", "condition": "minecraft:tool/can_silk_touch", "name": i("static_debris")},
                {"type": "minecraft:item", "name": i("static_shard"),
                 "modifier": [{"type": "minecraft:explosion_decay"}]},
            ],
        }],
    }],
    "random_sequence": f"{NS}:blocks/static_debris",
})
for b in ["static_block", "dead_static_block"]:
    write(f"{DATA}/{NS}/loot_table/blocks/{b}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "condition": {"type": "minecraft:survives_explosion"},
                   "entries": [{"type": "minecraft:item", "name": i(b)}]}],
        "random_sequence": f"{NS}:blocks/{b}",
    })

# ---------- Worldgen ----------
write(f"{DATA}/{NS}/worldgen/feature/static_debris.json", {"type": i("static_debris")})
write(f"{DATA}/{NS}/worldgen/placed_feature/static_debris.json", {
    "feature": i("static_debris"),
    "placement": [
        {"type": "minecraft:count", "count": {"type": "minecraft:uniform", "min_inclusive": 0, "max_inclusive": 2}},
        {"type": "minecraft:in_square"},
        {"type": "minecraft:biome"},
    ],
})

# ---------- Tags ----------
gear = lambda names: [i(f"static_{n}") for n in names]
tag("item", NS, "end_bound", [i("static_shard"), i("charged_static_shard"), i("static_ingot"), i("static_block")])
tag("item", NS, "calms_endermen", gear(ARMOR))
tag("item", NS, "repairs_static_armor", [i("static_ingot")])
tag("item", NS, "static_tool_materials", [i("static_ingot")])
tag("block", NS, "static_debris_replaceable", ["minecraft:end_stone", {"id": "#c:end_stones", "required": False}])
tag("block", NS, "needs_netherite_tool", [i("static_debris")])

for t in ["wooden", "stone", "copper", "gold", "iron", "diamond"]:
    tag("block", "minecraft", f"incorrect_for_{t}_tool", [f"#{NS}:needs_netherite_tool"])
tag("block", "minecraft", "mineable/pickaxe", [i(b) for b in BLOCKS])
tag("block", "minecraft", "needs_diamond_tool", [i("static_block"), i("dead_static_block")])
tag("block", "c", "ores", [i("static_debris")])
tag("block", "c", "storage_blocks", [i("static_block")])

for n, items in {"swords": ["sword"], "shovels": ["shovel"], "pickaxes": ["pickaxe"], "axes": ["axe"], "hoes": ["hoe"],
                 "spears": ["spear"], "head_armor": ["helmet"], "chest_armor": ["chestplate"],
                 "leg_armor": ["leggings"], "foot_armor": ["boots"]}.items():
    tag("item", "minecraft", n, gear(items))
tag("item", "minecraft", "beacon_payment_items", [i("static_ingot")])
tag("item", "c", "ingots", [i("static_ingot")])
tag("item", "c", "ores", [i("static_debris")])
tag("item", "c", "storage_blocks", [i("static_block")])

# ---------- Block states, models, item model definitions ----------
for b in BLOCKS:
    write(f"{ASSETS}/blockstates/{b}.json", {"variants": {"": {"model": f"{NS}:block/{b}"}}})
    write(f"{ASSETS}/items/{b}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:block/{b}"}})
write(f"{ASSETS}/models/block/static_block.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/static_block"}})
write(f"{ASSETS}/models/block/dead_static_block.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/dead_static_block"}})
write(f"{ASSETS}/models/block/static_debris.json", {
    "parent": "minecraft:block/cube_column",
    "textures": {"end": f"{NS}:block/static_debris_top", "side": f"{NS}:block/static_debris_side"},
})

def simple_item(name, parent="minecraft:item/generated"):
    write(f"{ASSETS}/models/item/{name}.json", {"parent": parent, "textures": {"layer0": f"{NS}:item/{name}"}})
    write(f"{ASSETS}/items/{name}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}})

for n in FLAT_ITEMS:
    simple_item(n)
for t in ["sword", "shovel", "pickaxe", "axe", "hoe"]:
    simple_item(f"static_{t}", "minecraft:item/handheld")

# Spear: flat icon in GUI, 3D-ish in hand (same as vanilla).
write(f"{ASSETS}/models/item/static_spear.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/static_spear"}})
write(f"{ASSETS}/models/item/static_spear_in_hand.json", {"parent": "minecraft:item/spear_in_hand", "textures": {"layer0": f"{NS}:item/static_spear_in_hand"}})
write(f"{ASSETS}/items/static_spear.json", {
    "model": {
        "type": "minecraft:select",
        "property": "minecraft:display_context",
        "cases": [{"when": ["gui", "ground", "fixed", "on_shelf"], "model": {"type": "minecraft:model", "model": f"{NS}:item/static_spear"}}],
        "fallback": {"type": "minecraft:model", "model": f"{NS}:item/static_spear_in_hand"},
    },
    "swap_animation_scale": 1.95,
})

# Armor: icon changes with the trim, like vanilla.
for a in ARMOR:
    name = f"static_{a}"
    write(f"{ASSETS}/models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{name}"}})
    cases = []
    for t in TRIMS:
        write(f"{ASSETS}/models/item/{name}_{t}_trim.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{NS}:item/{name}", "layer1": f"minecraft:trims/items/{a}_trim_{t}"},
        })
        cases.append({"when": f"minecraft:{t}", "model": {"type": "minecraft:model", "model": f"{NS}:item/{name}_{t}_trim"}})
    write(f"{ASSETS}/items/{name}.json", {
        "model": {"type": "minecraft:select", "property": "minecraft:trim_material", "cases": cases,
                  "fallback": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}},
    })

write(f"{ASSETS}/equipment/static.json", {
    "layers": {
        "humanoid": [{"texture": f"{NS}:static"}],
        "humanoid_baby": [{"texture": f"{NS}:static"}],
        "humanoid_leggings": [{"texture": f"{NS}:static"}],
    },
})

# ---------- Language ----------
lang = {
    "itemGroup.endstatic": "End Static",
    "block.endstatic.static_debris": "Static Debris",
    "block.endstatic.static_block": "Block of Static",
    "block.endstatic.dead_static_block": "Dead Block of Static",
    "item.endstatic.static_shard": "Static Shard",
    "item.endstatic.charged_static_shard": "Charged Static Shard",
    "item.endstatic.static_ingot": "Static Ingot",
    "item.endstatic.dead_static_shard": "Dead Static Shard",
    "item.endstatic.dead_static_ingot": "Dead Static Ingot",
    "item.endstatic.static_upgrade_smithing_template": "Smithing Template",
    "item.endstatic.smithing_template.static_upgrade.applies_to": "Netherite Equipment",
    "item.endstatic.smithing_template.static_upgrade.ingredients": "Static Ingot",
    "item.endstatic.smithing_template.static_upgrade.base_slot_description": "Add netherite armor, weapon, or tool",
    "item.endstatic.smithing_template.static_upgrade.additions_slot_description": "Add Static Ingot",
    "item.endstatic.static_upgrade_smithing_template.new": "Static Upgrade",
    "upgrade.endstatic.static_upgrade": "Static Upgrade",
    "tooltip.endstatic.alive": "Only stays alive in the End",
    "tooltip.endstatic.dead": "Comes back to life in the End",
}
for g in GEAR:
    lang[f"item.endstatic.static_{g}"] = f"Static {g.capitalize()}"
write(f"{ASSETS}/lang/en_us.json", lang)
print("data written")
