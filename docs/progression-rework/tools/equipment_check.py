#!/usr/bin/env python3
"""Compare a finished build with equipment/changes.tsv, without the game.
Usage: equipment_check.py <build-data dir> [alloygear.jar]      (PACK_MODS and PRISM_DATA as for the generator)
OK: the new value is in the build. OPEN: still the old one. WRONG: neither, or something else in the file moved too.
Ends with 1 on any WRONG or OPEN row."""
import csv, glob, json, os, re, sys, tomllib, zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", "..", ".."))
sys.path.insert(0, os.path.join(ROOT, "convergence-src"))
from pack_paths import MODS, need_vanilla

BUILD = sys.argv[1]
JAR = sys.argv[2] if len(sys.argv) > 2 else os.path.join(ROOT, "convergence-src", "alloygear", "alloygear.jar")
SCHOOLS = "archevoker cryomancer cultist electromancer plagued priest pyromancer shadowwalker wizard".split()


def nums(s):
    return [float(x) for x in re.findall(r"\d+(?:\.\d+)?", s)]


def judge(have, old, new):
    return "OK" if have == new else "OPEN" if have == old else "WRONG"


def built(path):
    p = os.path.join(BUILD, "data", *path.split("/"))
    return json.load(open(p, encoding="utf-8")) if os.path.exists(p) else None


def recipe(rid):
    ns, path = rid.split(":")
    return built(f"{ns}/recipe/{path}.json")


def config(name):
    return tomllib.load(open(os.path.join(ROOT, "minecraft", "config", name), "rb"))


def in_jar(pattern, name):
    with zipfile.ZipFile(glob.glob(os.path.join(glob.escape(MODS), pattern))[0]) as z:
        return json.loads(z.read(name).decode("utf-8-sig"))


def differences(a, b, at=""):
    if isinstance(a, dict) and isinstance(b, dict):
        return [d for k in a.keys() | b.keys() for d in differences(a.get(k), b.get(k), f"{at}/{k}")]
    if isinstance(a, list) and isinstance(b, list) and len(a) == len(b):
        return [d for i, (x, y) in enumerate(zip(a, b)) for d in differences(x, y, f"{at}/{i}")]
    return [] if a == b else [at]


with zipfile.ZipFile(JAR) as z:
    names = z.namelist()
    ITEMS = json.loads(z.read("alloygear_balance.json"))["items"]
    LINKED = "dev/convergence/alloygear/ItemBalance.class" in names and b"ItemBalance" in z.read("dev/convergence/alloygear/AlloyGear.class")
SOURCE = json.load(open(os.path.join(ROOT, "convergence-src", "alloygear", "res", "alloygear_balance.json"), encoding="utf-8"))["items"]
seen = set()


def items(row):
    """Rows for alloygear: the list in the jar holds [old, new] for each number."""
    ids = [row["target"]]
    if "*" in ids[0]:
        ids = [f"irons_spellbooks:{s}{re.search(r'_[a-z]+', ids[0].split('*')[1])[0]}" for s in SCHOOLS]
    keys = [k.strip().split()[0] for k in row["what"].split("/")]
    want = {k: [o, n] for k, o, n in zip(keys, nums(row["old"]), nums(row["new"]))}
    seen.update(ids)
    bad = [i for i in ids if ITEMS.get(i) != want]
    return ("OK", f"{len(ids)} item(s)") if not bad else ("OPEN" if not any(i in ITEMS for i in bad) else "WRONG", ", ".join(bad))


