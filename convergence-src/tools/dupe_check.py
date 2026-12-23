"""Looks for recipe circles that make something from nothing, across every machine and any number of ingredients or by-products.
Usage (from convergence-src, after gen/run.py): python3 tools/dupe_check.py [free]     free: stone, sand and wood cost nothing
How: every item starts with the same price, and a recipe whose results are worth more than its ingredients lowers the price of its
results. When the prices settle, no circle of recipes can multiply anything (with prices nobody gains by, there is nothing to gain).
A circle that does multiply keeps pushing its own prices down for ever; those are printed with the recipes that take part.
Chances count as averages. Power, time, vis and essentia are free here, so a circle that is only paid in those is listed too.
Breaking a block that can be crafted counts too, with Fortune III and without Silk Touch.
Not seen: recipes mods make in code, villager trades, other loot, and machine bonuses such as Ars Nouveau's Fortune on Crush."""
import collections, contextlib, io, json, math, os, re, sys, zipfile
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
with contextlib.redirect_stdout(io.StringIO()):
    import quest_flow as F

# a circle someone looked at and left alone: words in a recipe id -> why
KNOWN = {k: "Thaumaturge doubles these for essentia, which costs other items" for k in (
    "thaumaturge:crucible/dye", "thaumaturge:crucible/gunpowder", "thaumaturge:crucible/glowstone_dust", "thaumaturge:crucible/slime_ball")}
KNOWN |= {k: "the pack's own version (86_polish): the extra nugget is paid in essentia" for k in (
    "thaumaturge:crucible/gold_nugget_transmutation", "thaumaturge:crucible/iron_nugget_transmutation")}
KNOWN |= {k: "false alarm: a rod gives 4 powder and some sulfur, a rod costs 5 powder, and sulfur makes no powder" for k in (
    "immersiveengineering:metalpress/blaze_rod", "immersiveengineering:crusher/blaze_powder")}
KNOWN["simulated:sequenced_assembly/engine_assembly"] = "false alarm: a sheet gives back about an eighth of its iron, the prices only settle slowly (checked with a linear program)"
KNOWN["(breaking) minecraft:snow 0"] = "false alarm: only eight layers give the whole block"
SKIP_TYPES = re.compile(r"mineral_mix|:miner$|trade$|windmill|fuel|fertilizer|thermoelectric|scry|dispel|caster_tome|:empty$|generated_list|smithing_trim"
                        r"|enchantment$|liquid_burning|cladding|quantum_incantation|alakarkinos|:dye$|botanypots|dyeing|frame$|rotate_shape|multiblock")
fluid_tags = collections.defaultdict(set)


def scan(z):
    for n in z.namelist():
        if n.endswith(".jar"):
            with contextlib.suppress(zipfile.BadZipFile): scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
        elif m := re.match(r"data/([^/]+)/tags/fluid/(.+)\.json$", n):
            with contextlib.suppress(ValueError):
                fluid_tags[f"{m[1]}:{m[2]}"] |= {v if isinstance(v, str) else v["id"] for v in F.load(z.read(n)).get("values", [])}


def fluids(t, seen=()):
    out = set()
    for v in fluid_tags.get(t, ()):
        out |= (fluids(v[1:], seen + (t,)) if v[1:] not in seen else set()) if v.startswith("#") else {v}
    return out


def sized(x, n=1):
    """An ingredient as (all the things that will do, how many)."""
    if isinstance(x, dict) and "amount" in x and "aspect" not in x:
        t = x.get("tag") or x.get("fluidTag")
        ids = fluids(t) if t else {x.get("fluid") or x.get("id")}
        return {"fluid " + str(i).replace("flowing_", "") for i in ids}, x["amount"] * n
    if isinstance(x, dict):
        for k in ("basePredicate", "ingredient"):
            if k in x and "count" in x: return F.alts(x[k]), x["count"] * n
        if isinstance(x.get("item"), dict): return F.alts(x["item"]), n
        if "count" in x: n *= x["count"]
    return F.alts(x), n


def made(x, chance=1.0, d=None):
    """A result as (thing, average number). A machine that hands out a tag gives one of its members; any will do for this check."""
    if isinstance(x, str): return [(x, chance)]
    if isinstance(x, list): return [r for y in x for r in made(y, chance)]
    if not isinstance(x, dict): return []
    chance *= x.get("chance", 1)
    if "amount" in x and "count" not in x: return [("fluid " + (x.get("id") or x.get("fluid", "?")).replace("flowing_", ""), x["amount"] * chance)]
    for k in ("output", "stack", "basePredicate"):
        if isinstance(x.get(k), (dict, str)): return [(i, n * x.get("count", 1)) for i, n in made(x[k], chance)]
    if isinstance(x.get("tag"), str):
        m = sorted(F.expand(x["tag"])); return [(m[0], chance * x.get("count", 1))] if m else []
    i = x.get("id") or x.get("item")
    return made(i, chance * x.get("count", 1)) if i else []


