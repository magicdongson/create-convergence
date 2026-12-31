"""Two slabs of anything go back to their block, and every wood works wherever some wood does.
Everything is worked out from the recipes and tags in the mod jars, so a new wood or stone mod joins by itself.
Left alone on purpose: recipes about one particular wood (its own planks, doors and boats, occult rituals, the
crimson cane, the bamboo steamer), dyeing recipes, and fire (Nether and silverwood logs still make no charcoal).
Runs after 97c and before 98_dedupe."""
import io, json, os, re, zipfile
REQUIRES = ["create", "immersiveengineering", "farmersdelight", "kaleidoscope_cookery"]
MC, IE = "minecraft:", "immersiveengineering:"
VANILLA = "oak spruce birch jungle acacia dark_oak mangrove cherry crimson warped bamboo".split()
VANILLA_SLABS = """stone smooth_stone cobblestone mossy_cobblestone stone_brick mossy_stone_brick granite polished_granite diorite
polished_diorite andesite polished_andesite cobbled_deepslate polished_deepslate deepslate_brick deepslate_tile tuff polished_tuff
tuff_brick brick mud_brick sandstone smooth_sandstone cut_sandstone red_sandstone smooth_red_sandstone cut_red_sandstone prismarine
prismarine_brick dark_prismarine nether_brick red_nether_brick blackstone polished_blackstone polished_blackstone_brick
end_stone_brick purpur quartz smooth_quartz cut_copper exposed_cut_copper weathered_cut_copper oxidized_cut_copper waxed_cut_copper
waxed_exposed_cut_copper waxed_weathered_cut_copper waxed_oxidized_cut_copper bamboo_mosaic""".split()
# slabs whose block cannot be read from a recipe. The terrain_ ones are Terrain Slabs' surface pieces
SLAB_OF = {"alloyed:waxed_cut_bronze_slab": "alloyed:waxed_cut_bronze", "betterend:end_stone_slab": MC + "end_stone",
           "betternether:basalt_slab": MC + "basalt", "betterend:terminite_slab": "betterend:terminite_block",
           "betterend:thallasium_slab": "betterend:thallasium_block", "betternether:netherrack_slab": MC + "netherrack",
           "undead_revamp2:bostroxslabs": "undead_revamp2:blockofbostrox", "undead_revamp2:cobbledbostroxslab": "undead_revamp2:bostrokestone"}
SLAB_OF |= {f"terrain_slabs:terrain_{s}_slab": MC + s for s in """andesite blackstone cobbled_deepslate cobblestone diorite granite
            mossy_cobblestone prismarine red_sandstone sandstone stone tuff""".split()}

# vanilla recipes that name one wooden thing (or one furnace, one cobblestone) where any would do
V = {
    "lectern": ("redstone", ["SSS", " B ", " S "], {"S": "#minecraft:wooden_slabs", "B": "#c:bookshelves"}, 1),
    "shulker_box": ("misc", ["-", "#", "-"], {"-": MC + "shulker_shell", "#": "#convergence:any/chest"}, 1),
    "hopper": ("redstone", ["I I", "ICI", " I "], {"I": MC + "iron_ingot", "C": "#convergence:any/chest"}, 1),
    "crafter": ("redstone", ["###", "#C#", "RDR"], {"#": MC + "iron_ingot", "C": "#c:player_workstations/crafting_tables",
                                                    "D": MC + "dropper", "R": MC + "redstone"}, 1),
    "blast_furnace": ("misc", ["III", "IXI", "###"], {"#": MC + "smooth_stone", "I": MC + "iron_ingot", "X": "#c:player_workstations/furnaces"}, 1),
    "smoker": ("misc", [" # ", "#X#", " # "], {"#": "#minecraft:logs", "X": "#c:player_workstations/furnaces"}, 1),
    "piston": ("redstone", ["TTT", "#X#", "#R#"], {"T": "#minecraft:planks", "#": "#minecraft:stone_crafting_materials",
                                                   "X": MC + "iron_ingot", "R": MC + "redstone"}, 1),
    "dispenser": ("redstone", ["###", "#X#", "#R#"], {"#": "#minecraft:stone_crafting_materials", "X": MC + "bow", "R": MC + "redstone"}, 1),
    "dropper": ("redstone", ["###", "# #", "#R#"], {"#": "#minecraft:stone_crafting_materials", "R": MC + "redstone"}, 1),
    "lever": ("redstone", ["X", "#"], {"X": MC + "stick", "#": "#minecraft:stone_crafting_materials"}, 1),
    "observer": ("redstone", ["###", "RRQ", "###"], {"#": "#minecraft:stone_crafting_materials", "Q": MC + "quartz", "R": MC + "redstone"}, 1),
}
V_SHAPELESS = {"trapped_chest": ("redstone", ["#convergence:any/chest", MC + "tripwire_hook"]),
               "furnace_minecart": ("misc", ["#c:player_workstations/furnaces", MC + "minecart"])}
