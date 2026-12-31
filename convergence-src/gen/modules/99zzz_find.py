"""What EMI cannot see by itself about mob drops.

EMI Loot reads the loot table of each mob. It does not read NeoForge's global loot modifiers, drops a mod hands out in code, or
the elites of World Tiers (an elite is a mark on a mob, not a mob of its own). For those it takes loot tables from
data/<mod>/direct_drops, which only show; they drop nothing. This module writes them from the installed modifiers, so a mod
update changes them with the next build, and adds the drops made in code from the lists below.
Everything a mob drops without help is left to EMI Loot: nothing is listed twice.
"""
import io, json, os, re, zipfile

REQUIRES = ["emi_loot"]
KNIVES = "#farmersdelight:tools/knives"


def item(name, lo=1, hi=None, conds=(), nbt=None):
    e = {"type": "minecraft:item", "name": name}
    if (lo, hi or lo) != (1, 1):
        e["functions"] = [{"function": "minecraft:set_count", "count": lo if hi in (None, lo) else {"type": "minecraft:uniform", "min": lo, "max": hi}}]
    return pool([e], conds)


def pool(entries, conds=()):
    p = {"rolls": 1, "bonus_rolls": 0, "entries": entries}
    if conds:
        p["conditions"] = list(conds)
    return p


def table(name, conds=()):
    return pool([{"type": "minecraft:loot_table", "value": name}], conds)


def holding(what):
    return {"condition": "minecraft:entity_properties", "entity": "attacker", "predicate": {"equipment": {"mainhand": {"items": what}}}}


def chance(x):
    return {"condition": "minecraft:random_chance", "chance": x}


PLAYER = {"condition": "minecraft:killed_by_player"}
# a charged creeper's explosion, asked in Cataclysm's and Subterrous' code
CREEPER = {"condition": "minecraft:entity_properties", "entity": "attacker", "predicate": {"type": "minecraft:creeper", "nbt": "{powered:1b}"}}

# Loot modifiers with counts in their code (Ends Delight): least and most, chance
COUNTS = {"ends_delight:dragon_leg": (2, 2, 1), "ends_delight:dragon_meat": (5, 7, 1), "ends_delight:dragon_tooth": (3, 5, 1),
          "ends_delight:endermite_meat": (2, 4, 1), "ends_delight:enderman_gristle": (1, 1, .35), "ends_delight:shulker_meat": (1, 1, .9)}
ADDS_ITEM = {"farmersdelight:add_item", "occultism:add_item", *COUNTS}
ADDS_TABLE = {"neoforge:add_table": "table", "irons_spellbooks:append_loot": "key", "legendarysurvivaloverhaul:additional_loot_table": "lootTable"}

# Drops made in code. The epic shader bag of Immersive Engineering goes to every mob in #c:bosses that dies through the usual
# drop event; the others of that tag hand out their loot in ways of their own and gave none in the test of additions/loot.md
SHADER = "minecraft:ender_dragon ars_nouveau:wilden_boss cataclysm:ancient_remnant cataclysm:ender_guardian cataclysm:maledictus cataclysm:netherite_monstrosity cataclysm:scylla create_thaumaturgy:brass_colossus ec_ad:sculksaur irons_spellbooks:dead_king".split()
CODE = {
    "ars_nouveau:wilden_boss": [item("ars_nouveau:wilden_tribute")],
    "cataclysm:aptrgangr": [item("cataclysm:aptrgangr_head", conds=[CREEPER])],
    "cataclysm:draugr": [item("cataclysm:draugr_head", conds=[CREEPER])],
    "cataclysm:elite_draugr": [item("cataclysm:draugr_head", conds=[CREEPER])],
    "cataclysm:royal_draugr": [item("cataclysm:draugr_head", conds=[CREEPER])],
    "subterrous:miasmer": [item("subterrous:miasmer_head", conds=[CREEPER])],
    "minecraft:wither": [table("throwback:gameplay/redstone_golem_bag")],
    "throwback:redstone_golem": [table("throwback:gameplay/redstone_golem_bag")],
    "throwback:frightener": [table("throwback:frightener_loot")],
    "throwback:hellmuncher_head": [table("throwback:hellmuncher_loot")],
    "betternether:flying_pig": [item("minecraft:nether_wart", 1, 3, [chance(.25)])],  # one in four is grown over with wart
    # its table is empty; the one with jaws has this one
    "cataclysm:endermaptera": [table("cataclysm:entities/endermaptera_has_jaws")],
}
CODE["minecraft:hoglin"] = [item("mynethersdelight:hoglin_loin", 2, 4)]  # My Nether's Delight puts it in the place of the raw porkchop
CODE["thaumaturge:taint_sheep"] = [table("minecraft:entities/sheep/white")]
CODE["naturalist:starfish"] = [pool([{"type": "minecraft:item", "name": f"naturalist:{c}_starfish"} for c in ("orange", "red", "purple", "blue")])]  # the one of its own colour
CODE["throwback:spiketail"] = [item("throwback:spiked_tail", conds=[chance(.1)])]
# Looting adds 15 and 5 of a hundred for each level
for pigron in ("crimson_pigron", "warped_pigron"):
    CODE["throwback:" + pigron] = [item("throwback:pigron_tooth", conds=[chance(.1)]), item("throwback:old_dice", conds=[chance(.03)])]
