#!/usr/bin/env python3
"""Download the third-party mods listed in mods.lock.json into minecraft/mods, from their authors' pages on Modrinth and
CurseForge. Every file is checked (SHA-1); files already there are skipped. tools/setup.py runs this for you.
Run from the instance folder, with the game closed:  python3 tools/fetch_mods.py [--check]     (--check only reports)

Some authors allow no download outside CurseForge (entries with "manual"). This script never fetches those: it opens the
author's page, waits until the player has saved the file, finds it in their downloads folder, checks it and copies it in.
For a server, which has no browser:  python3 tools/fetch_mods.py --manual-into SERVER/mods [FILE or folder that has it]
PACK_DOWNLOADS=folder looks there instead, PACK_WAIT=seconds sets how long it waits, PACK_NO_BROWSER=1 opens nothing.
Ends with 0 when all is there, 3 when only such files are missing, 1 for anything else."""
import hashlib, io, json, os, re, shutil, subprocess, sys, time, urllib.parse, urllib.request, zipfile

root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
mods = os.path.join(root, "minecraft", "mods")
# mods that left the pack, with their SHA-1: taken out of the player's folder too
REMOVED = {"icys-better-horses-2.1.8-neo-1.21.1.jar": "5f99273b490a8e7f1626780819d72fcff5fef60e",
           "the_ravenous-3.0-neoforge-1.21.1.jar": "3435c7341f2b774940bada6cd50ff2a566358efe"}


def sha1(data):
    return hashlib.sha1(data).hexdigest()


def without_mixins(jar, drop):
    """The jar with some mixins switched off: `drop` is {mixin config in the jar: [names to take out]}."""
    out = io.BytesIO()
    with zipfile.ZipFile(io.BytesIO(jar)) as old, zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as new:
        for i in old.infolist():
            data = old.read(i)
            if i.filename in drop:
                conf = json.loads(data)
                for side in ("mixins", "client", "server"):
                    if side in conf:
                        conf[side] = [m for m in conf[side] if m not in drop[i.filename]]
                data = json.dumps(conf, indent="\t").encode()
            new.writestr(i, data)
    return out.getvalue()


def is_ready(path, e):
    if not os.path.exists(path):
        return False
    if "drop_mixins" not in e:
        with open(path, "rb") as f:
            return sha1(f.read()) == e["sha1"]
    try:  # changed on this PC, so its SHA-1 is not the author's: look at the change itself
        with zipfile.ZipFile(path) as z:
            return not any(m in names for conf, names in e["drop_mixins"].items()
                           for side in ("mixins", "client", "server") for m in json.loads(z.read(conf)).get(side, []))
    except (zipfile.BadZipFile, KeyError, ValueError):
        return False


def by_hand(e):
    """Where the author's own file sits if the player saved it in minecraft/mods under its own name."""
    return os.path.join(mods, urllib.parse.unquote(e["url"].rsplit("/", 1)[1]))


def fetch(e):
    if "drop_mixins" in e and os.path.exists(by_hand(e)):
        with open(by_hand(e), "rb") as f:
            data = f.read()
        if sha1(data) == e["sha1"]:
            return without_mixins(data, e["drop_mixins"])
    req = urllib.request.Request(e["url"], headers={"User-Agent": "Mozilla/5.0 (compatible; pack-setup)"})
    with urllib.request.urlopen(req, timeout=60) as r:
        data = r.read()
    if sha1(data) != e["sha1"]:
        raise ValueError("this is not the expected file (SHA-1 differs)")
    return without_mixins(data, e["drop_mixins"]) if "drop_mixins" in e else data


def download_folders(more=()):
    """Where a browser on this PC saves files."""
    home, found = os.path.expanduser("~"), list(more)
    if os.environ.get("PACK_DOWNLOADS"):
        return [*more, os.environ["PACK_DOWNLOADS"]]
    if sys.platform == "win32":
        import winreg
        try:  # it can be moved, to another drive say
            with winreg.OpenKey(winreg.HKEY_CURRENT_USER, r"Software\Microsoft\Windows\CurrentVersion\Explorer\User Shell Folders") as k:
                found.append(os.path.expandvars(winreg.QueryValueEx(k, "{374DE290-123F-4565-9164-39C4925E467B}")[0]))
        except OSError:
            pass
    else:
        try:  # its name depends on the language of the desktop
            with open(os.path.join(os.environ.get("XDG_CONFIG_HOME") or os.path.join(home, ".config"), "user-dirs.dirs"), encoding="utf-8") as f:
                m = re.search(r'^XDG_DOWNLOAD_DIR="(.+)"', f.read(), re.M)
            if m:
                found.append(m[1].replace("$HOME", home))
        except (OSError, ValueError):
            pass
    found.append(os.path.join(home, "Downloads"))
    return list(dict.fromkeys(os.path.normpath(p) for p in found if p and os.path.exists(p)))


def look_for(e, places):
    """(the file, None), or (None, a file that looks like another version). The name does not matter: "name (1).jar" is fine."""
    other, word = None, e["file"].split("-")[0].lower()
    for place in places:
        try:
            files = [place] if os.path.isfile(place) else [os.path.join(place, n) for n in os.listdir(place) if n.lower().endswith(".jar")]
        except OSError:
            continue
        for p in files:
            try:
                if os.path.getsize(p) == e["size"]:
                    with open(p, "rb") as f:
                        if sha1(f.read()) == e["sha1"]:
                            return p, None
                if os.path.basename(p).lower().startswith(word):
                    other = p
            except OSError:  # still being written
                pass
    return None, other


