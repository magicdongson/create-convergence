#!/usr/bin/env python3
"""Download the third-party mods listed in mods.lock.json into minecraft/mods, from their authors' pages on Modrinth and
CurseForge. Every file is checked (SHA-1); files already there are skipped. tools/setup.py runs this for you.
Run from the instance folder, with the game closed:  python3 tools/fetch_mods.py [--check]     (--check only reports)"""
import hashlib, io, json, os, sys, urllib.parse, urllib.request, zipfile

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


def main():
    with open(os.path.join(root, "mods.lock.json"), encoding="utf-8") as f:
        lock = json.load(f)
    os.makedirs(mods, exist_ok=True)
    todo = [e for e in lock if not is_ready(os.path.join(mods, e["file"]), e)]
    if "--check" in sys.argv:
        for e in todo:
            print("missing or different:", e["file"])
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
    if bad:
        print(f"\n{len(bad)} mods missing. Run this again, or download them by hand into minecraft/mods:")
        for e in bad:
            print(f"  {e['file']}\n    {e.get('page') or e['url']}" + ("\n    then run this again: the pack needs a changed copy" if "drop_mixins" in e else ""))
        return 1
    print(f"all {len(lock)} mods ready")
    return 0


if __name__ == "__main__":
    sys.exit(main())
