#!/usr/bin/env python3
"""Patch the Eclipse shader pack so modded snow/ice/moss slabs and modded leaves get the same SSS ids as their vanilla
counterparts. Reads the original zip, writes "<name>-convergence.zip" (and a copy of its .zip.txt option file) next to it;
the original is never touched. New ids are PREFIXED to the matching `block.N=` line (always safe, even with `\\` continuations
or `#define` macros).
Usage: patch_shader_ids.py [shaderpacks dir] [mods dir]   (defaults relative to this file: ../../minecraft/...)
Then set  shaderPack=<name>-convergence.zip  in minecraft/config/iris.properties (back it up first)."""
import glob, os, re, shutil, sys, zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
MC = os.path.normpath(os.path.join(HERE, "..", "..", "minecraft"))
SP = sys.argv[1] if len(sys.argv) > 1 else os.path.join(MC, "shaderpacks")
MODS = sys.argv[2] if len(sys.argv) > 2 else os.path.join(MC, "mods")
SRC = next(p for p in sorted(glob.glob(os.path.join(SP, "Eclipse*.zip"))) if "-convergence" not in p)
DST = SRC[:-4] + "-convergence.zip"

# block.N -> what it means in Eclipse's block.properties (see its section comments)
EXTRA = {
    79: ["terrain_slabs:packed_ice_slab", "terrain_slabs:blue_ice_slab"],          # strong sss (packed_ice, blue_ice)
    82: ["terrain_slabs:snow_slab", "terrain_slabs:snow_on_top", "terrain_slabs:moss_slab"],  # weak sss (snow_block, moss_block)
    336: ["terrain_slabs:ice_slab"],                                                # ice / frosted_ice
}
LEAVES = 56                                                                         # leaves (waving + sss)
LEAF_RE = re.compile(r"^assets/([^/]+)/blockstates/([^/]+_leaves)\.json$")
SKIP_NS = {"minecraft", "convergence"}


def modded_leaves():
    out = set()
    for j in sorted(glob.glob(os.path.join(MODS, "*.jar"))):
        try:
            for n in zipfile.ZipFile(j).namelist():
                m = LEAF_RE.match(n)
                if m and m[1] not in SKIP_NS:
                    out.add(f"{m[1]}:{m[2]}")
        except Exception:
            pass
    return out


def main():
    zin = zipfile.ZipFile(SRC)
    name = next(n for n in zin.namelist() if n.endswith("shaders/block.properties"))
    text = zin.read(name).decode("utf-8")
    present = set(re.findall(r"[^\s\\]+", text))
    extra = {k: list(v) for k, v in EXTRA.items()}
    extra[LEAVES] = sorted(modded_leaves())
    lines = text.split("\n")
    added = {}
    for i, l in enumerate(lines):
        m = re.match(r"^block\.(\d+)=", l)
        if m and int(m[1]) in extra:
            n = int(m[1])
            new = [b for b in extra[n] if b not in present]
            if new:
                lines[i] = f"block.{n}=" + " ".join(new) + " " + l[m.end():]
                added[n] = new
    missing = set(extra) - {int(re.match(r"^block\.(\d+)=", l)[1]) for l in lines if re.match(r"^block\.(\d+)=", l)}
    if missing:
        sys.exit(f"block ids not found in {name}: {sorted(missing)}")
    tmp = DST + ".tmp"
    with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as zout:
        for it in zin.infolist():
            data = "\n".join(lines).encode("utf-8") if it.filename == name else zin.read(it.filename)
            zout.writestr(it, data)
    os.replace(tmp, DST)
    if os.path.exists(SRC + ".txt") and not os.path.exists(DST + ".txt"):
        shutil.copy(SRC + ".txt", DST + ".txt")
    for n, v in sorted(added.items()):
        print(f"block.{n}: +{len(v)} ids" + (f" ({', '.join(v[:6])}{' ...' if len(v) > 6 else ''})" if len(v) else ""))
    print("wrote", DST)


main()