REMAINS = {"minecraft:water_bucket": "minecraft:bucket", "minecraft:lava_bucket": "minecraft:bucket", "minecraft:milk_bucket": "minecraft:bucket",
           "minecraft:honey_bottle": "minecraft:glass_bottle", "minecraft:dragon_breath": "minecraft:glass_bottle"}


def read(r, d):
    """(ingredients, results) of a recipe, or None when it is not a conversion."""
    t = d.get("type", "")
    if SKIP_TYPES.search(t): return None
    if t.endswith("no_container_item"): d = d["baseRecipe"]; t = d["type"]
    ing = []
    if "pattern" in d and "key" in d:
        ing = [sized(d["key"][c]) for row in d["pattern"] for c in row if c in d["key"]]
    elif t.endswith("sequenced_assembly"):
        loops = d.get("loops", 1)
        ing = [sized(d["ingredient"])]
        for s in d["sequence"]:
            if not s.get("keep_held_item"): ing += [sized(x, loops) for x in s.get("ingredients", [])[1:]]
        res = d["results"]; total = sum(x.get("chance", 1) for x in res)
        return ing, [(i, n / total) for x in res for i, n in made(x)]
    else:
        lists = d.get("ingredients", [])
        if d.get("keep_held_item"): lists = lists[:1]
        ing = [sized(x) for x in lists] if isinstance(lists, list) else [sized(x) for x in lists.values()]
        for k in ("ingredient", "input", "input0", "input1", "base", "addition", "template", "catalyst", "reagent", "activation_item", "fluid", "base_fluid"):
            if k in d and not (k == "ingredient" and ing) and not (k == "fluid" and re.search("squeezer|fermenter|cauldron|pressing_tub", t)):
                x = d[k]
                ing.append(sized(x if not isinstance(x, str) else {"item": x}, d.get("ingredient_count", 1) if k == "ingredient" else 1))
        for k in ("inputs", "pedestalItems", "components", "additives"):
            if t.endswith("imbuement"): break  # the pedestals keep their items
            if isinstance(d.get(k), list): ing += [sized(x) for x in d[k]]
        if "catalysts" in d: ing += [sized(x.get("item", x) if isinstance(x, dict) else x) for x in (d["catalysts"].values() if isinstance(d["catalysts"], dict) else d["catalysts"])]
        if d.get("carrier"): ing.append(sized(d["carrier"]))
    got = []
    for k in ("result", "results", "output", "outputs", "secondaries", "secondaryOutputs", "slag"):
        if k in d:
            g = made(d[k])
            if k == "result" and isinstance(d.get("count"), int) and len(g) == 1 and not (isinstance(d[k], dict) and "count" in d[k]): g = [(g[0][0], d["count"])]
            got += g
    if t.endswith("sawmill") and "stripped" in d: got += made(d.get("strippingSecondaries", []))
    if "fluid" in d and re.search("squeezer|fermenter|cauldron_fill", t): got += made(d["fluid"])
    if "creosote" in d: got.append(("fluid immersiveengineering:creosote", d["creosote"]))
    if t.startswith("minecraft:crafting"):
        for a, n in ing:
            if len(a) == 1 and (b := REMAINS.get(next(iter(a)))): got.append((b, n))
    if t.endswith("alchemist_cauldron_empty") and "fluid" in d: pass
    return ing, got


