#!/usr/bin/env python3
"""Patch the Eclipse shader pack so modded snow/ice/moss slabs and modded leaves get the same SSS ids as their vanilla
counterparts. Reads the original zip, writes "Eclipse Convergence.zip" (and a copy of its .zip.txt option file) next to it;
the original is never touched. New ids are PREFIXED to the matching `block.N=` line (always safe, even with `\\` continuations
or `#define` macros). Modded plants, moss, ice, crystals and ores get ids too, see GROUPS and ore().

Usage: patch_shader_ids.py [shaderpacks dir] [mods dir]   (defaults relative to this file: ../../minecraft/...)
The finished pack also holds edits made by hand (the solar eclipse, solid particles). So when "Eclipse Convergence.zip" is there
already, only its block ids are made anew and every other file stays as it is. --all makes everything from the original and
LOSES those edits.
Then set  shaderPack=Eclipse Convergence.zip  in minecraft/config/iris.properties (back it up first)."""
import collections, glob, io, os, re, shutil, sys, zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
MC = os.path.normpath(os.path.join(HERE, "..", "..", "minecraft"))
ARGS = [a for a in sys.argv[1:] if not a.startswith("--")] if __name__ == "__main__" else []
SP = ARGS[0] if ARGS else os.path.join(MC, "shaderpacks")
MODS = ARGS[1] if len(ARGS) > 1 else os.environ.get("PACK_MODS") or os.path.join(MC, "mods")
SRC = os.path.join(SP, "Eclipse Original.zip")
DST = os.path.join(SP, "Eclipse Convergence.zip")

# block.N -> what it means in Eclipse's block.properties (see its section comments)
EXTRA = {
    79: ["terrain_slabs:packed_ice_slab", "terrain_slabs:blue_ice_slab"],          # strong sss (packed_ice, blue_ice)
    82: ["terrain_slabs:snow_slab", "terrain_slabs:snow_on_top", "terrain_slabs:moss_slab"],  # weak sss (snow_block, moss_block)
    336: ["terrain_slabs:ice_slab", "betterend:emerald_ice", "oreganized:grooved_ice"],                                                # ice / frosted_ice
}
# ids of our own: dimensions/all_translucent.* in Eclipse Convergence knows them (BLOCK_PUDDLE, BLOCK_PUDDLE_ICE in lib/blocks.glsl)
OWN = {9: ["aeronauticswinds:puddle:frozen=false"], 10: ["aeronauticswinds:puddle:frozen=true"]}
SKIP_NS = {"minecraft", "convergence", "byg", "biomeswevegone"}
# what light passes through, by name: (group, id, names). visual_audit.py uses the same table.
GROUPS = [("leaves", 56, r"(leaves|leaf_pile|foliage)$"),
          ("saplings", 15, r"(sapling|seedling)$"),
          ("plants", 54, r"(flower|grass|fern|bush|crop|plant|roots|sprouts|reeds?|cattail|clover|bloom|petals|lily|tulip|orchid|lavender|berries|vines?|moss_carpet|lichen|thistle|mushroom|fungus|shroom|kelp|seagrass|anemone|coral|wheat|tomatoes|cabbages|onions)$"),
          ("snow, moss, wool, melon, mushroom blocks", 82, r"(snow_block|snow_slab|moss_block|moss|wool|(?<!stone_)melon|pumpkin|hay_block|bale|mushroom_block|shroom_block|cap|wart_block|honeycomb_block|sail|cushion|petal_block|cobweb)$"),
          ("ice", 79, r"(^|[_:])ice$"),
          ("crystals", 82, r"(crystal|cluster|amethyst|crystal_block|geode|shard_block|amber_block|budding_\w+)$"),
          ("sand", 84, r":(?!soul_|quick)(\w+_)?sand$"),
          ("wax, jelly, flesh", 82, r"(wax_block|slime_block|jelly|flesh_block|tallow_block|cheese_block|cheesecake|cake)$")]
