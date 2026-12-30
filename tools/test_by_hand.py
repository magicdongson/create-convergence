#!/usr/bin/env python3
"""Tests the part of fetch_mods.py that helps with files only the player may download. Works in folders of its own, opens
no page and downloads nothing:  python3 tools/test_by_hand.py"""
import hashlib, importlib.util, json, os, shutil, subprocess, sys, tempfile, threading, time

here = os.path.dirname(os.path.abspath(__file__))
good, NAME, bad = b"PK-the right file" * 5000, "somemod-1.0.jar", 0


def check(what, ok, out=""):
    global bad
    print("ok  " if ok else "FAIL", what)
    if not ok:
        bad += 1
        print(out)


def pack(tmp, n):
    root = os.path.join(tmp, f"pack {n}")
    os.makedirs(os.path.join(root, "tools"))
    os.makedirs(os.path.join(root, "minecraft", "mods"))
    shutil.copy(os.path.join(here, "fetch_mods.py"), os.path.join(root, "tools"))
    json.dump([{"file": NAME, "sha1": hashlib.sha1(good).hexdigest(), "size": len(good), "manual": True, "page": "https://example.invalid/somemod", "name": "Some Mod"}],
              open(os.path.join(root, "mods.lock.json"), "w"))
    down = os.path.join(tmp, f"downloads {n}")
    os.makedirs(down)
    return root, down, os.path.join(root, "minecraft", "mods")


def run(root, down, *args, wait="0", **env):
    r = subprocess.run([sys.executable, os.path.join(root, "tools", "fetch_mods.py"), *args], capture_output=True, text=True,
                       env={**os.environ, "PACK_DOWNLOADS": down, "PACK_WAIT": wait, "PACK_NO_BROWSER": "1", "PYTHONIOENCODING": "utf-8", **env})
    return r.returncode, r.stdout + r.stderr


def put(folder, name, data):
    with open(os.path.join(folder, name), "wb") as f:
        f.write(data)


def same(mods):
    p = os.path.join(mods, NAME)
    return os.path.exists(p) and open(p, "rb").read() == good and os.listdir(mods) == [NAME]


with tempfile.TemporaryDirectory() as tmp:
    root, down, mods = pack(tmp, 1)
    code, out = run(root, down)
    check("nothing there: code 3, the page, the file and the folder are named", code == 3 and "https://example.invalid/somemod" in out and NAME in out and "does not start without" in out, out)
    check("nothing half done is left in the mods folder", os.listdir(mods) == [], os.listdir(mods))
    put(down, "somemod-2.0.jar", b"PK another version")
    code, out = run(root, down)
    check("another version: said so, not taken", code == 3 and "somemod-2.0.jar is not the right file" in out and os.listdir(mods) == [], out)
    put(down, NAME, good[:-1] + b"x")
    code, out = run(root, down)
    check("right name and size, wrong SHA-1: not taken", code == 3 and "not the right file" in out and os.listdir(mods) == [], out)
    put(down, "somemod-1.0 (1).jar", good)
    code, out = run(root, down)
    check("second try finds it as \"(1)\"", code == 0 and same(mods), out)
    check("the player's downloads are left alone", len(os.listdir(down)) == 3)
    code, out = run(root, down)
    check("third run: nothing to do, nothing asked", code == 0 and "***" not in out, out)

    root, down, mods = pack(tmp, 2)
    put(mods, "somemod renamed.jar", good)
    code, out = run(root, down)
    check("saved in the mods folder under another name: renamed, not doubled", code == 0 and same(mods), out)

    root, down, mods = pack(tmp, 3)

    def browser():  # writes in two halves, as a download does
        time.sleep(3)
        put(down, NAME, good[:40000])
        time.sleep(3)
        put(down, NAME, good)
    t = threading.Thread(target=browser)
    t.start()
    code, out = run(root, down, wait="40")
    t.join()
    check("saved while it waits, also a slow download", code == 0 and same(mods), out)

    root, down, mods = pack(tmp, 4)
    server = os.path.join(tmp, "server mods")
    os.makedirs(server)
    code, out = run(root, down, "--manual-into", server)
    check("server, file missing: code 3", code == 3 and server in out, out)
    file = os.path.join(tmp, "from an usb stick.jar")
    put(tmp, "from an usb stick.jar", good)
    code, out = run(root, down, "--manual-into", server, file)
    check("server, file given: in place, the player's own mods folder untouched", code == 0 and same(server) and os.listdir(mods) == [], out)
    code, out = run(root, down, "--manual-into", os.path.join(tmp, "no such folder"))
    check("server, wrong folder: code 1", code == 1, out)
    code, out = run(root, down, "--check")
    check("--check names the page", code == 1 and "by hand" in out, out)

    spec = importlib.util.spec_from_file_location("fetch_mods", os.path.join(here, "fetch_mods.py"))
    fm = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(fm)
    os.environ.pop("PACK_DOWNLOADS", None)
    home = os.path.join(tmp, "home")
    if sys.platform == "win32":
        os.makedirs(os.path.join(home, "Downloads"))
        os.environ["USERPROFILE"] = home
        check("Windows: the profile's downloads folder", os.path.join(home, "Downloads") in fm.download_folders(), fm.download_folders())
    else:
        os.makedirs(os.path.join(home, "Téléchargements"))
        os.makedirs(os.path.join(home, ".config"))
        os.environ["HOME"] = home
        os.environ.pop("XDG_CONFIG_HOME", None)
        with open(os.path.join(home, ".config", "user-dirs.dirs"), "w", encoding="utf-8") as f:
            f.write('XDG_DESKTOP_DIR="$HOME/Bureau"\nXDG_DOWNLOAD_DIR="$HOME/Téléchargements"\n')
        check("Linux: the desktop's own name for the folder", fm.download_folders() == [os.path.join(home, "Téléchargements")], fm.download_folders())
        os.environ.pop("PACK_NO_BROWSER", None)
        os.environ.pop("DISPLAY", None)
        os.environ.pop("WAYLAND_DISPLAY", None)
        check("Linux without a desktop: opens nothing", sys.platform == "darwin" or fm.open_page("https://example.invalid") is False)
print("all good" if not bad else f"{bad} wrong")
sys.exit(1 if bad else 0)
