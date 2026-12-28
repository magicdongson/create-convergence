#!/usr/bin/env python3
"""Plays the route of docs/progression-rework/route.tsv in the game, age by age, see Walk.java.

    walk.py check     the route on paper (tools/route_check.py), and what is missing before a start; starts no game
    walk.py --slot    the test; only when the lead has given the test slot, because only one game may run at a time

--build DIR: generator output (default: makes a new one). --heap GB, --timeout SECONDS, --without NAME: as in run.py.
Results: lines PASS and FAIL, "---- age" lines between, pictures in testrun/walk/screenshots. Exit 0 only when the run reached its end without a FAIL.
The time was never measured."""
import argparse, os, re, subprocess, sys
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.dirname(HERE); INST = os.path.dirname(SRC); TOOLS = os.path.join(INST, "docs", "progression-rework", "tools")
sys.path.insert(0, TOOLS)
from static_check import find_pack, free_memory  # noqa: E402
NEED = 10e9
ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
ap.add_argument("what", nargs="?", choices=["run", "check"], default="run"); ap.add_argument("--slot", action="store_true"); ap.add_argument("--build", default="")
ap.add_argument("--heap", default="7"); ap.add_argument("--timeout", default="1800"); ap.add_argument("--without", action="append", default=[])
a = ap.parse_args()
if lack := find_pack(): sys.exit("\n".join(lack))
out = os.path.join(INST, "testrun"); steps = os.path.join(out, "walk-steps.txt"); build = os.path.abspath(a.build) if a.build else os.path.join(out, "walk-build")
os.makedirs(out, exist_ok=True)
if not a.build:
    subprocess.run([sys.executable, os.path.join(SRC, "gen", "run.py"), os.environ["PACK_MODS"], build], check=True, stdout=subprocess.DEVNULL)
    if os.path.exists(os.path.join(build, "packdata.pickle")): os.unlink(os.path.join(build, "packdata.pickle"))   # it belongs to the build before
paper = subprocess.run([sys.executable, os.path.join(TOOLS, "route_check.py"), build, "--out", steps]).returncode
bad = [f"{m}.jar is not built: tools/build.sh nexus nexustest questitems" for m in ("nexus", "nexustest", "questitems") if not os.path.exists(os.path.join(SRC, m, m + ".jar"))]
if free_memory() < NEED: bad.append(f"{free_memory() / 1e9:.1f} GB of memory free, {NEED / 1e9:.0f} needed")
if paper: bad.append("the route does not work on paper, see above")
if a.what == "check": sys.exit(print("game:", "; ".join(bad) or "ready") or paper)
if not a.slot: bad.append("no --slot: ask the lead for the test slot first")
if bad: sys.exit("not started:\n  " + "\n  ".join(bad))
# voxy and hdr_mod do not run in a hidden window (HANDOFF.md)
leave = [x for w in ("voxy", "hdr_mod", *a.without) for x in ("--without", w)]
text = subprocess.run([sys.executable, os.path.join(HERE, "run.py"), "walk", "Walk", "--all", *leave, "--heap", a.heap, "--timeout", a.timeout, "--script", steps],
                      capture_output=True, text=True, encoding="utf-8", errors="replace").stdout
print(text)
done = re.search(r"DONE passed=(\d+) failed=(\d+)", text)
if not done or int(done[2]) or not int(done[1]): sys.exit("RESULT: failed" if done else "RESULT: the run did not reach its end")
print("RESULT: passed")
