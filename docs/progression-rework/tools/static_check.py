"""Every static check of a build, with one command. Starts no game and changes nothing in the repository: it works on copies.

    python docs/progression-rework/tools/static_check.py                 the working tree as it is
        --build DIR    use this generator output instead of running gen/run.py (saves 25 s)
        --work DIR     keep the working folder there (default: a new one in the temp folder, removed at the end)
        --save FILE    write the results as the new baseline
        --baseline F   compare with this file (default docs/progression-rework/qa/baseline.json)
        --progress     a build half way: exit 0 when only things fail that failed in the baseline too
        --model        test the plan, not the build: applies the agreed gate changes to the recipe graph (gates only)
        --only a,b     ids gates loops conflicts chances rulings quests book route decisions ("decisions" alone needs no build and takes a second)
        --index        also write decisions/INDEX.md from everyone's log; for the lead, after a merge

Finds the mods folder and Prism's data folder itself; PACK_MODS and PRISM_DATA overrule that. Exit 0: everything passed. 1: something failed. 2: a check could not run.
OLD in front of a line: it failed in the baseline too. NEW: this build brought it.
"""
import argparse, collections, contextlib, glob, hashlib, io, json, os, re, shutil, subprocess, sys, tempfile, threading, time

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", "..", ".."))
SRC = os.path.join(ROOT, "convergence-src")
CHECKS = ["ids", "gates", "loops", "conflicts", "chances", "rulings", "quests", "book", "route", "decisions"]
LEAST_FREE = 1.2e9   # bytes; no further job starts below this
PEAK = 0.55e9        # what one job takes at most (measured: 520 MB)


# ---------------------------------------------------------------- the model checks; each returns ({key: text}, note)
def short(x): return x.split(":", 1)[-1]


def gates(pack, w):
    import expected, ways
    from chain import CLOSERS
    from gate_check import made
    bad, open_ = {}, []
    full, ways_there = ways.reach(w), {x[0] for x in w.all}
    for c in {*CLOSERS, *expected.CONVERGENCE}:
        if c not in full: bad[f"lost {c}"] = f"{c} can no longer be had at all"
    for age, target, need, how, routes in expected.GATES:
        name = f"{age}: {target} needs {' or '.join(need)}"
        if target not in full: bad[f"lost {target}"] = f"{target} can no longer be had at all"; continue
        for r in routes:
            if r not in ways_there: bad[f"route {r}"] = f"{name}: the route left open on purpose is gone: {r}"
        ok = lambda way: way[0] not in routes and (how == "found" or made(way))
        have = ways.reach(w, ok, ban=set(need))
        if target in have:
            tr = [x.strip() for x in ways.trace(w, have, target, maxd=5)]
            bad[name] = f"{name}; way around it: " + " | ".join(tr[:6])
        elif routes: open_.append(short(target))
    for target, dim in expected.EARLY:
        if target not in ways.reach(w, ban={dim}): bad[f"early {target}"] = f"{target} must be possible without {dim}, and is not"
    return bad, f"{len(expected.GATES)} gates" + (f"; ways left open on purpose for {', '.join(open_)}" if open_ else "")


# machines that take the first recipe that fits, so a second one for the same input never runs. Left out: machines where the player picks
# the result (stonecutter, End anvil, saw with a filter, blueprints, pots, rituals) and sequenced assembly.
PICKS = re.compile(r"^(create:(crushing|milling|pressing|splashing|haunting|mixing|compacting|mechanical_crafting|filling|emptying|deploying|item_application)|"
                   r"create_dragons_plus:(ending|freezing)|create_thaumaturgy:purifying|createaddition:(rolling|charging)|create_enchantment_industry:grinding|"
                   r"minecraft:(crafting_shaped|crafting_shapeless|smelting|blasting|smoking|campfire_cooking|smithing_transform)|bclib:alloying|"
                   r"immersiveengineering:(crusher|arc_furnace|alloy|metal_press|blast_furnace|coke_oven|squeezer|fermenter|refinery|mixer|bottling_machine|hammer_crushing)|"
                   r"ars_nouveau:(crush|enchanting_apparatus|imbuement)|occultism:(crushing|spirit_fire)|thaumaturge:(arcane_workbench_shaped|arcane_workbench_shapeless|infusion))$")
GRID = {"minecraft:crafting_shaped": "crafting", "minecraft:crafting_shapeless": "crafting",
        "thaumaturge:arcane_workbench_shaped": "arcane workbench", "thaumaturge:arcane_workbench_shapeless": "arcane workbench"}
INPUTS = ("ingredients", "ingredient", "input", "inputs", "input0", "input1", "base", "addition", "template", "reagent", "pedestalItems", "components", "catalyst", "catalysts",
          "additives", "mold", "fluid", "activation_item")


