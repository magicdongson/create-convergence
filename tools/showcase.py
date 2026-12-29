"""Builds the reworked pack's showcase from the files in this repo, so it never needs upkeep by hand. It writes to showcase/:
  index.html   the full page, pictures included, so the one file can be sent to anyone
  README.md    the short version, for reading on GitHub (with art/)
  mods.json    names, descriptions and icons from Modrinth, reused when Modrinth cannot be reached
The rework is the subpage "rework" of the normal pack's website. After a push to this branch .github/workflows/rework-site.yml starts the workflow
showcase.yml of main, which builds both pages and publishes them together. The look is in showcase.template.html.

  python tools/showcase.py [--offline]
Needs only Python 3.11 or newer. Reads: quest files, qc_web.py (mod map), qc_goals.py (wishes), mod_links.json,
mods.lock.json, the custom mods' neoforge.mods.toml, CONVERGENCE-README.md and the git log."""
import array, ast, base64, glob, hashlib, html, itertools, json, os, re, shutil, struct, subprocess, sys, tomllib, urllib.parse, urllib.request, zipfile, zlib

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC, OUT = os.path.join(ROOT, "convergence-src"), os.path.join(ROOT, "showcase")
ART = "convergence-src/build-data/assets/convergence/textures/quests"
QUESTS = os.path.join(ROOT, "minecraft", "config", "ftbquests", "quests")
MAPS = {"web", "flow", "goals"}  # chapters that are maps, shown in their own way


def read(*p):
    return open(os.path.join(ROOT, *p), encoding="utf-8-sig").read().replace("\r\n", "\n")


def git(*a):
    return subprocess.run(["git", "-C", ROOT, *a], capture_output=True, text=True, encoding="utf-8").stdout


# ---------------------------------------------------------------- quests
def plain(s):
    """Quest text without colour codes; rich text lines are JSON."""
    if s[:1] in "[{" and s[:7] != "{image:":
        try:
            def flat(o):
                if isinstance(o, str): return o
                if isinstance(o, list): return "".join(map(flat, o))
                return o.get("text", "") + "".join(map(flat, o.get("extra", [])))
            s = flat(json.loads(s))
        except ValueError:
            pass
    return re.sub(r"(?<!\\)&(#[0-9a-fA-F]{6}|[0-9a-fk-or])", "", s).replace("\\&", "&").strip()


def quest_book():
    lang = {}
    for line in read("minecraft/config/ftbquests/quests/lang/en_us.snbt").split("\n"):
        m = re.match(r"\s*([\w.]+): (.+)$", line)
        if m:
            try: lang[m[1]] = json.loads(m[2])
            except ValueError: lang[m[1]] = m[2].strip('"')
    groups = [{"id": i, "name": plain(lang.get(f"chapter_group.{i}.title", "")), "chapters": []}
              for i in re.findall(r'id: "(\w+)"', read("minecraft/config/ftbquests/quests/chapter_groups.snbt"))]
    chapters = []
    for f in glob.glob(os.path.join(QUESTS, "chapters", "*.snbt")):
        t = open(f, encoding="utf-8").read().replace("\r\n", "\n")
        one = lambda k: (re.search(rf'\n\t{k}: "?([^"\n]+)', t) or [0, ""])[1]
        cid, qs = one("id"), []
        for q in re.findall(r'\n\t\t\tid: "(\w+)"', t):
            title = lang.get(f"quest.{q}.title")
            if not title: continue
            desc = lang.get(f"quest.{q}.quest_desc") or []
            desc = [desc] if isinstance(desc, str) else desc
            pics = [p for d in desc for p in re.findall(r"\{image:convergence:textures/quests/([\w]+)\.png", d) if not p.startswith("div_")]
            text = [p for p in (plain(d) for d in desc if "{image:" not in d and d.strip() not in ("---", "{@pagebreak}")) if p and not p.startswith("Next: ")]
            sub = lang.get(f"quest.{q}.quest_subtitle") or ""
            qs.append({"id": q, "t": plain(title), "s": plain(sub), "d": text, "p": pics})
        sub = lang.get(f"chapter.{cid}.chapter_subtitle") or ""
        chapters.append({"key": one("filename"), "name": plain(lang.get(f"chapter.{cid}.title", one("filename"))), "sub": plain(" ".join(sub) if isinstance(sub, list) else sub),
                         "group": one("group"), "order": int(one("order_index") or 0), "quests": qs})
    chapters.sort(key=lambda c: c["order"])
    for g in groups:
        g["chapters"] = [c for c in chapters if c["group"] == g["id"] and c["key"] not in MAPS and c["quests"]]
    return [g for g in groups if g["chapters"]]


