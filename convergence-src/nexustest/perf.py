#!/usr/bin/env python3
"""Tick time, memory and loading time: the build before the rework against this one, on copies of one world. See Perf.java.

    perf.py check         what is missing before a start; prepares nothing, starts no game
    perf.py --slot        the test; only when the lead has given the test slot. Five starts: the world, then old, new, new, old
    perf.py report        judges the numbers of the last run again

The old build is made from git (--base) in testrun/perf-old: its own jars, its config and no Ultimate Factory. The old instance is not used.
--rounds N: how often "old, new, new, old" (default 1). --heap GB, --timeout SECONDS (for one start), --without NAME: as in run.py.
Close other programs and leave the computer alone: the test game runs at idle priority, so other work makes both builds slower, and not equally.
"slower" means worse by more than --limit percent (default 10) AND by more than two runs of the same build differ from each other.
Numbers: testrun/perf-result.tsv. Exit 0 only when every start reached its end and nothing is slower."""
import argparse, io, os, re, shutil, subprocess, sys, tarfile
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.dirname(HERE); INST = os.path.dirname(SRC); OUT = os.path.join(INST, "testrun")
sys.path.insert(0, os.path.join(INST, "docs", "progression-rework", "tools"))
NEED = 10e9
BASE = "c6c2161"                                  # last commit of the pack before the rework
ADDED = ("create_ultimate_factory",)              # jars of other authors that came with the rework and are not in git
# name: (what it is, smallest difference that counts, in its own unit)
JUDGED = {"quiet_ms": ("tick, nothing going on (ms, median)", .3), "quiet_p95_ms": ("the same, slowest 5% begin at", 1), "machines_ms": ("tick, 60 furnaces and 60 millstones", .3), "machines_p95_ms": ("the same, slowest 5% begin at", 1),
          "mobs_ms": ("tick, 100 mobs in a hall", .3), "mobs_p95_ms": ("the same, slowest 5% begin at", 1), "spawning_ms": ("tick, mobs spawn at night", .3), "spawning_p95_ms": ("the same, slowest 5% begin at", 1),
          "heap_mb": ("memory in use after the start (MB)", 50), "heap_end_mb": ("memory in use at the end (MB)", 50), "start_s": ("start until the title screen (s)", 3), "open_s": ("opening the world (s)", 2), "reload_s": ("/reload (s)", 1)}
SHOWN = {"mobs_count": "mobs in the hall", "spawning_count": "mobs that spawned", "recipes": "recipes loaded", "spawning_tps": "ticks per second while spawning"}


def judge(runs, limit):
    """runs: [(old or new, {name: value})]. Returns lines to print and the names that got worse."""
    lines, worse = [], []
    side = lambda s, k: [v[k] for b, v in runs if b == s and k in v]
    for k, (text, least) in JUDGED.items():
        a, b = side("old", k), side("new", k)
        if not a or not b: lines.append(f"  ?          {text}: no number"); worse.append(k); continue
        x, y = sum(a) / len(a), sum(b) / len(b); noise = max(max(a) - min(a), max(b) - min(b)); d = y - x; pct = 100 * d / x if x else 0
        big = abs(d) > least and abs(pct) > limit
        word = "same" if not big else "unclear" if abs(d) <= noise else "SLOWER" if d > 0 else "better"
        if k.startswith("heap") and word == "SLOWER": word = "MORE"
        if word in ("SLOWER", "MORE"): worse.append(k)
        lines.append(f"  {word:<10} {text}: old {x:.2f}, new {y:.2f} ({pct:+.0f}%), two runs of one build differ by up to {noise:.2f}")
    for k, text in SHOWN.items(): lines.append(f"  {text}: old {', '.join('%.4g' % v for v in side('old', k)) or '-'}; new {', '.join('%.4g' % v for v in side('new', k)) or '-'}")
    return lines, worse


def git(*a): return subprocess.run(["git", "-C", INST, *a], check=True, capture_output=True).stdout


def tracked(rev, folder): return set(git("ls-tree", "-r", "--name-only", "-z", rev, "--", folder).decode("utf-8").split("\0")) - {""}


