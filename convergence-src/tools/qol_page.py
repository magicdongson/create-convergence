"""Draws every recipe of gen/modules/97c_qol.py and 97d_any_block_any_wood.py on one HTML page, with sprites from the pack's own textures.
Usage (from convergence-src, after gen/run.py): python3 tools/qol_page.py <out.html> [instance folder for the resource pack]"""
import base64, collections, glob, html, importlib.util, io, json, os, re, sys, zipfile
HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, HERE)
import quest_art as Q
from PIL import Image
OUT, INST = sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else Q.INST
Q.PACK = f"{INST}/minecraft/resourcepacks/Ashen Bundle (dino magic).zip"
Q._build()
MC = "minecraft:"
e = html.escape

LANG = {}
for p in [n for n in Q.IDX if re.match(r"assets/[^/]+/lang/en_us\.json$", n)]:
    LANG.update(json.loads(Q._read(p).decode("utf-8-sig"), strict=False))


def name(i):
    a, b = i.split(":")
    return LANG.get(f"item.{a}.{b}") or LANG.get(f"block.{a}.{b}") or b.replace("_", " ").title()


# tag -> (what to call it, sprites that stand for it)
TAGS = {"#minecraft:wool": ("Any wool", [MC + "white_wool"]), "#minecraft:wool_carpets": ("Any carpet", [MC + "white_carpet"]),
        "#minecraft:saplings": ("Any sapling", [MC + "oak_sapling"]), "#minecraft:logs": ("Any logs", [MC + "oak_log"]),
        "#minecraft:planks": ("Any planks", [MC + "oak_planks"]), "#c:strings": ("String", [MC + "string"]),
        "#c:slime_balls": ("Any slimeball", [MC + "slime_ball"]), "#c:plates/iron": ("Iron Sheet", ["create:iron_sheet"]),
        "#c:plates/gold": ("Golden Sheet", ["create:golden_sheet"]), "#c:gems/diamond": ("Diamond", [MC + "diamond"]),
        "#c:tools/shear": ("Any shears", [MC + "shears"]), "#c:honey": ("Honey", ["create:honey_bucket"])}
for m in "iron gold copper zinc lead silver nickel aluminum uranium".split():
    i = {"zinc": "create:raw_zinc_block"}.get(m) or (f"{MC}raw_{m}_block" if m in ("iron", "gold", "copper") else f"immersiveengineering:raw_block_{m}")
    TAGS[f"#c:storage_blocks/raw_{m}"] = (name(i), [i])
for f in glob.glob(f"{HERE}/build-data/data/convergence/tags/item/dyed/*.json"):
    k = os.path.basename(f)[:-5]
    TAGS["#convergence:dyed/" + k] = ("Any dyed " + k.replace("_", " "), [v["id"] for v in json.load(open(f))["values"]])


