#!/usr/bin/env python3
"""Everything the pack needs after cloning or `git pull`, in one go: Prism's instance.cfg, the mods, the resource and
shader packs. Safe to run again: it only does what is missing. Run it with the game closed:  python3 tools/setup.py"""
import os, shutil, subprocess, sys

root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
cfg = os.path.join(root, "instance.cfg")
if not os.path.exists(cfg):
    shutil.copy(os.path.join(root, "instance.portable.cfg"), cfg)
    print("made instance.cfg")
failed = []
for name in ("fetch_mods.py", "build_packs.py"):  # in this order: the packs read textures from the mods
    print(f"\n== {name}", flush=True)
    if subprocess.run([sys.executable, os.path.join(root, "tools", name)]).returncode:
        failed.append(name)
print("\nNot finished: " + ", ".join(failed) + ". See the messages above, then run this again." if failed else "\nReady to play.")
sys.exit(1 if failed else 0)
