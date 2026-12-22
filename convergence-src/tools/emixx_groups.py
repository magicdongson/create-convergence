#!/usr/bin/env python3
"""Write EMIxx (EMI++) stack groups for this pack: minecraft/config/emixx/config.json and stack_groups/cv_*.json.

Format, checked against emixx-2.1.0.jar (concerrox.minecraft.emiplusplus):
- config/emixx/config.json is a flat Gson map: stack_groups_enabled (default true), show_group_border (true),
  show_group_fill (true), show_member_tooltip (true), creative_mode_tabs_enabled (false).
- config/emixx/stack_groups/*.json, one GroupConfig each (kotlinx, unknown keys ignored): "name" and "id" are required,
  "description" (""), "includes" ([]) and "color" (null) are optional. "id" is a ResourceLocation string; "color" is
  "#RRGGBB" (alpha 0x66 added) or "#AARRGGBB".
- An include is "item:<ns>:<path>" (exact id, exactly three ':' parts), "#item:<ns>:<tag>" (EMI tag ingredient) or
  "#block:<ns>:<tag>". A stack matching several groups is shown in every one of them.
- Open/closed state lives in config/emixx/group_state.json; a group missing there is collapsed. This tool never writes it.

Every group here lists exact item ids. Tags are resolved from the mod jars, the vanilla and NeoForge jars and
convergence's build-data, and each item goes to the FIRST group that wants it (list order below), so groups do not overlap.
Items in gen/hidden_items.json are left out (EMI hides them). Groups with fewer than two items are skipped, except
variant groups (one id whose stacks differ by components: potions, enchanted books, scrolls).
Re-run after adding or removing mods:  python3 -I convergence-src/tools/emixx_groups.py
"""
import collections, glob, io, json, os, re, sys, zipfile

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
from pack_paths import HERE, INST, MODS, NEOFORGE, need_vanilla

OUT = os.path.join(INST, "minecraft", "config", "emixx")
BUILD = os.path.join(HERE, "build-data")
PREFIX = "cv_"   # files this tool owns; groups made in the in-game editor keep their own names and are left alone

COLOURS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple",
           "blue", "brown", "green", "red", "black"]
WOOD_PARTS = ("planks", "log", "wood", "stem", "hyphae", "slab", "stairs", "fence", "fence_gate", "door", "trapdoor",
              "sign", "wall_sign", "hanging_sign", "button", "pressure_plate", "boat", "chest_boat", "raft", "chest_raft",
              "leaves", "sapling", "bookshelf", "chiseled_bookshelf", "ladder", "chest", "barrel", "crafting_table",
              "bark", "block", "mosaic", "mosaic_slab", "mosaic_stairs", "composter", "lectern", "table", "beam", "shelf")
GEAR_PARTS = ("sword", "pickaxe", "axe", "shovel", "hoe", "helmet", "chestplate", "leggings", "boots", "spear", "knife",
              "shield", "horse_armor")

# ---------------------------------------------------------------- read every jar once
lang_items, lang_blocks, item_models = set(), set(), set()
raw_tags = collections.defaultdict(list)   # "ns:path" -> entries, from every source


def scan(z):
    for n in z.namelist():
        if n.endswith(".jar") and "META-INF/jarjar" in n:
            try:
                scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
            except Exception:
                pass
            continue
        m = re.match(r"assets/([^/]+)/lang/en_us\.json$", n)
        if m:
            try:
                lang = json.loads(z.read(n).decode("utf-8-sig"))
            except Exception:
                continue
            for k in lang:
                mm = re.match(r"(item|block)\.([a-z0-9_.-]+)\.([a-z0-9_/.-]+)$", k)
                if mm and mm[2] == m[1]:
                    (lang_items if mm[1] == "item" else lang_blocks).add(f"{mm[2]}:{mm[3]}")
            continue
        m = re.match(r"assets/([^/]+)/models/item/(.+)\.json$", n)
        if m:
            item_models.add(f"{m[1]}:{m[2]}")
            continue
        m = re.match(r"data/([^/]+)/tags/items?/(.+)\.json$", n)
        if m:
            read_tag(f"{m[1]}:{m[2]}", z.read(n))