CODE["legendary_monsters:withered_abomination"] = [item("legendary_monsters:withered_horn", 2)]  # these two break off in the fight
CODE["legendary_monsters:frostbitten_golem"] = [item("legendary_monsters:primal_ice_shard", 2)]
# Icy's horses that use a vanilla horse's table
HORSES = {"donkey": [f"{b}_donkey" for b in "andalusian asinara mammoth miniature pega poitou zamorano".split()]}
for kind, like in {"mule": "mule", "skeleton_horse": "skeleton_horse", "stray_horse": "skeleton_horse", "sculk_horse": "skeleton_horse", "zombie_horse": "zombie_horse", "husk_horse": "zombie_horse", "drowned_horse": "zombie_horse"}.items():
    HORSES.setdefault(like, []).extend(f"{size}_{kind}" for size in ("small", "medium", "large"))
for like, all_ in HORSES.items():
    for h in all_:
        CODE["icys-better-horses:" + h] = [table("minecraft:entities/" + like)]
for boss in ("dead_king", "fire_boss"):
    CODE["irons_spellbooks:" + boss] = [table(f"irons_spellbooks:entities/{boss}_per_player")]
for boss in SHADER:
    CODE.setdefault(boss, []).append(item("immersiveengineering:shader_bag_epic"))
# extra loot of the ominous versions has no condition EMI Loot can write, so it gets pages of its own
PAGES = {
    "irons_spellbooks:dead_king_ominous": ("The Dead King, ominous: extra drops", ["irons_spellbooks:entities/dead_king_ominous", "irons_spellbooks:entities/dead_king_per_player_ominous"]),
    "irons_spellbooks:fire_boss_ominous": ("Tyros, ominous: extra drops", ["irons_spellbooks:entities/fire_boss_ominous", "irons_spellbooks:entities/fire_boss_per_player_ominous"]),
    # opened by using them; the names are spelled as the mod spells the items
    "throwback:copper_sachel": ("Inside a Copper Sachel", ["throwback:gameplay/copper_sachel"]),
    "throwback:silver_sachel": ("Inside a Silver Sachel", ["throwback:silver_sachel_loot"]),
    "throwback:golden_sachel": ("Inside a Golden Sachel", ["throwback:golden_sachel_loot"]),
    "throwback:diamond_sachel": ("Inside a Diamond Sachel", ["throwback:diamond_sachel_loot"]),
    "thaumaturge:hierophant_reliquary": ("Eldritch Hierophant: its Reliquary", ["thaumaturge:labyrinth/reward/hierophant"]),
}


# weapons of other mods that make their target bleed, from their code
# the claws are the tag of our mod Classes, once it has one
BLEEDS = ["legendary_monsters:golden_halbert", "#classes:claws"]