def signature(w, d):
    """(machine, layout or None, tuple of ingredients). An ingredient is the set of things that will do; special data makes it its own thing."""
    t = d["type"]

    def one(x):
        s = w.alts({**x, "amount": 1} if isinstance(x, dict) and "fluid" in x else x)
        extra = json.dumps(x, sort_keys=True) if "components" in json.dumps(x) else ""
        return frozenset(i + extra for i in s)
    if "pattern" in d:
        rows = [r for r in d["pattern"]]
        width = max(map(len, rows)); rows = [r.ljust(width) for r in rows]
        while rows and not rows[0].strip(): rows.pop(0)
        while rows and not rows[-1].strip(): rows.pop()
        cols = [i for i in range(width) if any(r[i] != " " for r in rows)]
        rows = [r[min(cols):max(cols) + 1] for r in rows]
        cells = [(y, x, c) for y, r in enumerate(rows) for x, c in enumerate(r) if c != " "]
        return GRID.get(t, t), tuple((y, x) for y, x, _ in cells), tuple(one(d["key"][c]) for *_, c in cells)
    ing = []
    for k in INPUTS:
        v = d.get(k)
        if v is None or t.startswith("immersiveengineering:") and k == "fluid" and re.search("squeezer|fermenter", t): continue
        if isinstance(v, dict) and k in ("catalysts",): v = list(v.values())
        if isinstance(v, list) and k != "ingredient":
            for x in v: ing += [one(x)] * (x.get("count", 1) if isinstance(x, dict) and "count" in x and t in GRID else 1)
        else: ing.append(one(v))
    heat = d.get("heat_requirement", "none")
    return GRID.get(t, t) + ("" if heat == "none" else " " + heat), None, tuple(ing)


def fits(a, b):
    """Can the same items satisfy both lists? Finds a full pairing."""
    match = {}

    def put(i, seen):
        for j in range(len(b)):
            if j not in seen and a[i] & b[j]:
                seen.add(j)
                if j not in match or put(match[j], seen): match[j] = i; return True
        return False
    return all(put(i, set()) for i in range(len(a)))


def conflicts(pack, w):
    import expected
    sig, at = {}, collections.defaultdict(set)
    skipped = 0
    for r, d in pack.recipes.items():
        if not PICKS.match(d.get("type", "")): continue
        try: m, layout, ing = signature(w, d)
        except (KeyError, TypeError, AttributeError, ValueError): skipped += 1; continue
        if not ing or not all(ing): continue           # an empty tag: it can never run
        sig[r] = (m, layout, ing)
        for i in set().union(*ing): at[(m, len(ing), i)].add(r)
    bad, twins, fine, amount = {}, 0, 0, {}
    def gives(r):
        if r not in amount:
            d = pack.recipes[r]; amount[r] = json.dumps(norm([x for x in [d.get("result"), *d.get("results", ())] if isinstance(x, dict)]), sort_keys=True, default=str)
        return amount[r]
    for r, (m, layout, ing) in sig.items():
        rare = min(ing, key=len)
        for o in sorted(set().union(*(at[(m, len(ing), i)] for i in rare))):
            if o <= r: continue
            _, l2, ing2 = sig[o]
            if layout and l2:
                if layout != l2 or not all(a & b for a, b in zip(ing, ing2)): continue
            elif not fits(ing, ing2): continue
            same = w.outs(pack.recipes[r]) == w.outs(pack.recipes[o])
            if same and gives(r) == gives(o): twins += 1; continue
            if any(re.fullmatch(x, f"{a} = {b}") for x, _ in expected.FINE for a, b in ((r, o), (o, r))): fine += 1; continue
            both = sorted(ing[0] & (ing2[0] if layout and l2 else set().union(*ing2)))
            bad[f"{r} = {o}"] = f"{m}: {r} and {o} take the same input" + (f" ({both[0].split('{')[0]})" if both else "") + (", same result in another amount" if same else ", different result")
    return bad, f"{len(sig)} recipes on machines that take the first fit; {twins} pairs give the same thing in the same amount, {fine} were judged harmless (expected.FINE)" + (f"; {skipped} not read" if skipped else "")


def norm(res):
    """Results as {item: sorted (chance, count)}."""
    out = collections.defaultdict(list)
    for x in res: out[x.get("id") or x.get("item")].append((round(float(x.get("chance", 1)), 6), int(x.get("count", 1))))
    return {k: sorted(v) for k, v in out.items()}


