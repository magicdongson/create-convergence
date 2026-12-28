#!/usr/bin/env python3
"""Do the Cursed Pyramid on dunes and the Frosted Prison in tundra stand on the ground, and how far away are they? New normal worlds with the whole pack, see Arenas.java.

    arenas.py check        what is missing before a start; starts nothing
    arenas.py find --slot  only the distance from 0 0 to the nearest one, over all biomes, for three seeds one after the other. Makes no land
    arenas.py --slot       the test of the ground, in one world

--slot: only when the lead has given the test slot, because only one game may run at a time.
--seed N: another world; for find several, --seed 1,2,3. --minutes N: time for the buildings of one biome (four biomes). --heap GB, --without NAME: as in run.py.
Needs the merged build in the mods folder (PACK_MODS).
find prints the rule of WORLD-042 at the end: a building whose middle distance of the seeds is above 6000 blocks gets the grid 40/25. Folder testrun/arenas-find.
The test gives lines PASS and FAIL, "site" lines with the ground of up to 12 sites for each biome, "built" lines with what hangs at each of them, and two pictures
for each biome in testrun/arenas/screenshots. Exit 0 only when the run reached its end without a FAIL.
Time: the first test took 10 minutes for 5 buildings. This one should take 20 to 30 for up to 48, reckoned from that log; find about 3 to 5 for each seed. Neither was measured."""
import argparse, glob, json, os, re, subprocess, sys, zipfile
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.dirname(HERE); INST = os.path.dirname(SRC)
sys.path.insert(0, os.path.join(INST, "docs", "progression-rework", "tools"))
from static_check import free_memory  # noqa: E402
NEED = 11e9  # not measured: rework.py build asks 10 GB with a flat world
TAGS = {"cursed_pyramid": ["natures_spirit:lively_dunes"], "frosted_prison": ["natures_spirit:tundra"]}
ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
ap.add_argument("what", nargs="?", choices=["run", "find", "check"], default="run"); ap.add_argument("--slot", action="store_true"); ap.add_argument("--seed", default="")
ap.add_argument("--heap", default="8"); ap.add_argument("--timeout", default="3600"); ap.add_argument("--minutes", type=float, default=5.5); ap.add_argument("--without", action="append", default=[])
a = ap.parse_args()
mods = os.environ.get("PACK_MODS") or os.path.join(INST, "minecraft", "mods")


def problems():
    e = [f"{m}.jar is not built: tools/build.sh nexus nexustest questitems" for m in ("nexus", "nexustest", "questitems") if not os.path.exists(os.path.join(SRC, m, m + ".jar"))]
    with open(os.path.join(HERE, "src", "dev", "convergence", "nexustest", "NexusTest.java"), encoding="utf-8") as f:
        if "area(WHAT)" not in f.read(): e.append("the runner does not find tests by class name yet: merge the QA branch (fcfc64b) and build nexustest again")
    build = glob.glob(os.path.join(mods, "convergence-1*.jar"))
    if not build: e.append(f"no convergence jar in {mods}")
    else:
        with zipfile.ZipFile(build[0]) as z:
            for s, want in TAGS.items():
                n = f"data/cataclysm/tags/worldgen/biome/has_structure/{s}_biomes.json"
                have = {v["id"] if isinstance(v, dict) else v for v in json.loads(z.read(n))["values"]} if n in z.namelist() else set()
                e += [f"the convergence jar is older than this work: {b} is not in {n}" for b in want if b not in have]
    if free_memory() < NEED: e.append(f"{free_memory() / 1e9:.1f} GB of memory free, {NEED / 1e9:.0f} needed")
    return e


bad = problems()
if a.what == "check": sys.exit(print("; ".join(bad) or "ready"))
if not a.slot: bad.append("no --slot: ask the lead for the test slot first")
if bad: sys.exit("not started:\n  " + "\n  ".join(bad))
# voxy and hdr_mod do not run in a hidden window (HANDOFF.md); run.py takes the view distance from RD and Java takes the seed from JDK_JAVA_OPTIONS
leave = [x for w in ("voxy", "hdr_mod", *a.without) for x in ("--without", w)]


def game(folder, seed, *java, rd="2"):
    env = {**os.environ, "RD": rd, "JDK_JAVA_OPTIONS": " ".join([f"-Dnexustest.seed={seed}", *java])}
    out = subprocess.run([sys.executable, os.path.join(HERE, "run.py"), folder, "Arenas", "--all", *leave, "--heap", a.heap, "--timeout", a.timeout], env=env,
                         capture_output=True, text=True, encoding="utf-8", errors="replace")
    print(out.stdout, out.stderr[-2000:], flush=True)
    return out.stdout, re.search(r"DONE passed=(\d+) failed=(\d+)", out.stdout)


def middle(seeds):
    """The rule of WORLD-042 (lead): the middle of the three distances decides, for each building by itself."""
    far, ok = {}, True
    for seed in seeds:
        text, done = game("arenas-find", seed, "-Dnexustest.find=true")
        if f"seed {seed}\n" not in text or not done or int(done[2]): ok = False; print(f"seed {seed}: the search did not end well")
        for building, grid, blocks in re.findall(r"PASS nearest cataclysm:(\w+) (\d+/\d+): (\d+) blocks", text): far.setdefault((building, grid), {})[seed] = int(blocks)
    print("\nblocks from 0 0 to the nearest one\n" + "\n".join(f"  {b:15} {g:6} " + "  ".join(f"seed {s}: {n}" for s, n in v.items()) for (b, g), v in sorted(far.items())))
    for b in TAGS:
        d = sorted(far.get((b, "80/50"), {}).values())
        if len(d) != len(seeds) or len(d) % 2 == 0: ok = False; print(f"{b}: no answer, {len(d)} distances of {len(seeds)}; the rule needs an odd number of seeds"); continue
        m = d[len(d) // 2]; print(f"{b}: middle {m}, so " + ("it gets 40/25" if m > 6000 else "it stays at 80/50"))
    print("RESULT: done" if ok else "RESULT: incomplete, do not decide on this"); sys.exit(0 if ok else 1)


if a.what == "find": middle([int(x) for x in (a.seed or "20261227,20261228,20261229").split(",")])
_, done = game("arenas", int(a.seed or 20261227), f"-Dnexustest.minutes={a.minutes}", rd="16")
print("pictures:", os.path.join(INST, "testrun", "arenas", "screenshots"))
if not done or int(done[2]): sys.exit("RESULT: failed" if done else "RESULT: the run did not reach its end")
print("RESULT: passed")