def read_tag(tid, data):
    try:
        raw_tags[tid] += json.loads(data.decode("utf-8-sig")).get("values", [])
    except Exception:
        pass


for j in [need_vanilla()] + NEOFORGE + sorted(glob.glob(os.path.join(glob.escape(MODS), "*.jar"))):
    try:
        scan(zipfile.ZipFile(j))
    except zipfile.BadZipFile:
        pass
for root, _, fs in os.walk(os.path.join(BUILD, "data")):
    for f in fs:
        p = os.path.join(root, f)
        m = re.match(r"data/([^/]+)/tags/items?/(.+)\.json$", os.path.relpath(p, BUILD).replace(os.sep, "/"))
        if m:
            read_tag(f"{m[1]}:{m[2]}", open(p, "rb").read())

# an id is an item if it has an item lang key, or a block lang key plus an item model
items = lang_items | (lang_blocks & item_models)
hidden = set(json.load(open(os.path.join(HERE, "gen", "hidden_items.json"), encoding="utf-8")))
items -= hidden


def tag(tid, seen=None):
    seen = seen or set()
    if tid in seen:
        return set()
    seen.add(tid)
    out = set()
    for v in raw_tags.get(tid, []):
        v = v.get("id", "") if isinstance(v, dict) else v
        if v.startswith("#"):
            out |= tag(v[1:], seen)
        elif v:
            out.add(v if ":" in v else "minecraft:" + v)
    return out


def ns(i):
    return i.split(":", 1)[0]


def path(i):
    return i.split(":", 1)[1]


# ---------------------------------------------------------------- groups, in claim order
groups = []   # (slug, name, colour, description, set of ids)


def add(slug, name, colour, desc, ids, variants=False):
    """variants=True: one id whose stacks differ only by components (potions, books); one id is enough."""
    ids = set(ids)
    groups.append((slug, name, colour, desc, ids & (items | {i for i in ids if path(i).startswith("glyph_")}), variants))


def tags(*tids):
    out = set()
    for t in tids:
        out |= tag(t)
    return out


def suffix(sfx, colours_only=True):
    return {i for i in items if path(i).endswith(sfx)
            and (not colours_only or path(i)[: -len(sfx)] in COLOURS or ns(i) == "delicate_dyes")}


# variants of one item (all share an id, so one include folds every potion / book / scroll)
add("potions", "Potions", "#C060E0", "Every drinkable potion", {"minecraft:potion"}, variants=True)
add("splash_potions", "Splash Potions", "#A050D0", "", {"minecraft:splash_potion"}, variants=True)
add("lingering_potions", "Lingering Potions", "#8040C0", "", {"minecraft:lingering_potion"}, variants=True)
add("tipped_arrows", "Tipped Arrows", "#9070B0", "", {"minecraft:tipped_arrow"}, variants=True)
add("enchanted_books", "Enchanted Books", "#E0C040", "", {"minecraft:enchanted_book"}, variants=True)
add("spell_scrolls", "Spell Scrolls", "#5080E0", "Iron's Spells 'n Spellbooks scrolls", {"irons_spellbooks:scroll"}, variants=True)
add("ars_glyphs", "Ars Nouveau Glyphs", "#6040A0", "", {i for i in item_models - hidden if ns(i) == "ars_nouveau" and path(i).startswith("glyph_")})
add("spawn_eggs", "Spawn Eggs", "#A0A080", "", {i for i in items if path(i).endswith("_spawn_egg")})
add("music_discs", "Music Discs", "#40A0A0", "", tags("c:music_discs") | {i for i in items if path(i).startswith("music_disc_")})

