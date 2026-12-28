"""Reads what the pack really contains: recipes, tags, loot, trades, worldgen, structures.

Everything comes from the installed jars, with the generator's output laid over them, so nothing here is typed in by hand.
Used by dependency_graph.py and gate_check.py.

    export PRISM_DATA=".../PrismLauncher"  PACK_MODS="<instance>/minecraft/mods"
    python convergence-src/gen/run.py "$PACK_MODS" <build folder>
    load(<build folder>) -> Pack            (first call reads the jars, later calls use <build folder>/packdata.pickle)
"""
import collections, glob, gzip, io, json, os, pickle, re, sys, tomllib, zipfile

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "..", ".."))
sys.path.insert(0, os.path.join(ROOT, "convergence-src"))
from pack_paths import MODS, PRISM, need_vanilla  # noqa: E402

ID = re.compile(r'"([a-z0-9_.\-]+:[a-z0-9_/.\-]+)"')


class Pack:
    def __init__(self):
        self.recipes = {}                               # id -> json (conditions already applied)
        self.src = {}                                   # id -> jar name, or "convergence"
        self.replaced = {}                              # id -> json of the mod's own recipe that ours replaces or removes
        self.tags = {k: collections.defaultdict(set) for k in ("item", "block", "fluid")}
        self.tagsteps = {k: {} for k in self.tags}      # tag -> [(added?, id or #tag), ...] in file order
        self.loot = {}                                  # table id -> json text
        self.loot_mods = {}                             # modifier id -> json text
        self.trades = {}                                # path -> json text
        self.worldgen = collections.defaultdict(set)    # block id -> worldgen files that place it
        self.structures = collections.defaultdict(set)  # block/item id -> structure files that hold it
        self.mods, self.names, self.items = {}, {}, set()
        self.modjar = {}


def _js(b):
    return json.loads(b.decode("utf-8-sig"), strict=False)


def _scan(z, jar, p, raw):
    for n in z.namelist():
        try:
            if n.endswith(".jar"):
                _scan(zipfile.ZipFile(io.BytesIO(z.read(n))), jar, p, raw); continue
            if n in ("META-INF/neoforge.mods.toml", "META-INF/mods.toml"):
                for m in tomllib.loads(z.read(n).decode("utf-8", "replace")).get("mods", []):
                    p.mods[m["modId"]] = m.get("displayName", m["modId"]); p.modjar.setdefault(m["modId"], jar)
                continue
            if n == "fabric.mod.json":
                d = _js(z.read(n)); p.mods.setdefault(d["id"], d.get("name", d["id"])); p.modjar.setdefault(d["id"], jar); continue
            if m := re.match(r"assets/([^/]+)/lang/en_us\.json$", n):
                for k, v in _js(z.read(n)).items():
                    if mm := re.match(r"(?:item|block|entity|fluid|fluid_type)\.([a-z0-9_\-]+)\.([a-z0-9_/]+)$", k):
                        p.names.setdefault(f"{mm[1]}:{mm[2]}", v)
                continue
            if m := re.match(r"assets/([^/]+)/models/item/(.+)\.json$", n):
                p.items.add(f"{m[1]}:{m[2]}"); continue
            m = re.match(r"data/([^/]+)/(.+)\.(json|nbt)$", n)
            if not m: continue
            ns, path, ext = m.groups()
            if ext == "nbt":
                if path.startswith("structure/") and "gametest" not in path:
                    b = z.read(n)
                    b = gzip.decompress(b) if b[:2] == b"\x1f\x8b" else b
                    for x in set(re.findall(rb"[a-z0-9_\-]{2,}:[a-z0-9_/]+", b)):
                        p.structures[x.decode()].add(f"{ns}:{path.split('/', 1)[1]}")
            elif path.startswith("recipe/"):
                raw[f"{ns}:{path[7:]}"] = (_js(z.read(n)), jar)
            elif mm := re.match(r"tags/(item|block|fluid)/(.+)", path):
                _tag(p, mm[1], f"{ns}:{mm[2]}", _js(z.read(n)))
            elif path.startswith("loot_table/"):
                p.loot[f"{ns}:{path[11:]}"] = z.read(n).decode("utf-8-sig", "replace")
            elif path.startswith("loot_modifiers/"):
                p.loot_mods[f"{ns}:{path[15:]}"] = z.read(n).decode("utf-8-sig", "replace")
            elif re.search(r"trade|barter", path):
                p.trades[f"{ns}:{path}"] = z.read(n).decode("utf-8-sig", "replace")
            elif path.startswith("worldgen/"):
                for x in ID.findall(z.read(n).decode("utf-8", "replace")):
                    p.worldgen[x].add(f"{ns}:{path[9:]}")
        except (ValueError, KeyError, AttributeError, TypeError, zipfile.BadZipFile, EOFError, OSError):
            p.bad = getattr(p, "bad", []) + [f"{jar}!{n}"]


