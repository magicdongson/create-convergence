"""Proves that every part of static_check.py can fail, and that it passes once the fault is gone. Changes copies only.

    python docs/progression-rework/tools/test_static_check.py BUILD_DIR      (a folder made by gen/run.py; about a minute)
"""
import copy, json, os, re, shutil, subprocess, sys, tempfile, threading

HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
ROOT = os.path.abspath(os.path.join(HERE, "..", "..", ".."))
import static_check as C  # noqa: E402
if lack := C.find_pack(): sys.exit("\n".join(lack))
import decisions, expected, packdata, ways  # noqa: E402

wrong = []
# these tests run on the build before the rework, which has no elites to leave a way open for
expected.GATES = [(*g[:4], [r for r in g[4] if not r.startswith("loot:worldtiers:")]) for g in expected.GATES]


def check(what, ok):
    print("ok  " if ok else "BAD ", what)
    if not ok: wrong.append(what)


def in_memory(build):
    pack = packdata.load(build); pack.build = build
    w = ways.build(pack)
    bad, _ = C.gates(pack, w)
    check("gates: today's build fails", len(bad) > 0)
    p1 = copy.copy(pack); p1.recipes = dict(pack.recipes)
    plan = C.plan(p1); bad, _ = C.gates(p1, plan)
    check("gates: the plan passes", not bad)
    for b in bad.values(): print("      ", b[:300])
    r = "ars_nouveau:enchanting_apparatus"; p2 = copy.copy(pack)
    p2.recipes = {**pack.recipes, r: {"type": "minecraft:crafting_shaped", "category": "misc", "key": {"d": {"item": "create:precision_mechanism"}, "g": {"tag": "c:ingots/electrum"}, "n": {"item": "create_wizardry:mithril_nugget"}, "s": {"item": "ars_nouveau:sourcestone"}}, "pattern": ["nsn", "gdg", "nsn"], "result": {"count": 1, "id": "ars_nouveau:enchanting_apparatus"}}}   # as the first merged build has it
    check("gates: the plan also passes on a build that already holds a part of it", p2.recipes[r] != pack.recipes[r] and not C.gates(p2, C.plan(p2))[0])
    plan.all.append(("loot:test:chests/tower", "loot", [], frozenset({"minecraft:blaze_rod"})))
    check("gates: a blaze rod in an Overworld chest is caught", list(C.gates(p1, plan)[0]) == ["V: dim:end needs dim:nether"])
    plan.all.pop()
    keep = plan.all
    plan.all = [x for x in keep if x[0] != "convergence:milling/ender_pearl_dust" and "betterend:ender_dust" not in x[3]]
    check("gates: purple chalk that needs the End is caught", "early occultism:chalk_purple_impure" in C.gates(p1, plan)[0])
    plan.all = list(keep)
    plan.all.append(("test:cheat", "minecraft:crafting_shapeless", [frozenset({"minecraft:dirt"})], frozenset({"createaddition:tesla_coil"})))
    bad, _ = C.gates(p1, plan)
    check("gates: a Tesla Coil made of dirt is caught, by its two gates only", len(bad) == 2 and all("tesla_coil" in b for b in bad))
    # conflicts
    old, _ = C.conflicts(pack, w)
    p2 = copy.copy(pack); p2.recipes = dict(pack.recipes)
    p2.recipes["test:crush"] = {"type": "create:crushing", "ingredients": [{"tag": "minecraft:logs"}], "results": [{"id": "minecraft:stick"}]}
    p2.recipes["test:crush2"] = {"type": "create:crushing", "ingredients": [{"item": "minecraft:oak_log"}], "results": [{"id": "minecraft:dirt"}]}
    p2.recipes["test:mill"] = {"type": "create:milling", "ingredients": [{"item": "minecraft:oak_log"}], "results": [{"id": "minecraft:dirt"}]}
    new = {k for k in C.conflicts(p2, w)[0] if k not in old}
    check("conflicts: a tag and an item of it on one machine are caught, another machine is not", "test:crush = test:crush2" in new and not any("test:mill" in k and "test:crush" in k for k in new))
    # chances: put the matrix into a copy
    p3 = copy.copy(pack); p3.recipes = dict(pack.recipes)
    for row in json.load(open(os.path.join(ROOT, "docs/progression-rework/renewables.json"), encoding="utf-8")):
        if row.get("switch_off"): p3.recipes.pop(row["switch_off"], None)
        for p in (row.get("proposal") or {}).get("recipes", []):
            if p["id"] in expected.NOT_AS_WRITTEN: continue
            if p["action"] == "off": p3.recipes.pop(p["id"], None)
            else: p3.recipes[p["id"]] = p["json"]
    g = "oreganized:crushing/glance"
    p3.recipes.update(expected.APPROVED)
    slab = p3.recipes[g + "_recycling"] = json.loads(json.dumps(pack.recipes[g + "_recycling"]))
    check("chances: a glance slab that pays like a block is caught", sum(k.startswith("slab ") for k in C.chances(p3, w)[0]) == 2)
    for x in slab["results"]: x["chance"] /= 2
    bad, _ = C.chances(p3, w)
    check("chances: the matrix as written passes", not bad)
    for b in bad.values(): print("      ", b[:300])
    r = "create_ultimate_factory:haunting_witherrose"
    p3.recipes[r] = json.loads(json.dumps(p3.recipes[r]).replace("0.01", "0.1"))
    check("chances: 10% instead of 1% is caught", list(C.chances(p3, w)[0]) == [r + " results"])
    p3.recipes["test:wolfram"] = {"type": "create:crushing", "ingredients": [{"item": "minecraft:deepslate"}], "results": [{"id": "subterrous:wolfram_nugget", "chance": .125}]}
    check("chances: wolfram from plain deepslate is caught", "wolfram test:wolfram" in C.chances(p3, w)[0])
    r = "convergence:mixing/mithril_scrap"; p3.recipes[r] = json.loads(json.dumps(p3.recipes[r]).replace("0.05", "0.5"))
    check("chances: mithril at ten times the chance is caught", r + " results" in C.chances(p3, w)[0])
    # rulings
    bad, _ = C.rulings(pack, w)
    p4 = copy.copy(pack); p4.recipes = dict(pack.recipes); p4.recipes.pop("immersiveengineering:alloysmelter/brass")
    check("rulings: switching brass off in the kiln clears ruling 1 and nothing else", set(bad) - set(C.rulings(p4, w)[0]) == {"1 immersiveengineering:alloysmelter/brass"})
    p4.recipes.pop(expected.CRUCIBLE)
    check("rulings: losing the crucible's brass is caught", any("crucible" in k for k in C.rulings(p4, w)[0]))
    t = "thaumaturge:thaumaturge/pech_trade/stalker"
    p5 = copy.copy(pack); p5.trades = {**pack.trades, t: pack.trades[t].replace("thaumaturge:eldritch_eye", "minecraft:ender_pearl")}
    check("rulings: a Pech who sells the eldritch eye is caught, a pearl is fine", f"W2 trade {t}" in bad and f"W2 trade {t}" not in C.rulings(p5, w)[0])
    p6 = copy.copy(pack); p6.recipes = {**pack.recipes, "test:flint": {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:gravel"}] * 3, "result": {"id": "minecraft:flint", "count": 2}}}
    bad, _ = C.conflicts(p6, w)
    check("conflicts: one input with two amounts of the same thing is caught", "convergence:qol/crafting/flint = test:flint" in bad)
    check("conflicts: a slab nobody can make is caught, a furnace of flavolite is not", "convergence:qol/crafting/flint = terrain_slabs:gravel_slab" in bad and not any("_furnace" in k for k in bad))
    # quests
    q = {"t.good": ["andesite", [], ["create:andesite_alloy"]], "t.early": ["brass", ["t.good"], ["minecraft:nether_star"]], "t.side": ["ars", ["t.good"], ["minecraft:nether_star"]]}
    bad, note, more = C.quests(pack, w, q)
    check("quests: a Nether Star asked for in Age II is caught, a side quest is only listed", list(bad) == ["t.early minecraft:nether_star"] and len(more["side"]) == 1)
    route(pack, w)


def route(pack, w):
    """The route through the ages: works as written, and not with a step missing, a later item too early or a machine never made."""
    import route_check as R
    r = R.read(os.path.join(ROOT, "docs/progression-rework/route.tsv")); bad = lambda x: R.Walker(pack, w).play(x)
    less = lambda *t: [l for l in r if not all(i in l for i in t)]
    check("route: Ages 0 to II work on paper as written", not bad([l for l in r if l[1] != "III"]))   # the build before the rework has another Tesla Coil
    few = [(*l[:4], 2, *l[5:]) if l[3] == "create:crafting/kinetics/mechanical_crafter" else l for l in r]
    check("route: too few Mechanical Crafters are caught", any("Mechanical Crafters, 6 are there" in b for b in bad(few)))
    check("route: a sequenced assembly without its Deployer is caught", any("precision_mechanism needs one of ['create:deployer']" in b for b in bad(less("make", "create:crafting/kinetics/deployer"))))
    many = [(*l[:4], 40, *l[5:]) if l[3] == "create:sequenced_assembly/precision_mechanism" else l for l in r]
    check("route: a sequenced assembly takes its parts once a loop", any("sequenced_assembly/precision_mechanism: nothing left" in b for b in bad(many)))
    hunt = {"ages": [{"age": 3, "steps": [{"item": "x:y", "how": "loot:minecraft:entities/warden"}], "proof": {"item": "createaddition:tesla_coil"}, "deed": None}]}
    check("route: drops of a mob nobody hunts are caught", len(R.misses(r, hunt)) == 1)
    old = [(*l[:3], "minecraft:iron_pickaxe", *l[4:]) if l[3] == "create_wt:dependencies/minecraft/iron_pickaxe" else l for l in r]
    check("route: the vanilla iron pickaxe, switched off by a setting, is caught", any("no recipe minecraft:iron_pickaxe" in b for b in bad(old)))
    check("route: ore never mined is caught", any("nothing left" in b for b in bad(less("mine", "minecraft:iron_ore@minecraft:stone_pickaxe"))))
    check("route: a sheet without a press is caught", any("create:mechanical_press" in b and "none was had" in b for b in bad(less("make", "create:crafting/kinetics/mechanical_press"))))
    check("route: a Blaze without the Nether is caught", any("lives in the Nether" in b for b in bad(less("go", "minecraft:the_nether"))))
    early = [(*l[:3], "create:shaft", *l[4:]) if l[1:3] == ("I", "close") else l for l in r]
    i = next(k for k, l in enumerate(r) if l[3] == "fs.table"); late = r[:i] + [r[i + 1], r[i]] + r[i + 2:]
    check("route: a quest that is complete before its line is caught", any("fs.table is complete before" in b for b in bad(late)))
    short = {"ages": [{"age": 1, "steps": [{"item": "create:deployer", "how": "create:crafting/kinetics/deployer"}, {"item": "dim:nether", "how": "access:dim:nether"}], "proof": {"item": "create:blaze_burner"}, "deed": {"entities": ["undead_revamp2:clogger"], "tier": 1}}]}
    check("route: a milestone and a deed the table leaves out are caught, the Nether and the end are found", len(R.misses(r, short)) == 2)
    check("route: a closing item that can be made before its age is caught", any("before age I begins" in b for b in bad(early)))


def logs():
    """The decision logs, in a small repository of their own."""
    d = tempfile.mkdtemp(prefix="static-test-"); folder = os.path.join(d, decisions.REL); os.makedirs(folder)
    git = lambda *a: subprocess.run(["git", "-C", d, "-c", "user.name=t", "-c", "user.email=t@t", "-c", "core.autocrlf=false", *a], check=True, capture_output=True)

    def entry(i, title="A choice", status="Active", leave=None):
        v = {f: "text" for f in decisions.FIELDS}; v["Date, status"] = "2026-12-27, " + status
        return f"### {i}: {title}\n" + "".join(f"- {k}: {x}\n" for k, x in v.items() if k != leave) + "\n"

    def write(a, *e): open(os.path.join(folder, a + ".md"), "w", encoding="utf-8", newline="\n").write("# Decisions\n\n" + "".join(e))
    qa = [entry("QA-001"), entry("QA-002", status="Replaced by LEAD-001; see there"), entry("QA-003")]
    for a in decisions.AGENTS: write(a, entry(f"{a.upper()}-001"))
    write("qa", *qa); git("init", "-q"); git("add", "."); git("commit", "-qm", "logs")
    bad = lambda: decisions.check(d)[0]
    check("decisions: good logs pass", not bad())
    for what, new, key in (("a deleted entry", qa[:2], "QA-003 deleted"), ("a number twice", qa + qa[2:], "QA-003 twice"), ("numbers that fall", [qa[0], qa[2], qa[1]], "QA-002 order"),
                           ("a missing field", qa + [entry("QA-004", leave="Why")], "QA-004 fields"), ("a pointer to nothing", qa + [entry("QA-004", status="Replaced by QA-099")], "QA-004 replaced"),
                           ("an unknown status", qa + [entry("QA-004", status="Maybe")], "QA-004 status"), ("an entry of another agent", qa + [entry("WORLD-004")], "WORLD-004 name")):
        write("qa", *new); check(f"decisions: {what} is caught, and nothing else", list(bad()) == [key])
    write("qa", *qa); os.unlink(os.path.join(folder, "world.md"))
    check("decisions: a missing log is caught", {"world file", "WORLD-001 deleted"} == set(bad()))
    git("checkout", "-q", "--", "."); git("checkout", "-qb", "side"); write("qa", *qa, entry("QA-004")); git("commit", "-qam", "side"); git("checkout", "-q", "-")
    write("lead", entry("LEAD-001"), entry("LEAD-002", "Newest")); git("commit", "-qam", "main"); git("merge", "-q", "-s", "ours", "--no-edit", "side")
    check("decisions: an entry lost in a merge is caught", list(bad()) == ["QA-004 deleted"])
    write("qa", *qa, entry("QA-004"), entry("QA-005", "Not committed yet")); b, _, all_ = decisions.check(d); f = os.path.join(folder, "INDEX.md"); decisions.index(all_, f)
    rows = re.findall(r"^\| \[(.+?)\]", open(f, encoding="utf-8").read(), re.M)
    check("decisions: the index holds every entry, newest first, and is no log itself", not b and len(rows) == len(all_) == 14 and rows[0] == "QA-005" and set(rows[1:3]) == {"QA-004", "LEAD-002"} and not bad())
    shutil.rmtree(d, onerror=lambda f, p, _: (os.chmod(p, 0o700), f(p)))


def on_disk(build):
    """ids and loops run other scripts, so they get a build with two planted recipes: an unknown item, and one that doubles iron."""
    d = tempfile.mkdtemp(prefix="static-test-")
    shutil.copytree(os.path.join(build, "data"), os.path.join(d, "data"))
    for n, item, out in (("unknown", "minecraft:no_such_thing", {"id": "minecraft:stick"}), ("doubles", "minecraft:iron_ingot", {"id": "minecraft:iron_ingot", "count": 2})):
        f = os.path.join(d, "data", "convergence", "recipe", f"test_{n}.json")
        json.dump({"type": "create:pressing", "ingredients": [{"item": item}], "results": [out]}, open(f, "w"))
    r = subprocess.run([sys.executable, os.path.join(HERE, "static_check.py"), "--build", d, "--only", "ids,loops"], capture_output=True, text=True, encoding="utf-8")
    new = [x for x in r.stdout.splitlines() if x.startswith("  NEW")]
    check("ids: an unknown item is caught", any("no_such_thing" in x for x in new))
    check("loops: iron that doubles is caught, both ways of counting", sum("test_doubles" in x for x in new) == 2)
    check("ids and loops: exit code 1", r.returncode == 1)
    if r.returncode == 2: print(r.stdout[-1500:])
    r = subprocess.run([sys.executable, os.path.join(HERE, "static_check.py"), "--build", d, "--only", "gates"], capture_output=True, text=True, encoding="utf-8", env={**os.environ, "PACK_MODS": d})
    check("a wrong PACK_MODS is named and gives exit code 2", r.returncode == 2 and "PACK_MODS should name" in r.stdout)
    shutil.rmtree(d)


def speed():
    """The verdict of nexustest/perf.py on made-up numbers, in its order old, new, new, old."""
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(HERE))), "convergence-src", "nexustest"))
    import perf
    same = {k: 100.0 for k in perf.JUDGED}
    worse = lambda *four: perf.judge([(b, {**same, **v}) for b, v in zip(("old", "new", "new", "old"), four)], 10)[1]
    check("speed: equal numbers pass", worse({}, {}, {}, {}) == [])
    check("speed: a slower tick is caught", worse({}, {"mobs_ms": 120}, {"mobs_ms": 121}, {}) == ["mobs_ms"])
    check("speed: a difference no larger than between two old runs is not called slower", worse({"mobs_ms": 90}, {"mobs_ms": 115}, {"mobs_ms": 121}, {"mobs_ms": 120}) == [])
    check("speed: faster, or slower by a hair, is no fault", worse({"quiet_ms": 1}, {"quiet_ms": 1.2, "mobs_ms": 60}, {"quiet_ms": 1.2, "mobs_ms": 60}, {"quiet_ms": 1}) == [])
    missing = perf.judge([("old", same), ("new", {k: v for k, v in same.items() if k != "reload_s"})], 10)[1]
    check("speed: a number that was not measured is a fault", missing == ["reload_s"])


if __name__ == "__main__":
    def guard(f, *a):
        try: f(*a)
        except Exception as e: check(f"{f.__name__} ran to its end: {e!r}", False)  # noqa: BLE001
    ts = [threading.Thread(target=guard, args=x) for x in ((on_disk, sys.argv[1]), (logs,))]
    for t in ts: t.start()
    guard(in_memory, sys.argv[1])
    guard(speed)
    for t in ts: t.join()
    print("RESULT:", f"{len(wrong)} wrong" if wrong else "every check can fail and can pass")
    sys.exit(bool(wrong))
