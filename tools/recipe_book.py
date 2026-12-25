#!/usr/bin/env python3
"""Makes the website's recipe explorer data out of what the game itself knows.
usage: recipe_book.py <folder>     the "recipes" folder that the test "recipes" of convergence-src/nexustest leaves behind (see HANDOFF.md)
Writes tools/recipes/recipes.json and tools/recipes/icons/<mod>.webp. Commit both: the website is built without the mods.
Needs Pillow."""
import collections, json, os, re, sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "recipes")
ICON, COLS, PER = 32, 64, 4096  # as in Recipes.java
WIDE = 32                       # icons in a row of a mod's sheet

# Kinds that say the same about every tool, food or scroll. They would bury the real recipes; the page explains them in a line each.
EVERY = {
    "framedblocks:framing_saw": "Framing Saw: turns any framed block into any other framed block of the same worth.",
    "flavorbuffs:infusing": "Food infusions: any food can be infused at a crafting table, for a longer, stronger or different effect.",
    "emi:anvil_repairing": "Anvil: repairs tools with their material and puts enchanted books on them.",
    "alloygear:press_repair": "Tool Repair: lay a metal tool or a broken head on a Depot, right-click it with ingots of its metal, and a Mechanical Press works them in.",
    "emi:grinding": "Grindstone: joins two worn tools and takes enchantments off.",
    "irons_spellbooks:arcane_anvil": "Arcane Anvil: raises scrolls, puts spells and upgrade orbs on gear.",
    "irons_spellbooks:scroll_forge": "Scroll Forge: ink, paper and a focus of the school make a scroll of any spell of that school.",
    "ars_n_spells:glyph_press": "Glyph Press: a scroll, a blank glyph plate and source gems make the glyph of that scroll's spell.",
    "legendarysurvivaloverhaul:sewing": "Sewing Table: sews a warm or cool coat onto any armor.",
}
# Pages about things, not ways to make them
SKIP = {"emiffect:status_effect_info", "emi_enchanting:enchantments", "emi:tag", "emi:info", "remi:item_tags", "remi:block_tags", "remi:fluid_tags", "remi:entity_type_tags"}
# Create shows other mods' recipes again on pages of its own; a recipe is listed once with every station that can do it
FOUND = {"emi_loot:mob_drops": "drop", "emi_loot:chest_loot": "chest", "emi_loot:gameplay_drops": "gift", "emi_loot:archaeology_drops": "dig", "emi_ores:oregen": "ore", "emi_ores:geode": "ore"}
NAMES = {"kaleidoscope_nether:star_dust": "Star Dust", "emi:world_interaction": "In the world", "emi_loot:block_drops": "Breaking a block", "minecraft:crafting": "Crafting Table"}

pretty = lambda s: re.sub(r"\s+", " ", re.sub(r"[_/.:]+", " ", s)).strip().title().replace("'S", "'s")
num = lambda x: int(x) if x == int(x) else round(x, 4)


def raw_of(raw, rid):
    """The recipe as its mod wrote it. JEI's pages carry the id as jei:/mod/path."""
    if rid in raw: return raw[rid]
    m = re.match(r"[a-z_]+:/([^/]+)/(.+)", rid)
    return raw.get(f"{m[1]}:{m[2]}", {}) if m else {}


def chance(x):
    if not isinstance(x, dict): return 1
    for k in ("chance", "probability"):
        if isinstance(x.get(k), (int, float)): return x[k]
    return 1


def facts(raw, r, kind):
    """What a player needs besides the items: heat, time, energy, research."""
    out = []
    heat = r.get("heat") or str(raw.get("heat_requirement", raw.get("heatRequirement", "")) or "").lower()
    if heat and heat != "none": out.append({"heated": "Needs a burning Blaze Burner", "superheated": "Needs a Blaze Burner fed with a Blaze Cake"}.get(heat, pretty(heat)))
    ns = str(raw.get("type", kind)).split(":")[0]
    t = raw.get("cookingtime") or raw.get("cooking_time")
    if isinstance(t, (int, float)) and t: out.append(f"{num(t / 20)} s")
    if ns == "immersiveengineering":
        if isinstance(raw.get("time"), (int, float)): out.append(f"{num(raw['time'] / 20)} s")
        if isinstance(raw.get("energy"), (int, float)): out.append(f"{raw['energy']:,.0f} FE")
    elif isinstance(raw.get("energy"), (int, float)): out.append(f"{raw['energy']:,.0f} FE")
    if isinstance(raw.get("experience"), (int, float)) and raw["experience"]: out.append(f"{num(raw['experience'])} XP")
    if isinstance(raw.get("vis"), (int, float)) and raw["vis"]: out.append(f"{num(raw['vis'])} vis")
    if isinstance(raw.get("instability"), (int, float)): out.append(f"Instability {num(raw['instability'])}")
    if isinstance(raw.get("research"), str) and raw["research"]: out.append("Research: " + pretty(raw["research"].split(":")[-1]))
    if kind == "create:sequenced_assembly" and isinstance(raw.get("sequence"), list):
        out.append("Steps: " + ", then ".join(pretty(str(s.get("type", "")).split(":")[-1]).lower() for s in raw["sequence"]))
        if raw.get("loops", 1) > 1: out.append(f"Do all steps {raw['loops']} times")
    return out


