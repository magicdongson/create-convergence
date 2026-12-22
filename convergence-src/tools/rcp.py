#!/usr/bin/env python3
"""Print recipes (compact JSON) whose id matches any regex given. Usage: rcp.py REGEX..."""
import io, json, os, re, sys, zipfile
MODS = "/home/mathew/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/1.21.1(1)/minecraft/mods"
VAN = "/home/mathew/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/libraries/com/mojang/minecraft/1.21.1/minecraft-1.21.1-client.jar"
pats = [re.compile(p) for p in sys.argv[1:]]


def scan(z, src):
    for n in z.namelist():
        if n.endswith(".jar"):
            try:
                scan(zipfile.ZipFile(io.BytesIO(z.read(n))), src)
            except Exception:
                pass
            continue
        m = re.match(r"data/([^/]+)/recipes?/(.+)\.json$", n)
        if m:
            rid = f"{m.group(1)}:{m.group(2)}"
            if any(p.search(rid) for p in pats):
                try:
                    d = json.loads(z.read(n).decode("utf-8-sig"))
                except Exception:
                    continue
                print(f"{rid} [{src}] {json.dumps(d, separators=(',', ':'))}")


for f in sorted(os.listdir(MODS)):
    if f.endswith(".jar"):
        scan(zipfile.ZipFile(os.path.join(MODS, f)), f[:18])
scan(zipfile.ZipFile(VAN), "vanilla")
