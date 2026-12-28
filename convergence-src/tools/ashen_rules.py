#!/usr/bin/env python3
"""What the plain recolour cannot do: rules that make modded art fit Ashen, used by build_ashen_bundle.py and extend_ashen.py.

block()     a block painted on vanilla's rock gets Ashen's rock behind it, pixel for pixel; vanilla's shades elsewhere in the
            picture become Ashen's shades of the same material; neutral greys get Ashen's warm tint
item()      no smooth gradients: at most ITEM_TONES tones, metals METAL_TONES
Rules.copper()  Create's pink copper becomes Ashen's orange
Rules.wood()    Ashen's barrel, bookshelf and crafting table in the colours of another wood
calm()      too strong a colour comes down to Ashen's limit, the hue stays; particles() does it for a whole animation at once
Numbers come from docs/progression-rework/ASHEN-REFERENCE.md, reasons from decisions/visuals.md.
All rules but the rock map a colour to a colour, so the patch for other players holds colour numbers and no picture. For the
rock it holds the name of the block (see HOSTS in the bundle and "onto" in tools/build_packs.py).
"""
import io, re
import numpy as np
from PIL import Image

W = np.array([.299, .587, .114])
HOSTS = "convergence_hosts.json"    # in the bundle: which picture stands on which rock
TEX = "assets/minecraft/textures/block/{}.png"
# vanilla blocks whose drawing is a surface: where a mod copied their pixels, Ashen's pixels take the place
ROCK = ("stone deepslate deepslate_top netherrack end_stone cobblestone cobbled_deepslate andesite diorite granite tuff calcite basalt_side "
        "basalt_top smooth_basalt blackstone blackstone_top sandstone sandstone_top sandstone_bottom red_sandstone red_sandstone_top stone_bricks mossy_stone_bricks "
        "deepslate_bricks deepslate_tiles polished_deepslate polished_andesite polished_diorite polished_granite polished_blackstone smooth_stone "
        "nether_bricks red_nether_bricks end_stone_bricks bricks dirt coarse_dirt gravel sand red_sand clay mud packed_mud obsidian "
        "packed_ice blue_ice ice soul_sand soul_soil").split()
# and those of which only the shades are taken over, because Ashen draws the thing differently
SHADES = ("netherite_block amethyst_block oak_planks spruce_planks birch_planks jungle_planks acacia_planks dark_oak_planks "
          "crimson_planks warped_planks mangrove_planks cherry_planks oak_log spruce_log birch_log jungle_log acacia_log dark_oak_log oak_log_top quartz_block_side").split()
# vanilla's own picture under another name, whole or with a frame painted over it: Ashen's drawing takes its place
COPIES = {"thaumaturge:al_furnace_side": "furnace_top", "thaumaturge:golem_fetter": "furnace_top", "thaumaturge:golem_fetter_active": "furnace_top",
          "kaleidoscope_nether:diamond_block": "diamond_block"}
# ores whose rock the mod drew itself, but in the wrong colour: the ground they lie in, and what is rock (Oklab a, b)
OWN_ROCK = {"betterend:ender_ore": ("end_stone", lambda c: c[..., 2] > .045),
            "occultism:iesnium_ore": ("netherrack", lambda c: (c[..., 1] > -.012) & (c[..., 2] > -.012))}
CASING = {"oak_planks", "spruce_planks", "dark_oak_planks", "oak_log", "spruce_log", "dark_oak_log", "oak_log_top"}      # the wood in Create's casings and cogwheels is part of its look
NOT_COPPER = re.compile(r"alumin|bauxite|leather")
SMOOTH = {"packed_ice", "blue_ice", "ice", "sand", "red_sand", "gravel", "sandstone", "sandstone_top", "red_sandstone"}
# Create's metals are the pack's machine look and stay as they are
MACHINES = re.compile(r"^(create|cgs|simulated|aeronautics|offroad|sliceanddice|immersiveengineering|brassterminal|protection_pixel|ntgl|trading_floor|deployer|weatherglass)")
METAL = re.compile(r"(ingot|nugget|plate|sheet|rod|wire|gear|bolt|coil)(_|$)|^(raw|dust)_")
# the copper that vanilla, Create and its addons share, new and weathered, and Ashen's shades from dark to light
COPPER = "5b2924 6d3421 8a4129 9c4529 904931 9c4e31 9a5038 a75a40 c15a36 b26247 c26b4c c87456 d67b5b e77c56 e3826c fc9982 fbc3b6"
ORANGE = "3a160d 682a19 793621 8e4929 a25c36 ae6a3d bc7f4c ca965b dcb886"
STAGES = "exposed_copper weathered_copper oxidized_copper".split()
FURNITURE = "barrel_side barrel_top barrel_top_open barrel_bottom bookshelf crafting_table_front crafting_table_side crafting_table_top".split()
NEON = re.compile(r"^better(end|nether)$")
ITEM_TONES, METAL_TONES, MAX_COLOUR = 12, 8, {"block": .45, "item": .40, "entity": .45, "particle": .56}