# vanilla furniture that BetterEnd and BetterNether also make from each of their woods, in the same shape. One slot (A) refuses the
# woods with a version of their own, so eight dragon tree planks always give the dragon tree chest and a mix still gives a plain one
OWN = {
    "chest": ("misc", ["###", "# #", "#A#"], "planks", {"#": "#minecraft:planks"}),
    "crafting_table": ("misc", ["##", "#A"], "planks", {"#": "#minecraft:planks"}),
    "bookshelf": ("building", ["###", "XXX", "#A#"], "planks", {"#": "#minecraft:planks", "X": MC + "book"}),
    "barrel": ("misc", ["PSP", "P P", "PAP"], "slab", {"P": "#minecraft:planks", "S": "#minecraft:wooden_slabs"}),
    "composter": ("misc", ["# #", "# #", "#A#"], "slab", {"#": "#minecraft:wooden_slabs"}),
    "chiseled_bookshelf": ("building", ["###", "XAX", "###"], "slab", {"#": "#minecraft:planks", "X": "#minecraft:wooden_slabs"}),
}
# another mod's recipes with the same problem: item -> what to accept, and which recipes (the rest name it on purpose)
SWAPS = [
    (MC + "chest", "convergence:any/chest", r"ars_nouveau:mimic_scroll|kaleidoscope_cookery:fruit_basket|\w+:\w+_chest_boat"),
    (MC + "crafting_table", "c:player_workstations/crafting_tables", r"immersiveengineering:crafting/craftingtable|ars_nouveau:(glyph_craft|wixie_charm)|"
     r"brassterminal:crafting_terminal|create:crafting/(appliances/crafting_blueprint|kinetics/mechanical_crafter)"),
    (MC + "barrel", "c:barrels/wooden", r"create:crafting/logistics/\w+_postbox|create_dragons_plus:crafting/fragile_fluid_tank|"
     r"simulated:velocity_sensor|kaleidoscope_cookery:kitchen_shelf"),
    (MC + "composter", "convergence:any/composter", r"kaleidoscope_cookery:trash_can"),
    (MC + "furnace", "c:player_workstations/furnaces", r"alloyed:crafting/forge|firebox:firebox|upfall:exhaust_vent"),
    (MC + "cobblestone", "minecraft:stone_crafting_materials", r"create:crafting/logistics/redstone_contact"),
    (MC + "white_wool", "minecraft:wool", r"aeronauticswinds:(climate_sensor|windcatcher_canvas)"),
    (MC + "oak_planks", "minecraft:planks", r"kaleidoscope_chinesefood:bowl_stack|undead_revamp2:beeboxhorm"),
]
# furniture made in a few woods only: the oak one takes every wood that has none of its own.
# recipe, siblings (recipes by id), the forms it uses
OAK_FOR_THE_REST = [
    ("kaleidoscope_cookery:chair_oak", r"kaleidoscope_cookery:chair_\w+", ("fence", "slab")),
    ("kaleidoscope_cookery:table_oak", r"kaleidoscope_cookery:table_\w+", ("fence", "slab")),
    ("kaleidoscope_cookery:cook_stool_oak", r"kaleidoscope_cookery:cook_stool_\w+", ("planks",)),
    ("kaleidoscope_cookery:eight_immortals_table", r"\w+:stripped_bamboo_eight_immortals_table", ("fence", "planks")),
    ("kaleidoscope_cookery:long_bench", r"\w+:stripped_bamboo_\w*bench", ("fence", "planks")),
    ("farmersdelight:oak_cabinet", r"\w+:[\w/]*_cabinet", ("slab", "trapdoor")),
    ("backpacked:oak_backpack_shelf", r"backpacked:\w+_backpack_shelf", ("slab",)),
    ("create:oak_window", r"\w+:(\w+/)*\w+_window", ("planks",)),
    ("betternether:oak_chair", r"\w+:\w+_chair", ("slab",)),
    ("betternether:oak_taburet", r"\w+:\w+_taburet", ("slab",)),
    ("betternether:oak_bar_stool", r"\w+:\w+_bar_stool", ("slab",)),
]
# vanilla shapes for a wood that lacks the piece: again the oak one
FORMS = {
    "door": (r"(?<!trap)door", ["##", "##", "##"], 3, "redstone", "wooden_door"), "trapdoor": (r"trapdoor", ["###", "###"], 2, "redstone", "wooden_trapdoor"),
    "fence": (r"fence(?!_gate)", ["#S#", "#S#"], 3, "misc", "wooden_fence"), "fence_gate": (r"gate", ["S#S", "S#S"], 1, "redstone", "wooden_fence_gate"),
    "button": (r"button", ["#"], 1, "redstone", "wooden_button"), "pressure_plate": (r"pressure_plate|_plate$", ["##"], 1, "redstone", "wooden_pressure_plate"),
    "sign": (r"(?<!hanging_)sign", ["###", "###", " S "], 3, "misc", "wooden_sign"), "boat": (r"boat|raft", ["# #", "###"], 1, "misc", "boat"),
    "slab": (r"slab", ["###"], 6, "building", "wooden_slab"), "stairs": (r"stair", ["#  ", "## ", "###"], 4, "building", "wooden_stairs"),
}
WOOD_TAGS = {"slab": "wooden_slabs", "stairs": "wooden_stairs", "door": "wooden_doors", "trapdoor": "wooden_trapdoors", "fence": "wooden_fences",
             "fence_gate": "fence_gates", "button": "wooden_buttons", "pressure_plate": "wooden_pressure_plates", "sign": "signs"}