def chances(pack, w):
    import expected
    bad, n = {}, 0
    rows = json.load(open(os.path.join(ROOT, "docs/progression-rework/renewables.json"), encoding="utf-8"))
    def compare(i, have, want):
        if not have: bad[i] = f"{i} is missing"; return
        for k, a, b in (("type", have.get("type"), want["type"]), ("time", have.get("processing_time"), want.get("processing_time")),
                        ("heat", have.get("heat_requirement"), want.get("heat_requirement")), ("results", norm(have.get("results", [])), norm(want["results"])),
                        ("input", sorted(map(sorted, map(w.alts, have.get("ingredients", [])))), sorted(map(sorted, map(w.alts, want["ingredients"]))))):
            if a != b: bad[f"{i} {k}"] = f"{i}: {k} is {a}, should be {b}"

    for row in rows:
        if row.get("switch_off"):
            n += 1
            if row["switch_off"] in pack.recipes: bad["off " + row["switch_off"]] = f"{row['switch_off']} is active, the matrix switches it off"
        for p in (row.get("proposal") or {}).get("recipes", []):
            i, have = p["id"], pack.recipes.get(p["id"])
            if i in expected.NOT_AS_WRITTEN: continue
            n += 1
            if p["action"] == "off":
                if have: bad["off " + i] = f"{i} is active, the matrix switches it off"
                continue
            compare(i, have, p["json"])
    for r, want in expected.APPROVED.items():
        n += 1; compare(r, pack.recipes.get(r), want)
    whole, metals = expected.GLANCE
    pays = lambda d: {k: sum(c * k2 for c, k2 in v) for k, v in norm(d.get("results", [])).items()}
    block = pays(pack.recipes.get(whole, {}))
    for r, d in pack.recipes.items():
        if d.get("type") == "create:crushing" and any(re.search("glance.*slab", i) for x in d.get("ingredients", []) for i in w.alts(x)):
            for m in metals:
                if pays(d).get(m, 0) > block.get(m, 0) / 2 + 1e-9: bad[f"slab {r} {m}"] = f"{r}: a glance slab gives {pays(d)[m]:g} {m}, a whole block {block.get(m, 0):g}; two slabs are one block"
        for thing, metal in expected.SEEDED:
            if re.match("create:(crushing|milling|mixing|compacting|splashing|haunting)$", d.get("type", "")) and thing in w.outs(d) and not any(metal in y for x in d.get("ingredients", []) for y in w.alts(x)):
                bad[f"{metal} {r}"] = f"{r} gives {thing} without anything made of {metal}"
    return bad, f"{n} rows of the matrix"


def rulings(pack, w):
    import expected
    bad = {}
    for no, r, state, *rest in expected.RULES:
        d = pack.recipes.get(r)
        if state == "off":
            if d: bad[f"{no} {r}"] = f"ruling {no}: {r} is still active"
            continue
        if not d: bad[f"{no} {r}"] = f"ruling {no}: {r} is not there"; continue
        need, never, give, nogive = (*rest, *[[]] * 4)[:4]
        ing, out = w.ins(d), w.outs(d)
        has = set().union(*ing) if ing else set()
        e = [f"does not take {x}" for x in need if x not in has] + [f"still takes {x}" for x in never if x in has]
        e += [f"does not give {x}" for x in give if x not in out] + [f"still gives {x}" for x in nogive if x in out]
        if e: bad[f"{no} {r}"] = f"ruling {no}: {r} " + ", ".join(e)
    for no, kind, a, b in expected.MAKES:
        if not any(d.get("type") == kind and b in w.outs(d) and any(a in x for x in w.ins(d)) for d in pack.recipes.values()):
            bad[f"{no} {b}"] = f"ruling {no}: no {kind} recipe makes {b} from {a}"
    for no, t, never, need in expected.LOOT:
        text = pack.loot.get(t)
        if text is None: bad[f"{no} {t}"] = f"ruling {no}: loot table {t} is not there"; continue
        text += "".join(m for m in pack.loot_mods.values() if f'"{t}"' in m)
        e = [f"still holds {x}" for x in never if f'"{x}"' in text] + [f"does not hold {x}" for x in need if f'"{x}"' not in text]
        if e: bad[f"{no} loot {t}"] = f"ruling {no}: loot table {t} " + ", ".join(e)
    for no, t, never, need in expected.TRADES:
        text = pack.trades.get(t, "")
        e = [f"still sells {x}" for x in never if f'"{x}"' in text] + [f"does not sell {x}" for x in need if f'"{x}"' not in text]
        if e: bad[f"{no} trade {t}"] = f"ruling {no}: trade {t} " + ", ".join(e)
    for no, t, never, need in expected.TAGS:
        have = w.tag(t)
        e = [f"still holds {x}" for x in never if x in have] + [f"does not hold {x}" for x in need if x not in have]
        if e: bad[f"{no} tag {t}"] = f"ruling {no}: tag {t} " + ", ".join(e)
    for no, t, need in expected.BIOMES:
        ns, path = t.split(":"); f = os.path.join(pack.build, "data", ns, "tags", "worldgen", "biome", path + ".json")
        text = open(f, encoding="utf-8").read() if os.path.exists(f) else ""
        e = [x for x in need if f'"{x}"' not in text]
        if e: bad[f"{no} biomes {t}"] = f"ruling {no}: our biome tag {t} does not name " + ", ".join(e)
    return bad, f"{sum(map(len, (expected.RULES, expected.MAKES, expected.LOOT, expected.TRADES, expected.TAGS, expected.BIOMES)))} rulings"