def special(i):
    """Beds and chests are drawn by code in the game, so cut their picture out of the entity texture."""
    if i.endswith("_bed"):
        t = Image.open(io.BytesIO(Q._read(f"assets/minecraft/textures/entity/bed/{i[10:-4]}.png"))).convert("RGBA")
        im = Image.new("RGBA", (32, 32))
        im.paste(t.crop((6, 6, 22, 22)), (8, 0)); im.paste(t.crop((6, 28, 22, 44)), (8, 16))
        return im
    if i == "create:crushing_wheel":  # its model is not a plain cube: draw the plates as a wheel
        t = Image.open(io.BytesIO(Q._read("assets/create/textures/block/crushing_wheel_plates.png"))).convert("RGBA")
        t = t.crop((0, 0, t.width // 2, t.height)).convert("RGBA"); im = Image.new("RGBA", (32, 32)); m = Image.new("L", (32, 32)); d = Q.ImageDraw.Draw(m)
        for x in range(0, 32, t.width):
            for y in range(0, 32, t.height): im.paste(t, (x, y))
        d.ellipse((1, 1, 30, 30), fill=255); d.ellipse((12, 12, 19, 19), fill=0); im.putalpha(m)
        return im
    if i == "immersiveengineering:craftingtable":  # a 3D model file: a treated wood block says enough
        return Q.icon("immersiveengineering:treated_wood_horizontal")
    if i in (MC + "chest", MC + "trapped_chest"):
        t = Image.open(io.BytesIO(Q._read(f"assets/minecraft/textures/entity/chest/{'trapped' if 'trapped' in i else 'normal'}.png"))).convert("RGBA")
        im = Image.new("RGBA", (16, 16))
        im.paste(t.crop((14, 14, 28, 19)).transpose(Image.FLIP_TOP_BOTTOM), (1, 1)); im.paste(t.crop((14, 33, 28, 43)).transpose(Image.FLIP_TOP_BOTTOM), (1, 6))
        im.paste(t.crop((1, 1, 3, 5)).transpose(Image.FLIP_TOP_BOTTOM), (7, 4))
        return im.resize((32, 32), 0)


SPR = {}


def spr(i):
    if i not in SPR:
        im = special(i) or Q.icon(i)
        b = io.BytesIO(); im.save(b, "PNG", optimize=True)
        SPR[i] = (len(SPR), base64.b64encode(b.getvalue()).decode())
    return SPR[i][0]


def pic(i, label=None):
    return f'<i class="s s{spr(i)}" role="img" aria-label="{e(label or name(i))}" title="{e(label or name(i))}"></i>'


BD = f"{HERE}/build-data/data"


def js(path):
    return json.load(open(f"{BD}/{path}.json"))


def tagged(t):
    """What our own data adds to an item tag."""
    a, b = t.lstrip("#").split(":")
    return [v["id"] for v in js(f"{a}/tags/item/{b}")["values"]] if os.path.exists(f"{BD}/{a}/tags/item/{b}.json") else []


TAGS |= {"#convergence:any/chest": ("Any wooden chest", [MC + "chest"]), "#convergence:any/composter": ("Any composter", [MC + "composter"]),
         "#c:player_workstations/crafting_tables": ("Any crafting table", [MC + "crafting_table"]), "#c:player_workstations/furnaces": ("Any furnace", [MC + "furnace"]),
         "#c:barrels/wooden": ("Any barrel", [MC + "barrel"]), "#c:bookshelves": ("Any bookshelf", [MC + "bookshelf"]), "#minecraft:wooden_slabs": ("Any wooden slab", [MC + "oak_slab"]),
         "#minecraft:stone_crafting_materials": ("Any cobblestone-like stone", [MC + "cobblestone"]), "#c:glass_blocks/colorless": ("Glass", [MC + "glass"]),
         "#c:ingots/iron": ("Iron Ingot", [MC + "iron_ingot"]), "#c:rods/wooden": ("Stick", [MC + "stick"]), "#c:rods/treated_wood": ("Treated Stick", ["immersiveengineering:stick_treated"]),
         "#immersiveengineering:treated_wood_slab": ("Treated wood slab", ["immersiveengineering:slab_treated_wood_horizontal"]), "#c:gems/emerald": ("Emerald", [MC + "emerald"]),
         "#c:dyes/white": ("White Dye", [MC + "white_dye"]), "#c:dusts/redstone": ("Redstone Dust", [MC + "redstone"]), "#c:stripped_logs": ("Any stripped log", [MC + "stripped_oak_log"])}
for f in glob.glob(f"{BD}/convergence/tags/item/oak_for/**/*.json", recursive=True):
    ids = [v["id"] for v in json.load(open(f))["values"]]
    TAGS["#convergence:oak_for/" + os.path.relpath(f, f"{BD}/convergence/tags/item/oak_for")[:-5]] = (name(ids[0]) + " or the like", ids)
for n in "chest crafting_table bookshelf barrel composter chiseled_bookshelf".split():
    ids = tagged("convergence:no_version_of_its_own/" + n)
    slab = "slab" in ids[0]
    TAGS["#convergence:no_version_of_its_own/" + n] = (f"{'slab' if slab else 'planks'} of a wood without its own {n.replace('_', ' ')}", [MC + ("oak_slab" if slab else "oak_planks")])


def key(x):
    if isinstance(x, list): x = x[0]
    return "#" + x["tag"] if "tag" in x else x.get("item") or x.get("id") or x.get("fluid")


def label(k):
    if k == MC + "water": return "Water"
    return TAGS[k][0] if k.startswith("#") else name(k)


def slot(k, count="", cls=""):
    if k is None: return '<span class="slot"></span>'
    item = {"create:honey": "create:honey_bucket", MC + "water": MC + "water_bucket"}.get(k) or (next((i for i in TAGS[k][1] if ":red_" in i), TAGS[k][1][0]) if k.startswith("#") else k)
    lab = "Honey" if k == "create:honey" else label(k)
    c = f"<b>{count}</b>" if count not in ("", 1) else ""
    return f'<span class="slot {cls}">{pic(item, lab)}{c}</span>'


STATION = collections.OrderedDict([  # folder -> name, sprite, what to do there
    ("chopping_board", ("Chopping Board", "kaleidoscope_cookery:chopping_board", "Put the item on the board and cut it with any kitchen knife. The board accepts only knives.")),
    ("bamboo_tray", ("Bamboo Tray", "kaleidoscope_cookery:bamboo_tray", "Leave it outside. Dye washes out in the rain (45 seconds); drying needs a clear sky (90 seconds).")),
    ("crafting", ("Crafting Table", MC + "crafting_table", "Where a recipe has a vanilla equivalent, the price is the same.")),
    ("stonecutting", ("Stonecutter", MC + "stonecutter", "")),
    ("blasting", ("Blast Furnace", MC + "blast_furnace", "A whole block at once, 45 seconds: the time and yield of nine single ones. Crushing first still gives more metal.")),
    ("deploying", ("Deployer", "create:deployer", "")),
    ("cutting", ("Mechanical Saw", "create:mechanical_saw", "")),
    ("mixing", ("Mechanical Mixer", "create:mechanical_mixer", "")),
    ("filling", ("Spout", "create:spout", "")),
    ("splashing", ("Fan and water", "create:encased_fan", "Bulk washing: a fan blowing through water. Create washes wool and glass this way already.")),
    ("crushing", ("Crushing Wheels", "create:crushing_wheel", "")),
    ("mechanical_crafting", ("Mechanical Crafter", "create:mechanical_crafter", ""))])
HAND = ["chopping_board", "bamboo_tray", "crafting", "stonecutting", "blasting"]

NOTE = {
    "chopping_board/wool_to_string": "Wool costs 4 string, so you get half back. Millstone: 1. Crushing Wheels: 2 or 3. Deployer with shears: 3. Immersive Crusher: 4.",
    "chopping_board/carpet_to_string": "Three carpets cost two wool.",
    "chopping_board/leather_horse_armor": "It costs 7 leather.",
    "chopping_board/saddle": "A Millstone gives 2 or 4.",
    "chopping_board/nether_wart_block": "A block costs 9. The Immersive Crusher gives all 9 back.",
    "chopping_board/honeycomb_block": "Nothing is lost.",
    "bamboo_tray/dead_bush": "Dries in 90 seconds under a clear sky.",
    "crafting/sticks_from_logs": "Same as going through planks.",
    "crafting/chests_from_logs": "Same as going through planks.",
    "crafting/bone_blocks": "Same as going through bone meal.",
    "bread": "Replaces the vanilla shape, so it fits the 2x2 inventory grid. Same price.",
    "paper": "Replaces the vanilla shape, so it fits the 2x2 inventory grid. Same price.",
    "crafting/cobweb": "Four string and something sticky.",
    "crafting/flint": "The hand version. A Millstone gives 1 flint from every gravel.",
    "crafting/saddle": "Vanilla has no saddle recipe. The sheets come from a Mechanical Press.",
    "crafting/sticky_piston_from_honeycomb": "For when you have bees but no slimes.",
    "crafting/podzol": "Vanilla has no recipe for it.",
    "crafting/mycelium": "Vanilla has no recipe for it.",
    "crafting/iron_horse_armor": "Crushing it gives back about half the iron.",
    "crafting/golden_horse_armor": "Crushing it gives back about 3 gold.",
    "mechanical_crafting/diamond_horse_armor": "Starts from golden horse armor. Crushing it gives back 1 diamond, sometimes more.",
    "stonecutting/pointed_dripstone": "The block costs 4, so nothing is lost.",
    "deploying/wool_to_string": "The deployer keeps its shears. One more string than the knife gives.",
    "cutting/sticks": "By hand a plank makes 2.",
    "mixing/packed_mud": "By hand, one straw covers two mud.",
    "mixing/tanned_leather": "The bark comes from sawing logs. Without machines: dry the flesh on a Bamboo Tray, 90 seconds each.",
    "mixing/honey_from_honeycomb": "Needs a heated basin. One harvest of a hive gives 3 combs or 1 bottle, so both are worth the same.",
    "filling/sticky_piston": "250 mB of honey, one bottle.",
    "crushing/chainmail_helmet": "A furnace gives one nugget for any chainmail piece.",
}


def load():
    got = collections.OrderedDict((s, []) for s in STATION)
    base = f"{HERE}/build-data/data/convergence/recipe/qol"
    for s in STATION:
        for f in sorted(glob.glob(f"{base}/{s}/*.json")):
            got[s].append((s + "/" + os.path.basename(f)[:-5], json.load(open(f))))
    for n in ("paper", "bread"):
        got["crafting"].insert(0, (n, json.load(open(f"{HERE}/build-data/data/minecraft/recipe/{n}.json"))))
    order = ["crafting/sticks", "crafting/chests", "bread", "paper", "crafting/bone", "crafting/flint", "crafting/cobweb", "crafting/saddle", "crafting/iron_h", "crafting/golden_h",
             "crafting/sticky", "crafting/brown", "crafting/red", "crafting/mushroom", "crafting/mycelium", "crafting/podzol"]
    got["chopping_board"].sort(key=lambda r: "wool" not in r[0])
    got["crafting"].sort(key=lambda r: next((n for n, o in enumerate(order) if r[0].startswith(o)), 99))
    return got


def card(rid, r, station, more=(), note=None):
    t = r["type"].split(":")[1]
    outs = r.get("results") or r.get("result") or r["output"]
    outs = outs if isinstance(outs, list) else [outs]
    if t in ("crafting_shaped", "mechanical_crafting"):
        w = max(map(len, r["pattern"]))
        cells = [slot(key(r["key"][c]) if c != " " else None) for row in r["pattern"] for c in row.ljust(w)]
        left = f'<span class="grid" style="--w:{w}">{"".join(cells)}</span>'
        ins = collections.Counter(key(r["key"][c]) for row in r["pattern"] for c in row if c != " ")
    elif t == "crafting_shapeless":
        ins = collections.Counter(key(i) for i in r["ingredients"])
        left = '<span class="grid" style="--w:2">' + "".join(slot(key(i)) for i in r["ingredients"]) + ("<span class=slot></span>" if len(r["ingredients"]) == 3 else "") + "</span>"
    else:
        lst = r.get("ingredients") or r.get("inputs") or (r["pedestalItems"] + [r["reagent"]] if "reagent" in r else [r["ingredient"]])
        ins = collections.Counter(); mb = {}
        for i in lst:
            k = key(i); ins[k] += 1
            if "amount" in i: mb[k] = i["amount"]
        left = '<span class="row">' + "".join(slot(k, f"{mb[k]} mB" if k in mb else n, "mb" if k in mb else "") for k, n in ins.items()) + "</span>"
        if t == "chopping_board": left += '<span class="plus">+</span>' + slot("kaleidoscope_cookery:iron_kitchen_knife", "", "tool")
        if r.get("heat_requirement"): left += f'<span class="plus">+</span>{slot("create:blaze_burner", "", "tool")}'
    right = "".join(slot(o["id"], f'{o["amount"]} mB' if "amount" in o else o.get("count", 1), "out" + (" mb" if "amount" in o else "")) for o in outs)
    o = outs[0]
    n = o.get("count", 1)
    title = ("Honey" if o["id"] == "create:honey" else name(o["id"])) + (f" x{n}" if n > 1 else "")
    fluid = {i: v for i, v in (mb if t not in ("crafting_shaped", "mechanical_crafting", "crafting_shapeless") else {}).items()}
    need = ", ".join((f"{label(k)}, {fluid[k]} mB" if k in fluid else (f"{c} " if c > 1 else "") + label(k)) for k, c in ins.items())
    need = need.replace("Any ", "any "); need = need[0].upper() + need[1:]
    if t == "chopping_board": need += f", cut {r['cut_count']} times"
    many = [k for k in ins if k.startswith("#convergence:dyed/")]
    strip = ('<div class="strip" aria-hidden="true">' + "".join(pic(i) for i in TAGS[many[0]][1]) + "</div>") if many else ""
    if more: strip = '<div class="strip">' + "".join(pic(i) for i in more) + "</div>"
    note = note or NOTE.get(rid, "")
    text = e(f"{title} {need} {STATION[station][0] if station in STATION else ''} {note} {' '.join(map(name, more))}".lower())
    return (f'<article class="card" data-id="{e(rid)}" data-t="{text}"><div class="how">{left}<span class="arrow" aria-label="makes"></span><span class="row">{right}</span></div>'
            f'<h3>{e(title)}</h3><p class="need">{e(need)}</p>{strip}{f"<p class=note>{e(note)}</p>" if note else ""}'
            f'<label class="drop"><input type="checkbox"> Leave this one out</label></article>')


MODS = {"minecraft": "Minecraft", "natures_spirit": "Nature's Spirit", "terrain_slabs": "Terrain Slabs", "betterend": "BetterEnd", "betternether": "BetterNether", "ars_nouveau": "Ars Nouveau",
        "ec_ad": "Ec_ad", "undead_revamp2": "Undead Revamp", "create_thaumaturgy": "Create: Thaumaturgy", "cataclysm": "L_Ender's Cataclysm", "mynethersdelight": "My Nether's Delight",
        "farmers_spell": "Farmer's Spell", "framedblocks": "FramedBlocks", "wan_ancient_beasts": "Wan's Ancient Beasts", "immersiveengineering": "Immersive Engineering"}


def mod(ns): return MODS.get(ns, ns.replace("_", " ").title())


def one(k): return key(k[0] if isinstance(k, list) else k)


def tiles(folder, make, names=None):
    """Compact recipes, one box per mod. make(recipe) -> (inputs, outputs)."""
    box = collections.defaultdict(list)
    for f in sorted(glob.glob(f"{BD}/convergence/recipe/qol/{folder}/**/*.json", recursive=True)):
        ins, outs = make(json.load(open(f)))
        t = f"{name(outs[0][0])} {name(ins[0][0])} {mod(ins[0][0].split(':')[0])}"
        box[ins[0][0].split(":")[0]].append(
            f'<span class="mini" data-t="{e(t.lower())}">{"".join(slot(i, n) for i, n in ins)}<span class="arrow" aria-label="makes"></span>{"".join(slot(i, n) for i, n in outs)}'
            f'<span class="nm">{e(name(outs[0][0]))}</span></span>')
    return box


def boxes(sec, parts):
    out = []
    for ns, ms in sorted(parts.items(), key=lambda x: (x[0] != "minecraft", -len(x[1]))):
        out.append(f'<article class="card wide" data-id="{e(sec)}: all from {e(mod(ns))}" data-t=""><h3>{e(mod(ns))} <small>{len(ms)}</small></h3><div class="minis">{"".join(ms)}</div>'
                   '<label class="drop"><input type="checkbox"> Leave this group out</label></article>')
    return "".join(out), sum(map(len, parts.values()))


def equal_sections():
    """The recipes of 97d: slabs, woods, and things that take any chest, barrel and so on."""
    spec = importlib.util.spec_from_file_location("m97d", f"{HERE}/gen/modules/97d_any_block_any_wood.py"); M = importlib.util.module_from_spec(spec); spec.loader.exec_module(M)
    def rec(rid): return js("{}/recipe/{}".format(*rid.split(":", 1)))
    written = [r for r in json.load(open(f"{HERE}/build-data/recipes_written.json"))]
    ones = lambda r: r.get("ingredients") or [r.get("input") or r.get("ingredient")]
    wood_parts = lambda *f: {k: sum((x.get(k, []) for x in parts), []) for parts in [[tiles(*a) for a in f]] for k in set().union(*parts)}
    secs = []
    b, n = boxes("Slabs", tiles("slabs", lambda r: ([(r["key"]["#"]["item"], 2)], [(r["result"]["id"], 1)])))
    secs.append(("slabs", "Slabs to blocks", MC + "smooth_stone_slab", n, "Two slabs side by side in any crafting grid. One on top of the other still makes the chiseled block, pillar or mosaic where there is one. "
                 "Create's and most of Immersive Engineering's slabs could already do this. Undead Revamp's bostrox slabs got dearer so this is no free bostrox: "
                 "3 blocks now make 6 slabs, where 3 ingots made 3.", b))
    logs, woods = tagged("c:stripped_logs"), tagged("c:stripped_woods")
    c = "".join(card(f"casings/{o.split(':')[1]}", {"type": "create:item_application", "ingredients": [{"tag": "c:stripped_logs"}, {"item": m}], "results": [{"id": o}]}, "casings", logs + woods if k == 0 else (),
                     "Use the metal on a placed log. The pictures are the stripped logs and wood that did not work before and now do." if k == 0 else "The same new woods as Andesite Casing.")
                for k, (o, m) in enumerate((("create:andesite_casing", "create:andesite_alloy"), ("create:copper_casing", MC + "copper_ingot"), ("create:brass_casing", "create:brass_ingot"),
                                            ("alloyed:bronze_casing", "alloyed:bronze_ingot"), ("alloyed:steel_casing", "alloyed:steel_ingot"))))
    secs.append(("casings", "Casings from any wood", "create:andesite_casing", 5, f"{len(logs) + len(woods)} stripped logs and woods were missing from the list Create reads. Stripped cedar was one of them.", c))
    fur = [r for r, *_ in M.OAK_FOR_THE_REST if r in written] + [f"minecraft:oak_{f}" for f in list(M.FORMS) + ["hanging_sign"] if f"minecraft:oak_{f}" in written]
    c = ""
    for rid in fur:
        r = rec(rid)
        tag = next(k for k in map(one, r["key"].values() if "key" in r else r["ingredients"]) if "oak_for" in k)
        c += card(rid, r, "oak", TAGS[tag][1][1:], "Now also takes these woods, which have no version of their own.")
    secs.append(("oak", "Furniture from any wood", "kaleidoscope_cookery:chair_oak", len(fur), "Woods that a mod made no furniture for now make its oak version. You can mix them.", c))
    ids = [MC + x for x in list(M.OWN) + list(M.V) + list(M.V_SHAPELESS)]
    ids += [r for r in written if r not in ids for _, _, rx in M.SWAPS if re.fullmatch(rx, r)]
    boats, posts = [i for i in ids if i.endswith("_chest_boat")], [i for i in ids if i.endswith("_postbox")]
    c = ""
    for rid in ids:
        if rid in boats[1:] or rid in posts and "white" not in rid: continue
        same = boats if rid in boats else posts if rid in posts else []
        note = ("BetterEnd and BetterNether woods make their own version." + (" Until now the game could give you either one." if rid[10:] in ("chest", "crafting_table", "bookshelf") else "")) if rid[10:] in M.OWN else \
            f"The same for all {len(same)} below." if same else "The kind of block no longer matters."
        c += card(rid, rec(rid), "any", [rec(i)["result"]["id"] for i in same], note)
    secs.append(("any", "Any chest, barrel, table", MC + "barrel", len(ids), "These asked for one exact block: the oak chest, the plain barrel, cobblestone. Now any of its kind works.", c))
    def cut(r): return [(one(r["ingredients"]), 1)], [(o["id"], o.get("count", 1)) for o in r["results"]]
    b, n = boxes("Saw", wood_parts(*[(f"cutting/{f}", cut) for f in ["bark", "planks"] + [x for x in M.FORMS if x != "boat"]]))
    secs.append(("saw", "Saw, every wood", "create:mechanical_saw", n, "What the Mechanical Saw already did for vanilla logs: tree bark while stripping, 6 planks from a stripped log. Create covers the rest itself.", b))
    def mill(r): return [(one(r["input"]), 1)], [(r["result"]["id"], r["result"].get("count", 1))]
    b, n = boxes("Sawmill", wood_parts(*[(f"sawmill/{f}", mill) for f in ("logs", "slab", "stairs", "door")]))
    secs.append(("sawmill", "Sawmill, every wood", "immersiveengineering:sawblade", n, "Immersive Engineering's Sawmill knew vanilla woods only. Same yields: 6 planks a log, plus sawdust.", b))
    return secs


KEEP = [  # already in the pack before this change: input, n, station sprite, station, output, n
    (MC + "rotten_flesh", 1, "kaleidoscope_cookery:bamboo_tray", "Bamboo Tray, clear sky", MC + "leather", "1"),
    (MC + "magma_block", 1, "kaleidoscope_cookery:millstone", "Kaleidoscope Millstone", MC + "magma_cream", "3"),
    (MC + "sugar_cane", 1, "create:mechanical_press", "Mechanical Press", MC + "paper", "1"),
    (MC + "gravel", 1, "create:millstone", "Millstone", MC + "flint", "1"),
    (MC + "red_wool", 1, "create:encased_fan", "Fan and water", MC + "white_wool", "1"),
    (MC + "red_stained_glass", 1, "create:encased_fan", "Fan and water", MC + "glass", "1"),
    (MC + "amethyst_block", 1, "create:crushing_wheel", "Crushing Wheels (plus a Source Gem)", MC + "amethyst_shard", "2"),
    (MC + "iron_horse_armor", 1, "create:crushing_wheel", "Crushing Wheels", MC + "iron_ingot", "2 or 3"),
    (MC + "golden_horse_armor", 1, "create:crushing_wheel", "Crushing Wheels", MC + "gold_ingot", "2 or 4"),
]
A, P, C, N = "added", "pack", "changed", "left"
AZ = [("2 logs to 16 sticks", A, "Same."), ("8 logs to 4 chests", A, "Same."), ("Dyed glass to glass", C, "Bamboo Tray in the rain, or a fan."),
      ("Dyed wool to white wool", C, "Bamboo Tray in the rain, or a fan."), ("9 bones to 3 bone blocks", A, "Same."),
      ("4 brown mushrooms to a block", A, "Same."), ("4 red mushrooms to a block", A, "Same."), ("Mushroom stem", A, "Same."),
      ("3 string to a cobweb", C, "4 string and a slimeball."), ("Magma block to 4 magma cream", P, "Kaleidoscope's Millstone gives 3."),
      ("4 nether wart to a block", N, "The block stays at 9 wart."), ("Nether wart block to 4 wart", C, "Chopping Board, 5 wart."),
      ("4 mud and 1 wheat to 4 packed mud", C, "Mixer: 4 mud and 1 straw."), ("Sticky piston from honey", C, "Honeycomb by hand, liquid honey with a Spout."),
      ("Honeycomb block to 4 honeycomb", C, "Chopping Board, also 4."), ("1 honeycomb to 3 honey bottles", C, "3 honeycomb make 1 bottle's worth in a heated mixer."),
      ("Amethyst block to 4 shards", P, "Crushing Wheels or the Immersive Crusher."), ("Dripstone block to 4 pointed", C, "Stonecutter, also 4."),
      ("Dyed terracotta to terracotta", C, "Bamboo Tray in the rain, or a fan."), ("Mycelium", C, "3 dirt and 1 mushroom make 3."), ("Podzol", C, "3 dirt and 1 spruce sapling make 3."),
      ("Wool to 4 string", C, "Chopping Board 2, Deployer with shears 3."), ("Metal armor to 3 of its metal", C, "Only chainmail, in Crushing Wheels, as nuggets. This pack removed armor salvage by hand on purpose."),
      ("Horse armor to 1 of its metal", P, "Crushing Wheels give more."), ("Leather horse armor to 3 leather", C, "Chopping Board, also 3."),
      ("3 wheat to 3 bread", C, "Fits the 2x2 grid, but still makes 1. Three would make farming pointless."), ("3 gravel to 2 flint", C, "Makes 1. The Millstone gives 3 for the same gravel."),
      ("3 sugar cane to 1 paper", C, "Fits the 2x2 grid and keeps vanilla's 3 paper."), ("Rotten flesh to leather, furnace", P, "Bamboo Tray. New: a mixer with tree bark."),
      ("Raw copper block to copper block", A, "Same, 45 seconds."), ("Raw iron block to iron block", A, "Same, 45 seconds."), ("Raw gold block to gold block", A, "Same, 45 seconds. Six modded metals too."),
      ("Rotten flesh to leather, smoker", P, "Bamboo Tray."), ("Sapling to dead bush", C, "Bamboo Tray, clear sky."),
      ("Iron horse armor", C, "5 iron sheets and leather horse armor, not 2 ingots."), ("Golden horse armor", C, "5 golden sheets and leather horse armor."), ("Diamond horse armor", C, "Mechanical Crafter, 5 diamonds.")]
WORD = {A: "Added", P: "Already in the pack", C: "Added, adapted", N: "Left out"}

got = load()
total = sum(map(len, got.values()))
TAGS["#c:honey"] = ("Honey", ["create:honey_bucket"])
body, nav = [], []
for s, rs in got.items():
    if not rs: continue
    n, i, how = STATION[s]
    nav.append(f'<button type="button" data-s="{s}" aria-pressed="false">{pic(i)}{e(n)} <small>{len(rs)}</small></button>')
    body.append(f'<section data-s="{s}"><h2>{pic(i)}{e(n)}</h2>{f"<p>{e(how)}</p>" if how else ""}<div class="cards">{"".join(card(a, b, s) for a, b in rs)}</div></section>')
count1 = total
for s, n, i, k, how, inner in equal_sections():
    total += k
    nav.insert(0 if s == "slabs" else len([x for x in nav if "data-new" in x]), f'<button type="button" data-new data-s="{s}" aria-pressed="false">{pic(i)}{e(n)} <small>{k}</small></button>')
    body.insert(len([x for x in body if "data-new" in x]), f'<section data-new data-s="{s}"><h2>{pic(i)}{e(n)}</h2><p>{e(how)}</p><div class="cards">{inner}</div></section>')
keep = "".join(f'<li><span class="how">{slot(a, n)}<span class="arrow" aria-label="makes"></span>{slot(b, "", "out")}</span><span><b>{e(name(a))} to {e(q)} {e(name(b))}</b><br>{pic(si)} {e(sn)}</span></li>' for a, n, si, sn, b, q in KEEP)
az = "".join(f"<tr><td>{e(a)}</td><td><span class='tag {k}'>{WORD[k]}</span></td><td>{e(w)}</td></tr>" for a, k, w in AZ)
css_s = "".join(f".s{n}{{background-image:url(data:image/png;base64,{b})}}" for n, b in SPR.values())
page = f"""<!DOCTYPE html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Convergence QoL recipes</title><style>
:root{{color-scheme:light dark;--bg:#f3f3f0;--card:#fff;--ink:#23241f;--dim:#5f6158;--line:#d9d9d2;--slot:#c9c9c4;--slot2:#a9a9a3;--acc:#8a5a12;--accbg:#f6e8cd}}
@media(prefers-color-scheme:dark){{:root{{--bg:#191a17;--card:#23241f;--ink:#ecece4;--dim:#a9aa9f;--line:#3a3b34;--slot:#45463f;--slot2:#2c2d28;--acc:#e5b563;--accbg:#40331a}}}}
*{{box-sizing:border-box}}body{{margin:0;background:var(--bg);color:var(--ink);font:16px/1.5 system-ui,sans-serif}}main,header{{max-width:1180px;margin:auto;padding:0 20px}}
header{{padding-top:36px}}h1{{font-size:32px;line-height:1.15;margin:0 0 8px}}header p{{max-width:68ch;color:var(--dim);margin:0 0 12px}}
h2{{display:flex;align-items:center;gap:10px;font-size:22px;margin:44px 0 4px}}section>p{{color:var(--dim);max-width:68ch;margin:0 0 14px}}h3{{font-size:16px;margin:12px 0 0}}
.s{{display:inline-block;width:32px;height:32px;background-size:100% 100%;image-rendering:pixelated;vertical-align:middle;flex:none}}
.bar{{position:sticky;top:0;z-index:2;background:var(--bg);border-bottom:1px solid var(--line);padding:10px 0;margin-top:20px}}.bar>div{{max-width:1180px;margin:auto;padding:0 20px;display:flex;flex-wrap:wrap;gap:6px}}
input[type=search]{{font:inherit;color:inherit;background:var(--card);border:1px solid var(--line);border-radius:6px;padding:5px 10px;width:220px}}
button{{font:inherit;font-size:14px;color:inherit;background:var(--card);border:1px solid var(--line);border-radius:6px;padding:4px 9px;cursor:pointer;display:inline-flex;align-items:center;gap:6px}}button .s{{width:20px;height:20px}}button small{{color:var(--dim)}}
button[aria-pressed=true]{{background:var(--accbg);border-color:var(--acc)}}:focus-visible{{outline:2px solid var(--acc);outline-offset:2px}}
.cards{{display:grid;grid-template-columns:repeat(auto-fill,minmax(270px,1fr));gap:12px;margin-top:14px}}
.card{{background:var(--card);border:1px solid var(--line);border-radius:8px;padding:14px;display:flex;flex-direction:column}}.card p{{margin:2px 0 0;font-size:14px}}.need,.note{{color:var(--dim)}}.card .note{{margin-top:8px;color:var(--ink)}}
.card.no{{opacity:.55}}.how{{display:flex;align-items:center;gap:8px;min-height:88px}}.grid{{display:grid;grid-template-columns:repeat(var(--w),40px);gap:2px}}.row{{display:flex;gap:2px}}
.slot{{position:relative;width:40px;height:40px;background:var(--slot);box-shadow:inset 2px 2px 0 var(--slot2);display:grid;place-items:center;flex:none}}.slot.out{{width:48px;height:48px}}.slot.tool{{background:none;box-shadow:none}}
.slot b{{position:absolute;right:1px;bottom:-1px;font-size:14px;line-height:1.1;color:#fff;text-shadow:1px 1px 0 #000,-1px 0 0 #000,0 -1px 0 #000,1px 0 0 #000}}.slot.mb b{{font-size:10px;white-space:nowrap}}
.arrow{{width:22px;height:12px;background:var(--dim);clip-path:polygon(0 35%,55% 35%,55% 0,100% 50%,55% 100%,55% 65%,0 65%);flex:none}}.plus{{color:var(--dim)}}
.card.wide{{grid-column:1/-1}}.card.wide h3{{margin:0 0 10px}}h3 small{{color:var(--dim);font-weight:400}}.minis{{display:grid;grid-template-columns:repeat(auto-fill,minmax(250px,1fr));gap:8px 14px}}
.mini{{display:flex;align-items:center;gap:6px;font-size:13px;line-height:1.25;min-width:0}}.mini .arrow{{width:14px;height:9px}}.mini .slot{{width:36px;height:36px}}.nm{{min-width:0;overflow-wrap:anywhere}}
.strip{{margin-top:8px;display:flex;flex-wrap:wrap;gap:2px}}.strip .s{{width:20px;height:20px}}.drop{{margin-top:auto;padding-top:12px;font-size:13px;color:var(--dim);cursor:pointer}}
.keep{{list-style:none;padding:0;display:grid;grid-template-columns:repeat(auto-fill,minmax(330px,1fr));gap:4px 20px}}.keep li{{display:flex;gap:14px;align-items:center;font-size:14px}}.keep .how{{min-height:56px}}.keep li>span:last-child .s{{width:20px;height:20px}}
.wrap{{overflow-x:auto}}table{{border-collapse:collapse;width:100%;font-size:14px}}td,th{{text-align:left;padding:7px 12px 7px 0;border-bottom:1px solid var(--line);vertical-align:top}}.tag{{white-space:nowrap;color:var(--dim)}}.tag.added,.tag.changed{{color:var(--acc)}}
#pick{{position:sticky;bottom:0;background:var(--accbg);border-top:1px solid var(--acc);padding:10px 20px;display:flex;gap:14px;justify-content:center;align-items:center}}[hidden]{{display:none!important}}footer{{height:60px}}
{css_s}</style></head><body>
<header><h1>Convergence QoL recipes</h1><p>{total} recipes. {count1} follow Az's QoL Recipes on this pack's own stations; the rest turn two slabs of anything back into the block and let every wood do what oak does. By hand you never do better than vanilla prices; Create machines are faster and sometimes give more.</p>
<p>This is a proposal: nothing is in your game yet, and the recipes have not been tried in game. Tick what you don't want and copy the list back to Claude.</p></header>
<div class="bar"><div><input type="search" id="q" placeholder="Search items" aria-label="Search recipes">{"".join(nav)}</div></div>
<main><p id="none" hidden>No recipe matches.</p>{"".join(body)}
<section class="x"><h2>Already in the pack</h2><p>Found while checking, so not added a second time.</p><ul class="keep">{keep}</ul></section>
<section class="x"><h2>Az's list, line by line</h2><p>Every recipe on the mod's page and what happened to it here.</p><div class="wrap"><table><thead><tr><th>Az's recipe</th><th>Here</th><th>How</th></tr></thead><tbody>{az}</tbody></table></div></section></main>
<div id="pick" hidden><span id="n"></span><button type="button" id="copy">Copy list</button></div><footer></footer>
<script>
const $=s=>[...document.querySelectorAll(s)],q=document.getElementById('q'),pick=document.getElementById('pick');let on='';
function show(){{const t=q.value.trim().toLowerCase();let any=0;$('section[data-s]').forEach(s=>{{let k=0;s.querySelectorAll('.card').forEach(c=>{{let v=!on||on===s.dataset.s;const ms=c.querySelectorAll('.mini');if(ms.length){{let m=0;if(v)ms.forEach(x=>{{const y=!t||x.dataset.t.includes(t);x.hidden=!y;m+=y}});v=v&&m>0}}else v=v&&(!t||c.dataset.t.includes(t));c.hidden=!v;k+=v}});s.hidden=!k;any+=k}});
$('.x').forEach(x=>x.hidden=!!(on||t));document.getElementById('none').hidden=any>0}}
q.oninput=show;$('.bar button').forEach(b=>b.onclick=()=>{{on=on===b.dataset.s?'':b.dataset.s;$('.bar button').forEach(x=>x.setAttribute('aria-pressed',x.dataset.s===on));show()}});
const ids=()=>$('.card.no').map(c=>c.dataset.id);
function count(){{const n=ids().length;pick.hidden=!n;document.getElementById('n').textContent=n+(n===1?' entry':' entries')+' to leave out'}}
$('.drop input').forEach(i=>{{i.checked=false;i.onchange=()=>{{i.closest('.card').classList.toggle('no',i.checked);count()}}}});
document.getElementById('copy').onclick=async ev=>{{const t='Leave out these QoL recipes: '+ids().join(', '),b=ev.currentTarget;try{{await navigator.clipboard.writeText(t);b.textContent='Copied';setTimeout(()=>b.textContent='Copy list',1500)}}catch(_){{prompt('Copy this list',t)}}}};
</script></body></html>"""
open(OUT, "w", encoding="utf-8").write(page)
print(total, "recipes,", len(SPR), "sprites,", len(page) // 1024, "KB; unresolved:", {k: v for k, v in Q.UNRESOLVED.items() if k in SPR and not special(k)})
