#!/usr/bin/env python3
"""Start a private test game, without Prism and without a window on the desktop.
usage: run.py <name> <what> [--mods list.txt | --all | --only modid,modid] [--without substring]... [--heap GB] [--user Name] [--sync dir] [--packs] [--script file] [--shaders zip] [--jar file]...
--only takes the named mods and whatever they require. --packs loads the pack's resource packs, --shaders FILE plays with that shader pack. "script" plays the lines of a file, see Script.java.
A *.zip given with --jar is a pack: one with a shaders/ folder, at the top or one folder down, goes into shaderpacks and is the one in use, with our settings file for it if there is one; any other is a resource pack above all others. A %20 in its name stands for a space.
--config DIR takes the settings from there, --world DIR puts a copy of that world into the game as "nexustest".
The game folder is <instance>/testrun/<name>. Only the game started here is ever stopped.
Linux needs gamescope. On Windows the game runs on a desktop of its own that is never shown, at idle priority on half of the processors.
PACK_RESOURCES is a folder with other resource packs for --packs. PRISM_DATA is Prism's folder if this is not an instance in it, PACK_MODS the mods folder to use instead of minecraft/mods."""
import argparse, glob, json, os, shutil, subprocess, sys, urllib.parse, zipfile, time
ap = argparse.ArgumentParser()
ap.add_argument("name"); ap.add_argument("what"); ap.add_argument("--mods"); ap.add_argument("--all", action="store_true")
ap.add_argument("--without", action="append", default=[]); ap.add_argument("--heap", default="4"); ap.add_argument("--user", default="NexusTester")
ap.add_argument("--sync", default=""); ap.add_argument("--timeout", type=int, default=900); ap.add_argument("--part", default="")
ap.add_argument("--only", default=""); ap.add_argument("--jar", action="append", default=[]); ap.add_argument("--packs", action="store_true"); ap.add_argument("--script", default=""); ap.add_argument("--level-type", default="minecraft:normal"); ap.add_argument("--shaders", default=""); ap.add_argument("--server", default="", help="folder of a server that runs beside the game, see server.py"); ap.add_argument("--own-server", action="store_true", help="that folder is only the pattern: a copy of it in the run's folder, with the same few mods as the game and a new normal world, is the one that runs"); ap.add_argument("--jvm", default="", help="options instead of the usual garbage collector, with commas between them: --jvm=-XX:+UseZGC,-XX:+ZGenerational")
ap.add_argument("--config", default=""); ap.add_argument("--world", default="")
a = ap.parse_args()
inst = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
win = os.name == "nt"
def real(p): return p[1].upper() + ":" + p[2:] if win and p[:1] == "/" and p[2:3] == "/" else p  # Git Bash paths
prism = os.path.abspath(real(os.environ.get("PRISM_DATA") or os.path.join(inst, "..", "..")))
mods = real(os.environ.get("PACK_MODS") or inst + "/minecraft/mods")
lib = prism + "/libraries"; src = inst + "/minecraft"; run = f"{inst}/testrun/{a.name}"
for m in ("nexus", "nexustest", "questitems"):  # a jar from an older pull would test the wrong build
    jar = f"{inst}/convergence-src/{m}/{m}.jar"
    new = max(os.path.getmtime(f) for d in ("src", "res") for f in glob.glob(f"{inst}/convergence-src/{m}/{d}/**/*", recursive=True) if os.path.isfile(f))
    if not os.path.exists(jar) or os.path.getmtime(jar) < new: sys.exit(f"{m}.jar is missing or older than its source: tools/build.sh nexus nexustest questitems")
shutil.rmtree(run, ignore_errors=True); os.makedirs(run + "/mods", exist_ok=True)
def closure(want):
    """The jars of these mods and of everything they require."""
    import io, re, tomllib
    have, needs = {}, {}
    def scan(z, jar, depth=0):
        for n in z.namelist():
            if n == "META-INF/neoforge.mods.toml":
                t = tomllib.loads(z.read(n).decode("utf-8", "replace").replace("\r", ""))
                for m in t.get("mods", []): have.setdefault(m["modId"], jar)
                for d in (t.get("dependencies") or {}).values():
                    needs.setdefault(jar, set()).update(x["modId"] for x in d if x.get("type", "required").lower() == "required" and x.get("mandatory", True) and x.get("side", "BOTH") != "SERVER")
            elif n.startswith("META-INF/jarjar/") and n.endswith(".jar") and depth < 2:
                try: scan(zipfile.ZipFile(io.BytesIO(z.read(n))), jar, depth + 1)
                except zipfile.BadZipFile: pass
    for j in sorted(os.listdir(mods)):
        if j.endswith(".jar"):
            try: scan(zipfile.ZipFile(f"{mods}/{j}"), j)
            except Exception as e: print("unreadable", j, e)
    out, todo = set(), list(want)
    while todo:
        m = todo.pop()
        if m in ("minecraft", "neoforge", "java"): continue
        if m not in have: print("no mod", m); continue
        if have[m] not in out: out.add(have[m]); todo += needs.get(have[m], ())
    return sorted(out)
