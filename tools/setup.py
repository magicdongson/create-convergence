#!/usr/bin/env python3
"""Everything the pack needs after cloning or `git pull`, in one go: Prism's instance.cfg, the mods, the resource and
shader packs. Safe to run again: it only does what is missing. Run it with the game closed:  python3 tools/setup.py"""
import json, os, shutil, subprocess, sys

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

# options.txt in git is only a start for new installs. From here on the file is the player's: git leaves it alone when updating
if os.path.isdir(os.path.join(root, ".git")) and shutil.which("git"):
    subprocess.run(["git", "-C", root, "update-index", "--skip-worktree", "minecraft/options.txt"], stderr=subprocess.DEVNULL)

# settings a new player starts with; from then on the file is theirs. HDR starts switched off, because it needs an HDR screen (F9 in the game)
for name in os.listdir(os.path.join(root, "tools", "defaults")):
    to = os.path.join(root, "minecraft", "config", name)
    if not os.path.exists(to):
        shutil.copy(os.path.join(root, "tools", "defaults", name), to)

failed, by_hand = [], False
for name in ("fetch_mods.py", "build_packs.py"):  # in this order: the packs read textures from the mods
    print(f"\n== {name}", flush=True)
    code = subprocess.run([sys.executable, os.path.join(root, "tools", name)]).returncode
    if name == "fetch_mods.py" and code == 3:
        by_hand = True
    elif code:
        failed.append(name)
if by_hand and not failed:  # 3: all is done except what only the player may download
    with open(os.path.join(root, "mods.lock.json"), encoding="utf-8") as f:
        files = [e for e in json.load(f) if e.get("manual") and not os.path.exists(os.path.join(root, "minecraft", "mods", e["file"]))]
    print("\nAlmost ready. Still to download by you:", *(f"\n  {e['file']}  from  {e['page']}" for e in files))
    sys.exit(3)
print("\nNot finished: " + ", ".join(failed) + ". See the messages above, then run this again." if failed else "\nReady to play.")
sys.exit(1 if failed else 0)
