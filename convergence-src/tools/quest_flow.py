"""Checks the quest book against every recipe in the pack, and measures how the mods connect.
Usage (from convergence-src, after gen/run.py): python tools/quest_flow.py
 - prints quest items nobody can obtain, quests that come before something they need, and same-chapter links missing
 - writes quest_links.json (links to quests in OTHER chapters, which gen_quests.py adds) and mod_links.json (for qc_web.py)"""
import collections, contextlib, glob, io, json, os, re, sys, tomllib, zipfile
HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, HERE); os.chdir(HERE)
from pack_paths import MODS, PRISM, need_vanilla
from quest_hints import COVERED, BASE, HINTS, NO_LINE, SAID

recs, mods, loot, drops, tags = {}, {"minecraft", "neoforge"}, set(), set(), collections.defaultdict(set)
untag = collections.defaultdict(set)  # a tag file may also remove entries
names, found = {}, collections.defaultdict(set)  # item -> loot tables it is in


def load(b):
    return json.loads(b.decode("utf-8-sig"))


def loot_file(ns, kind, path, text):
    where = [f"{ns}:{path}"] if kind == "loot_table" else re.findall(r'"loot_table_id"\s*:\s*"([^"]+)"', text) or [
        t.replace(":", ":entities/") for t in re.findall(r'"type"\s*:\s*"([a-z_]+:[a-z_]+)"', text) if not t.endswith(("_item", "_table", "_items", "_modifier"))]
    for x in set(re.findall(r'"(?:name|item|id|addition|value)"\s*:\s*"([a-z0-9_\-]+:[a-z0-9_/]+)"', text)):
        own = path.startswith("blocks/") and path.split("/")[-1] == x.split(":")[1].split("/")[-1]
        (drops if own else loot).add(x)
        if not own: found[x].update(where)


def scan(z):
    for n in z.namelist():
        try:
            if n.endswith(".jar"):
                scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
            elif m := re.match(r"data/([^/]+)/(loot_table|loot_modifiers)/(.+)\.json$", n):
                loot_file(m[1], m[2], m[3], z.read(n).decode("utf-8", "replace"))
            elif n == "META-INF/neoforge.mods.toml":
                mods.update(m["modId"] for m in tomllib.loads(z.read(n).decode("utf-8", "replace")).get("mods", []))
            elif re.match(r"assets/[^/]+/lang/en_us\.json$", n):
                names.update({k[7:].replace(".", ":", 1): v for k, v in load(z.read(n)).items() if k.startswith("entity.") and k.count(".") == 2})
            elif m := re.match(r"data/([^/]+)/recipe/(.+)\.json$", n):
                recs[f"{m[1]}:{m[2]}"] = load(z.read(n))
            elif m := re.match(r"data/([^/]+)/tags/item/(.+)\.json$", n):
                tags[f"{m[1]}:{m[2]}"] |= {v if isinstance(v, str) else v["id"] for v in load(z.read(n)).get("values", [])}
                untag[f"{m[1]}:{m[2]}"] |= {v if isinstance(v, str) else v["id"] for v in load(z.read(n)).get("remove", [])}
            elif m := re.match(r"data/([^/]+)/(?:trades?|villager_trades?)/(.+)\.json$", n):
                loot.update(re.findall(r'"(?:name|item|id)"\s*:\s*"([a-z0-9_]+:[a-z0-9_/]+)"', z.read(n).decode("utf-8", "replace")))
        except (ValueError, KeyError, AttributeError, zipfile.BadZipFile):
            pass


def cond(c):
    t = c.get("type", "").split(":")[-1]
    if t == "false": return False
    if t == "mod_loaded": return c.get("modid") in mods
    if t == "not": return c.get("value", {}).get("type", "").split(":")[-1] not in ("mod_loaded", "tag_empty") or not cond(c["value"])
    if t == "and": return all(map(cond, c.get("values", [])))
    if t == "or": return any(map(cond, c.get("values", [])))
    if t == "tag_empty": return not tags.get(c.get("tag"))
    return True


def expand(t, seen=()):
    out = set()
    for v in tags.get(t, ()):
        if v.startswith("#"):
            if v not in seen: out |= expand(v[1:], seen + (v,))
        else: out.add(v)
    return out