NOT = re.compile(r"(stone|plank|brick|_log|_wood|_ore$|_pot$|potted_|stem|stairs|_wall$|fence|glass|door|sign|button|pressure|lamp|lantern|_bookshelf|grindstone|table|crate|stuffed_|ladder|gate|chest|chair|stool|barrel|taburet|umbrella_tree_cluster|altar)")
ORE = re.compile(r"(^|_)ore(_|$)|^bostro(xore|kestone)$")
# plants stand on one block and sway as a whole (54). These hang, float, are stiff or grow in columns: light, but no movement (81)
STIFF = re.compile(r"vine|coral|lily|lotus|chorus|mushroom|shroom|fungus|anemone|kelp|_plant$|lichen|pillar|petal_block|jelly|stalk|wall|ceiling|eye_")
STAND = re.compile(r"(cross|crop|flower|grass)", re.I)


HDR = "#if defined HDR_MOD_INSTALLED && defined HDR_ENABLED"
HDR_EDITS = {  # file: [(line in Eclipse, what it becomes)]; {H} is the condition, the #else branch is always Eclipse's own line
    "composite6.fsh": [  # the picture after tone mapping needs room above 1.0
        ("const int colortex7Format = RGBA8;\t\t\t\t\t// Final output, transparencies id (gbuffer->composite4)\n", ""),
        ("#ifdef SCREENSHOT_MODE\n\t/*", "{H}\n\t/*\n\tconst int colortex7Format = RGBA16F;\n\t*/\n#else\n\t/*\n\tconst int colortex7Format = RGBA8;\n\t*/\n#endif\n\n#ifdef SCREENSHOT_MODE\n\t/*")],
    "composite11.fsh": [
        ("\tfloat VL_abs = texture(colortex7, texcoord*RENDER_SCALE).r;", "\tfloat VL_abs = texture(colortex7, texcoord*RENDER_SCALE).r;\n\t{H}\n\t\tVL_abs = isnan(VL_abs) ? 0.0 : clamp(VL_abs, 0.0, 1.0); // an 8 bit buffer did this by itself\n\t#endif"),
        ("\t\tcol = LinearTosRGB(TONEMAP(col));", "\t\t{H}\n\t\t\tcol = cvEncode(cvExpand(col, TONEMAP(col), dot(TONEMAP(vec3(0.18)), vec3(0.2126, 0.7152, 0.0722))));\n\t\t#else\n\t\tcol = LinearTosRGB(TONEMAP(col));\n\t\t#endif"),
        ("\tgl_FragData[0].rgb = clamp(int8Dither(col,texcoord),0.0,1.0);", "\t{H}\n\t\tgl_FragData[0].rgb = max(col, vec3(0.0));\n\t#else\n\tgl_FragData[0].rgb = clamp(int8Dither(col,texcoord),0.0,1.0);\n\t#endif")],
    "composite12.fsh": [
        ("  float contrast = 1.0 - luma(std)/5.0;", "  float contrast = max(1.0 - luma(std)/5.0, 0.0);"),
        ("\treturn saturate(graded_shadows * shadows_amount + graded_mids * mids_amount + graded_highlights * highlights_amount);",
         "\t{H}\n\t\treturn max(graded_shadows * shadows_amount + graded_mids * mids_amount + graded_highlights * highlights_amount, vec3(0.0));\n\t#else\n\treturn saturate(graded_shadows * shadows_amount + graded_mids * mids_amount + graded_highlights * highlights_amount);\n\t#endif"),
        ("\tgl_FragData[0] = vec4(clamp(int8Dither(color, texcoord),0.0,1.0), 0.0);", "\t{H}\n\t\tgl_FragData[0] = vec4(clamp(color, vec3(0.0), cvEncode(vec3(cvPeak()))), 0.0);\n\t#else\n\tgl_FragData[0] = vec4(clamp(int8Dither(color, texcoord),0.0,1.0), 0.0);\n\t#endif")],
    "final.fsh": [
        ("  gl_FragColor.rgb = COLOR;\n", "  {H}\n    // the mod scales everything by the UI brightness afterwards\n    COLOR = cvEncode(cvDecode(COLOR) * HdrGamePaperWhiteBrightness / max(HdrUIBrightness, 1.0));\n  #endif\n\n  gl_FragColor.rgb = COLOR;\n")],
}


