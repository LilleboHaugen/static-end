"""Generates placeholder textures by recoloring vanilla textures into "static":
a dark grey-purple with speckled noise, like a frozen frame of TV static.
Dead variants are washed-out grey, like dead coral.

Needs Pillow. Run from the project root:
  python3 tools/gen_textures.py /path/to/minecraft-client.jar
(Loom keeps it at ~/.gradle/caches/fabric-loom/26.3/minecraft-client.jar)
"""
import colorsys
import io
import os
import random
import sys
import zipfile

from PIL import Image

OUT = "src/main/resources/assets/staticend/textures"
VAN = "assets/minecraft/textures"

STATIC = ["#0f0c14", "#1c1724", "#2b2436", "#3d3449", "#52475f", "#6c6179", "#8e849b", "#b6aec0", "#dedae4"]
CHARGED = ["#141026", "#241d3d", "#372d58", "#4d4277", "#675c97", "#8679b5", "#a99fd0", "#cfc8ea", "#f4f1ff"]
DEAD = ["#3a3a3a", "#474747", "#545454", "#616161", "#6e6e6e", "#7b7b7b", "#888888", "#959595", "#a2a2a2"]


def hex_rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def is_handle(r, g, b):
    """Wooden/brown tool handles and other strongly coloured parts are kept as they are."""
    h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
    return s > 0.3 and 0.02 < h < 0.14


def recolor(img, palette, seed, speckle=0.28, keep_handles=True, sparkle=0.0):
    img = img.convert("RGBA")
    px = img.load()
    w, h = img.size
    pal = [hex_rgb(c) for c in palette]
    pixels = [(x, y) for y in range(h) for x in range(w)
              if px[x, y][3] > 0 and not (keep_handles and is_handle(*px[x, y][:3]))]
    if not pixels:
        return img
    lum = {p: 0.299 * px[p][0] + 0.587 * px[p][1] + 0.114 * px[p][2] for p in pixels}
    lo, hi = min(lum.values()), max(lum.values())
    rnd = random.Random(seed)
    top = len(pal) - 1
    for p in pixels:
        t = (lum[p] - lo) / (hi - lo) if hi > lo else 0.5
        idx = round(t * (top - 1))  # leave the brightest shade for sparkle
        if rnd.random() < speckle:
            idx += rnd.choice([-2, -1, 1, 2])
        idx = max(0, min(top - 1, idx))
        if sparkle and rnd.random() < sparkle:
            idx = top
        r, g, b = pal[idx]
        px[p] = (r, g, b, px[p][3])
    return img


def main(jar):
    z = zipfile.ZipFile(jar)
    load = lambda path: Image.open(io.BytesIO(z.read(f"{VAN}/{path}")))

    def save(img, path):
        full = f"{OUT}/{path}"
        os.makedirs(os.path.dirname(full), exist_ok=True)
        img.save(full)

    seed = 1
    def make(src, dst, palette=STATIC, **kw):
        nonlocal seed
        seed += 1
        save(recolor(load(src), palette, seed, **kw), dst)

    # Materials
    make("item/netherite_ingot.png", "item/static_ingot.png")
    make("item/netherite_ingot.png", "item/dead_static_ingot.png", DEAD, speckle=0.1)
    make("item/echo_shard.png", "item/static_shard.png")
    make("item/echo_shard.png", "item/charged_static_shard.png", CHARGED, sparkle=0.12)
    make("item/echo_shard.png", "item/dead_static_shard.png", DEAD, speckle=0.1)
    make("item/netherite_upgrade_smithing_template.png", "item/static_upgrade_smithing_template.png", keep_handles=False)

    # Gear icons
    for g in ["sword", "shovel", "pickaxe", "axe", "hoe", "spear", "spear_in_hand", "helmet", "chestplate", "leggings", "boots"]:
        make(f"item/netherite_{g}.png", f"item/static_{g}.png")


    # Blocks
    make("block/netherite_block.png", "block/static_block.png")
    make("block/netherite_block.png", "block/dead_static_block.png", DEAD, speckle=0.1)
    make("block/ancient_debris_side.png", "block/static_debris_side.png", keep_handles=False)
    make("block/ancient_debris_top.png", "block/static_debris_top.png", keep_handles=False)

    # Worn armor
    for layer in ["humanoid", "humanoid_leggings", "humanoid_baby"]:
        make(f"entity/equipment/{layer}/netherite.png", f"entity/equipment/{layer}/static.png")

    # Placeholder (Static Shovel): the block of static, re-speckled every frame so it flickers,
    # and see-through (the game draws it translucent because of that).
    frames = [recolor(load("block/netherite_block.png"), CHARGED, 1000 + f, speckle=0.7, sparkle=0.08) for f in range(8)]
    strip = Image.new("RGBA", (16, 16 * len(frames)))
    for f, frame in enumerate(frames):
        strip.paste(frame, (0, 16 * f))
    alpha = strip.getchannel("A").point(lambda a: a * 45 // 100)  # see-through, like stained glass
    strip.putalpha(alpha)
    save(strip, "block/static_placeholder.png")
    with open(f"{OUT}/block/static_placeholder.png.mcmeta", "w") as meta:
        meta.write('{"animation": {"frametime": 2}}\n')

    # Mod icon: the charged shard, scaled up
    shard = Image.open(f"{OUT}/item/charged_static_shard.png")
    shard.resize((128, 128), Image.NEAREST).save("src/main/resources/assets/staticend/icon.png")

    print("textures written")


if __name__ == "__main__":
    main(sys.argv[1])