# modded wood families: one stack per wood (every ns:<wood>_planks, with its logs, slabs, doors, signs, boats...)
woods = []
for p in sorted(i for i in items if path(i).endswith("_planks") and ns(i) != "minecraft"):
    w = path(p)[: -len("_planks")]
    if "/" in w or w.endswith("_mosaic"):
        continue
    mem = set()
    for i in items:
        if ns(i) != ns(p):
            continue
        q = path(i)
        for pre in ("stripped_", ""):
            if q.startswith(pre + w + "_") and q[len(pre + w) + 1:] in WOOD_PARTS:
                mem.add(i)
    woods.append((ns(p), w, mem))
# the reversed naming (Thaumaturge: plank_greatwood, log_greatwood, stripped_log_greatwood, greatwood, stripped_greatwood)
for p in sorted(i for i in items if path(i).startswith("plank_") and ns(i) != "minecraft"):
    w = path(p)[len("plank_"):]
    mem = {i for i in items if ns(i) == ns(p) and (
        path(i) in (w, "stripped_" + w) or any(path(i) in (f"{part}_{w}", f"stripped_{part}_{w}")
                                               for part in WOOD_PARTS + ("plank",)))}
    woods.append((ns(p), w, mem))
# a longer name that shares a prefix (dark_oak vs oak) keeps its own items
woods.sort(key=lambda t: -len(t[1]))
for n, w, mem in woods:
    add(f"wood_{n}_{w}", f"{w.replace('_', ' ').title()} Wood", "#8A6A40", f"{n} wood set", mem)

# alloy gear (Alloy Gear, Create Alloyed and any mod that uses the same names)
for a, c in (("bronze", "#C08040"), ("brass", "#D0B040"), ("constantan", "#C07050"), ("steel", "#8090A0")):
    add(f"gear_{a}", f"{a.title()} Gear", c, f"{a} tools and armour",
        {i for i in items if path(i).startswith(a + "_") and path(i)[len(a) + 1:] in GEAR_PARTS})

# colour sets
add("glazed_terracotta", "Glazed Terracotta", "#D08060", "", suffix("_glazed_terracotta", False) | tags("c:glazed_terracottas"))
add("concrete_powder", "Concrete Powder", "#B0B0B0", "", suffix("_concrete_powder") | tags("c:concrete_powders"))
add("concrete", "Concrete", "#909090", "", suffix("_concrete") | tags("c:concretes"))
add("stained_glass_panes", "Stained Glass Panes", "#80C0E0", "", suffix("_stained_glass_pane") | tags("c:glass_panes/dyed"))
add("stained_glass", "Stained Glass", "#A0D0F0", "", suffix("_stained_glass") | tags("c:glass_blocks/dyed"))
add("wool", "Wool", "#E0E0E0", "", tags("minecraft:wool"))
add("carpets", "Carpets", "#D0D0D0", "", tags("minecraft:wool_carpets"))
add("terracotta", "Terracotta", "#B06040", "", tags("minecraft:terracotta"))
add("beds", "Beds", "#C04040", "", tags("minecraft:beds"))
add("candles", "Candles", "#E0D090", "", tags("minecraft:candles"))
add("banners", "Banners", "#4060C0", "", tags("minecraft:banners"))
add("shulker_boxes", "Shulker Boxes", "#A070A0", "", suffix("_shulker_box") | tags("c:shulker_boxes"))
add("dyes", "Dyes", "#E06080", "", tags("c:dyes"))