def open_page(url):
    if os.environ.get("PACK_NO_BROWSER"):
        return False
    try:
        if sys.platform == "win32":
            os.startfile(url)
            return True
        tool = "open" if sys.platform == "darwin" else "xdg-open"
        if not shutil.which(tool) or (tool == "xdg-open" and not (os.environ.get("DISPLAY") or os.environ.get("WAYLAND_DISPLAY"))):
            return False
        subprocess.Popen([tool, url], stdin=subprocess.DEVNULL, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, start_new_session=True)
        return True
    except OSError:
        return False


def get_by_hand(e, into, more=()):
    """Help the player with a file only they may download. True when it is in place."""
    target, places = os.path.join(into, e["file"]), [into, *download_folders(more)]
    name = e.get("name", e["file"])
    found, other = look_for(e, places)
    if not found:
        wait = int(os.environ.get("PACK_WAIT") or (900 if sys.stdout.isatty() else 0))
        print(f"\n*** {name}: please download this one yourself ***\n"
              f"Its author allows downloads only on CurseForge, so this script may not get it for you.\n"
              f"  1. {'Your browser opens' if wait and open_page(e['page']) else 'Open'} this page:  {e['page']}\n"
              f"  2. Download the file  {e['file']}\n"
              f"  3. Leave it in your downloads folder. Nothing else to do: it is found there and put in its place.\n"
              f"Looking in: {', '.join(places[1:]) or 'no downloads folder found'}", flush=True)
        told, end = None, time.monotonic() + wait
        if wait:
            print(f"Waiting for the file, up to {max(1, wait // 60)} minutes (Ctrl+C stops) ...", flush=True)
        try:
            while True:
                if other and other != told:
                    told = other
                    print(f"  {os.path.basename(other)} is not the right file: another version, or not complete. The pack needs {e['file']}", flush=True)
                if time.monotonic() >= end:
                    return False
                time.sleep(min(2, max(0, end - time.monotonic())))
                found, other = look_for(e, places)
                if found:
                    break
        except KeyboardInterrupt:
            print()
            return False
    if os.path.normcase(os.path.abspath(found)) != os.path.normcase(os.path.abspath(target)):
        shutil.copyfile(found, target + ".tmp")
        with open(target + ".tmp", "rb") as f:
            same = sha1(f.read()) == e["sha1"]
        if not same:
            os.remove(target + ".tmp")
            print(f"  {found} changed while it was copied. Run this again.", file=sys.stderr)
            return False
        os.replace(target + ".tmp", target)
        if os.path.normcase(os.path.dirname(os.path.abspath(found))) == os.path.normcase(os.path.abspath(into)):
            os.remove(found)  # it was in the mods folder under another name: the game must not load the mod twice
    print(f"{name}: found, checked and put in place")
    return True


def not_there(bad, into, again):
    print("\nThe pack does not start without:")
    for e in bad:
        print(f"  {e['file']}\n    from {e['page']}\n    Save it in your downloads folder and {again}, or put it into {into} yourself.")


def manual_into(lock):
    """The server's side: only the files that have to be fetched by hand, into any mods folder."""
    args = sys.argv[sys.argv.index("--manual-into") + 1:]
    if not args or not os.path.isdir(args[0]):
        print("Give the server's mods folder:  python3 tools/fetch_mods.py --manual-into SERVER/mods [FILE]", file=sys.stderr)
        return 1
    bad = [e for e in lock if e.get("manual") and not is_ready(os.path.join(args[0], e["file"]), e) and not get_by_hand(e, args[0], args[1:])]
    if bad:
        not_there(bad, args[0], "run this again")
        return 3
    print("all files that have to be downloaded by hand are in", args[0])
    return 0


def main():
    with open(os.path.join(root, "mods.lock.json"), encoding="utf-8") as f:
        lock = json.load(f)
    if "--manual-into" in sys.argv:
        return manual_into(lock)
    os.makedirs(mods, exist_ok=True)
    todo = [e for e in lock if not is_ready(os.path.join(mods, e["file"]), e)]
    if "--check" in sys.argv:
        for e in todo:
            print("missing or different:", e["file"], "(download it by hand: " + e["page"] + ")" if e.get("manual") else "")
        print(f"{len(lock) - len(todo)} of {len(lock)} mods ready")
        return 1 if todo else 0
    for name, known in REMOVED.items():
        p = os.path.join(mods, name)
        if os.path.exists(p):
            with open(p, "rb") as f:
                same = sha1(f.read()) == known
            if same:
                os.remove(p)
                print("removed", name, "(no longer in the pack)")
    bad = []
    for e in todo:
        if e.get("manual"):
            continue
        print("downloading", e["file"], flush=True)
        p = os.path.join(mods, e["file"])
        try:
            data = fetch(e)
            with open(p + ".tmp", "wb") as f:
                f.write(data)
            os.replace(p + ".tmp", p)
            if "drop_mixins" in e and os.path.exists(by_hand(e)):
                os.remove(by_hand(e))  # the game must not load the mod twice
        except (OSError, ValueError) as err:
            print("  failed:", err, file=sys.stderr)
            bad.append(e)
    # last, because the player may have to wait for the others anyway
    by_player = [e for e in todo if e.get("manual") and not get_by_hand(e, mods)]
    if by_player:
        not_there(by_player, mods, "run the same command again")
    if bad:
        print(f"\n{len(bad)} mods missing. Run this again, or download them by hand into minecraft/mods:")
        for e in bad:
            print(f"  {e['file']}\n    {e.get('page') or e['url']}" + ("\n    then run this again: the pack needs a changed copy" if "drop_mixins" in e else ""))
        return 1
    if by_player:
        return 3
    print(f"all {len(lock)} mods ready")
    return 0


if __name__ == "__main__":
    sys.exit(main())