def plan(pack):
    """The recipe graph as it will be once every ruling is built: what_if.py for sections 8 and 10, the lines of expected.py on top."""
    import expected, ways, what_if
    pack.recipes.update(expected.APPROVED)
    w = ways.build(pack)
    what_if.REMOVE = {r for r in what_if.REMOVE if r not in (expected.CRUCIBLE, expected.NETHER_BRICKS)}
    needs = {x[0]: x[2] for x in w.all}                 # what_if.py expects the old part; on a build that already swapped it there is nothing to do
    what_if.SWAP = {r: x for r, x in what_if.SWAP.items() if any(x[0] in n for n in needs.get(r, ()))}
    what_if.apply(w)
    off = {x[1] for x in expected.RULES if x[2] == "off"}
    on = {r: ([*x, *[[]] * 4])[:4] for _, r, state, *x in expected.RULES if state == "on"}
    swap = {}
    for _, t, never, need in expected.LOOT:
        for r in ("loot:" + t, *(f"{k}:{t.replace(':blocks/', ':')}" for k in ("world", "structure", "break") if ":blocks/" in t)):
            a, b = swap.setdefault(r, (set(), set())); a |= set(never); b |= {x for x in need if ":chests/" not in x}
    for _, t, never, need in expected.TRADES: swap["trade:" + t] = (set(never), set(need))
    out = []
    for r, kind, needs, outs in w.all:
        if r in off: continue
        if r in on:
            need, _, give, nogive = on[r]
            needs = list(needs) + [n for n in (frozenset({x}) for x in need) if n not in needs]; outs = (outs - set(nogive)) | set(give)
        if r in swap: outs = (outs - swap[r][0]) | swap[r][1]
        if r == "occultism:crafting/chalk_purple_impure": needs = [frozenset({"betterend:ender_dust"}) if "aeronautics:end_stone_powder" in n else n for n in needs]
        if outs: out.append((r, kind, list(dict.fromkeys(needs)), frozenset(outs)))   # ways.reach never finishes a way that names one need twice
    w.all = out
    return w


def book(src):
    """The quest book as {quest key: (chapter, needs, items of its task)}. Loading the quest files prints and draws pictures, so this
    must only ever run on a copy; the pictures are not needed here and are left out."""
    if os.path.samefile(src, SRC): sys.exit("the quest files may only be loaded from a copy: they redraw pictures in the repository")
    sys.path.insert(0, src); os.chdir(src)
    import quest_art
    if not os.path.abspath(quest_art.__file__).startswith(os.path.abspath(src)): sys.exit("loaded the wrong quest_art.py")
    quest_art._save = lambda im, name, *_: name
    with contextlib.redirect_stdout(io.StringIO()):
        import quest_engine as E
        import qc_main, qc_magic, qc_world, qc_tech, qc_dims, qc_new, qc_immersive, qc_occult, qc_pixel, qc_guns, qc_guides, qc_everyday  # noqa
    out = {}
    for c in E.CH:
        for q in c["quests"]:
            t = q["task"]
            items = [x.replace("item:", "", 1).split("*")[0] for x in t.split("+")] if t.startswith("item") else []
            out[q["key"]] = (c["key"], [d for d in q["deps"]], [i for i in items if re.match(r"^[a-z0-9_.\-]+:[a-z0-9_/.\-]+$", i)])
    return out


def quests(pack, w, q):
    import ages, expected, ways
    dims = {"dim:nether": 2, "dim:end": 5, "dim:outer_lands": 4, "dim:upfall": 5}
    kinds = {"structure", "trade", "loot", "world", "block"}
    when = {}                                            # item -> the first age it can be had in
    for age in range(8):
        ban = {i for i, a in ages.FLOOR.items() if a > age} | {d for d, a in dims.items() if a > age}
        ok = lambda way: way[1] not in kinds and way[2] or ages.source_age(way[0]) <= age
        for i in ways.reach(w, ok, ban=ban): when.setdefault(i, age)
    unknown = [d for _, deps, _ in q.values() for d in deps if d not in q]
    memo = {}

    def hangs(k):                                        # the age a side quest hangs from: the latest main-line quest before it
        if k not in memo:
            memo[k] = 0
            c, deps, _ = q[k]
            memo[k] = max([expected.CHAPTER_AGE.get(c, 0), *(hangs(d) for d in deps if d in q)])
        return memo[k]
    bad, late, never, n = {}, [], [], 0
    for k, (c, _, items) in q.items():
        for i in items:
            n += 1
            if i not in when: never.append(f"{k} {i}"); continue
            when[i] = min(when[i], expected.CLOSES.get(i, when[i]))
            if c in expected.CHAPTER_AGE:
                if when[i] > expected.CHAPTER_AGE[c]:
                    bad[f"{k} {i}"] = f"quest {k} (age {expected.CHAPTER_AGE[c]}) asks for {i}, which comes in age {when[i]}"
            elif when[i] > hangs(k): late.append(f"{k} {i} {hangs(k)}->{when[i]}")
    return bad, f"{n} items in {len(q)} quests; {len(late)} side quests hang from an earlier age than their item; {len(never)} items the model cannot follow (quest_flow.py checks their source)", \
        {"side": sorted(late), "not followed": sorted(never)}