jars = closure(a.only.split(",")) if a.only else [j for j in os.listdir(mods) if j.endswith(".jar")] if a.all else open(a.mods).read().splitlines()
jars = [j for j in jars if j and not any(w.lower() in j.lower() for w in a.without)]
for j in jars: os.link(f"{mods}/{j}", f"{run}/mods/{j}")
for j in ("nexus.jar", "nexustest.jar", "questitems.jar"):
    if os.path.exists(f"{run}/mods/{j}"): os.unlink(f"{run}/mods/{j}")
    shutil.copy(f"{inst}/convergence-src/{j[:-4]}/{j}", f"{run}/mods/{j}")
zips = [j for j in a.jar if j.endswith(".zip")]
shaderzips = [j for j in zips if any(n.startswith("shaders/") or n.split("/")[1:2] == ["shaders"] and not n.startswith("assets/") for n in zipfile.ZipFile(j).namelist())]
for j in a.jar:
    if j in zips or j.endswith((".properties", ".json")): continue  # a settings file is for the server of --own-server
    to = f"{run}/mods/{os.path.basename(j)}"
    if os.path.exists(to): os.unlink(to)  # a hard link: copying onto it would overwrite the installed jar
    shutil.copy(j, to)
shutil.copytree(a.config or src + "/config", run + "/config", ignore=shutil.ignore_patterns("nexus-*"))
if a.world: shutil.copytree(a.world, run + "/saves/nexustest")
if os.path.exists(src + "/config/nexus-default-keys.txt"): shutil.copy(src + "/config/nexus-default-keys.txt", run + "/config/")
if a.shaders:
    pack = "Eclipse Convergence.zip"; os.makedirs(run + "/shaderpacks"); shutil.copy(a.shaders, f"{run}/shaderpacks/{pack}")
    open(f"{run}/shaderpacks/{pack}.txt", "w").write(open(f"{src}/shaderpacks/{pack}.txt").read() + "\n" + os.environ.get("SHADER_OPTIONS", "").replace(",", "\n"))
for j in shaderzips:
    pack = urllib.parse.unquote(os.path.basename(j)); os.makedirs(run + "/shaderpacks", exist_ok=True); shutil.copy(j, f"{run}/shaderpacks/{pack}")
    mine = f"{src}/shaderpacks/{pack}.txt"
    open(f"{run}/shaderpacks/{pack}.txt", "w").write((open(mine).read() if os.path.exists(mine) else "") + "\n" + os.environ.get("SHADER_OPTIONS", "").replace(",", "\n"))
    iris = run + "/config/iris.properties"
    keep = [l for l in open(iris, encoding="utf-8").read().splitlines() if not l.startswith(("shaderPack=", "enableShaders="))] if os.path.exists(iris) else []
    open(iris, "w", encoding="utf-8").write("\n".join(keep + ["enableShaders=true", "shaderPack=" + pack]) + "\n")
o = dict(l.split(":", 1) for l in open(src + "/options.txt", encoding="utf-8").read().splitlines() if ":" in l)
o.update(renderDistance=os.environ.get("RD", "2"), simulationDistance="5", pauseOnLostFocus="false", fullscreen="false", soundCategory_master="0.0", maxFps="30", guiScale="2", tutorialStep="none",
         onboardAccessibility="false", incompatibleResourcePacks="[]", **({} if a.packs else {"resourcePacks": "[]"}))
packdir = os.environ.get("PACK_RESOURCES") or src + "/resourcepacks"
extra = [j for j in zips if j not in shaderzips]
if extra:  # a folder of this run: the shared one is not written to
    os.makedirs(run + "/packs")
    if a.packs:
        for f in os.listdir(packdir):  # the game refuses packs that are symbolic links
            (shutil.copytree if os.path.isdir(f"{packdir}/{f}") else shutil.copy)(f"{packdir}/{f}", f"{run}/packs/{f}")
    for j in extra: shutil.copy(j, f"{run}/packs/{urllib.parse.unquote(os.path.basename(j))}")
    packdir = run + "/packs"
    o["resourcePacks"] = json.dumps(json.loads(o["resourcePacks"]) + ["file/" + urllib.parse.unquote(os.path.basename(j)) for j in extra], ensure_ascii=False)
open(run + "/options.txt", "w", encoding="utf-8").write("\n".join(f"{k}:{v}" for k, v in o.items()))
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
        if "os" not in x or x["os"].get("name") in (("windows", "windows-x86_64") if win else ("linux", "linux-x86_64")): ok = x["action"] == "allow"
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
sub = {"${library_directory}": lib, "${classpath_separator}": os.pathsep, "${version_name}": "minecraft-1.21.1-client"}
def s(x):
    for k, v in sub.items(): x = x.replace(k, v)
    return x