def build():
    for f in sorted(F.glob.glob(F.MODS + "/*.jar")):
        if not os.path.basename(f).startswith("convergence"): scan(zipfile.ZipFile(f))
    scan(zipfile.ZipFile(F.need_vanilla()))
    for f in F.glob.glob("build-data/data/*/tags/fluid/**/*.json", recursive=True):
        ns, rest = f.replace("\\", "/").split("build-data/data/")[1].split("/tags/fluid/")
        fluid_tags[f"{ns}:{rest[:-5]}"] |= {v if isinstance(v, str) else v["id"] for v in json.load(open(f, encoding="utf-8")).get("values", [])}
    out = {}
    for r, d in F.recs.items():
        if not all(map(F.cond, d.get("neoforge:conditions", []))): continue
        try: got = read(r, d)
        except (KeyError, TypeError, AttributeError, ValueError) as e:
            print("  NOT READ", r, d.get("type"), repr(e)); continue
        if not got: continue
        ing, res = got
        if not ing or not res or any(not a for a, _ in ing) or not all(isinstance(i, str) for i, _ in res): continue
        need = collections.Counter()
        for a, n in ing: need[frozenset(a)] += n
        give = collections.Counter()
        for i, n in res: give[i] += n
        for a in list(need):  # what goes in and comes out again was never spent
            for i in a & set(give):
                same = min(need[a], give[i]) if len(a) == 1 else 0
                need[a] -= same; give[i] -= same
        need, give = {a: n for a, n in need.items() if n > 0}, {i: n for i, n in give.items() if n > 0}
        if not give: continue
        if not need:
            if not any(k in r for k in KNOWN): print("  GROWS", r, d["type"], res)
            continue
        out[r] = (list(need.items()), list(give.items()))
    # Create writes these itself at start-up: stripped logs and woods give six planks
    for w in "oak spruce birch jungle acacia dark_oak mangrove cherry crimson warped".split():
        a, b = ("stem", "hyphae") if w in ("crimson", "warped") else ("log", "wood")
        for k in (a, b): out[f"(Create saw) stripped_{w}_{k}"] = [(frozenset({f"minecraft:stripped_{w}_{k}"}), 1)], [(f"minecraft:{w}_planks", 6)]
    return out


FORTUNE = {"minecraft:ore_drops": lambda n, p: n * 2.2, "minecraft:uniform_bonus_count": lambda n, p: n + 1.5 * p.get("bonusMultiplier", 1),
           "minecraft:binomial_with_bonus_count": lambda n, p: n + (3 + p.get("extra", 0)) * p.get("probability", 0)}


def average(v):
    if isinstance(v, (int, float)): return v
    if "min" in v and "max" in v: return (average(v["min"]) + average(v["max"])) / 2
    return average(v.get("n", v.get("value", 1))) * average(v.get("p", 1))


def drops(e):
    """The things one loot entry can give, each as (item, average count). Silk Touch and grown or generated states are left out."""
    cond = json.dumps(e.get("conditions", []))
    if ("silk_touch" in cond and "inverted" not in cond) or "block_state_property" in cond: return []
    if "children" in e: return [d for c in e["children"] for d in drops(c)]
    if not e.get("type", "").endswith("item") or "name" not in e: return []
    n = 1
    for f in e.get("functions", []):
        kind = f.get("function", "").split(":")[-1]
        if "block_state_property" in json.dumps(f.get("conditions", [])): continue
        if kind == "set_count": n = average(f["count"]) + (n if f.get("add") else 0)
        elif kind == "apply_bonus" and f.get("formula") in FORTUNE: n = FORTUNE[f["formula"]](n, f.get("parameters", {}))
        elif kind == "limit_count":
            most = f.get("limit", {}); n = min(n, most if isinstance(most, (int, float)) else most.get("max", n))
    for c in e.get("conditions", []):
        if c.get("condition", "").endswith("random_chance"): n *= average(c.get("chance", 1))
        elif c.get("condition", "").endswith("table_bonus"): n *= c["chances"][-1]
    return [(e["name"], n)]


def broken(recs):
    """Breaking a craftable block, as a recipe from the block to what it drops."""
    tables = {}

    def look(z):
        for n in z.namelist():
            if n.endswith(".jar"):
                with contextlib.suppress(zipfile.BadZipFile): look(zipfile.ZipFile(io.BytesIO(z.read(n))))
            elif m := re.match(r"data/([^/]+)/loot_table/blocks/(.+)\.json$", n):
                with contextlib.suppress(ValueError): tables[f"{m[1]}:{m[2]}"] = F.load(z.read(n))
    look(zipfile.ZipFile(F.need_vanilla()))
    for f in sorted(F.glob.glob(F.MODS + "/*.jar")):
        if not os.path.basename(f).startswith("convergence"): look(zipfile.ZipFile(f))
    for f in F.glob.glob("build-data/data/*/loot_table/blocks/**/*.json", recursive=True):
        ns, rest = f.replace("\\", "/").split("build-data/data/")[1].split("/loot_table/blocks/")
        tables[f"{ns}:{rest[:-5]}"] = json.load(open(f, encoding="utf-8"))
    craftable = {i for _, give in recs.values() for i, _n in give}
    out = {}
    for b, t in tables.items():
        if b not in craftable: continue
        pools = []
        for p in t.get("pools", []):
            if "block_state_property" in json.dumps(p.get("conditions", [])): continue
            ds = [d for e in p.get("entries", []) for d in drops(e)]
            if ds: pools.append([(i, n * average(p.get("rolls", 1))) for i, n in ds])
        for k in range(max(map(len, pools), default=0)):
            give = collections.Counter()
            for ds in pools: give[ds[min(k, len(ds) - 1)][0]] += ds[min(k, len(ds) - 1)][1]
            need = 1 - min(1, give[b]); give[b] -= min(1, give[b])
            give = {i: n for i, n in give.items() if n > 0}
            if give and need: out[f"(breaking) {b} {k}"] = [(frozenset({b}), need)], list(give.items())
            elif give: print("  GROWS when placed and broken:", b, give)
    return out