def route(pack, w, chapters=None):
    """route.tsv: does the way through the ages work with nothing but what its own steps bring? See route_check.py."""
    import route_check
    r = route_check.read(route_check.ROUTE); k = route_check.Walker(pack, w, chapters)
    bad = {re.sub(r"^line \d+ ", "", b): b for b in k.play(r)}; gap, note = route_check.compare(r)
    return {**bad, **{b: b for b in gap}}, f"{len(r)} steps, ages {' '.join(dict.fromkeys(x[1] for x in r))}{'' if gap else note}"


def model_part(build, wanted, out, model, chapters):
    sys.path.insert(0, HERE)
    import packdata, ways
    t = time.time(); pack = packdata.load(build); pack.build = build; w = plan(pack) if model else ways.build(pack)
    res = {"load": round(time.time() - t, 1), "checks": {}}
    for name, f in (("gates", gates), ("conflicts", conflicts), ("chances", chances), ("rulings", rulings), ("quests", quests), ("route", route)):
        if name not in wanted: continue
        t = time.time(); bad, note, *more = f(pack, w, json.load(open(chapters, encoding="utf-8"))) if name == "quests" or name == "route" and chapters else f(pack, w)
        res["checks"][name] = {"bad": bad, "note": note, "seconds": round(time.time() - t, 1), **({"more": more[0]} if more else {})}
    ours = {}
    for r, d in pack.recipes.items():
        ours[r] = hashlib.sha1(json.dumps(d, sort_keys=True).encode()).hexdigest()[:8]
    res["recipes"] = ours
    json.dump(res, open(out, "w", encoding="utf-8"), indent=0)


# ---------------------------------------------------------------- running the parts
def free_memory():
    if os.name != "nt":
        with open("/proc/meminfo") as f: return int(re.search(r"MemAvailable:\s*(\d+)", f.read())[1]) * 1024
    import ctypes

    class M(ctypes.Structure): _fields_ = [("n", ctypes.c_ulong), ("load", ctypes.c_ulong)] + [(x, ctypes.c_ulonglong) for x in "total free c d e f g".split()]
    m = M(); m.n = ctypes.sizeof(M); ctypes.windll.kernel32.GlobalMemoryStatusEx(ctypes.byref(m)); return m.free


class Jobs:
    """Runs commands side by side, but starts none while the computer is short of memory. One job always runs."""
    def __init__(self, work): self.work, self.lock, self.running, self.log = work, threading.Condition(), 0, {}

    def run(self, name, *cmd, cwd=None):
        with self.lock:
            while self.running and free_memory() < LEAST_FREE + PEAK * 1: self.lock.wait(1)
            self.running += 1
            time.sleep(.2)
        t = time.time(); path = os.path.join(self.work, name + ".txt")
        try:
            with open(path, "w", encoding="utf-8") as f:
                code = subprocess.run([sys.executable, *cmd], stdout=f, stderr=subprocess.STDOUT, cwd=cwd, env={**os.environ, "PYTHONIOENCODING": "utf-8", "PYTHONDONTWRITEBYTECODE": "1"}, timeout=600).returncode
        except subprocess.TimeoutExpired: code = "took over 10 minutes"
        with self.lock: self.running -= 1; self.lock.notify_all()
        text = open(path, encoding="utf-8", errors="replace").read()
        self.log[name] = {"exit": code, "seconds": round(time.time() - t, 1), "text": text}
        return self.log[name]


def state():
    """What git calls changed in the sources, to prove that this script left them alone."""
    return subprocess.run(["git", "-C", ROOT, "status", "--porcelain", "--", "convergence-src", "minecraft"], capture_output=True, text=True).stdout


def long(p):
    """Windows opens paths over 260 characters only in this form; the worktree of an agent is deep enough to need it."""
    return "\\\\?\\" + os.path.abspath(p) if os.name == "nt" else p


def link(target, at):
    """A folder that shows another one. The tools only read the recipes, and four copies of 3,400 files take 20 seconds."""
    if os.name == "nt":
        import _winapi; _winapi.CreateJunction(os.path.abspath(target), os.path.abspath(at))
    else: os.symlink(os.path.abspath(target), at)
    LINKS.append(at)


LINKS = []


