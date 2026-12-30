#!/usr/bin/env python3
"""Bring mods.lock.json up to date with the jars in minecraft/mods. Run it after adding or updating mods:

    python3 tools/lock_mods.py                         mods from Modrinth (found by their SHA-1)
    python3 tools/lock_mods.py --manual FILE.jar PAGE-URL ...   a mod whose author switched off downloads outside CurseForge:
                                                       players are asked to download it, see tools/fetch_mods.py
    python3 tools/lock_mods.py FILE.jar PAGE-URL ...   a mod from CurseForge: its jar in minecraft/mods and the address of
                                                       that file's page, .../mc-mods/<mod>/files/<number>

Never commit another author's jar: this repo is public, and most licences forbid it."""
import hashlib, json, os, re, sys, urllib.parse, urllib.request

root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(root, "tools"))
from showcase import jar_info

mods, lock_file = os.path.join(root, "minecraft", "mods"), os.path.join(root, "mods.lock.json")
AGENT = {"User-Agent": "Mozilla/5.0 (compatible; pack-setup)"}
with open(lock_file, encoding="utf-8") as f:
    old = {e["file"]: e for e in json.load(f)}
jars = {}
for f in sorted(os.listdir(mods)):
    if f.endswith(".jar"):
        with open(os.path.join(mods, f), "rb") as j:
            jars[f] = hashlib.sha1(j.read()).hexdigest()

lock = []
manual = "--manual" in sys.argv
if manual:
    sys.argv.remove("--manual")
for f, page in zip(sys.argv[1::2], sys.argv[2::2]):
    number = re.search(r"/files/(\d+)", page)
    if manual and f in jars and page.startswith("https://www.curseforge.com/"):
        name, text = jar_info(os.path.join(mods, f))
        lock.append({"file": f, "sha1": jars[f], "size": os.path.getsize(os.path.join(mods, f)), "manual": True, "page": page, "name": name or f[:-4], "text": text})
        continue
    if f not in jars or not number:
        sys.exit(f"need a jar in minecraft/mods and a page ending in /files/<number>: {f} {page}")
    n, size = int(number[1]), os.path.getsize(os.path.join(mods, f))
    url = f"https://mediafilez.forgecdn.net/files/{n // 1000}/{n % 1000}/{urllib.parse.quote(f)}"
    with urllib.request.urlopen(urllib.request.Request(url, method="HEAD", headers=AGENT), timeout=30) as r:
        if int(r.headers["Content-Length"]) != size:
            sys.exit(f"{f} is not the file on that page: the sizes differ")
    name, text = jar_info(os.path.join(mods, f))
    lock.append({"file": f, "sha1": jars[f], "size": size, "url": url, "page": page, "name": name or f[:-4], "text": text})

done = {e["file"] for e in lock}
req = urllib.request.Request("https://api.modrinth.com/v2/version_files", data=json.dumps({"hashes": list(jars.values()), "algorithm": "sha1"}).encode(),
                             headers={"Content-Type": "application/json", **AGENT})
with urllib.request.urlopen(req, timeout=60) as r:
    found = json.load(r)
for f, s in jars.items():
    if f in done:
        continue
    v = found.get(s)
    if v:
        fl = next(x for x in v["files"] if x["hashes"]["sha1"] == s)
        lock.append({"file": f, "sha1": s, "size": fl["size"], "url": fl["url"], "project": v["project_id"], "version": v["version_number"]})
    elif f in old and ("drop_mixins" in old[f] or old[f]["sha1"] == s):
        lock.append(old[f])  # from CurseForge, or changed after the download: keep what we know
    elif not (f.startswith("convergence-") or os.path.isdir(os.path.join(root, "convergence-src", f[:-4]))):
        print("not on Modrinth, NOT locked. Give its CurseForge page (see the top of this file):", f)
for f in sorted(old.keys() - {e["file"] for e in lock}):
    print("no longer in minecraft/mods, taken off the list:", f)
with open(lock_file, "w", encoding="utf-8", newline="\n") as f:
    json.dump(sorted(lock, key=lambda x: x["file"]), f, indent=1)
print(len(lock), "mods locked")