# building variants
add("walls", "Walls", "#808080", "", tags("minecraft:walls"))
add("stairs", "Stairs", "#8C7A60", "", tags("minecraft:stairs"))
add("slabs", "Slabs", "#8C7A60", "", tags("minecraft:slabs"))
add("fence_gates", "Fence Gates", "#7A6040", "", tags("minecraft:fence_gates", "c:fence_gates"))
add("fences", "Fences", "#7A6040", "", tags("minecraft:fences", "c:fences"))
add("trapdoors", "Trapdoors", "#7A6040", "", tags("minecraft:trapdoors"))
add("doors", "Doors", "#7A6040", "", tags("minecraft:doors"))
add("hanging_signs", "Hanging Signs", "#9A8050", "", tags("minecraft:hanging_signs"))
add("signs", "Signs", "#9A8050", "", tags("minecraft:signs"))
add("buttons", "Buttons", "#909090", "", tags("minecraft:buttons"))
add("pressure_plates", "Pressure Plates", "#909090", "", tags("minecraft:wooden_pressure_plates", "c:pressure_plates")
    | {i for i in items if path(i).endswith("pressure_plate")})
add("leaves", "Leaves", "#4C9A40", "", tags("minecraft:leaves"))
add("saplings", "Saplings", "#60B040", "", tags("minecraft:saplings"))
add("flowers", "Flowers", "#E070A0", "", tags("minecraft:flowers", "minecraft:small_flowers", "minecraft:tall_flowers"))
add("planks", "Planks", "#A88050", "", tags("minecraft:planks"))
add("logs", "Logs and Wood", "#6A5030", "", tags("minecraft:logs"))

# materials
add("crushed_ores", "Crushed Ores", "#A09070", "Create crushed raw ores", {i for i in items if path(i).startswith("crushed_raw_")})
add("ores", "Ores", "#707070", "", tags("c:ores"))
add("raw_materials", "Raw Ores", "#A08060", "", tags("c:raw_materials"))
add("ingots", "Ingots", "#D0D0D0", "", tags("c:ingots"))
add("nuggets", "Nuggets", "#D0C080", "", tags("c:nuggets"))
add("gems", "Gems", "#60D0D0", "", tags("c:gems"))
add("dusts", "Dusts", "#B0A090", "", tags("c:dusts"))
add("plates", "Plates and Sheets", "#B0B0C0", "", tags("c:plates"))
add("rods", "Rods", "#A0A0A0", "", tags("c:rods"))
add("wires", "Wires", "#C08050", "", tags("c:wires"))
add("storage_blocks", "Storage Blocks", "#B0B0B0", "Metal, gem and raw-ore blocks", tags("c:storage_blocks"))

# ---------------------------------------------------------------- claim and write
os.makedirs(os.path.join(OUT, "stack_groups"), exist_ok=True)
for f in glob.glob(os.path.join(glob.escape(OUT), "stack_groups", PREFIX + "*.json")):
    os.remove(f)
claimed, written, skipped = set(), 0, []
for slug, name, colour, desc, ids, variants in groups:
    mine = sorted(ids - claimed)
    if len(mine) < (1 if variants else 2):
        skipped.append(slug)
        continue
    claimed |= set(mine)
    g = {"name": name, "id": f"convergence:{slug}", "description": desc, "color": colour,
         "includes": [f"item:{i}" for i in mine]}
    with open(os.path.join(OUT, "stack_groups", f"{PREFIX}{slug}.json"), "w", encoding="utf-8") as fh:
        json.dump(g, fh, indent=1, ensure_ascii=False)
        fh.write("\n")
    written += 1
    print(f"{len(mine):5d}  {slug}")

cfg_path = os.path.join(OUT, "config.json")
cfg = json.load(open(cfg_path)) if os.path.exists(cfg_path) else {}
cfg.setdefault("stack_groups_enabled", True)
cfg.setdefault("show_group_border", True)
cfg.setdefault("show_group_fill", True)
cfg.setdefault("show_member_tooltip", True)
cfg.setdefault("creative_mode_tabs_enabled", False)   # EMIxx default; creative tabs stay off
with open(cfg_path, "w") as fh:
    json.dump(cfg, fh, indent=2)
    fh.write("\n")
print(f"{written} groups, {len(claimed)} items grouped; skipped (fewer than 2 items): {', '.join(skipped) or 'none'}")
