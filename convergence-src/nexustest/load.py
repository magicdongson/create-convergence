#!/usr/bin/env python3
"""What our own menus cost with a large storage, before and after the repairs of B13 to B16: see Load.java.

    load.py check       what is missing before a start; starts no game
    load.py --slot      the test; only when the lead has given the test slot. Two starts: old jars, new jars
    load.py report      the table of the last run again

Old: nexus, brassterminal and supergear as they are in git at --base. New: the same three from convergence-src, built with tools/build.sh.
Everything else is the same. --only old|new: one start. --heap GB, --timeout SECONDS, --without NAME: as in run.py.
Exit 0 only when both starts reached their end without a FAIL and nothing of LIMIT is over its limit in the new build."""
import argparse, os, re, subprocess, sys
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.dirname(HERE); INST = os.path.dirname(SRC); OUT = os.path.join(INST, "testrun")
sys.path.insert(0, os.path.join(INST, "docs", "progression-rework", "tools"))
BASE = "a027099"                                   # third merged build, before the repairs
MODS = ("nexus", "brassterminal", "supergear")
# name: (what it is, the bug, the most it may be). A game tick has 50 ms for everything, a frame at 60 pictures a second 16.7 ms.
LIMIT = {"refresh_ms": ("one look of an open terminal at the whole storage, server (ms)", "B14", 2.5),
         "frame_changing_long20_ms": ("longest frames while the storage changes once a second (ms)", "B11", 33),
         "search_changing_ticks": ("longest time without a finished search for what can be made, storage changes twice a second (ticks)", "B12", 200)}
SHOWN = {"scan_ms": "B14: finding the storages", "read_ms": "B14: reading them", "refresh_every_ticks": "B14: ticks between two looks", "emi_inventory_ms": "B11: making EMI's inventory", "emi_compare_ms": "B11: comparing two of them",
         "emi_craftables_ms": "B11: EMI's list of what can be made", "frame_calm_ms": "frame, nothing changes", "frame_calm_long20_ms": "longest frames, nothing changes", "frame_changing_ms": "frame, storage changes",
         "search_calm_ticks": "B12: the search when nothing changes (ticks)", "describe_ms": "B15: describing the slots, each tick", "effects_ms": "B13: the list of effects, each frame"}


def report():
    got = {}
    for side in ("old", "new"):
        f = os.path.join(OUT, f"load-{side}", "out.txt")
        got[side] = dict(re.findall(r"NXT TIME (\S+) (\S+)", open(f, encoding="utf-8", errors="replace").read())) if os.path.exists(f) else {}
    show = lambda s, k: got[s].get(k, "-")
    over = []
    for k, (text, bug, most) in LIMIT.items():
        v = got["new"].get(k); state = "?" if v is None else "SLOW" if float(v) > most else "fine"
        if state != "fine": over.append(bug)
        print(f"{state:<5} {bug}: {text}: old {show('old', k)}, new {show('new', k)}, at most {most}")
    for k, text in SHOWN.items(): print(f"      {text}: old {show('old', k)}, new {show('new', k)}")
    print("RESULT:", "nothing is over its limit" if not over else "repair or measure again: " + ", ".join(over))
    return bool(over)


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("what", nargs="?", choices=["run", "check", "report"], default="run"); ap.add_argument("--slot", action="store_true"); ap.add_argument("--base", default=BASE); ap.add_argument("--only", choices=["old", "new"])
    ap.add_argument("--heap", default="7"); ap.add_argument("--timeout", default="1500"); ap.add_argument("--without", action="append", default=[])
    a = ap.parse_args()
    if a.what == "report": sys.exit(report())
    from static_check import find_pack, free_memory
    if lack := find_pack(): sys.exit("\n".join(lack))
    bad = [f"{m}.jar is not built: tools/build.sh {' '.join(MODS)} nexustest questitems" for m in (*MODS, "nexustest", "questitems") if not os.path.exists(os.path.join(SRC, m, m + ".jar"))]
    if free_memory() < 10e9: bad.append(f"{free_memory() / 1e9:.1f} GB of memory free, 10 needed")
    if a.what == "check": print("game:", "; ".join(bad) or "ready"); return
    if not a.slot: bad.append("no --slot: ask the lead for the test slot first")
    if bad: sys.exit("not started:\n  " + "\n  ".join(bad))
    old = os.path.join(OUT, "load-jars"); os.makedirs(old, exist_ok=True); fine = True
    for m in MODS: open(os.path.join(old, m + ".jar"), "wb").write(subprocess.run(["git", "-C", INST, "show", f"{a.base}:minecraft/mods/{m}.jar"], check=True, capture_output=True).stdout)
    for side in ("old", "new"):
        if a.only and a.only != side: continue
        jars = [x for m in MODS for x in ("--jar", os.path.join(old, m + ".jar") if side == "old" else os.path.join(SRC, m, m + ".jar"))]
        leave = [x for w in ("voxy", "hdr_mod", *(m + ".jar" for m in MODS), *a.without) for x in ("--without", w)]
        text = subprocess.run([sys.executable, os.path.join(HERE, "run.py"), f"load-{side}", "Load", "--all", *leave, *jars, "--heap", a.heap, "--timeout", a.timeout], capture_output=True, text=True, encoding="utf-8", errors="replace")
        print(f"---- {side}\n{text.stdout}{text.stderr[-2000:]}", flush=True)
        done = re.search(r"DONE passed=(\d+) failed=(\d+)", text.stdout); fine &= bool(done) and int(done[2]) == 0
    over = report()
    if not fine: print("RESULT: a start did not reach its end or a check failed, see above")
    sys.exit(over or not fine)


if __name__ == "__main__": main()
