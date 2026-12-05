"""Original pixel art for Static Debris, the Static Shard family and Block of Static.

The shapes are drawn by hand below as character grids. Areas marked as "static" are filled with
deterministic noise, so the textures look like a frozen frame of TV static but never change
between runs. Needs Pillow. Run from the project root:  python3 tools/gen_custom_textures.py
"""
import os
import random

from PIL import Image

OUT = "src/main/resources/assets/endstatic"


def hex_rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


# Dark to light. The last colour is the bright "snow" pixel of the static.
STATIC = [hex_rgb(c) for c in ["#0c0a10", "#1a1521", "#2a2333", "#3d3449", "#574c66", "#7a6f8a", "#a69db3", "#ece9f2"]]
CHARGED = [hex_rgb(c) for c in ["#110d22", "#20193a", "#332a58", "#4b4080", "#6a5fa8", "#8f86cc", "#bdb6ea", "#ffffff"]]
DEAD = [hex_rgb(c) for c in ["#2e2e2e", "#3b3b3b", "#484848", "#565656", "#646464", "#737373", "#848484", "#999999"]]
# Pale End-stone-like stone around the debris (our own palette).
STONE = [hex_rgb(c) for c in ["#a8a46c", "#bdba80", "#cfcc92", "#dedca4", "#ebe9b8"]]


def noise_pick(rnd, palette, lo, hi, snow=0.0):
    """A random shade between lo and hi, sometimes a bright snow pixel."""
    if snow and rnd.random() < snow:
        return palette[-1]
    return palette[rnd.randint(lo, hi)]


def save(img, path, scale=1):
    full = f"{OUT}/{path}"
    os.makedirs(os.path.dirname(full), exist_ok=True)
    if scale != 1:
        img = img.resize((img.width * scale, img.height * scale), Image.NEAREST)
    img.save(full)


# ---------------------------------------------------------------- Shard
# o = outline, h = lit edge, # = static body, . = empty
SHARD = [
    "................",
    "..........oo....",
    ".........ohho...",
    "........oh##o...",
    ".......oh###o...",
    "......oh###o..o.",
    ".....oh####o.oh.",
    "....oh####o..o..",
    "...oh####o......",
    "..oh####o.......",
    "..o####o........",
    ".o###oo.........",
    ".o##o...........",
    ".ooo............",
    "................",
    "................",
]


def shard(palette, seed, snow):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(SHARD):
        for x, c in enumerate(row):
            if c == "o":
                img.putpixel((x, y), palette[0])
            elif c == "h":
                img.putpixel((x, y), noise_pick(rnd, palette, 5, 6, snow / 2))
            elif c == "#":
                # Darker toward the bottom-left, like light hitting the top-right edge.
                shade = 4 - (y - x + 6) // 6
                img.putpixel((x, y), noise_pick(rnd, palette, max(1, shade - 1), min(5, shade + 1), snow))
    return img


# ---------------------------------------------------------------- Block of Static
def static_block(palette, seed, snow):
    """A storage block that looks like a little CRT screen: a bevelled frame around static."""
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                color = palette[1]
            elif x == 1 or y == 1:
                color = palette[5]
            elif x == 14 or y == 14:
                color = palette[2]
            elif x in (2, 13) or y in (2, 13):
                color = palette[0]
            else:
                scanline = -1 if y % 2 == 0 else 0
                color = noise_pick(rnd, palette, max(1, 2 + scanline), 5 + scanline, snow)
            img.putpixel((x, y), color)
    # Corner rivets, like other storage blocks have.
    for x, y in [(1, 1), (14, 1), (1, 14), (14, 14)]:
        img.putpixel((x, y), palette[6])
    return img


# ---------------------------------------------------------------- Static Debris
# s = static patch, r = dark rim around a patch, anything else = pale stone
DEBRIS_SIDE = [
    "....rrrr........",
    "..rrssssrr......",
    ".rssssssssr.....",
    ".rsssssssssr....",
    "rssssssssssr..r.",
    "rsssssssssr..rsr",
    ".rssssssssr..rsr",
    "..rrsssssr....r.",
    "....rrrrr.......",
    "..........rrrr..",
    "...r.....rssssr.",
    "..rsr...rsssssr.",
    "..rsr...rsssssr.",
    "...r.....rsssr..",
    "..........rrr...",
    "................",
]
DEBRIS_TOP = [
    "................",
    ".rrr.......rr...",
    "rsssr.....rssr..",
    "rsssr....rssssr.",
    ".rrr....rsssssr.",
    "........rsssssr.",
    "....rrrrrssssr..",
    "...rsssssrrrr...",
    "..rssssssssr....",
    "..rsssssssssr...",
    "..rsssssssssr...",
    "...rsssssssr....",
    "....rrrrrrr...r.",
    "r............rsr",
    "sr............r.",
    "r...............",
]


def debris(grid, seed):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for y, row in enumerate(grid):
        for x, c in enumerate(row):
            if c == "s":
                color = noise_pick(rnd, STATIC, 1, 6, 0.16)
            elif c == "r":
                color = STATIC[rnd.randint(0, 1)]
            else:
                color = STONE[rnd.choice([0, 1, 1, 2, 2, 2, 3, 3, 4])]
            img.putpixel((x, y), color)
    return img


def main():
    save(shard(STATIC, 11, 0.06), "textures/item/static_shard.png")
    save(shard(CHARGED, 12, 0.22), "textures/item/charged_static_shard.png")
    save(shard(DEAD, 13, 0.0), "textures/item/dead_static_shard.png")

    save(static_block(STATIC, 21, 0.07), "textures/block/static_block.png")
    save(static_block(DEAD, 22, 0.0), "textures/block/dead_static_block.png")

    save(debris(DEBRIS_SIDE, 31), "textures/block/static_debris_side.png")
    save(debris(DEBRIS_TOP, 32), "textures/block/static_debris_top.png")

    # Mod icon: the shard, scaled up.
    save(shard(CHARGED, 12, 0.22), "icon.png", scale=8)
    print("custom textures written")


if __name__ == "__main__":
    main()
