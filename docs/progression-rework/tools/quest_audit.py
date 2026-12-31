"""Reads the finished quest book the way the game does and holds it against what the pack really has.

    python quest_audit.py <build folder> <quests folder> [--registries registries.json] [--table]

The build folder is the output of gen/run.py, the quests folder the output of gen_quests.py. registries.json is what a running game knows
(nexustest, `v6quests`, part "sweep", writes it to logs/registries.json); without it the ids come from the jars, which know every name but
not what the game threw away while loading. --table prints a table for a document. static_check.py runs this as "book".

What it finds is an error (ERROR, exit 1) or something a person has to look at once (LOOK). LOOK entries that were looked at stand in SEEN
with what was found; the quest text or an entry there is the answer, not silence.
Not checked here, because other checks do it: rewards that skip progress or finish other quests (quest_rewards.problems, stops the
generator), sources and order of items (tools/quest_flow.py), ages (static_check "quests")."""
import argparse, collections, glob, io, json, os, re, sys, zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE); sys.path.insert(0, os.path.join(HERE, "..", "..", "..", "convergence-src"))
GATE = "130446D8A60FC0D2"   # the hidden quest that is always done; it opens every other one
HIDDEN = "c:hidden_from_recipe_viewers"
BAG = 36                    # a task counts what the player carries at one time
# advancements that a mod's own code gives, checked in that code: prefix -> the class that does it
GIVES = {"flavorbuffs:infused/": "flavorbuffs Infusions", "worldtiers:tier_": "worldtiers Deeds", "throwback:dress_to_impress": "throwback DressToImpressObtainProcedure",
         "throwback:wing_of_the_jungle": "throwback WingOfTheJungleObtainProcedure"}
# (quest id, thing) -> where it comes from. Looked up in the mod; no file a program could read says it
SEEN = {
    ("3948DA420D356080", "wan_ancient_beasts:quick_sand_bucket"): "scooped up; the block lies in the mod's desert_ruins_1 and _2 structure files",
    ("7540B9AFB1E25C19", "wildorchard:iraqi_chai"): "tea seeds: loot table kaleidoscope_cookery:straw_hat_seed_drop",
    ("35EC1E00ED4FF8D0", "kaleidoscope_chinesefood:hk_milk_tea"): "tea seeds, as above",
    ("5C0A4A1CD9526683", "kaleidoscope_chinesefood:eggplant"): "seeds: loot table kaleidoscope_chinesefood:grass_eggplant_drop",
    ("10E79D9D313F28D7", "combine:confluence"): "from Rimefang on: Boreal Knife, frosted ice cream, amethyst beetroot, whose seeds a Deployer makes",
    ("5475748BFE8FD8FA", "combine:rimefang"): "Boreal Knife, as above", ("2E6650EBCCD7FA21", "combine:soulwinter"): "from Rimefang",
    ("33DBBA16E9FD9C07", "farmers_spell:amethyst_burger"): "amethyst beetroot, as above",
    ("094610D3FC6065E5", "create_connected:copycat_beam"): "zinc in the Stonecutter; the model takes the recipe's own condition for false",
    ("0E9BC26F32162D96", "create_connected:copycat_board"): "zinc in the Stonecutter, as above",
    ("6CA9D21B8CB181B8", "immersiveengineering:high_power_biodiesel_bucket"): "Refinery: biodiesel and a potion fluid with components, which the model does not follow",
    ("6F401A5E7613BC43", "immersiveengineering:revolver"): "recipe type immersiveengineering:revolver_assembly, which the model does not read",
    ("52C747B5293BFF5C", "mynethersdelight:roast_stuffed_hoglin"): "fungus colonies grow on Resurgent Soil: data map propagation_transformations",
    ("4C6B1684C6BF081D", "bossbags:boss_bag"): "our own code drops it from a boss",
    ("39B69FFFDC1AB956", "wildorchard:twin_fern_tea"): "a ripe fern turns gold by code, one in a hundred",
    ("2276DFF6AB5D8274", "protection_pixel:tosaki_chestplate"): "ceramic from clay, quartz and aluminium; the recipe's old heatRequirement key stops the model",
    ("21252A8720956CBD", "create_thaumaturgy:infernal_crusher"): "Infernal Mechanism, filled with essentia; the switch machine_mechanisms is on in the pack's config",
    ("7820B49AB12699A5", "natures_spirit:cheese_bucket"): "milk in a cauldron, MilkCauldronBlock",
}