def load(b):
    return np.asarray(Image.open(io.BytesIO(b)).convert("RGBA")).copy()


def png(a):
    o = io.BytesIO()
    Image.fromarray(a, "RGBA").save(o, "PNG", optimize=True)
    return o.getvalue()


def lab(rgb):
    """Oklab of 0..255 RGB."""
    c = np.asarray(rgb, float) / 255
    c = np.where(c <= .04045, c / 12.92, ((c + .055) / 1.055) ** 2.4)
    m = np.cbrt(c @ np.array([[.4122214708, .2119034982, .0883024619], [.5363325363, .6806995451, .2817188376], [.0514459929, .1073969566, .6299787005]]))
    return m @ np.array([[.2104542553, 1.9779984951, .0259040371], [.7936177850, -2.4285922050, .7827717662], [-.0040720468, .4505937099, -.8086757660]])


def rgb(c):
    m = (c @ np.array([[1, 1, 1], [.3963377774, -.1055613458, -.0894841775], [.2158037573, -.0638541728, -1.2914855480]])) ** 3
    c = m @ np.array([[4.0767416621, -1.2684380046, -.0041960863], [-3.3077115913, 2.6097574011, -.7034186147], [.2309699292, -.3413193965, 1.7076147010]])
    c = np.clip(c, 0, 1)
    return (np.where(c <= .0031308, c * 12.92, 1.055 * c ** (1 / 2.4) - .055) * 255 + .5).astype(np.uint8)


def hexes(s):
    return np.array([[int(c[i:i + 2], 16) for i in (0, 2, 4)] for c in s.split()])


def key(a):
    a = np.asarray(a).astype(np.uint32)
    return a[..., 0] << 16 | a[..., 1] << 8 | a[..., 2]


class Shades:
    """Vanilla's shades of a material and what Ashen makes of them: darkest to darkest, by how much of the block they cover."""
    def __init__(self, van, ash):
        k, first, n = np.unique(key(van).reshape(-1), return_index=True, return_counts=True)
        cols = van.reshape(-1, 4)[first][:, :3]
        l = lab(cols)[:, 0]
        o = np.argsort(l)
        self.keys, at = k, (np.cumsum(n[o]) - n[o] / 2) / n.sum()
        self.light, self.at = l[o], at
        self.line = lab(cols)[:, 1:].mean(0)
        px = ash.reshape(-1, 4)[ash.reshape(-1, 4)[:, 3] > 127][:, :3]
        self.sorted = px[np.argsort(lab(px)[:, 0], kind="stable")]

    def __call__(self, cols):
        q = np.interp(lab(cols)[:, 0], self.light, self.at)
        return self.sorted[np.minimum((q * len(self.sorted)).astype(int), len(self.sorted) - 1)]