def hdr(path, src):
    """Real HDR output with rrtt217's HDR Mod (tools/eclipse_hdr.glsl). Without the mod nothing changes."""
    base = os.path.basename(path)
    if "/dimensions/" not in path or base not in HDR_EDITS:
        return src
    crlf = "\r\n" in src
    src = src.replace("\r\n", "\n")
    for old, new in HDR_EDITS[base]:
        assert src.count(old) == 1, f"HDR: line not found once in {base}: {old[:70]!r}"
        src = src.replace(old, new.replace("{H}", HDR))
    if base != "composite6.fsh":
        inc = '#include "/lib/color_transforms.glsl"\n'
        assert src.count(inc) == 1, base
        src = src.replace(inc, inc + open(os.path.join(HERE, "eclipse_hdr.glsl"), encoding="utf-8").read())
    return src.replace("\n", "\r\n") if crlf else src


def ore(name):
    """The glow that vanilla's ores have (id 502). Chert is so yellow and bright that the rock itself would glow, not the ore."""
    return bool(ORE.search(name)) and not name.startswith("chert_")


def mod_files():
    """{path: bytes} of the mods' blockstates and block models."""
    out = {}

    def walk(z):
        for n in z.namelist():
            if re.match(r"assets/[^/]+/(blockstates/|models/block/).+\.json$", n):
                out.setdefault(n, z.read(n))
            elif n.endswith(".jar") and "META-INF/jarjar" in n:
                walk(zipfile.ZipFile(io.BytesIO(z.read(n))))
    for j in sorted(glob.glob(os.path.join(glob.escape(MODS), "*.jar"))):
        try:
            walk(zipfile.ZipFile(j))
        except zipfile.BadZipFile:
            pass
    return out


def stands(files, ns, name):
    """Is it drawn as a plant (crossed planes)? Read from its models."""
    try:
        text = files[f"assets/{ns}/blockstates/{name}.json"].decode("utf-8", "replace")
    except KeyError:
        return False
    for m in re.findall(r'"model"\s*:\s*"([^"]+)"', text)[:4]:
        for _ in range(6):
            mns, _, path = m.rpartition(":")
            if STAND.search(path.rsplit("/", 1)[-1]) and mns in ("", "minecraft"):
                return True
            b = files.get(f"assets/{mns or 'minecraft'}/models/{path}.json")
            par = b and re.search(r'"parent"\s*:\s*"([^"]+)"', b.decode("utf-8", "replace"))
            if not par:
                break
            m = par[1]
    return False


def modded(files, taken):
    """{id: [blocks]} for every modded block that needs one and has none."""
    out = collections.defaultdict(list)
    for n in sorted(files):
        m = re.match(r"assets/([^/]+)/blockstates/([^/]+)\.json$", n)
        if not m or m[1] in SKIP_NS or f"{m[1]}:{m[2]}" in taken:
            continue
        ns, name = m.groups()
        block = f"{ns}:{name}"
        if ore(name):
            out[502].append(block)
            continue
        i = next((i for _, i, rx in GROUPS if re.search(rx, block)), None)
        if i is None or NOT.search(name):
            continue
        if i == 54:
            text = files[n].decode("utf-8", "replace")
            if "half=lower" in text and "half=upper" in text and not STIFF.search(name):   # two blocks high: they bend together
                out[13].append(block + ":half=lower")
                out[14].append(block + ":half=upper")
                continue
            if STIFF.search(name) or not stands(files, ns, name):
                i = 81
        out[i].append(block)
    return out


SSS_IDS = (79, 80, 81, 82, 84, 336)          # full blocks that light passes through, see EXTRA
PLANT_IDS = (12, 15, 54, 80, 81, 87)