def sandbox(work, name, build, art):
    """A copy the quest tools may write into: they rewrite mod_links.json, quest_links.json, quest_sources.json and the pictures."""
    d = os.path.join(work, name)
    skip = shutil.ignore_patterns("classes", "*.jar", "src", "res", "__pycache__", ".cache", "build-data", "supergear-design", *([] if art else ["*.png"]))
    shutil.copytree(SRC, os.path.join(d, "convergence-src"), ignore=skip)
    os.makedirs(os.path.join(d, "convergence-src", "combine", "res"))   # the chapter reads the list of weapons that the mod reads too
    for x in ("combine_fusions.json", "gun_modifiers.json"): shutil.copy(os.path.join(SRC, "combine", "res", x), os.path.join(d, "convergence-src", "combine", "res"))
    bd = os.path.join(d, "convergence-src", "build-data"); os.makedirs(bd)
    if art:
        # the quest pictures are drawn again; copying them would only cost time
        shutil.copytree(long(os.path.join(SRC, "build-data", "assets")), long(os.path.join(bd, "assets")), ignore=lambda d, names: names if d.replace("\\", "/").endswith("textures/quests") else [])
        if os.path.isdir(os.path.join(ROOT, "minecraft", "config")): shutil.copytree(os.path.join(ROOT, "minecraft", "config"), os.path.join(d, "minecraft", "config"))
    link(os.path.join(build, "data"), os.path.join(bd, "data"))
    return os.path.join(d, "convergence-src")