class Rules:
    def __init__(self, vanilla, ashen):
        """vanilla(path), ashen(path) -> bytes or None"""
        self.van, self.ash, self.shades = {}, {}, {}
        for h in ROCK + SHADES + STAGES + sorted(set(COPIES.values())):
            v, a = vanilla(TEX.format(h)), ashen(TEX.format(h))
            if v is None or a is None:
                continue
            v, a = load(v), load(a)
            v, a = v[:16], a[:16]
            if v.shape == a.shape == (16, 16, 4):
                self.van[h], self.ash[h], self.shades[h] = v, a, Shades(v, a)
        for h in COPIES.values():
            self.shades.pop(h, None)        # only for the pictures named there
        self.names = [h for h in ROCK if h in self.van]
        self.stack = np.array([key(self.van[h]) for h in self.names])
        self.stages = {h: self.shades.pop(h) for h in STAGES if h in self.shades}
        c = hexes(COPPER)
        light = lab(c)[:, 0] * .85 + .02           # as dark as the plain recolour makes it
        ramp = lab(hexes(ORANGE))
        self.copper_keys = key(c)
        o = np.argsort(self.copper_keys)
        self.copper_keys, self.copper_to = self.copper_keys[o], rgb(np.stack([np.interp(light, ramp[:, 0], ramp[:, i]) for i in range(3)], 1))[o]
        # Ashen's greys: how much red-green and yellow a grey of this lightness has
        g = np.concatenate([self.ash[h].reshape(-1, 4)[:, :3] for h in ("stone", "deepslate", "cobblestone", "cobbled_deepslate", "stone_bricks") if h in self.ash])
        self.grey = np.median(lab(g)[:, 1:], 0)

    def host(self, raw):
        """The rock a picture was painted on: (name, mask of equal pixels), or None. 16x16, or a strip of such frames."""
        if raw.shape[1] != 16 or raw.shape[0] % 16:
            return None
        k = key(raw[:16])
        op = raw[:16, :, 3] > 127
        eq = (self.stack == k[None]) & op
        s = eq.reshape(len(eq), -1).mean(1)
        i = int(s.argmax())
        if s[i] < .25 or len(np.unique(k[eq[i]])) < 3:
            return None
        frames = raw.shape[0] // 16
        van = np.tile(self.stack[i], (frames, 1))
        return self.names[i], (key(raw) == van) & (raw[..., 3] > 127)

    def block(self, raw, done, ns, rel):
        """(picture, host or None). done is the plain recolour of raw."""
        if raw.shape != done.shape:
            return done, None
        out, op = done.copy(), raw[..., 3] > 127
        if op.sum() < 16:
            return done, None
        k = key(raw)
        hit = self.host(raw)
        copy = COPIES.get(f"{ns}:{rel}")
        if copy in self.van and raw.shape == (16, 16, 4):
            hit = copy, (k == key(self.van[copy])) & op
        left = op.copy()
        near = None
        if hit:
            near = None if copy else hit[0]
            left &= ~hit[1]
        # shades of a material that was copied, but not at the same place: bricks, slabs, crusts, mossy sides
        best, cover = None, .30
        for h, s in self.shades.items():
            if h in CASING and MACHINES.match(ns) or h == "mossy_stone_bricks":     # two materials: its shades have no single order
                continue
            m = np.isin(k, s.keys) & op
            c = m.sum() / op.sum()
            if c > cover and len(np.unique(k[m])) >= 4:
                best, cover = h, c
        for h in dict.fromkeys(x for x in (near, best) if x):
            s = self.shades[h]
            m = np.isin(k, s.keys) & left
            if h == near and h in ("stone", "deepslate", "andesite", "tuff", "cobblestone", "netherrack", "end_stone"):   # shadows around an ore
                l = lab(raw[..., :3])     # not darker than the rock itself: that is lead, coal or a shadow of the ore
                m |= left & (np.abs(l[..., 1:] - s.line).max(-1) < .008) & (l[..., 0] > s.light[0]) & (l[..., 0] < s.light[-1])
            if m.any():
                out[m, :3] = s(raw[m][:, :3])
                left &= ~m
        if near in SMOOTH and left.any():        # cracks and grooves in ice and sand: as far from the new ground as from the old
            s, c = self.shades[near], lab(raw[left][:, :3])
            old = lab(self.van[near].reshape(-1, 4)[:, :3])
            d = np.linalg.norm(c[:, None] - old[None], axis=-1)
            i, at = d.argmin(1), np.argwhere(left)
            ok = d.min(1) < .16
            new = lab(s(self.van[near].reshape(-1, 4)[i][:, :3])) + (c - old[i]) * 1.3
            at = at[ok]
            out[at[:, 0], at[:, 1], :3] = rgb(new[ok])
            left[at[:, 0], at[:, 1]] = False
        if f"{ns}:{rel}" in OWN_ROCK:
            h, rock = OWN_ROCK[f"{ns}:{rel}"]
            m = rock(lab(raw[..., :3])) & left
            l = lab(raw[m][:, :3])[:, 0]
            order = np.unique(l, return_inverse=True, return_counts=True)       # its darkest shade becomes the ground's darkest
            q = (np.cumsum(order[2]) - order[2] / 2) / len(l)
            s = self.shades[h].sorted
            out[m, :3] = s[(q[order[1]] * len(s)).astype(int)]
            left &= ~m
        left &= ~self.copper(raw, out, rel)
        if not MACHINES.match(ns) and not re.search(r"iron|steel|silver|metal|quartz|wool|snow", rel):
            self.warm(out, left)
        if hit:
            f = raw.shape[0] // 16
            out[hit[1], :3] = np.tile(self.ash[hit[0]], (f, 1, 1))[hit[1], :3]
        return out, hit and hit[0]

    def finish(self, raw, done, ns, rel):
        """All rules for a block. (picture, host or None)"""
        if NEON.match(ns):
            done = calm(done, "block")
        out, h = self.block(raw, done, ns, rel)
        return (calm(out, "block") if NEON.match(ns) and not h else out), h

    def copper(self, raw, out, rel=""):
        """Copper in vanilla's shades, which Create uses too, becomes Ashen's. Changes out, returns where."""
        op = raw[..., 3] > 5
        k = key(raw)
        if NOT_COPPER.search(rel):
            return np.zeros(op.shape, bool)
        m = np.isin(k, self.copper_keys) & op
        if m.sum() > .05 * op.sum() and len(np.unique(k[m])) >= 4:
            out[m, :3] = self.copper_to[np.searchsorted(self.copper_keys, k[m])]
            return m
        for s in self.stages.values():
            m = np.isin(k, s.keys) & op
            if m.sum() > .25 * op.sum() and len(np.unique(k[m])) >= 4:
                out[m, :3] = s(raw[m][:, :3])
                return m
        return np.zeros(op.shape, bool)

    def wood(self, pic, planks):
        """Ashen's drawing of a piece of furniture, its brown wood in the shades of other planks. Colour to colour."""
        own = lab(self.ash["spruce_planks"].reshape(-1, 4)[:, :3]).mean(0)
        new = lab(planks[planks[..., 3] > 127][:, :3]).mean(0)
        out, c = pic.copy(), lab(pic[..., :3])
        hue = np.arctan2(c[..., 2], c[..., 1])
        col = np.hypot(c[..., 1], c[..., 2])
        m = (pic[..., 3] > 127) & (np.abs(hue - np.arctan2(own[2], own[1])) < .45) & (col < .055) & (c[..., 0] < .62)
        l = c[m][:, 0] * (new[0] / own[0]) ** .9
        c[m] = np.stack([l, *(new[1:, None] * np.clip(l / new[0], .3, 1.15))], 1)
        out[m, :3] = rgb(c[m])
        return out

    def warm(self, a, where):
        """Neutral greys take Ashen's tint; the more colour a pixel has of its own, the less it changes."""
        if not where.any():
            return
        c = lab(a[where][:, :3])
        far = np.hypot(c[:, 1], c[:, 2])
        t = np.clip(1 - far / .02, 0, 1)[:, None]
        c[:, 1:] += self.grey * t
        a[where, :3] = rgb(c)