def terrain_slabs(files, ids):
    """{id: [blocks]}: every slab of Terrain Slabs looks like the full block it stands beside, so it gets that block's id. The
    full block is what the double slab shows. The plants that stand on a slab (short_grass_on_top) get the id of the plant."""
    out = collections.defaultdict(list)
    for n in sorted(files):
        m = re.match(r"assets/terrain_slabs/blockstates/([^/]+)\.json$", n)
        if not m or f"terrain_slabs:{m[1]}" in ids:
            continue
        if m[1].endswith("_on_top"):
            full, good = m[1][:-7], PLANT_IDS
        else:
            d = re.search(r'"type=double[^"]*"\s*:\s*[\[{][^}]*?"model"\s*:\s*"minecraft:block/([^"]+)"', files[n].decode("utf-8", "replace"))
            full, good = d and d[1], SSS_IDS
        for i in ids.get(f"minecraft:{full}", ()):
            if i in good:
                out[i].append(f"terrain_slabs:{m[1]}")
                break
    return out


def tidy(text):
    """Without the comment lines inside a list that goes on with a backslash. Iris turns such a comment into an empty line, which
    ends the list: every block after it lost its id (29 leaves of Nature's Spirit)."""
    out, going = [], False
    for l in text.split("\n"):
        if going and re.match(r"\s*#(?!\s*(if|ifdef|ifndef|elif|else|endif|define|undef)\b)", l):
            continue
        out.append(l)
        going = l.rstrip("\r").rstrip().endswith("\\")
    return "\n".join(out)


def ids_of(text):
    """{block: ids} as the game reads the lists (state conditions cut off)."""
    out, key = collections.defaultdict(set), None
    for l in text.split("\n"):
        l = l.rstrip()
        m = re.match(r"block\.(\d+)\s*=(.*)", l)
        if m:
            key, l = int(m[1]), m[2]
        if key is not None:
            for w in l.rstrip("\\").split():
                w = w.split(":")
                out[":".join(w[:2]) if len(w) > 1 and "=" not in w[1] else "minecraft:" + w[0]].add(key)
        if not l.endswith("\\"):
            key = None
    return out