def main(src):
    d = json.load(open(os.path.join(src, "recipes.json"), encoding="utf-8"))
    try: raw = json.load(open(os.path.join(src, "raw.json"), encoding="utf-8"))
    except OSError: raw = {}; print("no raw.json: chances, times and aspects will be missing")
    I, L, C, modname = d["items"], d["lists"], d["categories"], d["mods"]
    kinds = [c["id"] for c in C]

    plain = collections.Counter(n for n in {(c["id"], c["name"]) for c in C} for n in [n[1]])
    for c in C:  # two mods both have a Crushing page
        c["label"] = NAMES.get(c["id"], c["name"]) + (f" ({modname.get(c['id'].split(':')[0], c['id'].split(':')[0])})" if plain[c["name"]] > 1 and not c["id"].startswith(("create:", "minecraft:")) else "")
    first = {}
    for n, c in enumerate(C): first.setdefault(c["id"], n)
    for r in d["recipes"]: r["c"] = first[kinds[r["c"]]]  # and some pages are registered twice

    # ------------------------------------------------ names
    for it in I:
        it["name"] = re.sub("\u00a7.", "", it["name"]); it["tip"] = [re.sub("\u00a7.", "", t) for t in it.get("tip", [])]
        tip = [t.strip() for t in it.get("tip", [])]
        it["mod"] = it["id"].split(":")[0]
        it["tip"] = [t for t in tip if t and t != modname.get(it["mod"])]
        if it["kind"] == "JemiStack": it["name"] = pretty(it["id"].split(":")[-1])
        it["name"] = it["name"].strip() or pretty(it["id"].split(":")[-1])
    ids = collections.defaultdict(set)
    for it in I: ids[it["name"], it["mod"]].add((it["id"], it["tip"][0] if it["tip"] else ""))
    vague = {k for k, v in ids.items() if len(v) > 1}
    seen, same = {}, {}
    for n, it in enumerate(I):  # one entry per name: potions and books differ, the same sword with other numbers does not
        if (it["name"], it["mod"]) in vague and it["kind"] == "ItemEmiStack" and it["tip"] and len(it["tip"][0]) < 48 and not it["tip"][0].startswith(("Hold", "Press", "[", "When", "Slot")):
            if it["name"] in ("Music Disc", "Enchanted Book", "Smithing Template", "Banner Pattern", "Painting", "Spawn Egg") or "Upgrade" in it["name"]: it["name"] += ": " + it["tip"][0]
        same[n] = seen.setdefault((it["id"], it["name"], it["kind"]), n)

    # ------------------------------------------------ recipes
    fuel, aspects, book = {}, collections.defaultdict(list), {}
    members = lambda ref: list(dict.fromkeys(same[i] for i in L[ref][1:]))
    lists = {}
    def ref(x):
        """What a slot takes: an item, or ~n for the n-th list of items."""
        m = members(x)
        if len(m) == 1: return m[0]
        return ~lists.setdefault((L[x][0], tuple(m)), len(lists))
    def slots(l, grid=False):
        out, at = [], {}
        for x in l:
            if not x or not members(x[0]):
                if grid: out.append(0)
                continue
            r, n, c = ref(x[0]), x[1] or 1, x[2] if len(x) > 2 else 1
            if I[members(x[0])[0]]["kind"] == "BlockLootEmiStack": continue
            if not grid and (r, c) in at: at[r, c][1] += n; continue
            s = [r, n, c]; at[r, c] = s; out.append(s)
        return out
    pack = lambda l: tuple(0 if not s else (s[0], num(s[1]), num(s[2])) if s[2] != 1 else (s[0], num(s[1])) if s[1] != 1 else (s[0],) for s in l)
    counts = collections.Counter()
    for r in d["recipes"]:
        k = kinds[r["c"]]
        counts[k] += 1
        if k in EVERY or k in SKIP: continue
        if k == "emi:fuel":
            m = re.search(r"([\d.]+) item", " ".join(r.get("t", [])))
            for x in r["i"]:
                if x and m:
                    for i in members(x[0]): fuel[i] = max(fuel.get(i, 0), float(m[1]))
            continue
        if k == "thaumaturge:aspect_from_stacks":
            for x in r["i"]:
                if x:
                    for i in members(x[0]): aspects[i].append((I[members(r["o"][0][0])[0]]["name"], num(x[1])))
            continue
        R = raw_of(raw, r["id"])
        outs = [x for x in r["o"]]
        res = R.get("results")
        if isinstance(res, list) and len(res) == len([x for x in outs if x]):
            outs = [x if not x or len(x) > 2 else x[:2] + [chance(y)] for x, y in zip([x for x in outs if x], res)]
        elif isinstance(R.get("secondaries"), list) and outs:
            sec = R["secondaries"]; live = [x for x in outs if x]
            outs = live[:len(live) - len(sec)] + [x[:2] + [chance(y)] for x, y in zip(live[len(live) - len(sec):], sec)]
        ins = r["i"]
        if k.startswith("thaumaturge:") or k.startswith("create_thaumaturgy:"):  # each aspect is listed as itself, as a phial and as a crystal
            asp = R.get("aspects")
            aspect = lambda x: x and I[L[x[0]][1]]["kind"] == "JemiStack" if len(L[x[0]]) > 1 else False
            has = any(x and aspect(x) for x in ins)
            if has: ins = [x for x in ins if not x or not re.search(r":(phial|essentia_crystal|essentia)$", I[L[x[0]][1]]["id"]) or aspect(x)]
            if isinstance(asp, dict):
                flat = asp.get("aspects", asp)
                if isinstance(flat, dict): ins = [[x[0], flat.get(I[L[x[0]][1]]["id"], x[1])] if x and aspect(x) else x for x in ins]
            elif isinstance(asp, list):
                flat = {str(a.get("aspect", a.get("id"))): a.get("amount", a.get("count", 1)) for a in asp if isinstance(a, dict)}
                ins = [[x[0], flat.get(I[L[x[0]][1]]["id"], x[1])] if x and aspect(x) else x for x in ins]
        grid = "w" in r and k == "minecraft:crafting"
        if k == "create_dragons_plus:coloring": r["k"] = r["k"][-1:]  # the dye, its bucket and its liquid are the same choice
        a, o, c = slots(ins, grid), slots(outs), slots(r["k"])
        if k == "emi_loot:block_drops" and (not a or not o or {x[0] for x in o} <= {x[0] for x in a}): continue
        if not o or (not a and k not in FOUND): continue
        if {x[0] for x in o if x} == {x[0] for x in a if x} and len(a) == 1: continue
        text = [t for t in r.get("t", []) if not re.fullmatch(r"[*N\d.%x ]{1,6}|0\.0 XP|100%|Strict Recipe|Flex Recipe|Weight: .*|Chance: 100.*", t)]
        where = ""
        if k in FOUND:
            path = re.sub(r"^emi_\w+:/\w+/", "", r["id"])
            ns, _, rest = path.partition("/")
            if FOUND[k] in ("chest", "gift", "dig"):
                rest = re.sub(r"^(chests?|gameplay|archaeology|archeology|loot_tables)/", "", rest)
                where = pretty(rest) + ("" if ns == "minecraft" else f" ({modname.get(ns, ns)})")
                text = []
            elif FOUND[k] == "drop": where = text[0] if text else pretty(rest.split("/")[-1]); text = text[1:]
        note = facts(R, r, k)
        note += [t for t in text if not any(t in n or n in t for n in note)][:6]
        key = (r.get("w", 0) if grid else 0, pack(a), pack(o), pack(c), where)
        e = book.get(key)
        if e is None: book[key] = {"k": [r["c"]], "t": list(dict.fromkeys(note))}
        elif r["c"] not in e["k"]:
            e["k"].append(r["c"])
            if len(e["k"]) == 2: e["t"] = [t for t in e["t"] if not re.search(r"\bs$|FE$", t)]  # each station has its own speed
    # ------------------------------------------------ keep only what is used, sorted by mod so that an update changes few pictures
    lkeys = list(lists)
    used, lused = set(), {}
    def touch(l):
        for s in l:
            if not s: continue
            if s[0] < 0: lused.setdefault(s[0], len(lused)); used.update(lkeys[~s[0]][1])
            else: used.add(s[0])
    for (w, a, o, c, _) in book: touch(a); touch(o); touch(c)
    stations = {}
    for n, c in enumerate(C):
        if any(n in e["k"] for e in book.values()):
            stations[n] = [m[0] for x in c["at"] if x for m in [members(x[0])] if m][:12]
            used.update(stations[n])
    pics = sorted((i for i in used), key=lambda i: (I[i]["mod"], I[i]["kind"], I[i]["id"], I[i]["name"]))
    mods = sorted({I[i]["mod"] for i in pics})
    new = {i: n for n, i in enumerate(pics)}
    kindno = {n: j for j, n in enumerate(stations)}
    items = []
    for i in pics:
        it = I[i]
        row = [it["name"], mods.index(it["mod"]), it["id"].split(":", 1)[1]]
        info = {}
        if it["kind"] != "ItemEmiStack": info["k"] = {"FluidEmiStack": "Fluid", "MobEffectEmiStack": "Effect", "BiomeEmiStack": "Biome", "JemiStack": "Aspect"}.get(it["kind"], it["kind"])
        if it.get("food"): info["f"] = [it["food"], it["sat"]]
        if it.get("uses"): info["u"] = it["uses"]
        if i in fuel: info["b"] = num(fuel[i])
        if aspects.get(i): info["a"] = [list(a) for a in sorted(set(aspects[i]), key=lambda a: -a[1])]
        tip = [t for t in it["tip"] if not t.startswith(("Hold", "Press", "[", "Slot:")) and t not in it["name"]][:5]
        if tip: info["t"] = tip
        items.append(row + ([info] if info else []))
    move = lambda l: [0 if not s else ([~lused[s[0]] if s[0] < 0 else new[s[0]]] + list(s[1:])) for s in l]
    thin = lambda l: [s[0] if s and len(s) == 1 else s if s else None for s in l]
    recipes = []
    for (w, a, o, c, where), e in book.items():
        row = [[kindno[k] for k in e["k"]], thin(move(a)), thin(move(o)), thin(move(c)), w, e["t"], where]
        while row and not row[-1]: row.pop()
        recipes.append(row)
    recipes.sort(key=lambda r: (r[0], json.dumps(r[2]), json.dumps(r[1])))
    data = {
        "mods": [[m, modname.get(m, pretty(m))] for m in mods],
        "kinds": [[C[n]["id"], C[n]["label"], [new[i] for i in at], FOUND.get(C[n]["id"], "")] for n, at in stations.items()],
        "lists": [[lkeys[~l][0]] + [new[i] for i in lkeys[~l][1]] for l in lused],
        "every": [EVERY[k] for k in EVERY if counts[k]], "left": sum(counts[k] for k in EVERY), "items": items, "recipes": recipes}

    # ------------------------------------------------ write
    os.makedirs(os.path.join(OUT, "icons"), exist_ok=True)
    one = lambda v: json.dumps(v, ensure_ascii=False, separators=(",", ":"))
    with open(os.path.join(OUT, "recipes.json"), "w", encoding="utf-8", newline="\n") as f:  # a line each, so that git keeps updates small
        f.write("{" + ",\n".join(f'"{k}":' + ("[\n" + ",\n".join(map(one, v)) + "\n]" if isinstance(v, list) else one(v)) for k, v in data.items()) + "}\n")
    sheets = {}
    def picture(i):
        n, k = i // PER, i % PER
        if n not in sheets: sheets[n] = Image.open(os.path.join(src, f"sheet_{n}.png")).convert("RGBA")
        x, y = k % COLS * ICON, k // COLS * ICON
        return sheets[n].crop((x, y, x + ICON, y + ICON))
    old, blank = set(os.listdir(os.path.join(OUT, "icons"))), []
    for m in mods:
        mine = [i for i in pics if I[i]["mod"] == m]
        s = Image.new("RGBA", (WIDE * ICON, (len(mine) + WIDE - 1) // WIDE * ICON))
        for n, i in enumerate(mine):
            p = picture(i)
            if not p.getbbox() and I[i]["kind"] == "ItemEmiStack": blank.append(I[i]["id"])
            s.paste(p, (n % WIDE * ICON, n // WIDE * ICON))
        s.save(os.path.join(OUT, "icons", m + ".webp"), lossless=True, quality=100, method=4)
        old.discard(m + ".webp")
    for f in old: os.remove(os.path.join(OUT, "icons", f))
    from showcase import START  # the main page shows these; it is one file, so they are pictures of their own
    os.makedirs(os.path.join(OUT, "start"), exist_ok=True)
    for f in os.listdir(os.path.join(OUT, "start")): os.remove(os.path.join(OUT, "start", f))
    for i in reversed(pics):
        if I[i]["id"] in START: picture(i).save(os.path.join(OUT, "start", I[i]["id"].replace(":", "_") + ".png"), optimize=True)
    size = lambda p: os.path.getsize(p) / 1e6
    print(f"{len(recipes)} recipes, {len(items)} items, {len(lused)} lists, {len(stations)} kinds, {len(mods)} mods; left out {data['left']}")
    print(f"recipes.json {size(os.path.join(OUT, 'recipes.json')):.1f} MB, pictures {sum(size(os.path.join(OUT, 'icons', f)) for f in os.listdir(os.path.join(OUT, 'icons'))):.1f} MB; {len(blank)} without a picture: {blank[:12]}")


if __name__ == "__main__":
    if len(sys.argv) != 2: sys.exit(__doc__)
    main(sys.argv[1])
