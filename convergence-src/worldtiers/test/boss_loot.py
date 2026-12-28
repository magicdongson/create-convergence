"""Do the bosses give what the Creative Blaze Cake and the Convergence Armor need? Reads the loot tables and recipes of the pack, needs no game.
usage: boss_loot.py <generator output folder> [--tsv FILE]   (PRISM_DATA and PACK_MODS as for the generator)

Least per kill: what one kill gives for certain, with no Looting. A drop with a chance counts as 0; "killed by a player" counts as certain.
Need: what one full set of four pieces takes at the least, counted back through the recipes
always along the cheapest one. The two drops that are not in a loot table are in CODE, with the class they were read from. Exit 0: every drop is certain and route.json agrees."""
import argparse, collections, json, math, os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__)); DOCS = os.path.join(HERE, "../../../docs/progression-rework")
sys.path.insert(0, os.path.join(DOCS, "tools"))
from packdata import expand, load  # noqa: E402

PIECES = [f"supergear:convergence_{s}" for s in ("helmet", "chestplate", "leggings", "boots")]
CAKE, CORE = "create:creative_blaze_cake", "supergear:convergence_core"
# boss: its loot table
BOSSES = {
    "Ignis": "cataclysm:entities/ignis", "Maledictus": "cataclysm:entities/maledictus", "The Leviathan": "cataclysm:entities/the_leviathan",
    "Ender Guardian": "cataclysm:entities/ender_guardian", "Netherite Monstrosity": "cataclysm:entities/netherite_monstrosity",
    "Ancient Remnant": "cataclysm:entities/ancient_remnant", "Scylla": "cataclysm:entities/scylla", "The Harbinger": "cataclysm:entities/the_harbinger",
    "Ender Golem": "cataclysm:entities/ender_golem", "Fire Boss": "irons_spellbooks:entities/fire_boss", "The Obliterator": "legendary_monsters:entities/the_obliterator",
    "Possessed Paladin": "legendary_monsters:entities/posessed_paladin", "Withered Abomination": "legendary_monsters:entities/withered_abomination",
    "Fold Warden": "upfall:entities/fold_warden", "Ender Dragon": "irons_spellbooks:entities/additional_dragon_loot",  # added by entity_drops/ender_dragon_modifier, without a chance
    "The boss of a maze": "thaumaturge:labyrinth/primordial_pearl",  # out of its reliquary, not from the body: see pearls()
    "Unbound Marid": "occultism:entities/marid_unbound"}
CODE = {"Wilden Chimera": ("ars_nouveau:wilden_tribute", 1, "WildenChimera.dropCustomDeathLoot, Ars Nouveau 5.14.0"),
        "The Wither": ("minecraft:nether_star", 1, "WitherBoss.dropCustomDeathLoot, vanilla")}


def pearls():
    """ReliquaryClaims.earnsPearl of Thaumaturge 1.1.1: who took part in the fight gets a pearl, unless the server's config says otherwise."""
    f = os.path.join(HERE, "../../../minecraft/config/thaumaturge-server.toml")
    m = re.search(r"^\s*pearl_?policy\s*=\s*\"(\w+)\"", open(f, encoding="utf-8").read(), re.I | re.M) if os.path.exists(f) else None
    return m[1].upper() if m else "EACH_ELIGIBLE"  # the mod's default


def low(n):
    """The least of a number provider, rounded as the game does it. A binomial or a score may give nothing."""
    if isinstance(n, (int, float)): return math.floor(n + 0.5)
    if n.get("type", "minecraft:uniform") == "minecraft:uniform": return low(n["min"])
    return low(n["value"]) if n["type"] == "minecraft:constant" else 0


def certain(conditions): return all(c["condition"] == "minecraft:killed_by_player" for c in conditions or ())


def least(p, table, seen=()):
    """item -> how many are certain"""
    out = collections.Counter()
    if table in seen or table not in p.loot: return out
    for pool in json.loads(p.loot[table]).get("pools", []):
        if not certain(pool.get("conditions")): continue
        gives = [entry(p, e, seen + (table,)) for e in pool["entries"]]
        for i in set.intersection(*(set(g) for g in gives)): out[i] += low(pool.get("rolls", 1)) * min(g[i] for g in gives)
    return +out


def entry(p, e, seen):
    if not certain(e.get("conditions")): return {}
    kind = e["type"].split(":")[-1]
    if kind == "loot_table": return dict(least(p, e["value"], seen)) if isinstance(e.get("value"), str) else {}
    if kind != "item": return {}
    n = 1
    for f in e.get("functions", []):
        if f["function"] == "minecraft:set_count" and certain(f.get("conditions")): n = low(f["count"]) + (n if f.get("add") else 0)
    return {e["name"]: n}


FIELDS = ("ingredients", "pedestalItems", "reagent", "activation_item", "base", "addition", "template", "catalyst", "components", "ingredient", "input", "inputs", "additions")