class Jars:
    """Loot modifiers, loot tables, entity tags and mob names of the installed mods; what this build writes wins."""
    def __init__(self, g):
        self.glm, self.tables, self.tags, self.listed, self.direct, self.g = {}, {}, {}, set(), {}, g
        for f in sorted(os.listdir(g.mods_dir)):
            if f.endswith(".jar") and not f.startswith("convergence-"):
                self.scan(zipfile.ZipFile(os.path.join(g.mods_dir, f)))
        for root, _, files in os.walk(os.path.join(g.out, "data")):
            for f in files:
                p = os.path.join(root, f)
                self.take(os.path.relpath(p, g.out).replace(os.sep, "/"), lambda: open(p, "rb").read())

    def scan(self, z):
        for n in z.namelist():
            if n.endswith(".jar"):
                self.scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
            else:
                self.take(n, lambda: z.read(n))

    def take(self, n, read):
        m = re.match(r"data/([^/]+)/(loot_modifiers|loot_table|tags/entity_type|direct_drops)/(.+)\.json$", n)
        if not m:
            return
        try:
            o = json.loads(read().decode("utf-8-sig"), strict=False)
        except ValueError:
            return
        rid = f"{m[1]}:{m[3]}"
        if m[2] == "loot_table":
            self.tables[rid] = o
        elif m[2] == "direct_drops":
            self.direct[rid] = o
        elif m[2] == "loot_modifiers":
            if m[3] == "global_loot_modifiers":
                self.listed.update(o.get("entries", []))
            else:
                self.glm[rid] = o
        else:
            self.tags.setdefault(rid, []).extend(x["id"] if isinstance(x, dict) else x for x in o.get("values", []))

    def mobs(self, what):
        if isinstance(what, list):
            return [x for w in what for x in self.mobs(w)]
        what = what if ":" in what else what.replace("#", "#minecraft:") if what[0] == "#" else "minecraft:" + what
        if what[0] != "#":
            return [what]
        return [x for v in self.tags.get(what[1:], []) for x in self.mobs(v)]


def split(jars, conds):
    """The mobs a modifier is for (None: not for a mob), and its other conditions."""
    mobs, rest = None, []
    for c in conds:
        c = dict(c)
        kind, terms = c.get("condition"), c.get("terms", [])
        this = c.get("entity") == "this" and c.get("predicate", {})
        if kind == "neoforge:loot_table_id":
            m = re.match(r"([^:]+):entities/([^/]+)$", c["loot_table_id"])
            if not m:
                return None, []
            mobs = [f"{m[1]}:{m[2]}"]
        elif this and "type" in this:
            mobs = jars.mobs(this["type"])
            left = {k: v for k, v in this.items() if k != "type"}
            if left:
                rest.append({**c, "predicate": left})
        elif kind == "minecraft:any_of" and terms and all(t.get("entity") == "this" and "type" in t.get("predicate", {}) for t in terms):
            mobs = [x for t in terms for x in jars.mobs(t["predicate"]["type"])]
        else:
            rest.append(c)
    return mobs, rest


def needs(o):
    return {m for m in re.findall(r'"(?:name|value)": "([a-z0-9_.-]+):', json.dumps(o)) if m not in ("minecraft", "convergence")}