def hid(key):  # the same quest ids quest_engine.py makes
    return f"{int(hashlib.sha1(('convergence:q/' + key).encode()).hexdigest()[:16], 16) & 0x7FFFFFFFFFFFFFFF or 1:016X}"


def constants(path, *names):
    """Plain data out of a generator script, without running it."""
    env = {}
    for node in ast.parse(read(path)).body:
        if isinstance(node, ast.Assign) and len(node.targets) == 1:
            t = node.targets[0]
            want = [e.id for e in t.elts] if isinstance(t, ast.Tuple) else [getattr(t, "id", "")]
            if all(w.isupper() for w in want) and want[0]:
                try: exec(compile(ast.Module([node], []), path, "exec"), {"__builtins__": {}}, env)
                except Exception: pass
    return [env.get(n) for n in names]


# ---------------------------------------------------------------- mods
KINDS = [("Create", lambda m: "create" in m["name"].lower() or "create" in m["file"].lower()), ("Library", lambda m: "library" in m["cats"]),
         ("Magic", lambda m: "magic" in m["cats"]), ("Food", lambda m: "food" in m["cats"]), ("Performance", lambda m: "optimization" in m["cats"]),
         ("Creatures and combat", lambda m: {"mobs", "equipment"} & set(m["cats"])), ("World", lambda m: {"worldgen", "adventure"} & set(m["cats"])),
         ("Machines and storage", lambda m: {"technology", "storage", "transportation"} & set(m["cats"])), ("Look and feel", lambda m: {"decoration", "utility"} & set(m["cats"]))]

TEXTS = {"Bio-Scanner": "A field scanner that reads everything alive: creatures, plants and organic blocks."}  # its own text is in Italian


def jar_info(path):
    try:
        z = zipfile.ZipFile(path)
        n = next(n for n in ("META-INF/neoforge.mods.toml", "META-INF/mods.toml", "fabric.mod.json") if n in z.namelist())
        t = z.read(n).decode("utf-8", "replace")
        m = json.loads(t, strict=False) if n.endswith("json") else tomllib.loads(t)["mods"][0]
        d = m.get("description", "")
        return m.get("displayName") or m.get("name") or m.get("modId"), re.sub(r"(?:\u00a7.|\s)+", " ", d if isinstance(d, str) else "").strip()
    except Exception:
        return None, ""