def find_pack():
    """Sets PACK_MODS and PRISM_DATA for every tool started from here. A set variable wins. Otherwise look upwards from the repository: first
    the instance itself, then, from a git worktree inside it, the instance around it. A worktree's own mods folder holds only the tracked jars."""
    up = [ROOT]
    while os.path.dirname(up[-1]) != up[-1]: up.append(os.path.dirname(up[-1]))
    full = lambda d: bool(glob.glob(os.path.join(glob.escape(d), "create-1.21.1-*.jar")))
    prism = lambda d: os.path.isdir(os.path.join(d, "libraries", "com", "mojang", "minecraft"))
    lack = []
    for var, sub, good, what in (("PACK_MODS", os.path.join("minecraft", "mods"), full, "the mods folder of the instance (no create-1.21.1-*.jar in it)"),
                                 ("PRISM_DATA", "", prism, "Prism's data folder (no libraries/com/mojang/minecraft in it)")):
        d = os.environ.get(var) or next((os.path.join(u, sub) for u in up if good(os.path.join(u, sub))), "")
        if d and good(d): os.environ[var] = os.path.abspath(d)
        else: lack.append(f"{var} should name {what}; " + (f"it is set to {d}" if d else f"it is not set, and nothing was found from {ROOT} upwards"))
    return lack


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--build"); ap.add_argument("--work"); ap.add_argument("--save"); ap.add_argument("--baseline", default=os.path.join(ROOT, "docs/progression-rework/qa/baseline.json"))
    ap.add_argument("--progress", action="store_true"); ap.add_argument("--model", action="store_true"); ap.add_argument("--index", action="store_true"); ap.add_argument("--only", default=",".join(CHECKS))
    ap.add_argument("--part", help=argparse.SUPPRESS); ap.add_argument("--chapters", help=argparse.SUPPRESS); ap.add_argument("--book-of", help=argparse.SUPPRESS)
    a = ap.parse_args()
    want = ["gates"] if a.model else [c for c in CHECKS if c in a.only.split(",")]
    if a.book_of: return json.dump(book(a.book_of), open(a.part, "w", encoding="utf-8"))
    if a.part: return model_part(a.build, want, a.part, a.model, a.chapters)
    if not want: sys.exit("--only knows: " + " ".join(CHECKS))
    began = time.time()
    if "decisions" in want or a.index:
        sys.path.insert(0, HERE)
        import decisions
        bad, note, all_ = decisions.check()
        logs = {"bad": bad, "note": note, "seconds": round(time.time() - began, 1)}
        if a.index: decisions.index(all_, os.path.join(ROOT, decisions.REL, "INDEX.md")); print("wrote decisions/INDEX.md")
        if want == ["decisions"]:
            print(f"{'FAIL' if bad else 'PASS'} decisions: {len(bad)} wrong. {note}"); [print("  " + x) for x in bad.values()]
            sys.exit(bool(bad))
    if lack := find_pack():
        print("COULD NOT RUN: " + "\n               ".join(lack)); sys.exit(2)
    work = os.path.abspath(a.work or tempfile.mkdtemp(prefix="static-check-")); os.makedirs(work, exist_ok=True)
    sys.path.insert(0, SRC)
    from pack_paths import MODS
    if len(work) > 110: print("The working folder has a long path; Windows may refuse the longest picture names in it")
    jobs, broken, res, before = Jobs(work), [], {"decisions": logs} if "decisions" in want else {}, state()
    build = os.path.abspath(a.build) if a.build else os.path.join(work, "build")
    if not a.build:
        os.makedirs(build, exist_ok=True)
        r = jobs.run("generator", os.path.join(SRC, "gen", "run.py"), MODS, build)
        if r["exit"] != 0: print(r["text"][-3000:]); print("COULD NOT RUN: the generator failed"); sys.exit(2)

    def fail(name, r): broken.append(f"{name}: exit {r['exit']}\n" + "\n".join(r["text"].strip().splitlines()[-8:]))

    def model():
        out, chapters, extra = os.path.join(work, "model.json"), os.path.join(work, "chapters.json"), []
        if "quests" in want:
            src = sandbox(work, "c", build, True)
            r = jobs.run("chapters", os.path.abspath(__file__), "--book-of", src, "--part", os.path.abspath(chapters))
            if r["exit"] != 0: fail("chapters", r); want_here = [c for c in want if c != "quests"]
            else: want_here, extra = want, ["--chapters", chapters]
        else: want_here = want
        r = jobs.run("model", os.path.abspath(__file__), "--part", out, "--build", build, "--only", ",".join(want_here), *extra, *(["--model"] if a.model else []))
        if r["exit"] != 0: return fail("model", r)
        m = json.load(open(out, encoding="utf-8")); res.update(m["checks"]); res["_recipes"] = m["recipes"]

    def loops(free):
        import expected
        name = "loops_free" if free else "loops_paid"
        src = sandbox(work, "f" if free else "p", build, False)
        r = jobs.run(name, os.path.join(src, "tools", "dupe_check.py"), *(["free"] if free else []), cwd=src)
        text = r["text"]
        if r["exit"] != 0 or "recipes read" not in text: return fail(name, r)
        label = "with stone, sand, wood and water free" if free else "with everything at a price"
        bad = {}
        for block in re.split(r"\n  CIRCLE\n", "\n" + text)[1:]:
            ids = [ln.split()[0] for ln in block.splitlines() if ln.startswith("     ")]
            bad[f"{name} " + " ".join(sorted(ids))] = f"grows {label}: " + " -> ".join(ids)
        for ln in text.splitlines():
            if (ln.startswith("  GROWS") or "still falling" in ln) and not any(f in ln for f in expected.GROWS): bad[f"{name} {ln.strip()[:120]}"] = f"{label}: {ln.strip()[:300]}"
            if ln.startswith("  NOT READ"): bad[f"{name} {ln.strip()[:120]}"] = ln.strip()[:300]
        if not bad and "no more circles" not in text: return fail(name, r)
        with jobs.lock:
            c = res.setdefault("loops", {"bad": {}, "note": "", "seconds": 0})
            c["bad"].update(bad); c["seconds"] = max(c["seconds"], r["seconds"]); c["read"] = max(c.get("read", 0), int(re.search(r"(\d+) recipes read", text)[1]))   # the run with free stone leaves many out
            c["note"] = f"{c['read']} recipes, with and without free stone"

    def ids():
        import expected
        src = sandbox(work, "b", build, True); bad = {}; q = None; unused = [0]
        if {"quests", "ids", "book"} & set(want):
            r = jobs.run("flow", os.path.join(src, "tools", "quest_flow.py"), cwd=src)
            if r["exit"] != 0: fail("quest_flow", r)
            else:
                for ln in r["text"].splitlines():
                    if re.match(r"  (NO SOURCE|WRONG ORDER|TOO EARLY|CANNOT REACH|REWARD NOBODY|MISSING LINK|DEAD END)", ln):
                        # a "dead end" is a recipe of ours whose input has no known source. For the comfort recipes made for every wood and slab,
                        # and for those that turn an old copy of a metal into the kept one, that changes nothing for a player
                        # expected.CODED: made by the code of a mod, which quest_flow.py cannot read
                        if re.match(r"  DEAD END: convergence:(qol|merge)/", ln) or any(f"needs ['{i}']" in ln for i in expected.CODED): unused[0] += 1
                        else: bad[ln.strip()] = ln.strip()[:260]
                res["_unused"] = unused[0]
                res["_flow"] = bad
            out = os.path.join(work, "questbook"); refs = os.path.join(work, "refs.json")
            r = jobs.run("book_made", os.path.join(src, "gen_quests.py"), out, refs, cwd=src)
            if r["exit"] != 0 or not os.path.exists(refs): fail("gen_quests", r)
            else: q = refs
        if "book" in want and q:                         # the finished book against the pack; quest_audit.py says what it looks at
            to = os.path.join(work, "book.json")
            r = jobs.run("quest_audit", os.path.join(HERE, "quest_audit.py"), build, out, "--json", to)
            if r["exit"] != 0 or not os.path.exists(to): fail("quest_audit", r)
            else:
                b = json.load(open(to, encoding="utf-8"))
                res["book"] = {"bad": {f"{i} {what}": f"{name} ({i}): {what}: {why}" for i, name, what, why, _ in b["found"]}, "note": b["note"], "seconds": r["seconds"]}
                to = os.path.join(work, "paths.json")    # asked twice, rewards that skip a step, chapters cut off
                r = jobs.run("quest_paths", os.path.join(HERE, "quest_paths.py"), build, out, "--json", to)
                if r["exit"] != 0 or not os.path.exists(to): fail("quest_paths", r)
                else:
                    b = json.load(open(to, encoding="utf-8")); res["book"]["bad"].update({f"{k} {name} {what}": f"{name}: {k}: {what}" for k, name, what in b["found"]}); res["book"]["note"] += "; " + b["note"]
        if "ids" in want:
            r = jobs.run("validate", os.path.join(src, "validate.py"), build, *([q] if q else []), cwd=src)
            if r["exit"] not in (0, 1) or "registry:" not in r["text"]: return fail("validate", r)
            lines = [x for x in r["text"].splitlines() if x and not x.startswith(("OK:", "(registry"))]
            res["ids"] = {"bad": {x: x for x in lines}, "note": re.search(r"\(registry: (.+)\)", r["text"])[1] + ("" if q else "; WITHOUT the quest book"), "seconds": r["seconds"]}
    todo = []
    if {"gates", "conflicts", "chances", "rulings", "quests", "route"} & set(want): todo.append(model)
    if "loops" in want: todo += [lambda: loops(False), lambda: loops(True)]
    if {"ids", "quests", "book"} & set(want): todo.append(ids)

    def guard(f):
        try: f()
        except Exception as e:  # noqa: BLE001  one broken part must not hide the others
            import traceback; broken.append("".join(traceback.format_exception(e))[-1500:])
    ts = [threading.Thread(target=guard, args=(f,)) for f in todo]
    for t in ts: t.start()
    for t in ts: t.join()
    if "quests" in res and "_flow" in res:
        res["quests"]["bad"].update(res["_flow"]); res["quests"]["note"] += f"; {res['_unused']} comfort recipes wait for an input without a known source"
    elif "quests" in want: broken.append("quests: only a part of this check ran")
    jars = {os.path.basename(f): os.path.getsize(f) for f in glob.glob(os.path.join(MODS, "*.jar"))}
    base = json.load(open(a.baseline, encoding="utf-8")) if os.path.exists(a.baseline) else {"checks": {}}
    new = failed = 0
    for c in want:
        if c not in res: print(f"\n?    {c}: DID NOT RUN"); continue
        r = res[c]; old = base["checks"].get(c, {}).get("bad", {})
        fresh = [k for k in r["bad"] if k not in old]
        gone = [k for k in old if k not in r["bad"]]
        new += len(fresh); failed += len(r["bad"])
        print(f"\n{'PASS' if not r['bad'] else 'FAIL'} {c}: {len(r['bad'])} wrong ({len(fresh)} new, {len(gone)} gone since the baseline). {r['note']}. {r['seconds']} s")
        order = sorted(r["bad"], key=lambda k: (k in old, k)); most = len(fresh) + (12 if c in ("conflicts", "quests") else 80)
        for k in order[:most]: print(f"  {'OLD' if k in old else 'NEW'}  {r['bad'][k][:420]}")
        if len(order) > most: print(f"  ...  {len(order) - most} more OLD ones (all in the baseline file)")
    if "_recipes" in res and "recipes" in base:
        b, n = base["recipes"], res["_recipes"]
        print(f"\nRecipes against the baseline: {len(n)} active; {len(n.keys() - b.keys())} added, {len(b.keys() - n.keys())} gone, {sum(b[k] != n[k] for k in b.keys() & n.keys())} changed")
        for word, ks in (("added", n.keys() - b.keys()), ("gone", b.keys() - n.keys()), ("changed", [k for k in b.keys() & n.keys() if b[k] != n[k]])):
            for k in sorted(ks)[:60]: print(f"  {word:8}{k}")
    if "jars" in base:
        b = base["jars"]; ch = sorted(k for k in {*b, *jars} if b.get(k) != jars.get(k))
        if ch: print("\nJars that differ from the baseline:", ", ".join(ch))
    if state() != before: broken.append("the repository changed while this ran; look at git status")
    for x in broken: print("\nCOULD NOT RUN  " + x)
    print("\nSeconds:", ", ".join(f"{k} {v['seconds']}" for k, v in jobs.log.items()), f"| all together {time.time() - began:.0f}")
    if a.save and not broken:
        json.dump({"what": "Results of static_check.py before the rework. Made by --save, not by hand.", "jars": jars,
                   "checks": {c: {k: v for k, v in res[c].items() if k != "seconds"} for c in want if c in res and c != "decisions"}, "recipes": res.get("_recipes", {})},
                  open(a.save, "w", encoding="utf-8", newline="\n"), indent=0, sort_keys=True, ensure_ascii=False)
        print("saved", a.save)
    for x in LINKS: (os.rmdir if os.name == "nt" else os.unlink)(x)   # the link only, never what it shows
    if not a.work: shutil.rmtree(long(work), ignore_errors=True)
    print("RESULT:", "a check could not run" if broken else "everything passed" if not failed else f"{failed} wrong, {new} of them new")
    sys.exit(2 if broken else 1 if (new if a.progress else failed) else 0)


if __name__ == "__main__": main()