def old_build(base, mods):
    """testrun/perf-old: mods and config as they were. Jars that did not change are links to the ones of this instance."""
    home = os.path.join(OUT, "perf-old"); shutil.rmtree(home, ignore_errors=True); os.makedirs(os.path.join(home, "mods"))
    was, now = tracked(base, "minecraft/mods"), tracked("HEAD", "minecraft/mods")
    ours = {os.path.basename(f) for f in was | now if f.endswith(".jar")}; said = []
    for j in os.listdir(mods):
        if not j.endswith(".jar") or j in ours: continue
        if j.startswith(ADDED): said.append("without " + j); continue
        os.link(os.path.join(mods, j), os.path.join(home, "mods", j))
    for f in sorted(x for x in was if x.endswith(".jar")):
        data = git("show", f"{base}:{f}"); name = os.path.basename(f); open(os.path.join(home, "mods", name), "wb").write(data)
        here = os.path.join(mods, name)
        if not os.path.exists(here) or open(here, "rb").read() != data: said.append("old " + name)
    said += ["without " + os.path.basename(f) for f in sorted(now - was) if f.endswith(".jar")]
    shutil.copytree(os.path.join(INST, "minecraft", "config"), os.path.join(home, "config"))
    for f in tracked("HEAD", "minecraft/config") - tracked(base, "minecraft/config"):
        p = os.path.join(home, os.path.relpath(f, "minecraft"))
        if os.path.exists(p): os.unlink(p)
    with tarfile.open(fileobj=io.BytesIO(git("archive", base, "minecraft/config"))) as t:
        for m in t.getmembers():
            if m.isfile():
                p = os.path.join(home, os.path.relpath(m.name, "minecraft")); os.makedirs(os.path.dirname(p), exist_ok=True); open(p, "wb").write(t.extractfile(m).read())
    return home, said


def report(limit):
    f = os.path.join(OUT, "perf-result.tsv")
    if not os.path.exists(f): sys.exit("no numbers yet: " + f)
    runs = {}
    for l in open(f, encoding="utf-8").read().splitlines()[1:]:
        n, b, k, v = l.split("\t"); runs.setdefault((int(n), b), {})[k] = float(v)
    lines, worse = judge([(b, v) for (n, b), v in sorted(runs.items())], limit); print("\n".join(lines))
    print("RESULT:", "nothing is slower" if not worse else "look at " + ", ".join(worse)); return bool(worse)


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("what", nargs="?", choices=["run", "check", "report", "old"], default="run", help=argparse.SUPPRESS); ap.add_argument("--slot", action="store_true"); ap.add_argument("--base", default=BASE)
    ap.add_argument("--rounds", type=int, default=1); ap.add_argument("--limit", type=float, default=10); ap.add_argument("--heap", default="7"); ap.add_argument("--timeout", default="1800"); ap.add_argument("--without", action="append", default=[])
    a = ap.parse_args()
    if a.what == "report": sys.exit(report(a.limit))
    from static_check import find_pack, free_memory
    if lack := find_pack(): sys.exit("\n".join(lack))
    mods = os.environ["PACK_MODS"]
    if a.what == "old": print("\n".join(old_build(a.base, mods)[1])); return
    bad = [f"{m}.jar is not built: tools/build.sh nexus nexustest questitems" for m in ("nexus", "nexustest", "questitems") if not os.path.exists(os.path.join(SRC, m, m + ".jar"))]
    if free_memory() < NEED: bad.append(f"{free_memory() / 1e9:.1f} GB of memory free, {NEED / 1e9:.0f} needed")
    if a.what == "check": print("game:", "; ".join(bad) or "ready"); return
    if not a.slot: bad.append("no --slot: ask the lead for the test slot first")
    if bad: sys.exit("not started:\n  " + "\n  ".join(bad))
    home, said = old_build(a.base, mods); print("old build:", ", ".join(said), flush=True)
    world = os.path.join(OUT, "perf-world"); shutil.rmtree(world, ignore_errors=True)
    leave = [x for w in ("voxy", "hdr_mod", *a.without) for x in ("--without", w)]       # do not run in a hidden window (HANDOFF.md)

    def start(name, side, *more):
        env = dict(os.environ, RD="6"); extra = list(more)
        if side == "old": env["PACK_MODS"] = os.path.join(home, "mods"); extra += ["--config", os.path.join(home, "config")]
        text = subprocess.run([sys.executable, os.path.join(HERE, "run.py"), name, "Perf", "--all", *leave, "--heap", a.heap, "--timeout", a.timeout, *extra], capture_output=True, text=True, encoding="utf-8", errors="replace", env=env)
        print(f"---- {name}, {side}\n{text.stdout}{text.stderr[-2000:]}", flush=True)
        done = re.search(r"DONE passed=(\d+) failed=(\d+)", text.stdout)
        return bool(done) and int(done[2]) == 0 and int(done[1]) > 0

    if not start("perf-make", "old", "--part", "make"): sys.exit("RESULT: the world could not be made")
    shutil.copytree(os.path.join(OUT, "perf-make", "saves", "nexustest"), world)
    rows, fine = [], True
    for n, side in enumerate(["old", "new", "new", "old"] * a.rounds, 1):
        fine &= start(f"perf-{n}", side, "--world", world)
        f = os.path.join(OUT, f"perf-{n}", "perf.tsv")
        if os.path.exists(f): rows += [f"{n}\t{side}\t{l}" for l in open(f, encoding="utf-8").read().splitlines()]
        open(os.path.join(OUT, "perf-result.tsv"), "w", encoding="utf-8", newline="\n").write("\n".join(["run\tbuild\tname\tvalue", *rows]) + "\n")
    worse = report(a.limit)
    if not fine: print("RESULT: a start did not reach its end or a check failed, see above")
    sys.exit(bool(worse) or not fine)


if __name__ == "__main__": main()