FREE = ["#c:cobblestones", "#c:stones", "#c:sands", "#c:gravels", "#c:netherracks", "#c:end_stones", "#minecraft:logs", "#minecraft:planks",
        "#minecraft:dirt", "minecraft:ice", "minecraft:snow_block", "minecraft:clay_ball", "upfall:duskslate", "fluid minecraft:water", "fluid minecraft:lava"]


def with_free_stone(recs):
    """The same recipes when stone, sand, wood, water and all that is made of them alone cost nothing."""
    free = {i for x in FREE for i in (F.expand(x[1:]) if x.startswith("#") else [x])}
    recs = dict(recs)
    while True:
        done = [r for r, (need, _) in recs.items() if all(a & free for a, _n in need)]
        if not done: break
        for r in done: free |= {i for i, _ in recs.pop(r)[1]}
    print(len(free), "things count as free:", " ".join(sorted(i for i in free if re.search("ingot|nugget|gem|diamond|pearl|emerald|netherite|_dust|quartz|redstone|glowstone|xp|experience", i))))
    return {r: ([(a, n) for a, n in need if not a & free], [(i, n) for i, n in give if i not in free]) for r, (need, give) in recs.items()}


def settle(recs, rounds=400):
    price = collections.defaultdict(lambda: 1.0); users = collections.defaultdict(set); why = {}
    for r, (need, _) in recs.items():
        for a, _n in need:
            for i in a: users[i].add(r)
    todo = set(recs)
    for k in range(rounds):
        nxt = set()
        for r in sorted(todo):
            need, give = recs[r]
            cost = sum(n * min(price[i] for i in a) for a, n in need)
            worth = sum(n * price[i] for i, n in give)
            if worth > cost * (1 + 1e-9):
                for i, n in give:
                    if n <= 0: continue
                    price[i] *= cost / worth; why[i] = r
                    nxt |= users[i]
                nxt.add(r)
        todo = nxt
        if not todo: return price, why, k
        if k == rounds // 2: half = dict(price)
    return price, why, {i for i, p in price.items() if p < half.get(i, 1) * 0.9}


def main():
    recs = build()
    recs |= broken(recs)
    recs = {r: v for r, v in recs.items() if not any(k in r for k in KNOWN)}
    if "free" in sys.argv[1:]: recs = with_free_stone(recs)
    print(len(recs), "recipes read")
    for turn in range(200):
        price, why, falling = settle(recs, 600)
        if isinstance(falling, int):
            print("no more circles: prices settled after", falling, "rounds"); return
        # walk back along the recipes that lowered each price until an item repeats: that is a circle
        found = set()
        for start in sorted(falling, key=lambda i: price[i])[:400]:
            path, i = [], start
            while i in why and i not in path:
                path.append(i); need, _ = recs[why[i]]
                i = min((min(a, key=lambda x: price[x]) for a, _ in need), key=lambda x: (x not in falling, price[x]))
            if i in path: found.add(tuple(sorted({why[x] for x in path[path.index(i):]})))
        found = {c for c in found if c}
        if not found: print("still falling, but no simple circle:", sorted(falling)[:20]); return
        for c in sorted(found, key=len):
            print("  CIRCLE")
            for r in c:
                need, give = recs.get(r, ([], []))
                print("    ", r, F.recs.get(r, {}).get("type", ""), " + ".join(f"{n:g} {min(a, key=lambda x: price[x])}" for a, n in need), "->", " + ".join(f"{n:g} {i}" for i, n in give))
        cut = {min(c, key=lambda r: (sum(r in o for o in found) * -1, r)) for c in found}
        for r in cut: recs.pop(r, None)
        print(f"  ({len(falling)} prices falling; set aside to look further: {sorted(cut)})")


if __name__ == "__main__": main()
