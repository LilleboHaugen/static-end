"""Writes the mod's JSON data and asset files (recipes, tags, loot, worldgen, models, lang).

Run from the project root:  python3 tools/gen_data.py
"""
import json
import os

NS = "staticend"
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
# Copy a template, like vanilla's netherite one (with End stone in place of netherrack).
write(f"{DATA}/{NS}/recipe/static_upgrade_smithing_template.json", {
    "type": "minecraft:crafting_shaped",
    "category": "misc",
    "key": {"#": "minecraft:diamond", "C": "minecraft:end_stone", "S": i("static_upgrade_smithing_template")},
    "pattern": ["#S#", "#C#", "###"],
    "result": {"id": i("static_upgrade_smithing_template"), "count": 2},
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
        {"type": "minecraft:rarity_filter", "chance": 4},  # one try in every 4 chunks, like vanilla's rare features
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
# Debris replaces any natural island stone; these are the exceptions (structure blocks and the like).
tag("block", NS, "static_debris_cannot_replace", [
    "#minecraft:features_cannot_replace",
    "minecraft:obsidian",
    "minecraft:crying_obsidian",
    "minecraft:purpur_block",
    "minecraft:purpur_pillar",
    "minecraft:end_stone_bricks",
    i("static_debris"),
])
tag("block", NS, "needs_netherite_tool", [i("static_debris")])
# Frequency: what the Static Pickaxe mines three times as fast in the End.
tag("block", NS, "frequency_mineable", [
    "minecraft:end_stone",
    "minecraft:end_stone_bricks",
    "minecraft:end_stone_brick_slab",
    "minecraft:end_stone_brick_stairs",
    "minecraft:end_stone_brick_wall",
    "minecraft:purpur_block",
    "minecraft:purpur_pillar",
    "minecraft:purpur_slab",
    "minecraft:purpur_stairs",
])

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

# The Static Shovel's temporary block: no item, an animated texture of static.
write(f"{ASSETS}/blockstates/static_placeholder.json", {"variants": {"": {"model": f"{NS}:block/static_placeholder"}}})
write(f"{ASSETS}/models/block/static_placeholder.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/static_placeholder"}})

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

# ---------- Advancements (in vanilla's End tab) ----------
def advancement(name, parent, icon, items, frame="task", hidden=False, xp=0):
    """One inventory_changed advancement. `items` is a list of item predicates, all needed;
    each predicate is one item id or a list of ids (any of them)."""
    display = {
        "icon": {"id": icon},
        "title": {"translate": f"advancements.{NS}.{name}.title"},
        "description": {"translate": f"advancements.{NS}.{name}.description"},
        "frame": frame,
    }
    if hidden:
        display["hidden"] = True
    adv = {
        "parent": parent,
        "display": display,
        "criteria": {name: {"trigger": "minecraft:inventory_changed",
                            "conditions": {"items": [{"items": it} for it in items]}}},
        "requirements": [[name]],
    }
    if xp:
        adv["rewards"] = {"experience": xp}
    write(f"{DATA}/{NS}/advancement/{name}.json", adv)


advancement("bad_reception", "minecraft:end/root", i("static_shard"), [[i("static_shard"), i("static_debris")]])
advancement("dead_air", i("bad_reception"), i("dead_static_shard"),
            [[i("dead_static_shard"), i("dead_static_ingot"), i("dead_static_block")]], hidden=True)
advancement("turn_it_off_and_on_again", i("bad_reception"), i("charged_static_shard"), [i("charged_static_shard")])
advancement("clear_signal", i("turn_it_off_and_on_again"), i("static_ingot"), [i("static_ingot")])
advancement("interference", i("clear_signal"), i("static_pickaxe"), [[i(f"static_{g}") for g in GEAR]])
advancement("white_noise", i("interference"), i("static_chestplate"), [i(f"static_{a}") for a in ARMOR],
            frame="challenge", xp=100)