def _tag(p, kind, t, d):
    """One tag file. Like the game: a tag is a list of steps, file by file, first what a file adds, then what it removes."""
    ids = lambda k: [v if isinstance(v, str) else v["id"] for v in d.get(k, [])]
    steps = [] if d.get("replace") else p.tagsteps[kind].get(t, [])
    p.tagsteps[kind][t] = steps + [(True, v) for v in ids("values")] + [(False, v) for v in ids("remove")]
    direct = set()                                      # p.tags: the entries that stand in the tag itself
    for add, v in p.tagsteps[kind][t]: direct.add(v) if add else direct.discard(v)
    p.tags[kind][t] = direct


CONFIG = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../../minecraft/config")


def _cond(c, p):
    t = c.get("type", "").split(":")[-1]
    if t == "false": return False
    if t == "mod_loaded": return c.get("modid") in p.mods
    if t == "not": return not _cond(c["value"], p)
    if t == "and": return all(_cond(x, p) for x in c.get("values", []))
    if t == "or": return any(_cond(x, p) for x in c.get("values", []))
    if t == "tag_empty": return not expand(p, c.get("tag"))
    if t == "item_exists": return c.get("item") in p.items or c.get("item", "").startswith("minecraft:")
    return _switch(c) == (c.get("value") is not False)  # some recipes are only there while a switch is off


def _switch(c):
    """Is the config switch on that a mod's own condition asks for? What the config folder does not switch off counts as on."""
    ns, _, key = c.get("feature", c.get("config", "")).rpartition(":")
    f = os.path.join(CONFIG, (ns or c.get("type", "").split(":")[0]) + "-common.toml")
    if not key or not os.path.exists(f): return True
    with open(f, encoding="utf-8") as x: return not re.search(r'^\s*"?' + re.escape(key.split(".")[-1]) + r'"?\s*=\s*false', x.read(), re.M)


def expand(p, t, kind="item", seen=()):
    out = set()
    for add, v in p.tagsteps[kind].get(t, ()):          # a removal also takes out what an included tag brought
        if not v.startswith("#"): got = {v}
        elif v not in seen: got = expand(p, v[1:], kind, seen + (v,))
        else: got = set()
        out = out | got if add else out - got
    return out


def load(build):
    cache = os.path.join(build, "packdata.pickle")
    written = os.path.join(build, "recipes_written.json")  # the generator writes it last: an older cache describes an older build
    newest = max(os.path.getmtime(f) for f in (written, __file__) if os.path.exists(f))   # and one older than this file was read by other rules
    if os.path.exists(cache) and os.path.getmtime(cache) >= newest:
        p = Pack()
        with open(cache, "rb") as f: old = pickle.load(f)
        if "tagsteps" in old: p.__dict__.update(old); return p    # an older cache is read anew
    p, raw = Pack(), {}
    _scan(zipfile.ZipFile(need_vanilla()), "vanilla", p, raw)
    for f in glob.glob(os.path.join(PRISM, "libraries/net/neoforged/neoforge/21.1.268/*universal.jar")):
        _scan(zipfile.ZipFile(f), "neoforge", p, raw)
    for f in sorted(os.listdir(MODS)):
        if f.endswith(".jar") and not f.startswith("convergence"):
            _scan(zipfile.ZipFile(os.path.join(MODS, f)), f, p, raw)
    p.mods.setdefault("minecraft", "Minecraft"); p.mods.setdefault("neoforge", "NeoForge"); p.mods.setdefault("convergence", "Convergence")
    base = os.path.join(build, "data").replace("\\", "/")
    for f in glob.glob(base + "/*/**/*.json", recursive=True):
        ns, path = f.replace("\\", "/")[len(base) + 1:-5].split("/", 1)
        with open(f, encoding="utf-8") as h: text = h.read()
        d = json.loads(text)
        if path.startswith("recipe/"):
            r = f"{ns}:{path[7:]}"
            if r in raw: p.replaced[r] = raw[r][0]
            raw[r] = (d, "convergence")
        elif mm := re.match(r"tags/(item|block|fluid)/(.+)", path):
            _tag(p, mm[1], f"{ns}:{mm[2]}", d)
        elif path.startswith("loot_table/"): p.loot[f"{ns}:{path[11:]}"] = text
        elif path.startswith("loot_modifiers/"): p.loot_mods[f"{ns}:{path[15:]}"] = text
        elif re.search(r"trade|barter", path): p.trades[f"{ns}:{path}"] = text
        elif path.startswith("worldgen/"):
            for x in ID.findall(text): p.worldgen[x].add(f"{ns}:{path[9:]}")
    for r, (d, jar) in raw.items():
        if isinstance(d, dict) and all(_cond(c, p) for c in d.get("neoforge:conditions", [])):
            p.recipes[r] = d; p.src[r] = jar
    with open(cache, "wb") as f: pickle.dump(p.__dict__, f)
    return p


if __name__ == "__main__":
    p = load(sys.argv[1])
    print(len(p.recipes), "recipes,", len(p.loot), "loot tables,", len(p.trades), "trade files,", len(p.structures), "ids in structures,", len(getattr(p, "bad", [])), "files not read")