# ---------------------------------------------------------------- the files
def snbt(t):
    """The part of SNBT that FTB Quests writes."""
    at, end = 0, len(t)
    bare, key, nums = re.compile(r"[^\s,\]}]+"), re.compile(r"[\w.+-]+"), re.compile(r"([+-]?(?:\d+\.?\d*|\.\d+)(?:[eE][+-]?\d+)?)[bslfdBSLFD]?")

    def ws():
        nonlocal at
        while at < end and t[at] in " \t\r\n,": at += 1

    def text():
        nonlocal at
        q, out = t[at], []; at += 1
        while t[at] != q:
            if t[at] == "\\": at += 1
            out.append(t[at]); at += 1
        at += 1
        return "".join(out)

    def value():
        nonlocal at
        ws(); c = t[at]
        if c == "{":
            at += 1; d = {}
            while True:
                ws()
                if t[at] == "}": at += 1; return d
                if t[at] in "\"'": k = text()
                else: m = key.match(t, at); k = m[0]; at = m.end()
                ws()
                if t[at] != ":": raise ValueError(f"no value at {t[at - 40:at + 20]!r}")
                at += 1; d[k] = value()
        if c == "[":
            at += 1; out = []
            if m := re.compile(r"[BIL];").match(t, at): at = m.end()
            while True:
                ws()
                if t[at] == "]": at += 1; return out
                out.append(value())
        if c in "\"'": return text()
        m = bare.match(t, at); at = m.end(); w = m[0]
        if w in ("true", "false"): return w == "true"
        if n := nums.fullmatch(w): return float(n[1]) if re.search(r"[.eE]", n[1]) else int(n[1])
        return w
    return value()


def read(folder):
    """[(chapter, quest)], {quest id: title}, chapters"""
    chapters = [snbt(open(f, encoding="utf-8").read()) for f in sorted(glob.glob(os.path.join(folder, "chapters", "*.snbt")))]
    lang = snbt(open(os.path.join(folder, "lang", "en_us.snbt"), encoding="utf-8").read())
    return chapters, lang


def jars(build):
    """Advancements and living-creature names of all jars and of our own data; and which files name a creature."""
    from pack_paths import MODS, NEOFORGE, need_vanilla
    adv, named, where = {}, set(), collections.defaultdict(set)
    mob = re.compile(r'"([a-z0-9_.\-]+:[a-z0-9_/.\-]+)"')

    def one(n, get):
        if m := re.match(r"assets/[^/]+/lang/en_us\.json$", n):
            for k in re.findall(rb'"entity\.([a-z0-9_\-]+\.[a-z0-9_/]+)"', get()): named.add(k.decode().replace(".", ":", 1))
        elif m := re.match(r"data/([^/]+)/advancement/(.+)\.json$", n): adv[f"{m[1]}:{m[2]}"] = json.loads(get().decode("utf-8-sig"), strict=False)
        elif re.match(r"data/[^/]+/(worldgen/(biome|structure|configured_feature)|neoforge/biome_modifier|recipe|tags/entity_type|spawn|entity_spawn|legendaryshrines)", n) and n.endswith(".json"):
            for x in mob.findall(get().decode("utf-8", "replace")): where[x].add(n.split("/", 2)[2].split("/")[0] if "tags/" not in n else "tag")
        elif n.endswith(".nbt") and "/structure" in n:
            import gzip
            b = get()
            try: b = gzip.decompress(b) if b[:2] == b"\x1f\x8b" else b
            except OSError: return
            for x in set(re.findall(rb"[a-z0-9_\-]+:[a-z0-9_/]+", b)): where[x.decode()].add("structure file")

    def scan(z):
        for n in z.namelist():
            try:
                if n.endswith(".jar"): scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
                else: one(n, lambda: z.read(n))
            except (ValueError, zipfile.BadZipFile): pass
    for f in [need_vanilla(), *NEOFORGE, *sorted(glob.glob(os.path.join(glob.escape(MODS), "*.jar")))]:
        if not os.path.basename(f).startswith("convergence"): scan(zipfile.ZipFile(f))
    for f in glob.glob(os.path.join(glob.escape(build), "data", "**", "*.json"), recursive=True):
        one(os.path.relpath(f, build).replace(os.sep, "/"), lambda: open(f, "rb").read())
    return adv, named, where