def build(g):
    jars, drops, unknown = Jars(g), {}, []

    def add(mob, p):
        if (mob.startswith("minecraft:") or g.has(mob.split(":")[0])) and g.has(*needs(p)):
            have = drops.setdefault(mob, [])
            if p not in have:
                have.append(p)

    for rid in sorted(jars.listed):
        o = jars.glm.get(rid)
        if not o:
            continue
        mobs, rest = split(jars, o.get("conditions", []))
        if not mobs:
            continue
        kind = o["type"]
        if kind in ADDS_ITEM:
            i = o["item"] if isinstance(o["item"], str) else o["item"]["id"]
            lo, hi, p = COUNTS.get(kind, (int(o.get("count", 1)),) * 2 + (1,))
            new = item(i, lo, hi, rest + ([chance(p)] if p < 1 else []))
        elif kind in ADDS_TABLE:
            if o[ADDS_TABLE[kind]] not in jars.tables:
                unknown.append(f"{rid}: no table {o[ADDS_TABLE[kind]]}")
                continue
            new = table(o[ADDS_TABLE[kind]], rest)
        else:
            unknown.append(f"{rid}: {kind}")
            continue
        for mob in mobs:
            add(mob, new)
    for mob, pools in CODE.items():
        for p in pools:
            add(mob, p)
    if g.has("advancednetherite"):  # chances of config/advancednetherite-server.toml
        for mob, tag, i, lo, hi, p in (("phantom", "phantom", "phantom_membrane", 0, 2, .5), ("zombified_piglin", "zombified_piglin", "gold_nugget", 0, 3, .5),
                                       ("piglin", "piglin", "gold_ingot", 1, 1, .15), ("enderman", "enderman", "ender_pearl", 0, 1, .3)):
            add("minecraft:" + mob, item("minecraft:" + i, lo, hi, [holding(f"#advancednetherite:drops_additional_{tag}_loot"), chance(p)]))

    for mob, pools in sorted(drops.items()):
        ns, path = mob.split(":")
        theirs = jars.direct.get(f"{ns}:entities/{path}", {}).get("pools", [])  # EMI Loot lists some drops of vanilla mobs in the same file; ours takes its place
        g.file(f"data/{ns}/direct_drops/entities/{path}.json", {"type": "minecraft:entity", "pools": theirs + [p for p in pools if p not in theirs]})
        # EMI Loot makes no page for a mob without a loot table. An empty one changes nothing in the game
        if f"{ns}:entities/{path}" not in jars.tables and ns != "minecraft":
            g.file(f"data/{ns}/loot_table/entities/{path}.json", {"type": "minecraft:entity"})

    names = {}
    def page(rid, name, tables, conds=()):
        ns, path = rid.split(":")
        # a loot table that nothing in the game rolls. EMI Loot reads a direct_drops file of this kind twice
        g.file(f"data/{ns}/loot_table/chests/{path}.json", {"type": "minecraft:gift", "pools": [table(t, conds) for t in tables]})
        names[f"emi_loot.gameplay.{ns}:chests/{path}"] = name

    for rid, (name, tables) in PAGES.items():
        if all(t in jars.tables for t in tables):
            page(rid, name, tables)
    for t in sorted(jars.tables):
        if t.startswith("worldtiers:elites/"):
            name = t.split("/")[1]
            e = json.load(open(os.path.join(g.out, f"data/worldtiers/worldtiers/elites/{name}.json"), encoding="utf-8"))
            page(t, f"{e['name']} (elite)", [t], [PLAYER])
    g.lang("emi_loot", names)
    # EMI Loot makes a page without items for each block that drops nothing
    g.file("assets/emi/recipe/filters/convergence_find.json", {"filters": [{"id": "emi_loot:/block_drops/minecraft/blocks/empty"}]})
    words(g)
    print(f"  EMI loot: {len(drops)} mobs, {len(names)} pages" + "".join("\n    not shown: " + u for u in unknown))


def words(g):
    """Tags the item search (mod Finder) asks for: which mobs are bosses, and what makes its target bleed."""
    here = os.path.dirname(os.path.abspath(__file__)) + "/../../"
    table = open(here + "bossbags/data.py", encoding="utf-8").read().split('TABLE = """')[1].split('"""')[0]
    g.tag("entity_type", "convergence:bosses", [l.split()[0] for l in table.strip().splitlines() if l.startswith("minecraft:") or g.has(l.split(":")[0])])
    made = json.load(open(here + "combine/res/combine_fusions.json", encoding="utf-8"))["weapons"]
    bleed = ["combine:" + w["id"] for w in made if any(e.get("do") == "mark" and e.get("kind", "bleed") == "bleed" for e in w.get("effects", []))]
    g.tag("item", "convergence:mechanic/bleeding", bleed + BLEEDS)
