#!/usr/bin/env python3
"""Start a private test game, without Prism and without a window on the desktop.
usage: run.py <name> <what> [--mods list.txt | --all] [--without substring]... [--heap GB] [--user Name] [--sync dir]
The game folder is <instance>/testrun/<name>. Only the game started here is ever stopped."""
import argparse, glob, json, os, shutil, subprocess, sys, zipfile
ap = argparse.ArgumentParser()
ap.add_argument("name"); ap.add_argument("what"); ap.add_argument("--mods"); ap.add_argument("--all", action="store_true")
ap.add_argument("--without", action="append", default=[]); ap.add_argument("--heap", default="4"); ap.add_argument("--user", default="NexusTester")
ap.add_argument("--sync", default=""); ap.add_argument("--timeout", type=int, default=900); ap.add_argument("--part", default="")
a = ap.parse_args()
inst = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
prism = os.path.abspath(os.path.join(inst, "..", ".."))
lib = prism + "/libraries"; src = inst + "/minecraft"; run = f"{inst}/testrun/{a.name}"
for m in ("nexus", "nexustest", "questitems"):  # a jar from an older pull would test the wrong build
    jar = f"{inst}/convergence-src/{m}/{m}.jar"
    new = max(os.path.getmtime(f) for d in ("src", "res") for f in glob.glob(f"{inst}/convergence-src/{m}/{d}/**/*", recursive=True) if os.path.isfile(f))
    if not os.path.exists(jar) or os.path.getmtime(jar) < new: sys.exit(f"{m}.jar is missing or older than its source: tools/build.sh nexus nexustest questitems")
shutil.rmtree(run, ignore_errors=True); os.makedirs(run + "/mods")
jars = [j for j in os.listdir(src + "/mods") if j.endswith(".jar")] if a.all else open(a.mods).read().splitlines()
jars = [j for j in jars if j and not any(w.lower() in j.lower() for w in a.without)]
for j in jars: os.link(f"{src}/mods/{j}", f"{run}/mods/{j}")
for j in ("nexus.jar", "nexustest.jar", "questitems.jar"):
    if os.path.exists(f"{run}/mods/{j}"): os.unlink(f"{run}/mods/{j}")
    shutil.copy(f"{inst}/convergence-src/{j[:-4]}/{j}", f"{run}/mods/{j}")
shutil.copytree(src + "/config", run + "/config", ignore=shutil.ignore_patterns("nexus-*"))
o = dict(l.split(":", 1) for l in open(src + "/options.txt").read().splitlines() if ":" in l)
o.update(renderDistance="2", simulationDistance="5", pauseOnLostFocus="false", fullscreen="false", soundCategory_master="0.0", maxFps="30", guiScale="2", tutorialStep="none",
         onboardAccessibility="false", resourcePacks="[]", incompatibleResourcePacks="[]")
open(run + "/options.txt", "w").write("\n".join(f"{k}:{v}" for k, v in o.items()))
cp = []
def path(name):
    p = name.split(":"); ext = "jar"
    if "@" in p[-1]: p[-1], ext = p[-1].split("@")
    return f"{lib}/{p[0].replace('.','/')}/{p[1]}/{p[2]}/{p[1]}-{p[2]}{'-'+p[3] if len(p)>3 else ''}.{ext}"
inst_jar = f"{lib}/net/neoforged/neoforge/21.1.268/neoforge-21.1.268-installer.jar"
ver = json.loads(zipfile.ZipFile(inst_jar).read("version.json"))
seen = set()
def allowed(l):
    r = l.get("rules")
    if not r: return True
    ok = False
    for x in r:
        if "os" not in x or x["os"].get("name") in ("linux", "linux-x86_64"): ok = x["action"] == "allow"
    return ok
def add(l):
    n = l["name"]; p = n.split(":"); key = p[0] + p[1] + (p[3] if len(p) > 3 else "")
    if key in seen or not allowed(l): return
    f = path(n)
    if os.path.exists(f): seen.add(key); cp.append(f)
for l in ver["libraries"]: add(l)
for m in ("org.lwjgl3/3.3.3", "net.minecraft/1.21.1"):
    for l in json.load(open(f"{prism}/meta/{m}.json"))["libraries"]: add(l)
cp.append(f"{lib}/com/mojang/minecraft/1.21.1/minecraft-1.21.1-client.jar")
sub = {"${library_directory}": lib, "${classpath_separator}": ":", "${version_name}": "minecraft-1.21.1-client"}
def s(x):
    for k, v in sub.items(): x = x.replace(k, v)
    return x
java = prism + "/java/java-runtime-delta/bin/java"
cmd = [java, f"-Xmx{a.heap}g", "-Xms1g", "-XX:+UseG1GC", "-XX:+IgnoreUnrecognizedVMOptions", "-XX:-UseBASE64Intrinsics", f"-Dnexustest={a.what}", f"-Dnexustest.sync={a.sync}", f"-Dnexustest.part={a.part}", *map(s, ver["arguments"]["jvm"]),
       "-cp", ":".join(cp), ver["mainClass"], "--username", a.user, "--version", "1.21.1", "--gameDir", run, "--assetsDir", prism + "/assets", "--assetIndex", "17",
       "--uuid", "0" * 31 + str(len(a.user) % 10), "--accessToken", "0", "--userType", "legacy", "--versionType", "test", "--width", "1280", "--height", "720", *ver["arguments"]["game"]]
full = ["nice", "-n", "10", "gamescope", "--backend", "headless", "-W", "1280", "-H", "720", "-w", "1280", "-h", "720", "-r", "30", "--", *cmd]
out = open(run + "/out.txt", "w")
p = subprocess.Popen(full, cwd=run, stdout=out, stderr=subprocess.STDOUT, start_new_session=True)
open(run + "/pid", "w").write(str(p.pid)); print("pid", p.pid, len(jars), "mods", flush=True)
try: print("exit", p.wait(a.timeout))
except subprocess.TimeoutExpired:
    os.killpg(p.pid, 15); print("timeout: stopped")
seen = set()
for l in open(run + "/out.txt", errors="replace"):
    i = l.find("NXT ")
    if i >= 0 and l[i:] not in seen: seen.add(l[i:]); print(l[i + 4:].rstrip())