def alts(x):
    if isinstance(x, str): return expand(x[1:]) if x.startswith("#") else ({x} if ":" in x else set())
    if isinstance(x, list): return set().union(*map(alts, x))
    if isinstance(x, dict):
        if x.get("type") == "neoforge:difference": return alts(x["base"]) - alts(x["subtracted"])
        if isinstance(x.get("tag"), str): return expand(x["tag"].lstrip("#"))
        for k in ("item", "id", "items", "ingredient", "children", "base", "basePredicate", "stack"):
            if k in x: return alts(x[k])
    return set()


OUT = ("result", "results", "output", "outputs")
SKIP = {"secondaryOutputs", "strippingSecondaries", "type", "requirement", "required_school", "category", "group", "neoforge:conditions", "show_notification", "pattern", "conditions", "experience",
        "processing_time", "heat_requirement", "transitional_item", "pentacle_id", "ritual_type", "ritual_dummy", "entity_to_sacrifice", "entity_to_summon", "secondaries", "stripped", "mold", "fluid", "slag", "allowedTools", "anvilLevel",
        "model_id", "cooking_texture", "finished_texture", *OUT}


def outs(d):
    o = {d[k] for k in OUT if isinstance(d.get(k), str)}
    text = json.dumps([d.get(k) for k in (*OUT, "secondaries")])
    o |= set(re.findall(r'"(?:id|item)": "([^"]+)"', text))
    return o.union(*(expand(t) for t in re.findall(r'"tag": "([^"]+)"', text)))  # a machine may hand out "any steel ingot"


def ins(d):
    got = []
    for k, v in d.items():
        if k in SKIP: continue
        if k == "sequence": got += [alts(x) for s in v for x in s.get("ingredients", [])[1:]]
        elif k == "key" and isinstance(v, dict): got += map(alts, v.values())
        elif isinstance(v, list) and k != "ingredient": got += map(alts, v)
        elif isinstance(v, (dict, str)) or k == "ingredient": got.append(alts(v))
    return [a for a in got if a]


for f in sorted(glob.glob(MODS + "/*.jar")):
    if not os.path.basename(f).startswith("convergence"): scan(zipfile.ZipFile(f))
scan(zipfile.ZipFile(need_vanilla()))
for f in glob.glob(os.path.join(PRISM, "libraries/net/neoforged/neoforge/*/*universal.jar")):
    scan(zipfile.ZipFile(f))  # the shared c: tags
ours = set()
for p in glob.glob("build-data/data/*/**/*.json", recursive=True):
    ns, rest = p.replace("\\", "/").split("build-data/data/")[1].split("/", 1)
    d = json.load(open(p, encoding="utf-8"))
    if rest.startswith("recipe/"):
        recs[r := f"{ns}:{rest[7:-5]}"] = d; ours.add(r)
    elif rest.startswith(("loot_table/", "loot_modifiers/")):
        loot_file(ns, *rest[:-5].split("/", 1), json.dumps(d))
    elif rest.startswith("tags/item/"):
        t = f"{ns}:{rest[10:-5]}"
        tags[t] = (set() if d.get("replace") else tags[t]) | {v if isinstance(v, str) else v["id"] for v in d["values"]}
        untag[t] |= {v["id"] for v in d.get("remove", [])}
for t, gone in untag.items():
    tags[t] = tags[t] - gone
mods |= {m.replace("_", "-") for m in mods}  # Better Horses: mod id with "_", item ids with "-"
by, how, pairs = collections.defaultdict(list), collections.defaultdict(list), {}
# the quest where a player builds the machine a recipe runs on
MACHINE = {"create:mechanical_crafting": "b.crafter", "create:mixing": "b.mixer", "create:compacting": "a.press", "create:pressing": "a.press",
           "create:deploying": "b.deployer", "create:filling": "b.spout", "create:crushing": "a.crush", "create:milling": "a.mill",
           "create:splashing": "a.fan", "create:haunting": "a.fan", "createaddition:rolling": "e.rolling"}


def machines(d):
    got = {MACHINE[d["type"]]} if d.get("type") in MACHINE else set()
    for s in d.get("sequence", []): got |= machines(s)
    return got | ({"b.burner"} if d.get("heat_requirement") in ("heated", "superheated") else set())


