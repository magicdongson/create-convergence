#!/usr/bin/env python3
"""Download the third-party mods listed in mods.lock.json into minecraft/mods (sha1-verified, skips ones present).
Run from the instance folder:  python3 tools/fetch_mods.py"""
import hashlib, json, os, sys, urllib.request
root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
mods = os.path.join(root, "minecraft", "mods")
os.makedirs(mods, exist_ok=True)
lock = json.load(open(os.path.join(root, "mods.lock.json"), encoding="utf-8"))
bad = 0
for e in lock:
    p = os.path.join(mods, e["file"])
    if os.path.exists(p) and hashlib.sha1(open(p, "rb").read()).hexdigest() == e["sha1"]:
        continue
    print("downloading", e["file"])
    data = urllib.request.urlopen(urllib.request.Request(e["url"], headers={"User-Agent": "convergence-pack-fetch"})).read()
    if hashlib.sha1(data).hexdigest() != e["sha1"]:
        print("  SHA1 MISMATCH, skipped", file=sys.stderr); bad += 1; continue
    open(p + ".tmp", "wb").write(data); os.replace(p + ".tmp", p)
print("done" if not bad else f"{bad} failed")