def item_tags(mods_dir):
    tags, gone = {}, {}

    def scan(z):
        for n in z.namelist():
            m = re.match(r"data/([^/]+)/tags/item/(.+)\.json$", n)
            if n.endswith(".jar"):
                try:
                    scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
                except zipfile.BadZipFile:
                    pass
            elif m:
                try:
                    d = json.loads(z.read(n).decode("utf-8-sig"), strict=False)
                except ValueError:
                    continue
                for field, store in (("values", tags), ("remove", gone)):
                    store.setdefault(f"{m[1]}:{m[2]}", set()).update(v if isinstance(v, str) else v["id"] for v in d.get(field, []))

    for f in sorted(os.listdir(mods_dir)):
        if f.endswith(".jar") and not f.startswith("convergence"):
            scan(zipfile.ZipFile(os.path.join(mods_dir, f)))
    return tags, gone


def build(g):
    I = g.I
    tags, gone = item_tags(g.mods_dir)
    for (kind, tid), values in getattr(g, "tags", {}).items():
        if kind == "item":
            tags.setdefault(tid, set()).update(values)
    tags.setdefault("minecraft:logs", set()).add("#minecraft:logs_that_burn")
    tags.setdefault("minecraft:planks", set()).update(f"{MC}{w}_planks" for w in VANILLA)

    def members(tid, seen=()):
        out = set()
        for v in tags.get(tid, ()):
            if v.startswith("#"):
                out |= members(v[1:], seen + (tid,)) if v[1:] not in seen else set()
            else:
                out.add(v)
        return out - gone.get(tid, set())

    def items(ing):
        if isinstance(ing, list):
            return set().union(*map(items, ing)) if ing else set()
        if "tag" in ing:
            return members(ing["tag"])
        return {ing["item"]} if "item" in ing else set()

    def real(i):
        return i.startswith(MC) or i in g.items and g.has(i.split(":")[0])  # some mods ship pieces of mods that are not here

    def cur(rid):
        return g.written[rid] if rid in g.written else g.orig(rid)

    def put(rid, obj):
        if rid in g.written:
            g.written[rid] = obj
            g.file("data/{}/recipe/{}.json".format(*rid.split(":", 1)), obj)
        else:
            g.write(rid, obj)

    def result(r):
        x = r.get("result")
        return (x.get("id") or x.get("item"), x.get("count", 1)) if isinstance(x, dict) else (None, 0)

    live = {}
    for rid in sorted(set(g.orig_index) | set(g.written)):
        r = cur(rid)
        if r and r.get("type"):
            live[rid] = r

    def add(kind, name, obj):
        g.write(f"convergence:qol/{kind}/{name}", obj)

    def flat(i):
        return i.replace("minecraft:", "").replace(":", "/")

    # ================================================================ slabs
    # Undead Revamp sells slabs by the ingot, eight or six to a block: two could not give the block back. Same trade as every other slab now
    UR = "undead_revamp2:"
    if g.has("undead_revamp2"):
        for rid, block, slab in (("bostroxslab", "blockofbostrox", "bostroxslabs"), ("cobbledbostrocslab", "bostrokestone", "cobbledbostroxslab")):
            put(UR + rid, g.shaped(["###"], {"#": UR + block}, UR + slab, 6))
            live[UR + rid] = cur(UR + rid)
        for rid in ("bostroxcutslab", "cobbledbostroxslabcut"):
            r = g.orig(UR + rid)
            r["result"]["count"] = 2
            put(UR + rid, r)
    block_of = {f"{MC}{w}_slab": f"{MC}{w}_planks" for w in VANILLA}
    for s in VANILLA_SLABS:
        block_of[f"{MC}{s}_slab"] = MC + {"purpur": "purpur_block", "quartz": "quartz_block"}.get(
            s, s + "s" if s.endswith(("brick", "tile")) else s)
    back, cut = set(), {}
    for rid, r in live.items():
        out, n = result(r)
        if r["type"] == "minecraft:crafting_shaped":
            cells = "".join(r["pattern"]).replace(" ", "")
            if len(r["key"]) != 1 or len(set(cells)) != 1:
                continue
            src = items(next(iter(r["key"].values())))
            if len(cells) == 3 and n == 6 and out and "slab" in out and 1 in (len(r["pattern"]), max(map(len, r["pattern"]))) and len(src) == 1:
                block_of.setdefault(out, src.pop())
            elif len(cells) == 2:
                back |= {(s, out) for s in src}
        elif r["type"] == "minecraft:crafting_shapeless" and len(r["ingredients"]) == 2 and r["ingredients"][0] == r["ingredients"][1]:
            back |= {(s, out) for s in items(r["ingredients"][0])}
        elif r["type"] == "minecraft:stonecutting" and out and out.endswith("_slab") and n == 2:
            stem = out[:-5]
            for b in (stem, stem + "s"):
                if b in items(r["ingredient"]):
                    cut[out] = b
    for more in (cut, SLAB_OF):
        for s, b in more.items():
            block_of.setdefault(s, b)
    for s in g.items:  # slabs without any recipe: the block of the same name
        for b in (s[:-5], s[:-5] + "s"):
            if s.endswith("_slab") and b in g.items:
                block_of.setdefault(s, b)
    # what is out of the item list has a kept item in its place, or no source at all: no recipe of ours brings it back
    hidden = set(json.load(open(os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "hidden_items.json"), encoding="utf-8")))
    for s, b in sorted(block_of.items()):
        if (s, b) in back or s in hidden or b in hidden or not real(s) or not real(b) or s.startswith("framedblocks:") and s != "framedblocks:framed_slab":
            continue
        # side by side: one on top of the other already makes the chiseled block, pillar or mosaic
        add("slabs", flat(s), g.shaped(["##"], {"#": s}, b))

    # ================================================================ woods
    planks = {p for p in members("minecraft:planks") | {"betternether:nether_reed_planks"} if real(p) and not p.startswith(IE)}
    logs, per_log = {p: set() for p in planks}, {}
    for w in VANILLA:
        log, wood = ("stem", "hyphae") if w in ("crimson", "warped") else ("log", "wood")
        logs[f"{MC}{w}_planks"] = {f"{MC}{a}{w}_{b}" for a in ("", "stripped_") for b in (log, wood)} if w != "bamboo" else {MC + "bamboo_block", MC + "stripped_bamboo_block"}
        per_log[f"{MC}{w}_planks"] = 2 if w == "bamboo" else 4
    made = {p: {} for p in planks}  # planks -> form -> this wood's own piece
    only = {next(iter(m)): t for t in tags for m in [members(t)] if len(m) == 1 and next(iter(m)) in planks}
    for rid, r in live.items():
        out, n = result(r)
        if not out:
            continue
        if out in planks and r["type"] == "minecraft:crafting_shapeless" and len(r["ingredients"]) == 1 and n >= 2:
            logs[out] |= {i for i in items(r["ingredients"][0]) if real(i)}
            per_log[out] = max(n, per_log.get(out, 0))
        if r["type"] in ("minecraft:crafting_shaped", "minecraft:crafting_shapeless") and real(out):
            ings = list(r["key"].values()) if "key" in r else r["ingredients"]
            for ing in ings:
                p = items(ing)
                if len(p) == 1 and next(iter(p)) in planks and all(i == ing or items(i) & {MC + "stick"} for i in ings):
                    for f, (rx, *_) in FORMS.items():
                        if re.search(rx, out.split(":")[1]):
                            made[next(iter(p))].setdefault(f, out)
    for w in VANILLA:
        made[f"{MC}{w}_planks"] = {f: f"{MC}{w}_{f}" for f in FORMS if f != "boat"} | {"boat": "-"}  # no crimson, warped boats: vanilla means it
    made[MC + "oak_planks"]["boat"] = MC + "oak_boat"
    for p in planks:
        made[p]["planks"] = p

    def stripped(i):
        return "stripped" in i

    def is_wood(i):  # bark on every side
        return bool(re.search(r"(_wood|_hyphae|_bark)$|^\w+:(stripped_)?(greatwood|silverwood|rootwood)$", i))

    # ---- tags: Create's casings (andesite, brass, copper, bronze, steel) take c:stripped_logs and c:stripped_woods
    everything = set().union(*logs.values()) | {i for i in g.items if re.search(r"^natures_spirit:stripped_\w+_bundle$|^betternether:gloomwood_transition_stripped_log$", i)}
    for kind, want in (("c:stripped_logs", False), ("c:stripped_woods", True)):
        g.tag("item", kind, sorted(i for i in everything if stripped(i) and is_wood(i) == want and not i.startswith(MC) and i not in members(kind)))
    g.tag("item", "minecraft:planks", ["betternether:nether_reed_planks"])
    g.tag("item", "minecraft:logs", sorted(i for p, l in logs.items() if per_log.get(p) == 4 for i in l if not i.startswith(MC) and i not in members("minecraft:logs")))
    for f, t in WOOD_TAGS.items():
        have = members("minecraft:" + t)
        missing = sorted(o[f] for o in made.values() if f in o and not o[f].startswith(MC) and o[f] not in have)
        if missing:
            g.tag("item", "minecraft:" + t, missing)
            if f in ("slab", "stairs"):
                g.tag("block", "minecraft:" + t, missing)
    g.tag("item", "convergence:any/chest", [MC + "chest"] + sorted(members("c:chests/wooden") - {MC + "chest", MC + "trapped_chest"}))
    for word, t in (("crafting_table", "c:player_workstations/crafting_tables"), ("composter", "convergence:any/composter"), ("furnace", "c:player_workstations/furnaces")):
        g.tag("item", t, [MC + word] + sorted(i for i in g.items if re.match(rf"better(end|nether):\w+_{word}$", i)))

    # ---- recipes that name one of many equals
    for name, (cat, pattern, key, n) in V.items():
        put(MC + name, g.shaped(pattern, key, MC + name, n) | {"category": cat})
    for name, (cat, pattern, form, key) in OWN.items():
        own = set()
        for r in live.values():
            out, _ = result(r)
            if r["type"] == "minecraft:crafting_shaped" and out and re.fullmatch(rf"\w+:(?!\w*chiseled)\w+_{name}" if name == "bookshelf" else rf"\w+:\w+_{name}", out):
                own |= set().union(*(m for m in map(items, r["key"].values()) if len(m) == 1))
        every = members("minecraft:planks") | {"betternether:nether_reed_planks"} if form == "planks" else \
            members("minecraft:wooden_slabs") | {m["slab"] for m in made.values() if "slab" in m} | {IE + "slab_treated_wood_" + k for k in ("horizontal", "packaged", "vertical")}
        tag = "convergence:no_version_of_its_own/" + name
        g.tag("item", tag, sorted(i for i in every if real(i) and i not in own))
        put(MC + name, g.shaped(pattern, key | {"A": "#" + tag}, MC + name) | {"category": cat})
    for name, (cat, ings) in V_SHAPELESS.items():
        put(MC + name, {"type": "minecraft:crafting_shapeless", "category": cat, "ingredients": [I(i) for i in ings], "result": {"id": MC + name, "count": 1}})

    def swap(x, item, tag):
        if isinstance(x, list):
            return [swap(i, item, tag) for i in x]
        if x == {"item": item}:
            return {"tag": tag}
        return {k: v if k in ("result", "results") else swap(v, item, tag) for k, v in x.items()} if isinstance(x, dict) else x

    for item, tag, rx in SWAPS:
        for rid, r in live.items():
            if re.fullmatch(rx, rid) and swap(r, item, tag) != r:
                put(rid, swap(r, item, tag))

    # ---- furniture and vanilla pieces for woods that have none of their own: the oak one
    for rid, siblings, forms in OAK_FOR_THE_REST:
        if rid not in live:
            continue
        used = set()
        for other, r in live.items():
            if other != rid and re.fullmatch(siblings, other) and r["type"] == "minecraft:crafting_shaped":
                used |= set().union(*(items(i) for i in r["key"].values()))
        r = live[rid]
        for f in forms:
            pool = [m[f] for m in made.values() if f in m]
            own = {p for p, m in made.items() if used & {m.get(x) for x in forms}}
            pool = sorted(m[f] for p, m in made.items() if f in m and p not in own and m[f] != f"{MC}oak_{f}")
            tag = f"convergence:oak_for/{rid.split(':')[1]}/{f}"
            g.tag("item", tag, [f"{MC}oak_{f}"] + pool)
            r = swap(r, f"{MC}oak_{f}", tag)
        put(rid, r)
    for f, (_, pattern, n, cat, group) in FORMS.items():
        rest = sorted(p for p, m in made.items() if f not in m)
        if rest:
            g.tag("item", f"convergence:oak_for/{f}", [MC + "oak_planks"] + rest)
            key = {"#": f"#convergence:oak_for/{f}"} | ({"S": MC + "stick"} if "S" in "".join(pattern) else {})
            put(f"{MC}oak_{f}", g.shaped(pattern, key, f"{MC}oak_{f}", n) | {"category": cat, "group": group})

    hung = set().union(*(items(i) for r in live.values() if r["type"] == "minecraft:crafting_shaped" and "hanging_sign" in (result(r)[0] or "") for i in r["key"].values()))
    bald = sorted(i for p, l in logs.items() if per_log.get(p) == 4 and not hung & l for i in l if stripped(i) and not is_wood(i) and not i.startswith(MC))
    g.tag("item", "convergence:oak_for/hanging_sign", [MC + "stripped_oak_log"] + bald)
    put(MC + "oak_hanging_sign", g.shaped(["X X", "###", "###"], {"#": "#convergence:oak_for/hanging_sign", "X": MC + "chain"}, MC + "oak_hanging_sign", 6) | {"group": "hanging_sign"})

    # ---- machines: Create's saw and Immersive Engineering's sawmill
    sawn, milled = set(), set()
    for r in live.values():
        if r["type"] == "create:cutting":
            sawn |= items(r["ingredients"][0])
        elif r["type"] == IE + "sawmill":
            milled |= items(r["input"])
    a = re.compile(r"stripped_(\w*)(_log|_wood|_stem|_hyphae|_block|(?<!_)wood)$")
    b = re.compile(r"(\w*)(_log|_wood|_stem|_hyphae|_block|(?<!_)wood)(\w*)_stripped(\w*)")

    def create_knows(i, p):
        """Create writes saw recipes itself at start-up for stripped wood whose name it can read (RuntimeDataGenerator)."""
        ns, path = i.split(":")
        m = a.search(path) or b.search(path)
        return bool(m) and f"{ns}:{m[1]}{'wood' if m[2] == 'wood' else ''}_planks" == p or "blue_archwood" in path

    def bare(i, family):
        """The stripped version of a log."""
        ns, path = i.split(":")
        for c in (f"stripped_{path}", re.sub(r"_(log|bark|wood)$", r"_stripped_\1", path)):
            if c != path and f"{ns}:{c}" in family:
                return f"{ns}:{c}"
        return None

    def cutting(name, i, results):
        add("cutting", name, {"type": "create:cutting", "ingredients": [I(i)], "processing_time": 50, "results": results})

    def sawmill(name, template, swaps):
        r = g.orig(IE + "sawmill/" + template)
        r = json.loads(re.sub(r'"(minecraft:[a-z_]+)"', lambda m: json.dumps(swaps.get(m[1], m[1])), json.dumps(r)))
        add("sawmill", name, r)

    for p in sorted(planks):
        n = per_log.get(p, 0)
        if p.startswith(MC) or n < 2:
            continue
        family = {i for i in logs[p] if "molten" not in i}
        for i in sorted(family):
            s = bare(i, family)
            if n == 4 and i not in sawn:
                if stripped(i):
                    if not create_knows(i, p):
                        cutting("planks/" + flat(i), i, [g.res(p, 6)])
                elif s:
                    cutting("bark/" + flat(i), i, [g.res(s), g.res("farmersdelight:tree_bark")])
                elif not i.endswith("_stem"):
                    cutting("planks/" + flat(i), i, [g.res(p, 6)])
            if i in milled:
                continue
            wood = "oak" if n == 4 else "bamboo"
            log = MC + ("oak_log" if n == 4 else "bamboo_block")
            bald = MC + ("stripped_oak_log" if n == 4 else "stripped_bamboo_block")
            if s:
                sawmill("logs/" + flat(i), wood + "_log", {log: i, bald: s, f"{MC}{wood}_planks": p})
            else:
                r = g.orig(f"{IE}sawmill/stripped_{wood}_log")
                r["input"], r["result"]["id"] = I(i), p
                add("sawmill", "logs/" + flat(i), r)
        for f in ("slab", "stairs", "door"):
            piece = made[p].get(f)
            if piece and (p if f == "slab" else piece) not in milled:
                sawmill(f"{f}/{flat(p)}", "oak_" + f, {f"{MC}oak_{f}": piece, MC + "oak_planks": p})
    # Create cuts planks into pieces only for planks it can name; these it cannot
    for p in sorted(planks):
        ns, path = p.split(":")
        if per_log.get(p) == 4 and not any(create_knows(i, p) for i in logs[p]) and ns not in ("betterend", "betternether", "minecraft"):
            for f, piece in sorted(made[p].items()):
                if f not in ("planks", "boat"):
                    cutting(f"{f}/{flat(p)}", p, [g.res(piece, 2 if f == "slab" else 1)])