for r, d in recs.items():
    if not all(map(cond, d.get("neoforge:conditions", []))): continue
    i, o = ins(d), outs(d)
    if d.get("type", "").split(":")[-1] in ("mineral_mix", "miner", "spirit_trade", "windmill_biome"):  # digs or trades: a find, not a way to make it
        if d["type"].endswith("trade"): loot.update(o)
        continue
    for x in o: by[x].append(i); how[x].append((i, machines(d)))
    if "creative" in r: continue  # the final cake touches every mod and would hide the real links
    ns = {x.split(":")[0] for x in o} | {d.get("type", "").split(":")[0]}
    for a in i:
        s = {x.split(":")[0] for x in a}
        if len(s) == 1: ns |= s
        elif "create" in s and "minecraft" not in s: ns.add("create")  # shared plates and ingots: Create is the maker here
    ns = sorted(ns & mods - {"minecraft", "neoforge", "convergence"})
    for n, a in enumerate(ns):
        for b in ns[n + 1:]:
            p = pairs.setdefault(f"{a} {b}", [0, []]); p[0] += 1
            if o: p[1].append((r not in ours, r, sorted(o)[0]))
json.dump({k: [n, [x[2] for x in sorted(ex)[:3]]] for k, (n, ex) in sorted(pairs.items())},
          open("mod_links.json", "w", encoding="utf-8", newline="\n"), indent=0)

with contextlib.redirect_stdout(io.StringIO()):
    import quest_engine as E, qc_main, qc_magic, qc_world, qc_tech, qc_dims, qc_new, qc_immersive, qc_occult, qc_pixel, qc_guns, qc_guides, qc_everyday, qc_beyond  # noqa
Q, item = {}, {}
for c in E.CH:
    for q in c["quests"]:
        Q[q["key"]] = (c["key"], set(q["deps"]))
        for t in q["task"].split("+") if q["task"].startswith("item") and q["sub"] != "Factory" else []:  # a factory asks for its input, it does not teach it
            item.setdefault(t.replace("item:", "", 1).split("*")[0], q["key"])


def before(k, seen=None):
    seen = set() if seen is None else seen
    for d in Q[k][1]:
        if d not in seen: seen.add(d); before(d, seen)
    return seen


print(f"{len(Q)} quests, {len(recs)} recipes")
KNOWN = {"thaumaturge:research_table": "", "natures_spirit:cheese_bucket": "scooped from a cauldron"}
for i, k in item.items():
    if i not in by and i not in loot and i not in drops and i not in KNOWN and k not in COVERED and not i.endswith("_bucket"):
        print("  NO SOURCE:", k, i)
links = collections.defaultdict(list)
for i, k in item.items():
    ways = [r for r in by.get(i, []) if not any(i in a for a in r)]
    if not ways or i in loot: continue
    must = set.intersection(*[{next(iter(a)) for a in r if len(a) == 1} for r in ways])
    for m in sorted(must):
        p = item.get(m)
        if not p or p == k or m.startswith("minecraft:") or p in before(k) or (k, p) in SAID: continue
        if k in before(p): print(f"  WRONG ORDER: {k} needs {m}, whose quest {p} comes later")
        elif Q[p][0] == Q[k][0]: print(f"  MISSING LINK: {k} -> {p} ({Q[k][0]})")
        else: links[k].append(p); Q[k][1].add(p)
# A quest should not ask for something before the machine that makes it. "later" means the machine's own quest waits for this one.
for i, k in item.items():
    ways = [m for r, m in how.get(i, []) if not any(i in a for a in r)] if i not in loot else []
    for p in sorted(set.intersection(*ways) if ways else ()):
        if p == k or p in before(k): continue
        if k not in before(p) and Q[p][0] != Q[k][0]: links[k].append(p); Q[k][1].add(p)
        else: print(f"  TOO EARLY: {k} ({i}) is made with the machine of {p}" + (", which comes later" if k in before(p) else ""))
# Dead ends: follow recipes from what the world gives, and see which of our recipes can never be made.
have = {x for r in recs.values() for a in ins(r) for x in a if x not in by} | loot | drops
# a block that drops itself only counts as found in the world when no recipe makes it
have = {x for x in have if x.startswith("minecraft:") or x in loot or (x in drops and x not in by) or x.endswith("_bucket")} | BASE
todo, grew = {x: r for x, r in by.items() if x not in have}, True
while grew:
    new = [x for x, rs in todo.items() if any(all(a & have for a in r) for r in rs)]
    have.update(new); grew = bool(new)
    for x in new: del todo[x]