ADVANCEMENT_LANG = {
    "bad_reception": ("Bad Reception", "Mine Static Debris from the bottom of an End island"),
    "dead_air": ("Dead Air", "Take Static out of the End and watch it die"),
    "turn_it_off_and_on_again": ("Turn It Off and On Again", "Throw a Static Shard through an End Gateway"),
    "clear_signal": ("Clear Signal", "Craft a Static Ingot"),
    "interference": ("Interference", "Upgrade a piece of netherite gear to Static"),
    "white_noise": ("White Noise", "Get a full suit of Static armor"),
}

# ---------- Language ----------
lang = {
    "itemGroup.staticend": "Static End",
    "block.staticend.static_debris": "Static Debris",
    "block.staticend.static_block": "Block of Static",
    "block.staticend.dead_static_block": "Dead Block of Static",
    "item.staticend.static_shard": "Static Shard",
    "item.staticend.charged_static_shard": "Charged Static Shard",
    "item.staticend.static_ingot": "Static Ingot",
    "item.staticend.dead_static_shard": "Dead Static Shard",
    "item.staticend.dead_static_ingot": "Dead Static Ingot",
    "item.staticend.static_upgrade_smithing_template": "Smithing Template",
    "item.staticend.smithing_template.static_upgrade.applies_to": "Netherite Equipment",
    "item.staticend.smithing_template.static_upgrade.ingredients": "Static Ingot",
    "item.staticend.smithing_template.static_upgrade.base_slot_description": "Add netherite armor, weapon, or tool",
    "item.staticend.smithing_template.static_upgrade.additions_slot_description": "Add Static Ingot",
    "item.staticend.static_upgrade_smithing_template.new": "Static Upgrade",
    "upgrade.staticend.static_upgrade": "Static Upgrade",
    "tooltip.staticend.alive": "Only stays alive in the End",
    "tooltip.staticend.dead": "Comes back to life in the End",
    "block.staticend.static_placeholder": "Placeholder",
    "ability.staticend.antenna": "Antenna",
    "ability.staticend.antenna.description": "Crackles when Static Debris is near",
    "ability.staticend.glitch_dodge": "Glitch Dodge",
    "ability.staticend.glitch_dodge.description": "1 in 5 projectiles pass through you",
    "ability.staticend.lag": "Lag",
    "ability.staticend.lag.description": "Getting hit gives a burst of Speed",
    "ability.staticend.steady_signal": "Steady Signal",
    "ability.staticend.steady_signal.description": "Sneak to sink while levitating; land safely after",
    "ability.staticend.ghost_signal": "Full set: Ghost Signal",
    "ability.staticend.ghost_signal.description": "Float out of the void, at a cost in durability",
    "ability.staticend.jammed": "Jammed",
    "ability.staticend.jammed.description": "Endermen and shulkers you hit can't teleport",
    "ability.staticend.placeholder": "Placeholder",
    "ability.staticend.placeholder.description": "Use on the air for a block that lasts 10 seconds",
    "ability.staticend.frequency": "Frequency",
    "ability.staticend.frequency.description": "Mines End stone and purpur much faster",
    "ability.staticend.chorus_cutter": "Chorus Cutter",
    "ability.staticend.chorus_cutter.description": "Fells a whole chorus plant at once",
    "ability.staticend.fast_forward": "Fast Forward",
    "ability.staticend.fast_forward.description": "Use on a chorus flower to make it grow",
    "ability.staticend.long_wave": "Long Wave",
    "ability.staticend.long_wave.description": "Lunge reaches half as far again",
    "jei.staticend.static_debris": "Static Debris",
    "jei.staticend.static_debris.hint": "Found on the bottom of End islands",
    "jei.staticend.gateway_charging": "Gateway Charging",
    "jei.staticend.gateway_charging.hint": "Throw it into an End Gateway",
}
for g in GEAR:
    lang[f"item.staticend.static_{g}"] = f"Static {g.capitalize()}"
for name, (title, description) in ADVANCEMENT_LANG.items():
    lang[f"advancements.{NS}.{name}.title"] = title
    lang[f"advancements.{NS}.{name}.description"] = description
write(f"{ASSETS}/lang/en_us.json", lang)
print("data written")
