#!/usr/bin/env python3
"""Handcrafted's furniture in Ashen's materials, used by extend_ashen.py.

The mod paints every piece from the shades of vanilla blocks: oak furniture from oak planks, cushions from wool, the oven
from bricks and deepslate. So each colour goes to the block it came from, and from there to Ashen's shades of that block.
Oak stays apart from spruce, cloth from wood, metal from stone. What belongs to no block (glaze, jam, books) gets the
plain recolour for items, so that a cup on the table and in the hand look alike.
A colour becomes a colour, so the patch for other players holds numbers and no picture (see ashen_rules.py).
Trophies that are vanilla's own mob texture take Ashen's texture of that mob.
"""
import re
import numpy as np
import ashen_rules as R

NS = "handcrafted"
WANT = re.compile(r"assets/handcrafted/textures/(block|item|painting)/(.+)\.png$")
WOODS = "dark_oak oak spruce birch jungle acacia mangrove cherry bamboo crimson warped".split()
DYES = "light_blue light_gray white orange magenta yellow lime pink gray cyan purple blue brown green red black".split()
# a word in the path -> the vanilla blocks whose shades it was painted with
STONES = {"andesite": "polished_andesite", "blackstone": "polished_blackstone", "bricks": "bricks", "calcite": "calcite", "deepslate": "polished_deepslate",
          "diorite": "polished_diorite", "dripstone": "dripstone_block", "granite": "polished_granite", "quartz": "quartz_block_bottom",
          "red_sandstone": "red_sandstone_top", "sandstone": "sandstone_top", "smooth_stone": "smooth_stone", "stone": "stone_bricks"}
MOBS = {"fox": "fox/fox", "goat": "goat/goat", "phantom": "phantom", "salmon": "fish/salmon", "wolf": "wolf/wolf", "silverfish": "silverfish",
        "wither_skeleton": "skeleton/wither_skeleton", "pufferfish": "fish/pufferfish"}
NEAR = .055     # further from every material than this: not one of them


def materials(kind, rel):
    """Names of vanilla blocks this picture is made of, the main one first."""
    name = rel.rsplit("/", 1)[-1]
    if rel.startswith(("crockery", "stackable", "trophy/vanilla")) and "wood" not in name and "terracotta" not in name:
        return []
    if rel.startswith("shelf/overlay"):
        return []
    if "oven/" in rel:
        return ["bricks", "deepslate", "hopper_outside"]
    if "kitchen_hood" in rel:
        return ["hopper_outside"]
    if name in ("bench", "metal_particles"):
        return ["anvil_top"]
    if "golden_" in name:
        return ["gold_block"]
    if "terracotta" in name:
        return ["terracotta"]
    if name.startswith("wood_"):
        return ["spruce_planks"]
    if "trophy_wall" in name or kind == "painting":
        return ["spruce_planks", "gold_block"]
    if re.search(r"_(cushion|sheet)$", name):
        dye = next((d for d in DYES if name.startswith(d + "_")), None)
        return [dye + "_wool"] + ["white_wool"] * (kind == "block" and dye != "white") if dye else []
    if "trim/" in rel or "counter/top/" in rel:
        stone = next((s for s in sorted(STONES, key=len, reverse=True) if name.startswith(s)), None)
        if stone:
            return [STONES[stone]]
    wood = next((w for w in WOODS if re.search(rf"(^|/){w}(_|/|$)", rel)), None)
    if wood:
        return [wood + "_planks"] + ["bamboo_block"] * (wood == "bamboo") + ["anvil_top"] * bool(re.search(r"cupboard|counter|drawer|nightstand|desk", rel))
    return []