lost = collections.Counter(next(iter(a)) for r in recs.values() for a in ins(r) if len(a) == 1 and not a & have and next(iter(a)) not in by)
if "--lost" in sys.argv: print("needed by recipes, given by nothing:", sorted(lost.items()))
for i, k in item.items():
    if i not in have and i in by: print("  CANNOT REACH:", k, i, "for want of", sorted({sorted(a)[0] for r in by[i] for a in r if not a & have and i not in a})[:4])
# Rewards have to be things a player could also get without the quest. SERVED: cut or ladled from a placed dish, or grown wild, which happens in code.
SERVED = {"minecraft:sugar_cane", "betternether:agave_leaf", "ends_delight:dragon_meat_stew", "farmersdelight:honey_glazed_ham", "farmersdelight:roast_chicken", "farmersdelight:shepherds_pie",
          "farmersdelight:stuffed_pumpkin", *(f"wildorchard:{f}_pie_slice" for f in ("cherry", "orange", "pear", "plum"))}
given = collections.defaultdict(list)
with contextlib.redirect_stdout(io.StringIO()):
    import qc_brew, quest_rewards  # noqa
for c in E.CH:
    for q in c["quests"]:
        for i, n in quest_rewards.rewards(c, q): given[i].append(q["key"])
for i, ks in sorted(given.items()):
    if i not in have | SERVED: print("  REWARD NOBODY CAN GET:", i, "from", *ks[:4])
print(f"{len(given)} different rewards")
for r in sorted(ours):
    for a in ins(recs[r]):
        if not a & have: print("  DEAD END:", r, "needs", sorted(a)[:4])
# Where dropped items come from. Packing into a block and back does not count as making the item.
def packed(i):
    return {x for r in by.get(i, []) if len({frozenset(a) for a in r}) == 1 for x in r[0] if any(set().union(*w) == {i} for w in by.get(x, []) if w)}


def crafted(i):
    return any(i not in set().union(*r) and not (set().union(*r) & packed(i)) for r in by.get(i, []) if r)


src = {}
for i, k in item.items():
    if not crafted(i) and not i.startswith("minecraft:"):
        src[i] = sorted(found[i].union(*(found[x] for x in packed(i)))) or (["mined"] if i in drops else [])
        if not src[i] and k not in HINTS and k not in COVERED and not i.endswith("_bucket") and i != "aeronautics:levitite": print("  not made or dropped, needs a hint:", k, i)
def words(tables):
    got = collections.defaultdict(list)
    for t in tables:
        if t == "mined":
            got["Found"].append("in the world: mine or pick it"); continue
        ns, path = t.split(":")
        kind, _, what = path.removeprefix("inject/").partition("/")
        nice = what.split("/")[-1].replace("_", " ")
        if kind == "entities" and f"{ns}:{what}" in names: got["Dropped by"].append(names[f"{ns}:{what}"])
        elif kind == "chests" and ns == "convergence": got["Found in"].append("dungeon, mineshaft, stronghold, desert pyramid, jungle temple and end city chests")
        elif kind == "chests": got["Found in"].append(nice.removesuffix(" chest") + " chests")
        elif "bartering" in path: got["Traded by"].append("Piglins, for gold")
        elif kind == "blocks" and "potted" not in what: got["Break"].append(nice)
    return [f"{k} " + ", ".join(sorted(set(v))[:4]) + (" and more" if len(set(v)) > 4 else "") + "." for k, v in got.items()]


HINTED = {i for i, k in item.items() if k in HINTS}
src = {i: " ".join(words(t)) for i, t in src.items() if i not in NO_LINE and i not in HINTED}
src = {i: t for i, t in src.items() if t}
json.dump(src, open("quest_sources.json", "w", encoding="utf-8", newline="\n"), indent=1, sort_keys=True)
json.dump({"by": {k: v for k, v in ((x, [[sorted(a)[:4] for a in r] for r in rs]) for x, rs in by.items())}, "found": {k: sorted(v) for k, v in found.items()}}, open(sys.argv[1], "w")) if len(sys.argv) > 1 and sys.argv[1].endswith(".json") else None
json.dump(links, open("quest_links.json", "w", encoding="utf-8", newline="\n"), indent=1, sort_keys=True)
print(sum(map(len, links.values())), "links to other chapters,", len(pairs), "mod pairs")