def mod_list(offline):
    lock = json.loads(read("mods.lock.json"))
    cache_file = os.path.join(OUT, "mods.json")
    cache = json.load(open(cache_file, encoding="utf-8")) if os.path.exists(cache_file) else {}
    ids = sorted({m["project"] for m in lock if "project" in m})  # the others are from CurseForge and bring their name and text along
    if not offline:
        try:
            for i in range(0, len(ids), 60):
                url = "https://api.modrinth.com/v2/projects?ids=" + urllib.parse.quote(json.dumps(ids[i:i + 60]))
                for p in json.load(urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent": "modpack-showcase"}), timeout=30)):
                    cache[p["id"]] = {"name": p["title"], "text": p["description"], "cats": p["categories"], "icon": p["icon_url"] or "", "slug": p["slug"]}
        except OSError as e:
            print("Modrinth not reachable, using the saved details:", e)
        cache = {i: cache[i] for i in ids if i in cache}
        json.dump(cache, open(cache_file, "w", encoding="utf-8", newline="\n"), indent=1, sort_keys=True, ensure_ascii=False)
    mods = []
    for m in lock:
        if "project" not in m:
            mods.append({"file": m["file"], "name": m["name"], "text": m["text"], "cats": m.get("cats", []), "icon": "", "url": ""})
            continue
        c = cache.get(m["project"], {})
        mods.append({"file": m["file"], "name": c.get("name") or re.split(r"[-_ ]\d", m["file"])[0], "text": c.get("text", ""), "cats": c.get("cats", []), "icon": c.get("icon", ""),
                     "url": f"https://modrinth.com/mod/{c['slug']}" if c.get("slug") else ""})
    own = []
    tomls = {}
    for p in glob.glob(os.path.join(SRC, "*", "res", "META-INF", "neoforge.mods.toml")):
        t = tomllib.loads(open(p, encoding="utf-8").read())["mods"][0]
        tomls[os.path.basename(os.path.dirname(os.path.dirname(os.path.dirname(p))))] = t
    locked = {m["file"] for m in lock}
    for f in git("ls-files", "minecraft/mods").split("\n"):
        if not f.endswith(".jar") or os.path.basename(f) in locked: continue
        stem = os.path.basename(f)[:-4]
        if stem in tomls:
            t = tomls[stem]
            technical = re.compile(r"config/|\.json|\.toml|See DESIGN|Mods > |framebuffer|/\w+ reload")
            keep = list(itertools.takewhile(lambda s: not technical.search(s), re.split(r"(?<=[.!?])\s+", re.sub(r"\s+", " ", t.get("description", "")).strip())))
            own.append({"name": t.get("displayName", stem), "text": " ".join(keep[:3])})
        elif not stem.startswith("convergence"):
            n, d = jar_info(os.path.join(ROOT, f))
            mods.append({"file": os.path.basename(f), "name": n or stem, "text": d, "cats": [], "icon": "", "url": ""})
    for m in mods:
        m["kind"] = next((k for k, f in KINDS if f(m)), "More")
        if len(m["text"]) >= 230:  # whole sentences only: as many as fit, at least one
            parts = re.split(r"(?<=[.!?])\s+", m["text"])
            m["text"] = " ".join(p for p, n in zip(parts, itertools.accumulate(len(p) + 1 for p in parts)) if n <= 231) or parts[0]
    for m in mods + own: m["text"] = re.sub(r"\s+", " ", re.sub(r"[,\s]*(\.{3}|\u2026)", "", TEXTS.get(m["name"], m["text"])))
    return sorted(mods, key=lambda m: re.sub(r"^\[\w+\] ", "", m["name"]).lower()), sorted(own, key=lambda m: m["name"])


def mod_map(titles):
    (mods,) = constants("convergence-src/qc_web.py", "MODS")
    keys = list(mods or {})
    owner = {m: k for k in keys for m in mods[k][3]}
    links = {}
    for pair, (n, _) in json.loads(read("convergence-src/mod_links.json")).items():
        a, b = (owner.get(x) for x in pair.split())
        if a and b and a != b:
            links[tuple(sorted((a, b)))] = links.get(tuple(sorted((a, b))), 0) + n
    palette = []
    out = []
    for k in keys:
        name, _, colour, _, stages, text = mods[k]
        if colour not in palette: palette.append(colour)
        out.append({"k": k, "n": name, "g": palette.index(colour), "t": text, "s": [titles[hid(s)] for s in stages or [] if hid(s) in titles]})
    out.sort(key=lambda m: m["g"])
    at = {m["k"]: i for i, m in enumerate(out)}
    return out, [[at[a], at[b], n] for (a, b), n in sorted(links.items(), key=lambda x: x[1])]


def changelog():
    """CHANGELOG.md as [{t: title, b: [[kind, html]]}], newest first. Kinds: h (heading), p, li."""
    text = lambda t: re.sub(r"\[([^\]]+)\]\([^)]*\)", r"\1", re.sub(r"`([^`]+)`", r"<code>\1</code>", re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", html.escape(t, False))))
    out = []
    for line in read("CHANGELOG.md").split("\n"):
        if line.startswith("## "): out.append({"t": line[3:], "b": []})
        elif not out or not line.strip(): continue
        elif line.startswith("#"): out[-1]["b"].append(["h", text(line.lstrip("# "))])
        elif re.match(r"\s*- ", line): out[-1]["b"].append(["li", text(line.strip()[2:])])
        elif line.startswith("|"):
            cells = [c.strip() for c in line.strip("| ").split("|")]
            if not all(re.fullmatch(r":?-+:?", c) for c in cells): out[-1]["b"].append(["li", ": ".join(text(c) for c in cells if c)])
        else: out[-1]["b"].append(["p", text(line)])
    return out


def news():
    skip = re.compile(r"^(handoff|readme|status|restore|take |merge|update the showcase|rebuild showcase|test |docs|documents?:|qa\b|tracker|hold back |pack jar |.*\bmerged build|create ars nouveau left out)", re.I)
    out = []
    for c in git("log", "-80", "--format=%ad%x1f%s%x1f%b%x1e", "--date=format:%Y-%m-%d").split("\x1e"):
        p = c.strip("\n").split("\x1f")
        if len(p) < 3 or skip.match(p[1]): continue
        body = re.sub(r"(?im)^(co-authored-by|not yet tested|tested in|needed on).*$", "", p[2]).strip()
        lines = [re.sub(r"\s+", " ", b).strip(" -") for b in re.split(r"\n\s*\n|\n(?=- )", body)]
        out.append({"day": p[0], "t": p[1], "d": [b for b in lines if b]})
    return out[:40]


def notes():
    md = read("CONVERGENCE-README.md")
    out = {}
    for head in ("How the mods connect", "Progression gates"):
        m = re.search(rf"## {head}\n(.*?)(?=\n## |\Z)", md, re.S)
        out[head] = [b.strip() for b in re.findall(r"^- (.+)$", m[1], re.M)] if m else []
    return out


# ---------------------------------------------------------------- output
def small_png(path):
    """The same picture, pixel for pixel, with a palette: about 40% fewer bytes. Pictures it cannot shrink come back as they are."""
    raw = open(path, "rb").read()
    w, h, depth, kind, _, _, lace = struct.unpack(">IIBBBBB", raw[16:29])
    if (depth, kind, lace) != (8, 6, 0): return raw
    at, idat = 8, b""
    while at < len(raw):
        n, name = struct.unpack(">I4s", raw[at:at + 8])
        if name == b"IDAT": idat += raw[at + 8:at + 8 + n]
        at += n + 12
    data, row, up, px = zlib.decompress(idat), w * 4, bytearray(w * 4 + 4), bytearray()
    for y in range(h):  # undo PNG's row filters; the 4 empty bytes in front stand for the pixel left of the edge
        f, cur = data[y * (row + 1)], bytearray(4) + data[y * (row + 1) + 1:(y + 1) * (row + 1)]
        if f:
            for i in range(4, row + 4):
                a, b, c = cur[i - 4], up[i], up[i - 4]
                if f == 1: p = a
                elif f == 2: p = b
                elif f == 3: p = (a + b) // 2
                else:
                    q = a + b - c
                    pa, pb, pc = abs(q - a), abs(q - b), abs(q - c)
                    p = a if pa <= pb and pa <= pc else b if pb <= pc else c
                cur[i] = (cur[i] + p) & 255
        px += cur[4:]
        up = cur
    dots = array.array("I", bytes(px))
    colours = sorted(set(dots), key=lambda c: struct.pack("=I", c)[::-1])  # the see-through ones first, so tRNS stays short
    if len(colours) > 256: return raw
    index = {c: i for i, c in enumerate(colours)}
    flat = bytes(map(index.get, dots))
    rgba = [struct.pack("=I", c) for c in colours]
    chunk = lambda name, d: struct.pack(">I", len(d)) + name + d + struct.pack(">I", zlib.crc32(name + d))
    out = (raw[:8] + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 3, 0, 0, 0)) + chunk(b"PLTE", b"".join(c[:3] for c in rgba)) +
           chunk(b"tRNS", bytes(c[3] for c in rgba)) + chunk(b"IDAT", zlib.compress(b"".join(b"\0" + flat[y * w:(y + 1) * w] for y in range(h)), 9)) + chunk(b"IEND", b""))
    return min(raw, out, key=len)


def build(argv):
    groups = quest_book()
    titles = {q["id"]: q["t"] for g in groups for c in g["chapters"] for q in c["quests"]}
    where = {q["id"]: c["key"] for g in groups for c in g["chapters"] for q in c["quests"]}
    mods, own = mod_list("--offline" in argv)
    nodes, links = mod_map(titles)
    wishes, label = constants("convergence-src/qc_goals.py", "WISHES", "LABEL")
    wish = [{"band": b, "cards": [{"t": t, "d": d, "s": [[(label or {}).get(k) or titles.get(hid(k), k), where.get(hid(k), ""), hid(k)] for k in ks.split() if hid(k) in titles]}
                                  for _, _, t, d, ks in cards]} for b, _, cards in wishes or []]
    art = {f[:-4] for f in os.listdir(os.path.join(ROOT, ART)) if f.endswith(".png")}
    for g in groups:
        for c in g["chapters"]:
            c["b"] = f"bn_{c['key']}" if f"bn_{c['key']}" in art else ""
            for q in c["quests"]: q["p"] = [p for p in q["p"] if p in art]
            del c["group"], c["order"]
    recipes = len(json.loads(read("convergence-src/build-data/recipes_written.json")))
    nq, nc = len(titles), sum(len(g["chapters"]) for g in groups)
    data = {"groups": groups, "mods": [{k: m[k] for k in ("name", "text", "icon", "url", "kind")} for m in mods], "own": own, "nodes": nodes, "links": links,
            "wishes": wish, "news": news(), "log": changelog(), "notes": notes(),
            "stats": [[f"{len(mods) + len(own)}", "mods"], [f"{nq}", "quests"], [f"{recipes:,}", "custom recipes"], [f"{len(own)}", "mods made for this pack"]]}
    built = os.path.join(ROOT, "tools", "packs", "packs.json")  # made on the player's PC by build_packs.py
    built = "\n".join(o["file"] for o in json.load(open(built, encoding="utf-8"))["outputs"]) if os.path.exists(built) else ""
    looks = {"ashen": "/Ashen" in git("ls-files", "minecraft/resourcepacks") + built, "eclipse": "Eclipse Convergence.zip" in git("ls-files", "minecraft/shaderpacks") + built}
    data["looks"], data["look"] = looks, recipe_page()
    page = open(os.path.join(ROOT, "tools", "showcase.template.html"), encoding="utf-8").read()
    blob = lambda d: json.dumps(d, ensure_ascii=False, separators=(",", ":")).replace("</", "<\\/")
    used = sorted(({c["b"] for g in groups for c in g["chapters"]} | {p for g in groups for c in g["chapters"] for q in c["quests"] for p in q["p"]}) - {""})
    data["img"] = {n: "data:image/png;base64," + base64.b64encode(small_png(os.path.join(ROOT, ART, n + ".png"))).decode() for n in used}
    open(os.path.join(OUT, "index.html"), "w", encoding="utf-8", newline="\n").write(page.replace("/*DATA*/null", blob(data)))
    shutil.rmtree(os.path.join(OUT, "art"), ignore_errors=True)
    os.makedirs(os.path.join(OUT, "art"))
    for n in used:
        if n.startswith("bn_"): shutil.copy(os.path.join(ROOT, ART, n + ".png"), os.path.join(OUT, "art"))
    open(os.path.join(OUT, "README.md"), "w", encoding="utf-8", newline="\n").write(markdown(data))
    print(f"showcase/: {len(mods)} mods, {len(own)} own, {nq} quests in {nc} chapters, {len(nodes)} map entries, {len(links)} links, {len(data['news'])} news")


# The items the explorer offers before anything is typed
START = """create:precision_mechanism create:andesite_alloy create:brass_ingot create:goggles create:blaze_burner thaumaturge:salis_mundus thaumaturge:thaumonomicon ars_nouveau:source_gem
immersiveengineering:cokebrick create:steam_engine minecraft:ender_eye create:track_station""".split()


def recipe_page():
    """Writes recipes.html with its data and pictures, which tools/recipe_book.py made on a player's PC."""
    src = os.path.join(ROOT, "tools", "recipes")
    page = open(os.path.join(ROOT, "tools", "recipes.template.html"), encoding="utf-8").read()
    data = open(os.path.join(src, "recipes.json"), "rb").read()
    open(os.path.join(OUT, "recipes.html"), "w", encoding="utf-8", newline="\n").write(page.replace("/*START*/[]", json.dumps(START)).replace("SIZE*100", f"{len(data)}*100")
        .replace("VERSION", f"{zlib.crc32(data):x}"))  # browsers must not mix old data with new pictures
    shutil.rmtree(os.path.join(OUT, "recipes"), ignore_errors=True)
    shutil.copytree(src, os.path.join(OUT, "recipes"))
    d = json.loads(data)
    names = {f"{d['mods'][i[1]][0]}:{i[2]}": i[0] for i in reversed(d["items"])}
    pic = lambda k: os.path.join(src, "start", k.replace(":", "_") + ".png")
    png = lambda k: "data:image/png;base64," + base64.b64encode(open(pic(k), "rb").read()).decode()
    owner, _, repo = os.environ.get("GITHUB_REPOSITORY", "magicdongson/create-convergence").partition("/")
    return {"recipes": len(d["recipes"]), "items": len(d["items"]), "site": f"https://{owner}.github.io/{repo}/rework/",
            "start": [[k, names[k], png(k)] for k in START if k in names and os.path.exists(pic(k))]}


def markdown(d):
    esc = lambda s: s.replace("|", "\\|").replace("<", "&lt;")
    L = ["<!-- Made by tools/showcase.py after every push. Do not edit. -->", "# Create: Convergence, Progression Rework", "",
         "Everything runs on gears. " + ", ".join(f"**{a}** {b}" for a, b in d["stats"]) + ".", "",
         "This is the short version. **[Open the full interactive page](https://magicdongson.github.io/create-convergence/rework/)**, or [download it as one file](https://magicdongson.github.io/create-convergence/rework/create-convergence-rework.html). Both follow the pack by themselves.", "",
         "[What's new](#whats-new) · [What do you want to do?](#what-do-you-want-to-do) · [Made for this pack](#made-for-this-pack) · [Quest book](#quest-book) · [Every mod](#every-mod)", "", "## What's new", ""]
    day = None
    for n in d["news"][:12]:
        if n["day"] != day: day = n["day"]; L += ["", f"**{day}**", ""]
        L.append(f"- {esc(n['t'])}")
    L += ["", "## What do you want to do?", "", "Easiest first.", "", "| Wish | How |", "|---|---|"]
    L += [f"| **{esc(c['t'])}** | {esc(' → '.join(s[0] for s in c['s']))} |" for b in d["wishes"] for c in b["cards"]]
    L += ["", "## Made for this pack", ""] + [f"- **{esc(m['name'])}:** {esc(m['text'])}" for m in d["own"]]
    L += ["", "## Quest book", ""]
    for g in d["groups"]:
        L += [f"### {esc(g['name'])}", ""]
        for c in g["chapters"]:
            if c["b"]: L += [f'<img src="art/{c["b"]}.png" width="420" alt="{html.escape(c["name"], True)}">', ""]
            L += ["<details><summary>" + f"{html.escape(c['name'])}: {len(c['quests'])} quests</summary>", "", ", ".join(esc(q["t"]) for q in c["quests"]), "", "</details>", ""]
    L += ["## How the mods connect", ""] + [f"- **{esc(m['n'])}:** {esc(m['t'])}" for m in d["nodes"]]
    L += ["", "## Every mod", "", "| Mod | What it does |", "|---|---|"]
    L += [f"| {'[' + esc(m['name']) + '](' + m['url'] + ')' if m['url'] else esc(m['name'])} | {esc(m['text'])} |" for m in d["mods"]]
    return "\n".join(L) + "\n"


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    build(sys.argv[1:])
