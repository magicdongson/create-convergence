"""One of each metal after Oreganized and Create: Alloyed. Immersive Engineering's silver, lead and steel and Crafts &
Additions' electrum stay; Oreganized's ingots, nuggets, raw metal and ores and Alloyed's steel ingot, nugget, block and
sheet were copies, so they leave the c: tags and JEI, their ores stop generating, and every recipe that made them now
makes the pack's metal (or is gone when another mod already did the same job). Oreganized's silver, lead and electrum
blocks stay as decorative blocks, cut from the pack's storage blocks. Advanced Netherite's alloys are mixed or
arc-melted instead of crafted by hand."""
import glob, io, json, os, re, zipfile
REQUIRES = ["oreganized", "alloyed", "immersiveengineering", "createaddition", "create"]
O, IE, CA, AL = "oreganized:", "immersiveengineering:", "createaddition:", "alloyed:"

# copy -> (the pack's item, its c: tag)
SAME = {
    O + "silver_ingot": (IE + "ingot_silver", "c:ingots/silver"), O + "silver_nugget": (IE + "nugget_silver", "c:nuggets/silver"),
    O + "raw_silver": (IE + "raw_silver", "c:raw_materials/silver"), O + "raw_silver_block": (IE + "raw_block_silver", "c:storage_blocks/raw_silver"),
    O + "silver_ore": (IE + "ore_silver", "c:ores/silver"), O + "deepslate_silver_ore": (IE + "deepslate_ore_silver", "c:ores/silver"),
    O + "lead_ingot": (IE + "ingot_lead", "c:ingots/lead"), O + "lead_nugget": (IE + "nugget_lead", "c:nuggets/lead"),
    O + "raw_lead": (IE + "raw_lead", "c:raw_materials/lead"), O + "raw_lead_block": (IE + "raw_block_lead", "c:storage_blocks/raw_lead"),
    O + "lead_ore": (IE + "ore_lead", "c:ores/lead"), O + "deepslate_lead_ore": (IE + "deepslate_ore_lead", "c:ores/lead"),
    O + "electrum_ingot": (CA + "electrum_ingot", "c:ingots/electrum"), O + "electrum_nugget": (CA + "electrum_nugget", "c:nuggets/electrum"),
    AL + "steel_ingot": (IE + "ingot_steel", "c:ingots/steel"), AL + "steel_nugget": (IE + "nugget_steel", "c:nuggets/steel"),
    AL + "steel_block": (IE + "storage_steel", "c:storage_blocks/steel"), AL + "steel_sheet": (IE + "plate_steel", "c:plates/steel"),
}
# decorative blocks: out of the storage tags (so 9 ingots never pick them), cut from and back into the pack's blocks
DECOR = {O + "silver_block": (IE + "storage_silver", "c:storage_blocks/silver"), O + "lead_block": (IE + "storage_lead", "c:storage_blocks/lead"),
         O + "electrum_block": (CA + "electrum_block", "c:storage_blocks/electrum")}


def walk(o, fn, skip=("result", "results")):
    """Apply fn to every ingredient dict, not to results."""
    if isinstance(o, dict):
        n = fn(o)
        if n is not None:
            return n
        return {k: (v if k in skip else walk(v, fn, skip)) for k, v in o.items()}
    if isinstance(o, list):
        return [walk(v, fn, skip) for v in o]
    return o