def fewer(a, tones):
    """At most this many tones, without dithering."""
    op = a[..., 3] > 5
    px = a[op][:, :3]
    if len(np.unique(key(px))) <= tones:
        return a
    side = int(np.ceil(np.sqrt(len(px))))
    pad = np.repeat(px[:1], side * side, 0)
    pad[:len(px)] = px
    q = Image.fromarray(pad.reshape(side, side, 3), "RGB").quantize(colors=tones, method=Image.Quantize.MEDIANCUT, kmeans=2, dither=Image.Dither.NONE)
    pal = np.array(q.getpalette()[:tones * 3], np.uint8).reshape(-1, 3)
    out = a.copy()
    out[op, :3] = pal[np.asarray(q).reshape(-1)[:len(px)]]
    return out


def item(a, rel):
    """An item without smooth gradients. Big pictures and long animations keep more tones."""
    n = METAL_TONES if METAL.search(rel.rsplit("/", 1)[-1]) else ITEM_TONES
    w, h = a.shape[1], a.shape[0]
    n = int(n * max(1, w / 16) ** .5 * max(1, h // w) ** .5)
    return fewer(a, min(64, n))


def calm(a, kind):
    """Colour (largest minus smallest channel) down to Ashen's limit, hue and brightness kept."""
    op = a[..., 3] > 127
    if op.sum() < 8:
        return a
    c = a[op][:, :3] / 255
    mean = (c.max(1) - c.min(1)).mean()
    if mean <= MAX_COLOUR[kind]:
        return a
    out, at = a.copy(), a[..., 3] > 5
    c = a[at][:, :3] / 255
    l = (c @ W)[:, None]
    out[at, :3] = (np.clip(l + (c - l) * MAX_COLOUR[kind] / mean, 0, 1) * 255 + .5).astype(np.uint8)
    return out


def particles(frames, kind="particle"):
    """{name: picture} of one animation, all calmed by the same share, so that it does not flicker. Only what changed."""
    px = np.concatenate([a[a[..., 3] > 40][:, :3] for a in frames.values()]) / 255
    if not len(px):
        return {}
    mean = (px.max(1) - px.min(1)).mean()
    if mean <= MAX_COLOUR[kind]:
        return {}
    out = {}
    for n, a in frames.items():
        at = a[..., 3] > 5
        c = a[at][:, :3] / 255
        l = (c @ W)[:, None]
        out[n] = a.copy()
        out[n][at, :3] = (np.clip(l + (c - l) * MAX_COLOUR[kind] / mean, 0, 1) * 255 + .5).astype(np.uint8)
    return out
