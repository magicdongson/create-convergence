#!/usr/bin/env python3
"""Regenerate mods.lock.json from the jars in minecraft/mods (Modrinth hash lookup). Jars not found on Modrinth are
printed: commit those directly and add a '!minecraft/mods/<file>' line to .gitignore.
Run after adding/updating mods:  python3 tools/lock_mods.py"""
import hashlib, json, os, urllib.request
root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
mods = os.path.join(root, "minecraft", "mods")
h = {hashlib.sha1(open(os.path.join(mods, f), "rb").read()).hexdigest(): f for f in sorted(os.listdir(mods)) if f.endswith(".jar")}
req = urllib.request.Request("https://api.modrinth.com/v2/version_files", data=json.dumps({"hashes": list(h), "algorithm": "sha1"}).encode(),
                             headers={"Content-Type": "application/json", "User-Agent": "convergence-pack-lock"})
res = json.load(urllib.request.urlopen(req))
lock = []
for s, f in h.items():
    v = res.get(s)
    if not v:
        print("not on Modrinth (commit it):", f); continue
    fl = next(x for x in v["files"] if x["hashes"]["sha1"] == s)
    lock.append({"file": f, "sha1": s, "size": fl["size"], "url": fl["url"], "project": v["project_id"], "version": v["version_number"]})
json.dump(sorted(lock, key=lambda x: x["file"]), open(os.path.join(root, "mods.lock.json"), "w", encoding="utf-8", newline="\n"), indent=1)
print(len(lock), "mods locked")