java = prism + "/java/java-runtime-delta/bin/java" + (".exe" if win else "")
CLIENT = ("IrisExtension", "blurperfected", "dioramaframed", "dynamicsurroundings", "emi_enchanting", "emiffect", "entity_model", "entity_texture", "immersiveoverlays", "iris", "livinghorizons", "packview", "questitems", "remi", "shaderfixes", "sodium", "sorted", "tetheredcam", "thinoutline", "voxy-", "roxy", "weatherglass", "Toadlib", "nexustest",
          "cloudcache", "Controlling", "craftingtree", "CutThrough", "entityculling", "finder", "handfit", "hdr_mod", "mealtime", "punchy", "Searchables", "ShoulderSurfing", "titlescreen")  # with --all
if a.server and a.own_server:
    own = run + "/server"; shutil.copytree(a.server, own, symlinks=True, ignore=shutil.ignore_patterns("mods", "libraries", "world", "logs", "out.txt", ".cache", ".mixin.out"))
    os.symlink(os.path.realpath(a.server + "/libraries"), own + "/libraries"); os.makedirs(own + "/mods")
    if os.path.isdir(run + "/config/ftbquests"):  # the server sends its own book to the players
        shutil.rmtree(own + "/config/ftbquests", ignore_errors=True); shutil.copytree(run + "/config/ftbquests", own + "/config/ftbquests")
    for j in os.listdir(run + "/mods"):
        if not j.lower().startswith(tuple(c.lower() for c in CLIENT)): shutil.copy(f"{run}/mods/{j}", f"{own}/mods/{j}")
    for j in a.jar:
        if j.endswith((".properties", ".json")): shutil.copy(j, own + "/config/")
    f = own + "/server.properties"; t = [l for l in open(f).read().splitlines() if not l.startswith(("level-type=", "level-seed="))]
    open(f, "w").write("\n".join(t + ["level-type=" + a.level_type.replace(":", "\\:"), "level-seed=1"]) + "\n"); a.server = own
if a.server:
    a.sync = run + "/sync"; os.makedirs(a.sync, exist_ok=True)
    side = subprocess.Popen([sys.executable, os.path.dirname(os.path.abspath(__file__)) + "/server.py", a.server, a.sync, java], stdout=open(run + "/server.txt", "w"), stderr=subprocess.STDOUT)
cmd = [java, f"-Xmx{a.heap}g", "-Xms1g", *(a.jvm.split(",") if a.jvm else ["-XX:+UseSerialGC" if float(a.heap) < 3 else "-XX:+UseG1GC"]), "-XX:+IgnoreUnrecognizedVMOptions", "-XX:-UseBASE64Intrinsics", f"-Dnexustest={a.what}", f"-Dnexustest.sync={a.sync}", f"-Dnexustest.part={a.part}", *(["-Dnexustest.script=" + os.path.abspath(a.script)] if a.script else []), *(["-Djdk.net.unixdomain.tmpdir=C:/nonexistent"] if win else []), *map(s, ver["arguments"]["jvm"]),
       "-cp", os.pathsep.join(cp), ver["mainClass"], "--username", a.user, "--version", "1.21.1", "--gameDir", run, "--assetsDir", prism + "/assets", "--assetIndex", "17",
       "--uuid", "0" * 31 + str(len(a.user) % 10), "--accessToken", "0", "--userType", "legacy", "--versionType", "test", "--width", "1280", "--height", "720", *(["--resourcePackDir", packdir] if a.packs or extra else []), *ver["arguments"]["game"]]