class Material:
    """Vanilla's shades of a block and Ashen's. In between by lightness, beyond the ends with the same step."""
    def __init__(self, van, ash):
        solid = lambda a: R.lab(a.reshape(-1, 4)[a.reshape(-1, 4)[:, 3] > 127][:, :3])
        v, a = solid(van), solid(ash)
        v, a = v[np.argsort(v[:, 0], kind="stable")], a[np.argsort(a[:, 0], kind="stable")]
        at = np.array([.04, .2, .4, .6, .8, .96])
        self.v = v[(at * (len(v) - 1)).astype(int)]
        self.a = a[(at * (len(a) - 1)).astype(int)]
        self.v[:, 0] = np.maximum.accumulate(self.v[:, 0] + np.arange(6) * 1e-5)
        self.span = np.clip((self.a[-1, 0] - self.a[0, 0]) / max(self.v[-1, 0] - self.v[0, 0], .02), .7, 1.0)

    def far(self, c):
        """How far a colour is from this material, whatever its brightness; much darker or lighter counts a little."""
        ab = np.stack([np.interp(c[:, 0], self.v[:, 0], self.v[:, i]) for i in (1, 2)], 1)
        out = np.maximum(0, np.maximum(self.v[0, 0] - c[:, 0], c[:, 0] - self.v[-1, 0]))
        # a shadow has less colour than the thing it falls on
        ab *= np.clip(c[:, :1] / np.clip(c[:, :1], self.v[0, 0], None), .3, 1)
        return np.hypot(*(c[:, 1:] - ab).T) + out * .15

    def __call__(self, c):
        l = np.interp(c[:, 0], self.v[:, 0], self.a[:, 0])
        l += np.minimum(c[:, 0] - self.v[0, 0], 0) * self.span + np.maximum(c[:, 0] - self.v[-1, 0], 0) * self.span
        l = np.clip(l, .08, .97)
        ab = np.stack([np.interp(l, self.a[:, 0] + np.arange(6) * 1e-6, self.a[:, i]) for i in (1, 2)], 1)
        ab *= np.clip(l[:, None] / self.a[0, 0], .3, 1)
        return R.rgb(np.concatenate([l[:, None], ab], 1))


class Furniture:
    def __init__(self, vanilla, ashen):
        """vanilla(path), ashen(path) -> bytes or None"""
        self.vanilla, self.ashen, self.known = vanilla, ashen, {}

    def material(self, block):
        if block not in self.known:
            v, a = self.vanilla(R.TEX.format(block)), self.ashen(R.TEX.format(block))
            self.known[block] = Material(R.load(v), R.load(a)) if v and a else None
            if not self.known[block]:
                print("  furniture: no shades for", block)
        return self.known[block]

    def restyle(self, path, raw, grade):
        """The finished picture, or the bytes of Ashen's own when it is a copy of vanilla's mob. grade: the plain recolour."""
        kind, rel = WANT.match(path).groups()
        if kind == "painting" and not rel.endswith("_frame"):
            return grade(raw, .90, .05, .83)
        mob = MOBS.get(rel.rsplit("/", 1)[-1]) if rel.startswith("trophy/vanilla/") else None
        if mob:
            v, a = (f(f"assets/minecraft/textures/entity/{mob}.png") for f in (self.vanilla, self.ashen))
            if v and a and R.load(v).shape == raw.shape == R.load(a).shape and (R.load(v)[..., 3] > 0).sum() and (R.load(v) == raw)[raw[..., 3] > 0].all():
                return a
        if rel.startswith("trophy/") and "wall" not in rel:
            return grade(raw, .89, .03, .80)
        op = raw[..., 3] > 5
        if not op.any():
            return raw
        out = grade(raw, .80, .04, .62)
        cols, inv = np.unique(raw[op][:, :3], axis=0, return_inverse=True)
        c, new = R.lab(cols), None
        mats = [m for m in map(self.material, materials(kind, rel)) if m]
        if mats:
            d = np.stack([m.far(c) for m in mats])
            d[1:] += .006       # when in doubt, the main material
            pick, ok = d.argmin(0), d.min(0) < NEAR
            if re.search(r"_cushion$", rel) or kind == "item" and rel.endswith("_sheet"):       # one cloth, without a pattern: its light and shadow lean to other hues
                pick, ok = np.zeros(len(c), int), np.ones(len(c), bool)
            plain = out[op][np.unique(inv.reshape(-1), return_index=True)[1]][:, :3]
            new = plain.copy()
            for i, m in enumerate(mats):
                at = ok & (pick == i)
                if at.any():
                    new[at] = m(c[at])
            if rel.startswith("oven/") and rel.endswith("_on"):     # the fire keeps its light, as in Ashen's own furnace
                hot = (cols[:, 0] > 170) & (cols[:, 0].astype(int) - cols[:, 2] > 90) & (c[:, 2] > .09)
                new[hot] = grade(np.dstack([cols[hot][None], np.full((1, hot.sum(), 1), 255, np.uint8)]), .95, .03, .85)[0, :, :3]
            out[op, :3] = new[inv.reshape(-1)]
        return out
