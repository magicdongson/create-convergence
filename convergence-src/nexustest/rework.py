#!/usr/bin/env python3
"""The game tests of the progression rework, one command each. Nothing starts without --slot, because only one game may run at a time.

    rework.py build   --slot       a world of its own: recipes loaded, machine outputs counted against the matrix (about 5 minutes, 9 GB)
    rework.py restart --slot --server FOLDER    a dedicated server and a client that joins it, stops it, starts it and joins again (about 12 minutes, 14 GB; see --heap)
    rework.py check                what is missing before a test can start; starts nothing

--build DIR: generator output (default: makes a new one). --server: a test server as HANDOFF.md "Server test" describes, NEVER the live one: it has to
hold a file named TEST-SERVER, online-mode=false, server-ip=127.0.0.1, server-port=25599 and an accepted eula.txt. Its mods folder must hold the merged build.
Results: lines PASS and FAIL; exit 0 only when the run reached its end without a FAIL."""
import argparse, glob, os, re, shutil, subprocess, sys, threading, time
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.dirname(HERE); INST = os.path.dirname(SRC)
NEED = {"build": 10e9, "restart": 15e9}
ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
ap.add_argument("what", choices=["build", "restart", "check"]); ap.add_argument("--slot", action="store_true", help="the lead has given the test slot")
ap.add_argument("--build", default=""); ap.add_argument("--server", default=""); ap.add_argument("--heap", default="7"); ap.add_argument("--without", action="append", default=[])
a = ap.parse_args()
out = os.path.join(INST, "testrun"); sync = os.path.join(out, "rework-sync"); expect = os.path.join(out, "rework-expect.txt")
sys.path.insert(0, os.path.join(INST, "docs", "progression-rework", "tools"))
from static_check import find_pack, free_memory  # noqa: E402
lack = find_pack()                                                # also for run.py and the generator, which read the same two variables
prism, mods = os.environ.get("PRISM_DATA", ""), os.environ.get("PACK_MODS", "")


def server_problems():
    if not a.server: return ["--server FOLDER is missing"]
    e = [f"{a.server}/{f} is missing" for f in ("TEST-SERVER", "eula.txt", "server.properties", "mods") if not os.path.exists(os.path.join(a.server, f))]
    if e: return e
    p = open(os.path.join(a.server, "server.properties"), encoding="utf-8").read()
    for l in ("online-mode=false", "server-ip=127.0.0.1", "server-port=25599"):
        if l not in p.split(): e.append(f"server.properties needs {l}")
    if not re.search(r"level-type=.*flat", p): e.append("server.properties needs level-type=minecraft\\:flat")
    if "eula=true" not in open(os.path.join(a.server, "eula.txt")).read(): e.append("eula.txt is not accepted")
    if os.path.exists(os.path.join(a.server, "world")): e.append("the server still has a world: an old one hides missing worldgen; move it away yourself")
    return e


def problems(what):
    e = []
    e += lack
    for m in ("nexus", "nexustest", "questitems"):
        if not os.path.exists(os.path.join(SRC, m, m + ".jar")): e.append(f"{m}.jar is not built: tools/build.sh nexus nexustest questitems")
    if free_memory() < NEED[what]: e.append(f"{free_memory() / 1e9:.1f} GB of memory free, {NEED[what] / 1e9:.0f} needed")
    return e + (server_problems() if what == "restart" else [])


def report(text):
    print(text); done = re.search(r"DONE passed=(\d+) failed=(\d+)", text)
    if not done or int(done[2]) or not int(done[1]): print("RESULT: failed" if done else "RESULT: the run did not reach its end"); return 1
    print("RESULT: passed"); return 0


if a.what == "check":
    for w in NEED: print(w + ":", "; ".join(problems(w)) or "ready")
    sys.exit()
bad = problems(a.what) + ([] if a.slot else ["no --slot: ask the lead for the test slot first"])
if bad: sys.exit("not started:\n  " + "\n  ".join(bad))
os.makedirs(out, exist_ok=True)
build = os.path.abspath(a.build) if a.build else os.path.join(out, "rework-build")
if not a.build: subprocess.run([sys.executable, os.path.join(SRC, "gen", "run.py"), mods, build], check=True, stdout=subprocess.DEVNULL)
pickle = os.path.join(build, "packdata.pickle")
if not a.build and os.path.exists(pickle): os.unlink(pickle)      # it belongs to the build before
subprocess.run([sys.executable, os.path.join(HERE, "expect.py"), build, expect], check=True)
# voxy and hdr_mod do not run in a hidden window (HANDOFF.md)
leave = [x for w in ["voxy-0" if a.what == "restart" else "voxy", "hdr_mod", *a.without] for x in ("--without", w)]
run = [sys.executable, os.path.join(HERE, "run.py"), "rework-" + a.what, a.what, "--all", *leave, "--heap", a.heap, "--script", expect]
if a.what == "build": sys.exit(report(subprocess.run(run, capture_output=True, text=True, encoding="utf-8", errors="replace").stdout))

java = os.path.join(prism, "java", "java-runtime-delta", "bin", "java" + (".exe" if os.name == "nt" else ""))
codes = []


def serve():
    for turn in (1, 2):  # server.py ends when the client says "left"
        r = subprocess.run([sys.executable, os.path.join(HERE, "server.py"), a.server, sync, java], capture_output=True, text=True)
        log = os.path.join(a.server, "out.txt")
        if os.path.exists(log): shutil.copy(log, os.path.join(out, f"rework-server-{turn}.txt"))
        codes.append((turn, r.returncode, r.stdout.strip().splitlines()[-1:]))
        if r.returncode: return


os.makedirs(sync, exist_ok=True)
for f in glob.glob(os.path.join(sync, "*")): os.unlink(f)         # a "hosting" from the last run would send the client in too early
t = threading.Thread(target=serve, daemon=True); t.start()
got = subprocess.run([*run, "--user", "Guest", "--sync", sync, "--timeout", "1500"], capture_output=True, text=True, encoding="utf-8", errors="replace").stdout
code = report(got)
if t.is_alive(): open(os.path.join(sync, "left"), "w").close()    # the client stopped early: let the server go too
t.join(120)
print("server runs:", codes)
for turn in (1, 2):
    f = os.path.join(out, f"rework-server-{turn}.txt")
    if os.path.exists(f):
        x = open(f, encoding="utf-8", errors="replace").read()
        print(f"server start {turn}: {x.count('Parsing error loading recipe')} recipes not read (about 66 is normal), {len(re.findall('/ERROR]', x))} error lines")
sys.exit(code or len(codes) != 2 or any(c[1] for c in codes))
