"""The last metals that existed twice (85b_metals and 94_gunsmithing did the others): Create's brass stays, not Thaumaturge's
Alchemical Brass, and Immersive Engineering's netherite nugget, not Oreganized's. The copies are hidden and nothing makes them;
one crafting step turns those already in a world into the pack's metal."""
import json, os, re, zipfile
REQUIRES = []
T, C, IE, O = "thaumaturge:", "create:", "immersiveengineering:", "oreganized:"
BRASS = {T + "ingot_brass": C + "brass_ingot", T + "nugget_brass": C + "brass_nugget", T + "plate_brass": C + "brass_sheet",
         T + "metal_brass": C + "brass_block", T + "plate_iron": C + "iron_sheet"}
KIND = {"ingot": "ingots", "nugget": "nuggets", "plate": "plates", "metal": "storage_blocks"}


def swap(s, same):
    for old, new in same.items():
        s = s.replace(f'"{old}"', f'"{new}"')
    return s


def retire(g, same, tag_of):
    g.need(*same, *same.values())
    for old, new in same.items():
        g.untag("item", "c:" + tag_of(old), [old])
        g.write("convergence:merge/" + old.replace(":", "_"), {"type": "minecraft:crafting_shapeless", "category": "misc",
                "ingredients": [g.I(old)], "result": {"count": 1, "id": new}})
    g.tag("item", "c:hidden_from_recipe_viewers", sorted(same))


def build(g):
    if g.has("thaumaturge", "create"):
        def tag_of(i):
            kind, metal = i.split(":")[1].split("_")
            return f"{KIND[kind]}/{metal}"
        retire(g, BRASS, tag_of)
        g.untag("item", "c:storage_blocks", [T + "metal_brass"])
        g.untag("item", "minecraft:trim_materials", [T + "ingot_brass"])  # Alloy Gear has a trim for Create's brass
        for rid in ("metal_brass", "ingot_brass_from_block", "nugget_brass", "nugget_brass_from_nuggets"):
            g.disable(T + rid)
        r = g.orig(T + "crucible/ingot_brass")
        r["result"]["id"] = C + "brass_ingot"
        # brass grows from brass: from copper alone it skipped the Nether, zinc and the mixer. The aspects are what an ingot is worth
        r["catalyst"] = {"tag": "c:ingots/brass"}
        r["aspects"] = [{"amount": 10, "aspect": T + "metallum"}, {"amount": 5, "aspect": T + "instrumentum"}]
        r["result"]["count"] = 2
        g.write(T + "crucible/ingot_brass", r)
        # loot, research pages and scans that named the copies
        for jar in sorted(os.listdir(g.mods_dir)):
            if not re.match(r"(create_)?thaumaturg.*\.jar$", jar):
                continue
            z = zipfile.ZipFile(os.path.join(g.mods_dir, jar))
            for n in z.namelist():
                if not re.match(r"data/[^/]+/(loot_table/(chests|entities)|thaumaturge/(research_entry|scan))/.+\.json$", n):
                    continue
                s = z.read(n).decode("utf-8")
                d = json.loads(s)
                if "/research_entry/" in n:
                    for st in d.get("stages", []):  # pages of recipes that are gone
                        if "recipes" in st:
                            st["recipes"] = [x for x in st["recipes"] if not (x in g.written and g.written[x] is None)]
                d = json.loads(swap(json.dumps(d), BRASS))
                if d != json.loads(s) and any(f'"{old}"' in s for old in BRASS):
                    g.file(n, d)
        g.lang("thaumaturge", {"research.thaumaturge.metallurgy.stage_0": "Brass is a sturdy, low friction metal, perfect for intricate mechanical devices.<BR>Engineers blend it from copper and zinc in a heated basin. Alchemy cannot make it from nothing, but it can make it grow: a single ingot, dropped into a crucible rich in metal and craft, comes out as two.<BR>No zinc, no blaze. I only need the first ingot."})
        g.lang("thaumaturge", {"research.thaumaturge.metallurgy.stage_1": lang(g, "research.thaumaturge.metallurgy.stage_1").replace("Alchemical Brass", "brass made by alchemy")})
    if g.has("oreganized", "immersiveengineering"):
        retire(g, {O + "netherite_nugget": IE + "nugget_netherite"}, lambda i: "nuggets/netherite")
        for rid in ("netherite_nugget", "netherite_ingot_from_nuggets"):
            g.disable(O + rid)


def lang(g, key):
    for jar in os.listdir(g.mods_dir):
        if jar.startswith("thaumaturge"):
            return json.loads(zipfile.ZipFile(os.path.join(g.mods_dir, jar)).read("assets/thaumaturge/lang/en_us.json"))[key]
