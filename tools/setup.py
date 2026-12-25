#!/usr/bin/env python3
"""Everything the pack needs after cloning or `git pull`, in one go: Prism's instance.cfg, the mods, the resource and
shader packs. Safe to run again: it only does what is missing. Run it with the game closed:  python3 tools/setup.py"""
import os, shutil, subprocess, sys

root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
cfg = os.path.join(root, "instance.cfg")
if not os.path.exists(cfg):
    shutil.copy(os.path.join(root, "instance.portable.cfg"), cfg)
    print("made instance.cfg")

# the pack's icon in Prism: into the launcher's icon folder, and chosen unless the player has picked another one
KEY = "create_convergence"
icons = os.path.join(os.path.dirname(os.path.dirname(root)), "icons")
if os.path.basename(os.path.dirname(root)) == "instances" and os.path.exists(os.path.join(os.path.dirname(icons), "prismlauncher.cfg")):
    os.makedirs(icons, exist_ok=True)
    shutil.copy(os.path.join(root, "tools", "icons", KEY + ".png"), icons)
    text = open(cfg, encoding="utf-8").read()
    if "\niconKey=default\n" in text:
        open(cfg, "w", encoding="utf-8", newline="\n").write(text.replace("\niconKey=default\n", f"\niconKey={KEY}\n"))
        print("chose the pack's icon in Prism")
failed = []
for name in ("fetch_mods.py", "build_packs.py"):  # in this order: the packs read textures from the mods
    print(f"\n== {name}", flush=True)
    if subprocess.run([sys.executable, os.path.join(root, "tools", name)]).returncode:
        failed.append(name)
print("\nNot finished: " + ", ".join(failed) + ". See the messages above, then run this again." if failed else "\nReady to play.")
sys.exit(1 if failed else 0)