def build(g):
    g.need(*[v[0] for v in SAME.values()], *[v[0] for v in DECOR.values()], *SAME, *DECOR)
    for item, (_, tag) in SAME.items():
        g.untag("item", tag, [item])
    for item, (_, tag) in DECOR.items():
        g.untag("item", tag, [item])
    g.untag("item", "c:storage_blocks", list(DECOR))
    # Alloyed's steel gear repairs with any steel: worldrules/mixin/AlloyedRepairMixin and AlloyedArmorRepairMixin
    g.tag("item", "c:hidden_from_recipe_viewers", sorted(SAME))
    g.write("convergence:merge/alloyed_steel_ingot", {"type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [g.I(AL + "steel_ingot")], "result": {"count": 1, "id": IE + "ingot_steel"}})

    # ---- Immersive Engineering's ores are the only silver and lead ores
    for f in ("add_silver_ores", "add_lead_ores", "savannah_ores"):
        g.file(f"data/oreganized/neoforge/biome_modifier/{f}.json", {"type": "neoforge:none"})

    # ---- recipes
    def as_tag(d):
        it = d.get("item") if isinstance(d.get("item"), str) else None
        if it in SAME:
            return {"tag": SAME[it][1]}
        return None

    def mentions(r, ids):
        s = json.dumps({k: v for k, v in r.items() if k not in ("result", "results")})
        return any(f'"{i}"' in s for i in ids)

    def result_ids(r):
        res = r.get("result") or r.get("results") or []
        res = res if isinstance(res, list) else [res]
        ids = []
        for x in res:
            x = x.get("item", x) if isinstance(x, dict) and isinstance(x.get("item"), dict) else x
            if isinstance(x, dict):
                ids.append(x.get("id") or x.get("item"))
        return ids

    copies = set(SAME) | set(DECOR)
    for rid in sorted(g.orig_index):
        if not (rid.startswith(O) or rid.startswith(AL)) or rid in g.written:
            continue
        r = g.orig(rid)
        if any(c.get("type") == "neoforge:mod_loaded" and c.get("modid") not in g.loaded for c in r.get("neoforge:conditions", [])):
            if mentions(r, SAME):
                g.disable(rid)  # for a mod this pack does not have, and it named a copy
            continue
        outs = result_ids(r)
        if any(o in SAME for o in outs) or (any(o in DECOR for o in outs) and mentions(r, SAME)):
            hand = r.get("type") in ("minecraft:crafting_shaped", "minecraft:crafting_shapeless", "create:mixing", "create:pressing", "create:compacting")
            if mentions(r, copies) or hand:
                g.disable(rid)  # ore/raw/nugget/block steps of the copy, or a job another mod already does
                continue
            # gear melted back, glance crushed, the Alloy Forge: they now give the pack's metal
            s = json.dumps(r)
            for old, (new, _) in SAME.items():
                s = s.replace(f'"{old}"', f'"{new}"')
            g.write(rid, json.loads(s))
            continue
        if mentions(r, SAME):
            g.write(rid, walk(r, as_tag))
    if AL + "mixing/steel_ingot" not in g.written:
        g.disable(AL + "mixing/steel_ingot")  # steel comes out of the blast furnace, the arc furnace or the Alloy Forge
    for metal in ("silver", "lead"):  # Create's compat: crushed ore makes Immersive Engineering's metal
        for rid in (f"create:smelting/{metal}_ingot_compat_oreganized", f"create:blasting/{metal}_ingot_compat_oreganized", f"create:splashing/oreganized/crushed_raw_{metal}"):
            if g.exists(rid):
                g.disable(rid)
    if g.exists("create_wt:filling/ingots/steel_alloyed"):
        g.disable("create_wt:filling/ingots/steel_alloyed")
    for block, (pack, _) in DECOR.items():
        name = block.split(":")[1]
        g.write(f"convergence:stonecutting/{name}", {"type": "minecraft:stonecutting", "ingredient": g.I(pack), "result": g.res(block)})
        g.write(f"convergence:stonecutting/{name}_back", {"type": "minecraft:stonecutting", "ingredient": g.I(block), "result": g.res(pack)})

    # ---- loot that handed out the copies (antique piles, glance, thermometers, ore blocks)
    for jar in glob.glob(os.path.join(g.mods_dir, "Oreganized*.jar")):
        outer = zipfile.ZipFile(jar)
        for inner in outer.namelist():
            if not inner.endswith(".jar"):
                continue
            z = zipfile.ZipFile(io.BytesIO(outer.read(inner)))
            for n in z.namelist():
                if not re.match(r"data/oreganized/(loot_modifiers|loot_table)/.+\.json$", n):
                    continue
                s = z.read(n).decode("utf-8")
                t = s
                for old, (new, _) in SAME.items():
                    t = t.replace(f'"{old}"', f'"{new}"')
                if t != s:
                    g.file(n, json.loads(t))

    # ---- Advanced Netherite: each alloy is netherite plus four parts, in a superheated mixer or an arc furnace.
    # From gold on, one of the four is a metal of the age the gear belongs to: its armor and swords beat those of the age before
    if g.has("advancednetherite"):
        AN = "advancednetherite:"
        for tier, add_mix, add_arc, late in (("iron", "#c:plates/iron", "#c:ingots/iron", None), ("gold", "#c:plates/gold", "#c:ingots/gold", "irons_spellbooks:mithril_ingot"),
                                             ("emerald", "#c:gems/emerald", "#c:gems/emerald", "occultism:iesnium_ingot"), ("diamond", "#c:gems/diamond", "#c:gems/diamond", "upfall:nimbusite_ingot")):
            out, base = f"{AN}netherite_{tier}_ingot", f"#{AN}ingot/upgrade_to_netherite_{tier}"
            g.need(out, *([late] if late else []))
            n, extra = (3, [g.I(late)]) if late else (4, [])
            g.disable(f"{AN}netherite_{tier}_ingot")
            g.write(f"convergence:mixing/netherite_{tier}_ingot", {"type": "create:mixing", "heat_requirement": "superheated",
                    "ingredients": [g.I(base)] + [g.I(add_mix)] * n + extra, "results": [g.res(out)]})
            g.write(f"convergence:arc_furnace/netherite_{tier}_ingot", {"type": IE + "arc_furnace", "input": g.I(base),
                    "additives": [{"basePredicate": g.I(add_arc), "count": n}] + extra, "results": [{"id": out}], "time": 400, "energy": 409600})
