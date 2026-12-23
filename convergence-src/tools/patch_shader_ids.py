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
    os.replace(tmp, DST)
    if os.path.exists(SRC + ".txt") and not os.path.exists(DST + ".txt"):
        shutil.copy(SRC + ".txt", DST + ".txt")
    for n, v in sorted(added.items()):
        print(f"block.{n}: +{len(v)} ids" + (f" ({', '.join(v[:6])}{' ...' if len(v) > 6 else ''})" if len(v) else ""))
    print("emissive-ore gate patched in:", ", ".join(os.path.basename(f) for f in sorted(patches)) or "NOTHING (check Eclipse version)")
    print("wrote", DST)


main()
