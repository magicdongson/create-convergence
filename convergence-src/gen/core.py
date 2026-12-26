"""Create: Convergence generator core: shared helpers for every compat module.

A module is a file in modules/ named NN_area.py that defines:
    REQUIRES = ["modid", ...]   # module is skipped unless every listed mod is installed
    def build(g): ...           # g is the Gen instance below
Modules run in file-name order. Add a module to support a new mod; nothing else needs changing.
"""
import io, json, os, re, tomllib, zipfile

INFRA = {"minecraft", "c", "neoforge", "convergence", "forge"}


class Gen:
    def __init__(self, mods_dir, out):
        self.mods_dir, self.out = mods_dir, out
        self.written, self.orig_index, self.loaded = {}, {}, set()
        self.items, self.aspects = set(), set()  # ids with an item model; Thaumaturge aspect ids
        self.insulated, self.armor_tags = set(), {}  # items with temperature values of their own mod; what armor tags list
        self.focus, self.spells = {}, set()  # items per spell focus tag; spells that have a name
        self._scan()

    # ------------------------------------------------------------ discovery
    def _scan(self):
        def scan(z):
            for n in z.namelist():
                if n.endswith(".jar"):
                    try:
                        scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
                    except Exception:
                        pass
                elif n in ("META-INF/neoforge.mods.toml", "META-INF/mods.toml"):
                    try:
                        for m in tomllib.loads(z.read(n).decode("utf-8", "replace")).get("mods", []):
                            self.loaded.add(m["modId"])
                    except Exception:
                        pass
                elif n == "fabric.mod.json":
                    try:
                        self.loaded.add(json.loads(z.read(n), strict=False)["id"])
                    except Exception:
                        pass
                else:
                    m = re.match(r"data/([^/]+)/recipe/(.+)\.json$", n)
                    a = re.match(r"assets/([^/]+)/models/item/(.+)\.json$", n)
                    t = re.match(r"data/([^/]+)/thaumaturge/aspect/(.+)\.json$", n)
                    if a:
                        self.items.add(f"{a.group(1)}:{a.group(2)}")
                    elif t:
                        self.aspects.add(f"{t.group(1)}:{t.group(2)}")
                    w = re.match(r"data/([^/]+)/legendarysurvivaloverhaul/temperature/items/(.+)\.json$", n)
                    v = re.match(r"data/(?:minecraft|c)/tags/item/((?:head|chest|leg|foot)_armor|armors(?:/.+)?|trimmable_armor)\.json$", n)
                    f = re.match(r"data/[^/]+/tags/item/([a-z_]+_focus)\.json$", n)
                    s = re.match(r"assets/([^/]+)/lang/en_us\.json$", n)
                    if f:
                        self.focus.setdefault(f.group(1), set()).update(x["id"] if isinstance(x, dict) else x for x in json.loads(z.read(n).decode("utf-8-sig")).get("values", []))
                    if s:
                        self.spells |= {f"{s.group(1)}:{x}" for x in re.findall(r'"spell\.' + s.group(1) + r'\.([a-z0-9_]+)\.guide"', z.read(n).decode("utf-8", "replace"))}
                    if w:
                        self.insulated.add(f"{w.group(1)}:{w.group(2)}")
                    if v:
                        for x in json.loads(z.read(n).decode("utf-8-sig")).get("values", []):
                            self.armor_tags.setdefault(x["id"] if isinstance(x, dict) else x, n)
                    if m:
                        self.orig_index.setdefault(f"{m.group(1)}:{m.group(2)}", z.read(n))

        for f in sorted(os.listdir(self.mods_dir)):
            if f.endswith(".jar") and not f.startswith("convergence"):
                scan(zipfile.ZipFile(os.path.join(self.mods_dir, f)))

    def has(self, *mods):
        return all(m in self.loaded for m in mods)

    # ------------------------------------------------------------ recipes
    def orig(self, rid):
        if rid not in self.orig_index:
            raise SystemExit(f"original recipe missing: {rid}")
        return json.loads(self.orig_index[rid].decode("utf-8-sig"))

    def need(self, *ids):
        """Stop the build when a mod item id does not exist (typo, or the mod dropped it)."""
        bad = [i for i in ids if not i.startswith("minecraft:") and i not in self.items]
        if bad:
            raise SystemExit(f"no such item: {', '.join(bad)}")

    def exists(self, rid):
        return rid in self.orig_index

    @staticmethod
    def mods_in(obj):
        found = set()
        for s in re.findall(r'"([a-z0-9_.-]+):[a-z0-9_/.-]+"', json.dumps(obj)):
            if s not in INFRA:
                found.add(s)
        return found

    def write(self, rid, obj):
        """Write a recipe. New convergence: recipes get mod_loaded conditions for every mod they mention, so they
        disappear cleanly if a mod is removed. In-place overrides of another mod's recipe get none (a failed condition
        would delete the recipe instead of falling back to the original); rerun the generator after changing mods."""
        if rid in self.written:
            raise SystemExit(f"duplicate recipe id {rid}")
        ns, path = rid.split(":", 1)
        obj = dict(obj)
        if ns == "convergence":
            conds = [{"type": "neoforge:mod_loaded", "modid": m} for m in sorted(self.mods_in(obj))]
            if conds:
                obj["neoforge:conditions"] = conds
        self.written[rid] = obj
        self.file(f"data/{ns}/recipe/{path}.json", obj)

    def tag(self, kind, tid, values):
        """Add to a tag. Several modules may add to the same one."""
        self.tags = getattr(self, "tags", {})
        have = self.tags.setdefault((kind, tid), [])
        have += [v for v in values if v not in have]
        self._tagfile(kind, tid)

    def untag(self, kind, tid, values):
        """Take entries out of a tag, so machines that hand out "any iron plate" cannot pick these."""
        self.untags = getattr(self, "untags", {})
        have = self.untags.setdefault((kind, tid), [])
        have += [v for v in values if v not in have]
        self._tagfile(kind, tid)

    def _tagfile(self, kind, tid):
        ns, path = tid.split(":", 1)
        obj = {"replace": False, "values": [{"id": v, "required": False} for v in getattr(self, "tags", {}).get((kind, tid), [])]}
        gone = getattr(self, "untags", {}).get((kind, tid))
        if gone:
            obj["remove"] = [{"id": v, "required": False} for v in gone]
        self.file(f"data/{ns}/tags/{kind}/{path}.json", obj)

    def lang(self, ns, names):
        """Rename things of another mod. Several modules may rename in the same mod."""
        self.langs = getattr(self, "langs", {})
        self.langs.setdefault(ns, {}).update(names)
        self.file(f"assets/{ns}/lang/en_us.json", self.langs[ns])

    def loot(self, name, target, table):
        """Add our loot table `table` to another mod's loot table `target`."""
        self.file(f"data/convergence/loot_modifiers/{name}.json", {"type": "neoforge:add_table", "table": table,
                  "conditions": [{"condition": "neoforge:loot_table_id", "loot_table_id": target}]})
        self.modifiers = getattr(self, "modifiers", []) + ["convergence:" + name]
        self.file("data/neoforge/loot_modifiers/global_loot_modifiers.json", {"replace": False, "entries": self.modifiers})

    def file(self, rel, obj):
        p = os.path.join(self.out, rel)
        os.makedirs(os.path.dirname(p), exist_ok=True)
        with open(p, "w", encoding="utf-8", newline="\n") as f:
            json.dump(obj, f, indent=2)

    # ------------------------------------------------------------ builders
    @staticmethod
    def I(x):
        return {"tag": x[1:]} if x.startswith("#") else {"item": x}

    def shaped(self, pattern, key, result, count=1):
        return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
                "key": {k: self.I(v) for k, v in key.items()}, "result": {"count": count, "id": result}}

    def mech(self, pattern, key, result, count=1):
        w = max(len(r) for r in pattern)
        return {"type": "create:mechanical_crafting", "accept_mirrored": False, "category": "misc",
                "pattern": [r.ljust(w) for r in pattern], "key": {k: self.I(v) for k, v in key.items()},
                "result": {"count": count, "id": result}, "show_notification": True}

    @staticmethod
    def res(item, count=1, chance=None):
        r = {"id": item}
        if count != 1:
            r["count"] = count
        if chance is not None:
            r["chance"] = chance
        return r

    @staticmethod
    def mechify(r):
        """Turn a shaped crafting recipe (dict) into a Create Mechanical Crafting recipe with the same grid."""
        assert r["type"] == "minecraft:crafting_shaped", r["type"]
        w = max(len(x) for x in r["pattern"])
        return {"type": "create:mechanical_crafting", "accept_mirrored": True, "category": r.get("category", "misc"),
                "pattern": [x.ljust(w) for x in r["pattern"]], "key": r["key"], "result": r["result"],
                "show_notification": False}

    def disable(self, rid):
        """Remove another mod's recipe (it is replaced by a machine route elsewhere)."""
        self.written[rid] = None
        ns, path = rid.split(":", 1)
        self.file(f"data/{ns}/recipe/{path}.json", {"neoforge:conditions": [{"type": "neoforge:false"}],
                  "type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:barrier"}],
                  "result": {"id": "minecraft:barrier"}})

    def replace_key(self, rid, letter, new):
        r = self.orig(rid)
        if letter not in r["key"]:
            raise SystemExit(f"{rid}: key {letter} absent")
        r["key"][letter] = self.I(new)
        self.write(rid, r)
        return r