def check(row):
    t, what, old, new = row["target"], row["what"], row["old"], row["new"]
    if t == "minecraft:enchantment/protection":
        o = built("minecraft/enchantment/protection.json")
        if o is None:
            return "OPEN", "no file"
        with zipfile.ZipFile(need_vanilla()) as z:
            van = json.loads(z.read("data/minecraft/enchantment/protection.json"))
        v = o["effects"]["minecraft:damage_protection"][0]["effect"]["value"]
        extra = [d for d in differences(van, o) if not d.endswith(("/value/base", "/value/per_level_above_first"))]
        return ("WRONG", "also differs from the game's file: " + ", ".join(extra)) if extra else (judge([v["base"], v["per_level_above_first"]], nums(old), nums(new)), str(v))
    if t.startswith("file:cgs "):
        path = "cgs/" + t.split()[1]
        o, org = built(path), in_jar("create-gunsmithing-*.jar", "data/" + path)
        if o is None:
            return "OPEN", "no file"
        ammo = {"gatling": ["cgs:round_gatling_piercing", "cgs:round_gatling"], "nailgun": ["cgs:nail_steel", "cgs:nail"]}[os.path.basename(path)[:-5]]
        paths = [f"/ammoData/{a}/projectile/damage" for a in ammo] + (["/general/rate"] if "rate" in what else [])
        read = lambda f: [f["ammoData"][a]["projectile"]["damage"] for a in ammo] + ([f["general"]["rate"]] if "rate" in what else [])
        if read(org) != nums(old):
            return "WRONG", f"the mod itself now has {read(org)}"
        extra = [d for d in differences(org, o) if d not in paths]
        return ("WRONG", "also changed: " + ", ".join(extra)) if extra else (judge(read(o), nums(old), nums(new)), str(read(o)))
    if t.startswith("config:"):
        name, _, where = t[7:].partition(" ")
        o = config(name)
        if name.startswith("irons_artifice"):
            have = [g.get(what) for g in o["guns"]["overrides"] if g["item"] == where]
            if not o["guns"]["enabled"] or len(have) != 1:
                return "WRONG", "overrides are off or the gun is not listed once"
            return ("OPEN", "no override") if have[0] is None else (judge(have, None, nums(new)), str(have[0]))
        if not where:
            have = re.findall(rf"{what}'?: (True|False)", str(o))
            return judge(have, [old.capitalize()], [new.capitalize()]), str(have)
        for part in where.split("."):
            o = o[part]
        for part in [v for v in o.values() if isinstance(v, dict)]:  # a boss has its limits in tables of their own
            o = {**o, **part}
        have = [float(o[k.strip()]) for k in what.split("/")]
        return judge(have, nums(old), nums(new)), str(have)
    if "alloygear" in row["where"]:
        return items(row)
    o = recipe(t)
    if row["group"] == "duplicate":
        gone = [t] + re.findall(r"convergence:\S+", new)
        left = [r for r in gone if "neoforge:false" not in json.dumps(recipe(r)) and not (r.startswith("convergence:") and recipe(r) is None)]
        return ("OPEN", "still there: " + ", ".join(left)) if left else ("OK", "removed")
    if t.startswith("alloyed:mixing/bronze"):
        both = [recipe(t), recipe(t + "_x3")]
        return ("OPEN", "not replaced") if None in both else (("OPEN", "heated") if "heat" in json.dumps(both) else ("OK", "no heat"))
    ids = re.findall(r"[a-z_]+:[a-z_]+", new)
    text = json.dumps(o)
    return ("OPEN", "not in the recipe: " + ", ".join(ids)) if o is None or not all(i in text for i in ids) else ("OK", ", ".join(ids))


failed, count = [], {"OK": 0, "OPEN": 0, "WRONG": 0}
for row in csv.DictReader(open(os.path.join(HERE, "..", "equipment", "changes.tsv"), encoding="utf-8"), delimiter="\t", quoting=csv.QUOTE_NONE):
    state, note = check(row)
    count[state] += 1
    if state != "OK":
        failed.append(row["target"])
    print(f"{state:5} {row['rank']} {row['target']} | {row['what']}: {note}")
for ok, text in ((LINKED, "alloygear.jar holds ItemBalance and starts it"), (ITEMS == SOURCE, "the list in the jar is the one in the source"),
                 (set(ITEMS) == seen, "the list holds no item without a row: " + ", ".join(sorted(set(ITEMS) - seen)))):
    print("OK   " if ok else "WRONG", text)
    if not ok:
        failed.append(text)
print(count, "failed:", failed or "none")
sys.exit(bool(failed))