def main():
    everything = "--all" in sys.argv or not os.path.exists(DST)
    zin = zipfile.ZipFile(SRC)
    name = next(n for n in zin.namelist() if n.endswith("shaders/block.properties"))
    text = tidy(zin.read(name).decode("utf-8"))
    # a snowy grass slab is what a snowy grass block is: snow on top, dirt below
    assert text.count("terrain_slabs:grass_slab ") == 1 and len(re.findall(r"^block\.90=", text, re.M)) == 1, "grass slab not found"
    text = text.replace("terrain_slabs:grass_slab ", "terrain_slabs:grass_slab:snowy=false ").replace("block.90=", "block.90=terrain_slabs:grass_slab:snowy=true ")
    extra = {k: list(v) for k, v in EXTRA.items()}
    present = set(re.findall(r"[^\s\\]+", text))
    files, ids = mod_files(), ids_of(text)
    named = {b: {k} for k, v in EXTRA.items() for b in v}
    slabs = terrain_slabs(files, {**ids, **named})
    for k, v in [*slabs.items(), *modded(files, set(ids) | set(named) | {b for v in slabs.values() for b in v}).items()]:
        extra[k] = extra.get(k, []) + v
    assert not re.search(r"^block\.(%s)=" % "|".join(map(str, OWN)), text, re.M), "one of our own block ids is in use in this Eclipse"
    lines = text.rstrip("\n").split("\n") + ["", "    ## Convergence"] + [f"block.{k}=" + " ".join(v) for k, v in OWN.items()] + [""]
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
    # Emissive ores: Eclipse lights every bright pixel with >5-15% saturation, so pale stone, snow overlays and
    # Ashen's faintly tinted greys glow along with the ore. Require real colour (>=20-35% saturation) for ore glow.
    ORE_GATE = "smoothstep(0.20, 0.35, RgbToHsv(%s).y)"
    patches = {}
    for it in zin.infolist():
        f = it.filename
        if not f.endswith((".glsl", ".fsh", ".vsh", ".gsh")):
            continue
        src = zin.read(f).decode("utf-8", "replace")
        new = src
        new = new.replace("EMISSIVE *= getEmission(Albedo.rgb);", "EMISSIVE *= getEmission(Albedo.rgb) * (data_in.blockID == 502 ? " + ORE_GATE % "Albedo.rgb" + " : 1.0);")
        new = new.replace("SpecularTex.a *= getEmission(Albedo.rgb);", "SpecularTex.a *= getEmission(Albedo.rgb) * " + ORE_GATE % "Albedo.rgb" + ";")
        new = new.replace("EMISSIVE *= getPhotonicsEmission(albedo);\n\t\t\t\tEMISSIVE = clamp", "EMISSIVE *= getPhotonicsEmission(albedo) * " + ORE_GATE % "albedo" + ";\n\t\t\t\tEMISSIVE = clamp")
        # Translucent particles (Create Atmospherics sea foam, ripples) get 2.5x sky ambient under Iris, so pure-white
        # foam blooms like a light at night against dark water. Light them like terrain instead.
        if f.endswith("dimensions/all_particles.fsh"):
            new = new.replace("\t\t\t\tAmbientLightColor *= 2.5;", "\t\t\t\tAmbientLightColor *= 2.5;\n\t\t\t\t#ifdef PARTICLES_TRANSLUCENT\n\t\t\t\t\tAmbientLightColor *= 0.3; Direct_lighting *= 0.6;\n\t\t\t\t#endif", 1)
            assert new.count("PARTICLES_TRANSLUCENT\n\t\t\t\t\tAmbient") == 1, "particle ambient line not found"
        # Create Atmospherics paints foam, wakes and murk onto the water after this program has lit it, in a fixed light. That
        # is far too bright on this pack's scale, most of all at night. Hand it the light that fell on the water: shaderfixes
        # (AtmosphericsFoamLightMixin) looks for this name and lights the foam with it.
        if f.endswith("dimensions/all_translucent.fsh"):
            new = new.replace("\nvoid main() {", "\nvec3 convergence_packLight = vec3(0.0);\n\nvoid main() {", 1)
            lit = "\tvec3 FinalColor = (Indirect_lighting + Direct_lighting) * Albedo;"
            assert new.count(lit) == 1 and "vec3 convergence_packLight" in new, "water light line not found"
            new = new.replace(lit, "\tconvergence_packLight = (Indirect_lighting + Direct_lighting) * 0.1;\n" + lit)
        new = hdr(f, new)
        if "data_in.blockID" not in src:  # voxel/voxy programs name it plain blockID
            new = new.replace("(data_in.blockID == 502 ?", "(blockID == 502 ?")
        if new != src:
            patches[f] = new
    if not everything:   # keep what was edited by hand: every file but the list of ids comes from the finished pack
        zin, patches = zipfile.ZipFile(DST), {}
    tmp = DST + ".tmp"
    with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as zout:
        for it in zin.infolist():
            if it.filename == name:
                data = "\n".join(lines).encode("utf-8")
            elif it.filename in patches:
                data = patches[it.filename].encode("utf-8")
            else:
                data = zin.read(it.filename)
            zout.writestr(it, data)
    zin.close()
    os.replace(tmp, DST)
    if os.path.exists(SRC + ".txt") and not os.path.exists(DST + ".txt"):
        shutil.copy(SRC + ".txt", DST + ".txt")
    for n, v in sorted(added.items()):
        print(f"block.{n}: +{len(v)} ids" + (f" ({', '.join(v[:6])}{' ...' if len(v) > 6 else ''})" if len(v) else ""))
    if everything:
        print("NOTE: made from the original. The edits by hand (solar eclipse, solid particles) are not in it.")
        print("emissive-ore gate patched in:", ", ".join(os.path.basename(f) for f in sorted(patches)) or "NOTHING (check Eclipse version)")
    print("wrote", DST)


if __name__ == "__main__":
    main()