# ---------------------------------------------------------------- the checks
def audit(build, folder, registries=None):
    """[(quest id, "chapter: name", what, why, error?)], a note"""
    import packdata, ways
    pack = packdata.load(build); w = ways.build(pack); have = ways.reach(w)
    chapters, lang = read(folder); adv, named, where = jars(build)
    real = json.load(open(registries, encoding="utf-8")) if registries else {}
    known = open(os.path.join(HERE, "..", "..", "..", "convergence-src", "registered_items.txt"), encoding="utf-8").read().split()
    items = set(real.get("item") or {*known, *pack.items, *pack.names}); living = set(real.get("living") or named)
    dims = set(real.get("dimension") or {"minecraft:overworld", "minecraft:the_nether", "minecraft:the_end", "upfall:the_upfall"})
    advs = set(real.get("advancement") or adv); recipes = set(real.get("recipe") or pack.recipes)
    hidden = packdata.expand(pack, HIDDEN)
    quests = {q["id"]: (c, q) for c in chapters for q in c["quests"]}
    plain = lambda s: re.sub(r"[&§][0-9a-fk-or]", "", str(s))
    title = {}
    for i, (c, q) in quests.items():
        t = lang.get(f"quest.{i}.title")
        if not t:
            first = (q.get("tasks") or [{}])[0]
            t = pack.names.get(first.get("item", {}).get("id", ""), first.get("item", {}).get("id") or first.get("entity") or first.get("advancement") or "no name")
        title[i] = f"{c['filename']}: {plain(t)}"
    out = []

    def say(i, what, why, error=True):
        if error or (i, what) not in SEEN: out.append((i, title.get(i, "?"), what, why, error))

    def thing(i, stack, use):
        x = stack.get("id", "") if isinstance(stack, dict) else str(stack)
        if x not in items: say(i, x or "no item", f"{use}: the game has no such item")
        elif x in hidden and use != "icon": say(i, x, f"{use}: this item is taken out of the pack's use (tag {HIDDEN})")
        return x
    ids = collections.Counter(x["id"] for c in chapters for q in c["quests"] for x in [q, *q.get("tasks", []), *q.get("rewards", [])])
    ids.update(c["id"] for c in chapters)
    wants, asked = collections.defaultdict(list), collections.Counter()
    for i, (c, q) in quests.items():
        if ids[i] > 1: say(i, i, "this id is used twice")
        if i == GATE or c["id"] == GATE: continue
        if not q.get("tasks"): say(i, "no task", "nothing can finish it")
        if not q.get("rewards"): say(i, "no reward", "a finished quest gives nothing", False)
        text = lang.get(f"quest.{i}.quest_desc") or []
        if not "".join(map(str, text)).strip(): say(i, "no text", "the quest explains nothing")
        if q.get("icon"): thing(i, q["icon"], "icon")
        deps = q.get("dependencies", [])
        for d in deps:
            if d not in quests and d not in {x["id"] for x in chapters}: say(i, d, "waits for a quest that does not exist")
        if GATE not in deps and deps: say(i, "dependencies", "is not open from the start like all others")
        if deps and q.get("dependency_requirement") != "one_completed": say(i, "dependency_requirement", "needs every quest before it, while the book lets quests be done in any order")
        for t in q.get("tasks", []):
            k = t["type"]; asked[k] += 1
            if k == "item":
                x = thing(i, t["item"], "task"); n = t.get("count", 1); wants[x, json.dumps(t["item"].get("components"), sort_keys=True)].append((i, n, len(q["tasks"])))
                if t["item"].get("count", 1) > 1: say(i, f"{t['item']['count']} {x}", "the amount stands in the item, where the game ignores it: one is enough to finish this")
                if n > BAG * 64 or n > BAG and re.search(r"_(sword|pickaxe|axe|helmet|chestplate|leggings|boots)$", x): say(i, f"{n} {x}", "more than fits into a bag at one time")
                if x in items and x not in have and "Where to get it" not in json.dumps(text) and x not in "".join(map(str, text)):
                    say(i, x, "no recipe, chest or creature found that gives it, and the text does not say where it comes from", False)
            elif k == "kill":
                x = t.get("entity", "")
                if x not in living: say(i, x, "no such creature" if registries else "no jar has a name for this creature")
                elif not where.get(x): say(i, x, "no biome, structure or recipe names it: where does it come from?", False)
            elif k == "advancement":
                x = t["advancement"]
                if x not in advs: say(i, x, "no such advancement, so the quest can never be finished")
                elif x in adv:
                    a = adv[x]; crit = t.get("criterion")
                    if crit and crit not in a["criteria"]: say(i, f"{x} {crit}", "the advancement has no such step")
                    if any(v["trigger"] == "minecraft:impossible" for v in a["criteria"].values()) and not x.startswith(tuple(GIVES)): say(i, x, "only code can give this advancement", False)
                    for y in set(re.findall(r'"items?":\s*(?:\[\s*)?"([a-z0-9_.\-]+:[a-z0-9_/.\-]+)"', json.dumps(a["criteria"]))) - items: say(i, f"{x}: {y}", "the advancement waits for an item that is not there")
            elif k == "dimension":
                if t["dimension"] not in dims: say(i, t["dimension"], "no such dimension")
            elif k != "checkmark": say(i, k, "a kind of task this check does not know", False)
        for r in q.get("rewards", []):
            if r["type"] == "item": thing(i, r["item"], "reward")
    # a ring of quests that wait for each other is hidden by the gate, but the arrows would lead nowhere
    state = {}

    def ring(i, path):
        state[i] = 1
        for d in quests[i][1].get("dependencies", []):
            if d not in quests or d == GATE: continue
            if state.get(d) == 1: say(i, " > ".join(title[x] for x in path[path.index(d):] + [d]), "these quests wait for each other in a ring")
            elif d not in state: ring(d, path + [d])
        state[i] = 2
    for i in quests:
        if i not in state: ring(i, [i])
    # two quests that the same single item finishes
    for (x, _), l in sorted(wants.items()):
        alone = [(i, n) for i, n, size in l if size == 1]
        if len(alone) > 1 and len({n for _, n in alone}) < len(alone):
            for i, _n in alone[1:]: say(i, x, "the same item finishes this quest and " + title[alone[0][0]], False)
    for c in chapters:
        for l in c.get("quest_links", []):
            if l["linked_quest"] not in quests: say(l["id"], l["linked_quest"], f"a link in {c['filename']} leads to no quest")
        if not lang.get(f"chapter.{c['id']}.title") and c["id"] != GATE: say(c["id"], c["filename"], "the chapter has no name")
    # recipes the texts show
    src = os.path.join(HERE, "..", "..", "..", "convergence-src")
    for f in sorted(glob.glob(os.path.join(src, "qc_*.py"))):
        for how, r in re.findall(r"@(recipe|card):([a-z0-9_.\-]+:[a-z0-9_/.\-]*[a-z0-9_])(?![a-z0-9_/.\-])", open(f, encoding="utf-8").read()):
            if r not in recipes and not (how == "recipe" and w.by.get(r)):
                out.append(("-", os.path.basename(f), r, "a text shows a recipe that is not there", True))   # @recipe names the item, @card the recipe
    big = collections.Counter(x.split(":")[0] for x in items if real); spoken = json.dumps([c["quests"] for c in chapters])
    if real:
        for m, n in big.most_common():
            if n >= 40 and f'"{m}:' not in spoken: out.append(("-", m, f"{n} items", "a mod this big has no quest and no reward in the book", False))
    note = f"{len(quests)} quests in {len(chapters)} chapters; tasks " + ", ".join(f"{n} {k}" for k, n in asked.most_common()) + f"; ids from {'a running game' if real else 'the jars'}"
    return out, note


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("build"); ap.add_argument("quests"); ap.add_argument("--registries"); ap.add_argument("--table", action="store_true"); ap.add_argument("--json")
    a = ap.parse_args(); out, note = audit(a.build, a.quests, a.registries)
    if a.json: return json.dump({"found": out, "note": note}, open(a.json, "w", encoding="utf-8"))
    for i, t, what, why, bad in sorted(out, key=lambda x: (not x[4], x[3], x[1])):
        print(f"| {t} | {i} | `{what}` | {why} |" if a.table else f"{'ERROR' if bad else 'LOOK '} {i:16} {t}: {what}: {why}")
    bad = sum(x[4] for x in out)
    print(f"{note}. {bad} errors, {len(out) - bad} to look at"); sys.exit(bool(bad))


if __name__ == "__main__": main()