BROKEN = ("Error during pre-loading phase", "Failed to load registries due to", "to a broken mod state")
def windows():
    """subprocess cannot name a desktop, so this calls CreateProcess itself."""
    import ctypes, msvcrt
    from ctypes import wintypes as w
    k, u = ctypes.WinDLL("kernel32", use_last_error=True), ctypes.WinDLL("user32", use_last_error=True)
    class SI(ctypes.Structure):
        _fields_ = [("cb", w.DWORD), ("r", w.LPWSTR), ("desktop", w.LPWSTR), ("title", w.LPWSTR), *[(n, w.DWORD) for n in "x y xs ys xc yc fill flags".split()],
                    ("show", w.WORD), ("cb2", w.WORD), ("r2", ctypes.c_void_p), ("stdin", w.HANDLE), ("stdout", w.HANDLE), ("stderr", w.HANDLE)]
    class PI(ctypes.Structure): _fields_ = [("process", w.HANDLE), ("thread", w.HANDLE), ("pid", w.DWORD), ("tid", w.DWORD)]
    u.CreateDesktopW.restype = w.HANDLE
    u.CreateDesktopW.argtypes = [w.LPCWSTR, w.LPCWSTR, ctypes.c_void_p, w.DWORD, w.DWORD, ctypes.c_void_p]
    desk = u.CreateDesktopW("nexustest", None, None, 0, 0x10000000, None)
    if not desk: raise ctypes.WinError(ctypes.get_last_error())
    out = open(run + "/out.txt", "w"); h = msvcrt.get_osfhandle(out.fileno()); os.set_handle_inheritable(h, True)
    si = SI(cb=ctypes.sizeof(SI), desktop="nexustest", flags=0x100, stdout=h, stderr=h); pi = PI()
    k.CreateProcessW.argtypes = [w.LPCWSTR, w.LPWSTR, ctypes.c_void_p, ctypes.c_void_p, w.BOOL, w.DWORD, ctypes.c_void_p, w.LPCWSTR, ctypes.c_void_p, ctypes.c_void_p]
    # the class path is too long for a command line: java reads it from a file
    esc = lambda x: '"' + x.replace("\\", "/" if ";" in x or ":" in x[:3] else "\\\\").replace('"', '\\"') + '"'
    open(run + "/args.txt", "w", encoding="utf-8").write("\n".join(map(esc, cmd[1:])))
    line = ctypes.create_unicode_buffer(f'"{java}" "@{run}/args.txt"')
    if not k.CreateProcessW(None, line, None, None, True, 0x40 | 0x08000000, None, run, ctypes.byref(si), ctypes.byref(pi)): raise ctypes.WinError(ctypes.get_last_error())
    n = os.cpu_count() or 2; k.SetProcessAffinityMask(w.HANDLE(pi.process), ctypes.c_size_t(((1 << n) - 1) ^ ((1 << n // 2) - 1)))
    open(run + "/pid", "w").write(str(pi.pid)); print("pid", pi.pid, len(jars), "mods", flush=True)
    end = time.time() + a.timeout; checked = 0
    while k.WaitForSingleObject(w.HANDLE(pi.process), 2000):
        why = "timeout" if time.time() > end else ""
        if checked < 60:  # a wrong set of mods ends in an error screen that waits for a click
            checked += 1
            try: why = why or next((l.strip() for l in open(run + "/logs/latest.log", errors="replace") if any(x in l for x in BROKEN)), "")
            except OSError: pass
        if why: k.TerminateProcess(w.HANDLE(pi.process), 1); print("stopped:", why[:400]); return
    code = w.DWORD(); k.GetExitCodeProcess(w.HANDLE(pi.process), ctypes.byref(code)); print("exit", code.value)
if win: windows()
else:
    full = ["nice", "-n", "10", "gamescope", "--backend", "headless", "-W", "1280", "-H", "720", "-w", "1280", "-h", "720", "-r", "30", "--", *cmd]
    out = open(run + "/out.txt", "w")
    p = subprocess.Popen(full, cwd=run, stdout=out, stderr=subprocess.STDOUT, start_new_session=True)
    open(run + "/pid", "w").write(str(p.pid)); print("pid", p.pid, len(jars), "mods", flush=True)
    end = time.time() + a.timeout; why = ""
    while p.poll() is None and not why:
        time.sleep(2)
        why = "timeout" if time.time() > end else ""
        try: why = why or next((l.strip() for l in open(run + "/logs/latest.log", errors="replace") if any(x in l for x in BROKEN)), "")  # the error screen waits for a click
        except OSError: pass
    if why: os.killpg(p.pid, 15); p.wait(); print("stopped:", why[:400])
    else: print("exit", p.returncode)
if a.server:
    try: side.wait(90)
    except subprocess.TimeoutExpired: side.terminate()
    os.makedirs(run + "/logs", exist_ok=True); shutil.copy(a.server + "/out.txt", run + "/logs/server.txt"); shutil.copy(run + "/server.txt", run + "/logs/server-run.txt")
seen = set()
for l in open(run + "/out.txt", errors="replace"):
    i = l.find("NXT ")
    if i >= 0 and l[i:] not in seen: seen.add(l[i:]); print(l[i + 4:].rstrip())
# a shader that does not compile is no crash: the mod draws without it and every check may still pass (Voxy then draws far land without the pack)
import re
SHADER = re.compile(r"Shader compilation failed|Failed to compile shader|using normal pipeline to prevent errors|Failed to create shader rendering pipeline|\berror C\d{4}: |ERROR: \d+:\d+: ")
bad = []
try: bad = [l.strip() for l in open(run + "/logs/latest.log", errors="replace") if SHADER.search(l)]
except OSError: pass
if bad:
    print("FAIL shaders: %d lines in the log, first: %s" % (len(bad), bad[0][:300]))
    sys.exit(1)