DONE = " (infused)"
changed = set()  # items that an infusion changes in place; the next recipe asks for the changed one


def ingredients(p, r):
    """[(items that fit, count)]"""
    def one(x, n=1):
        if isinstance(x, list): return [(set().union(*(a for y in x for a, _ in one(y))), n)] if x else []
        if isinstance(x, str): return [(expand(p, x[1:]) if x[0] == "#" else {x}, n)]
        if not isinstance(x, dict): return []
        n *= x["count"] if isinstance(x.get("count"), int) else 1
        if "ingredient" in x: return one(x["ingredient"], n)
        if "tag" in x: return [(expand(p, x["tag"]), n)]
        i = x.get("item") or x.get("items") or x.get("id")
        if x.get("type") == "neoforge:components" and isinstance(i, str) and i + DONE in changed: i += DONE
        return one(i, n) if i else []
    out = []
    if "key" in r and "pattern" in r:
        for k, n in collections.Counter("".join(r["pattern"])).items():
            if k in r["key"]: out += one(r["key"][k], n)
        return out
    for f in FIELDS:
        for x in (r[f] if isinstance(r.get(f), list) else [r[f]] if f in r else []): out += one(x)
    return out


def results(r):
    if "catalyst_patch" in r: yield r["catalyst"]["item"] + DONE, 1
    for x in [r.get("result")] + (r["results"] if isinstance(r.get("results"), list) else []) + [r.get("output")]:
        if isinstance(x, str): yield x, 1
        elif isinstance(x, dict) and (i := x.get("id") or x.get("item")) and isinstance(i, str) and x.get("chance", 1) == 1: yield i, x.get("count", 1)


def need(made, drops, goal, limit=16):
    """How much of each drop one of `goal` takes at the least. Everything starts at nothing and grows until it no longer changes."""
    out = {}
    for d in drops:
        cost = {d: 1.0}
        for _ in range(limit):
            new = {d: 1.0}
            for item, ways in made.items():
                if item == d: continue
                c = min(sum(n * min((cost.get(i, 0) for i in fit), default=0) for fit, n in ing) / count for ing, count in ways)
                if c: new[item] = c
            if new == cost: break
            cost = new
        out[d] = [cost.get(g, 0) for g in goal]
    return out


def main():
    a = argparse.ArgumentParser(); a.add_argument("build"); a.add_argument("--tsv"); a = a.parse_args()
    p = load(a.build); made, bad = collections.defaultdict(list), []
    changed.update(r["catalyst"]["item"] + DONE for r in p.recipes.values() if "catalyst_patch" in r)
    for r in p.recipes.values():
        ing = ingredients(p, r)
        if ing:
            for i, n in results(r): made[i].append((ing, n))
    kills = {k["boss"]: k for k in json.load(open(os.path.join(DOCS, "route.json"), encoding="utf-8"))["kills"]}
    for b in kills.keys() - BOSSES.keys() - CODE.keys(): bad.append(f"{b} is in route.json, but not in this check")
    rows, need_of = [], need(made, sorted({k["drop"] for k in kills.values()}), PIECES + [CAKE, CORE])
    for b, k in kills.items():
        d = k["drop"]
        if b in CODE: gives, source = CODE[b][1] if CODE[b][0] == d else 0, CODE[b][2]
        else:
            source = BOSSES.get(b, "?"); g = least(p, source)
            if source not in p.loot: bad.append(f"{b}: no loot table {source}")
            # a block of it counts as what it is worth on the crafting table
            gives = g[d] + sum(n * max((c for ing, c in made[d] if len(ing) == 1 and ing[0] == ({i}, 1)), default=0) for i, n in g.items() if i != d)
        n = need_of[d]; total = math.ceil(sum(n[:4]) - 1e-6)
        if not gives: bad.append(f"{b}: {d} is not certain")
        if not total: bad.append(f"{d} from {b}: the armor does not need it")
        if gives != k["per_kill"]: bad.append(f"{b}: gives {gives} {d}, route.json says {k['per_kill']}")
        # more is fine: the Wither's star is also for the key and the Harbinger
        if total > k["needed"]: bad.append(f"{b}: the armor takes {total} {d}, route.json says {k['needed']}")
        rows.append((b, d, gives, round(n[4], 2), round(n[5], 2), total, math.ceil(total / gives) if gives else "-", source))
    if (policy := pearls()) != "EACH_ELIGIBLE": bad.append(f"the pearl of a maze: the config says {policy}")
    head = ("boss", "drop", "least_per_kill", "per_cake", "per_core", "full_set", "kills", "source")
    text = ["\t".join(map(str, r)) for r in [head] + rows]
    print("\n".join(text))
    if a.tsv: open(a.tsv, "w", encoding="utf-8", newline="\n").write("\n".join(text) + "\n")
    print("\n".join("BAD " + b for b in bad) or "all good"); return bool(bad)


if __name__ == "__main__": sys.exit(main())
