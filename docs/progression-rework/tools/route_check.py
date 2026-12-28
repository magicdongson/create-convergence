"""Plays a route through the ages on paper: every step may only use what an earlier step brought. Starts no game.

    python docs/progression-rework/tools/route_check.py BUILD [--route FILE] [--chapters FILE] [--out FILE]

BUILD: generator output. --chapters: chapters.json of static_check.py --work, then the quests' items are checked too. --out: the steps for the game test (Walk.java).
A route is a table: age, kind, id, count, note, with tabs between. Lines with # are comments; ages are 0 to 7 or 0 to VII. Kinds:
    find ITEM             taken from the world; the note says where. Not proven here
    mine BLOCK@TOOL       COUNT blocks, with a tool in hand; without @ by hand
    hunt MOB              COUNT animals or monsters, their loot table
    make RECIPE           COUNT times; takes the inputs, asks for the machine and its heat
    strip LOG@AXE   fill CONTAINER   catch MOB@ITEM   sleep BED
    go DIMENSION          the Nether asks for flint and steel and a bucket (a frame is cast from lava and water)
    kill MOB@TIER         a deed, and the world tier after it
    quest NAME            its item is in the pocket in the right number, and the quests before it are done. The line stands right behind the step that completes it
    close ITEM            ends the age. At the start of the age no recipe may give it from what the player had until then
route.json, the Progression Architect's short route, is the measure: each of its steps, its proofs and its deeds must be in the table, for every age the table covers.
Counts of random finds are taken at 60% of their mean, results with a chance below 1 likewise. A sequenced assembly takes its parts once a loop and gives one result;
Mechanical Crafters must be there for each filled square. Exit 0: the route works. 1: it does not."""
import argparse, ast, collections, glob, json, math, os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, "..", "..", ".."))
sys.path[:0] = [HERE, os.path.join(ROOT, "convergence-src")]
import static_check  # noqa: E402
ROUTE = os.path.join(ROOT, "docs", "progression-rework", "route.tsv"); SHORT = os.path.join(ROOT, "docs", "progression-rework", "route.json")
AGES = ["0", "I", "II", "III", "IV", "V", "VI", "VII"]
KINDS = ("find", "mine", "hunt", "make", "strip", "fill", "catch", "sleep", "go", "kill", "quest", "close")
FILL = {"minecraft:glass_bottle": "minecraft:potion"}
CATCH = {"create:empty_blaze_burner": "create:blaze_burner"}
SEQ, MECH = "create:sequenced_assembly", "create:mechanical_crafting"
CRAFT = {"minecraft:crafting_shaped", "minecraft:crafting_shapeless"}
COOK = {"minecraft:smelting": "minecraft:furnace", "minecraft:blasting": "minecraft:blast_furnace", "minecraft:smoking": "minecraft:smoker", "minecraft:campfire_cooking": "minecraft:campfire"}


def read(path):
    out = []
    for n, l in enumerate(open(path, encoding="utf-8"), 1):
        if not l.strip() or l.startswith(("#", "age\t")): continue
        f = l.rstrip("\n").split("\t") + [""] * 5
        if f[0].isdigit(): f[0] = AGES[int(f[0])]
        if f[1] not in KINDS: raise SystemExit(f"line {n}: no kind {f[1]!r}")
        out.append((n, f[0], f[1], f[2], int(f[3] or 1), f[4]))
    return out


def quests():
    """Name: (task, quests before it), from the sources of the quest book, with names such as {N} from the top of the chapter filled in.
    Most of this function is the Progression Architect's (69c9194, edbb117)."""
    out = {}
    for f in glob.glob(os.path.join(ROOT, "convergence-src", "qc_*.py")):
        tree = ast.parse(open(f, encoding="utf-8").read()); names = {}
        for n in ast.walk(tree):
            if isinstance(n, ast.Assign) and len(n.targets) == 1:
                t, v = n.targets[0], n.value
                for a, b in zip(t.elts, v.elts) if isinstance(t, ast.Tuple) and isinstance(v, ast.Tuple) else [(t, v)]:
                    if isinstance(a, ast.Name) and isinstance(b, ast.Constant) and isinstance(b.value, str): names.setdefault(a.id, b.value)

        def text(x):
            if isinstance(x, ast.Constant): return x.value
            if isinstance(x, ast.JoinedStr):
                p = [y.value if isinstance(y, ast.Constant) else names.get(getattr(y.value, "id", "")) for y in x.values]
                return "".join(p) if None not in p else None
        for n in ast.walk(tree):
            if isinstance(n, ast.Call) and getattr(n.func, "id", "") == "Q" and len(n.args) > 1 and (q := text(n.args[0])) and (task := text(n.args[1])):
                d = n.args[4] if len(n.args) > 4 else next((k.value for k in n.keywords if k.arg == "deps"), None)
                try: d = ast.literal_eval(d) if d is not None else []
                except ValueError: d = []                                  # worked out in the source: the game test sees it
                out[q] = (task, [d] if isinstance(d, str) else list(d))
    return out


def mean(v):
    if isinstance(v, (int, float)): return v
    if not isinstance(v, dict): return 1
    if "min" in v: return (mean(v["min"]) + mean(v["max"])) / 2
    if "n" in v: return mean(v["n"]) * mean(v["p"])
    return mean(v.get("value", 1))


def drops(pack, table):
    """Item: (mean count, always the same), without Silk Touch and Fortune."""
    got, dice = collections.Counter(), set(); text = pack.loot.get(table)
    if text is None: return None
    silk = lambda e: "match_tool" in json.dumps(e.get("conditions", []))

    def entry(e, share):
        if e["type"] == "minecraft:alternatives": return entry(next(c for c in e["children"] if not silk(c)), share)
        if e["type"] != "minecraft:item" or silk(e): return
        n = 1
        for f in e.get("functions", []):
            if f["function"] == "minecraft:set_count" and not f.get("conditions"): n = mean(f["count"]) + (n if f.get("add") else 0)
            if f["function"] == "minecraft:set_count" and not isinstance(f["count"], (int, float)): dice.add(e["name"])
        if share != 1 or [c for c in e.get("conditions", []) if c["condition"] != "minecraft:survives_explosion"]: dice.add(e["name"])
        got[e["name"]] += n * share
    for p in json.loads(text).get("pools", []):
        total = sum(e.get("weight", 1) for e in p["entries"])
        for e in p["entries"]: entry(e, mean(p.get("rolls", 1)) * e.get("weight", 1) / total)
    return {i: (n, i not in dice) for i, n in got.items()}


class Walker:
    def __init__(self, pack, w, chapters=None):
        self.pack, self.w, self.chapters = pack, w, chapters
        self.bag, self.had, self.dims, self.quests, self.bad, self.lines = collections.Counter(), {"fluid:minecraft:water"}, {"minecraft:overworld"}, set(), [], []
        self.before, self.sealed = collections.Counter(), 0

    def get(self, i, n):
        if n > 0: self.bag[i] += n; self.had.add(i)

    def take(self, alts, n, what):
        """The game test takes the largest pile too, so that no single machine is used up."""
        for _ in range(n):
            i = max((x for x in alts if self.bag[x] > 0), key=lambda x: (self.bag[x], x), default=None)
            if i is None: self.bad.append(f"{self.at}: {what}: nothing left of {sorted(alts)[:4]}"); return False
            self.bag[i] -= 1
        return True

    def slots(self, d):
        """[(alternatives, how many)] for one run."""
        w = self.w
        if d["type"] == "minecraft:crafting_shaped":
            n = collections.Counter("".join(d["pattern"])); return [(w.alts(v), n[k]) for k, v in d["key"].items()]
        if d["type"] == MECH:
            n = collections.Counter("".join(d["pattern"])); return [(w.alts(v), n[k]) for k, v in d["key"].items()]
        if d["type"] == SEQ: return [(w.alts(d["ingredient"]), 1)] + [(a, d["loops"]) for s in d["sequence"] for a in (w.alts(x) for x in s["ingredients"][1:]) if not any(i.startswith("fluid:") for i in a)]
        if d["type"] in COOK: return [(w.alts(d["ingredient"]), 1)]
        return [(a, 1) for a in (w.alts(x) for x in d["ingredients"]) if not any(i.startswith("fluid:") for i in a)]

    def needs(self, d):
        t = d["type"]
        if t in CRAFT:
            small = len(d.get("pattern", ())) <= 2 and all(len(r) <= 2 for r in d.get("pattern", ())) and len(d.get("ingredients", ())) <= 4
            return [] if small else [{"minecraft:crafting_table"}]
        return [{COOK[t]}] if t in COOK else self.w.machines(d)

    def make(self, rid, n):
        d = self.pack.recipes.get(rid)
        if not d: self.bad.append(f"{self.at}: no recipe {rid} in this build"); return
        if d["type"] not in CRAFT and d["type"] not in COOK and d["type"] not in (SEQ, MECH) and not (d["type"].startswith(("create:", "createaddition:rolling")) and "ingredients" in d):
            self.bad.append(f"{self.at}: {rid}: {d['type']} is not supported yet"); return
        for m in self.needs(d):
            if not m & (self.had | {"dim:" + x.split(":")[1] for x in self.dims}): self.bad.append(f"{self.at}: {rid} needs one of {sorted(m)}, none was had before")
        if d["type"] == MECH and self.bag["create:mechanical_crafter"] < (cells := sum(c != " " for r in d["pattern"] for c in r)):
            self.bad.append(f"{self.at}: {rid} fills {cells} Mechanical Crafters, {self.bag['create:mechanical_crafter']} are there")
        for x in [x for s in d["sequence"] for x in s["ingredients"][1:]] if d["type"] == SEQ else d.get("ingredients", ()) if d["type"].startswith("create:") else ():
            f = [i for i in self.w.alts(x) if i.startswith("fluid:")]
            if f and not set(f) & self.had: self.bad.append(f"{self.at}: {rid} needs {f[:3]}")
        for a, k in self.slots(d):
            if not self.take(a, k * n, rid): return
        out = d["results"] if "results" in d else [d["result"]]
        if d["type"] == SEQ:                                                # one result a run, drawn by weight; the route counts on the first
            out = [{**out[0], "chance": out[0].get("chance", 1) / sum(r.get("chance", 1) for r in out)}]
        for r in out:
            c = r.get("chance", 1); i = r.get("id") or r.get("item"); k = r.get("count", 1) * n
            self.get(i, k if c >= 1 else math.floor(k * c * .6))
        self.lines.append(("make", rid, n, "&".join("|".join(sorted(m)) for m in self.needs(d)) or "-"))

    def book_ids(self):
        """Every id in the files of the quest book, so that the game test asks for quests that exist."""
        if not hasattr(self, "ids"):
            self.ids = set()
            for f in glob.glob(os.path.join(ROOT, "minecraft", "config", "ftbquests", "quests", "chapters", "*.snbt")): self.ids |= set(re.findall(r'"([0-9A-F]{16})"', open(f, encoding="utf-8").read()))
        return self.ids

    def seal(self, n):
        """Adds what the last step brought and its line in the table: the game test gives it when the step fails, so that each later failure has its own cause."""
        got = ",".join(f"{i}={k - self.before[i]}" for i, k in sorted(self.bag.items()) if k > self.before[i]) or "-"
        for j in range(self.sealed, len(self.lines)): self.lines[j] = (*self.lines[j], got if j == len(self.lines) - 1 else "-", n)
        self.sealed = len(self.lines); self.before = self.bag.copy()

    def locked(self, item):
        """Recipes that would give the closing item from what the player ever had."""
        have = self.had | {"dim:" + x.split(":")[1] for x in self.dims}
        return [r for r, _, needs, outs in self.w.all if item in outs and r in self.pack.recipes and all(n & have for n in needs)]

    def play(self, route):
        import quest_engine
        book = quests(); listed = [x[3] for x in route if x[2] == "quest"]

        def ready(q):
            task, deps = book[q]
            if any(d in listed and d not in self.quests for d in deps): return False
            if "+" in task and all(t.startswith("item:") for t in task.split("+")):
                return all(self.bag[i] >= int(n or 1) for i, _, n in (t[5:].partition("*") for t in task.split("+")))
            what, _, n = task.partition("*"); kind, _, i = what.partition(":")
            if kind == "item": return self.bag[i] >= int(n or 1)
            return i in self.dims if kind == "dim" else None          # ticks, kills and advancements: only the game knows
        ends = {a: i for _, a, k, i, *_ in route if k == "close"}; now = last = None
        for n, age, kind, what, count, note in route:
            self.seal(last); last = n; self.at = f"line {n} (age {age})"
            if kind != "quest": self.bad += [f"{self.at}: quest {q} is complete before its line" for q in listed if q not in self.quests and q in book and ready(q)]
            if age != now:
                now = age; self.lines.append(("age", age, 1, ends.get(age, "-")))
                if age not in ends: self.bad.append(f"{self.at}: age {age} has no closing item")
                elif open_ := self.locked(ends[age]): self.bad.append(f"{self.at}: {ends[age]} can be made before age {age} begins: {open_[:3]}")
            what, _, extra = what.partition("@")
            if kind == "make": self.make(what, count); continue
            line = (kind, what, count, extra or "-")
            if kind == "find": self.get(what, count)
            elif kind in ("mine", "hunt"):
                ns, name = what.split(":"); got = drops(self.pack, f"{ns}:{'blocks' if kind == 'mine' else 'entities'}/{name}")
                if not got: self.bad.append(f"{self.at}: {what} drops nothing that can be read")
                if extra and self.bag[extra] < 1: self.bad.append(f"{self.at}: no {extra} in the pocket")
                for i, (m, sure) in (got or {}).items(): self.get(i, math.floor(count * m * (1 if sure else .6)))
            elif kind == "strip":
                ns, name = what.split(":")
                if self.bag[extra] < 1: self.bad.append(f"{self.at}: no {extra} in the pocket")
                if self.take({what}, count, "strip"): self.get(f"{ns}:stripped_{name}", count)
            elif kind == "fill":
                if self.take({what}, count, "fill"): self.get(FILL[what], count)
            elif kind == "catch":
                if what == "minecraft:blaze" and "minecraft:the_nether" not in self.dims: self.bad.append(f"{self.at}: a Blaze lives in the Nether")
                if self.take({extra}, count, "catch"): self.get(CATCH[extra], count)
            elif kind == "sleep":
                if self.bag[what] < 1: self.bad.append(f"{self.at}: no {what}")
            elif kind == "go":
                if what == "minecraft:the_nether":
                    for i in ("minecraft:flint_and_steel", "minecraft:bucket"):
                        if i not in self.had: self.bad.append(f"{self.at}: no {i} for the portal")
                self.dims.add(what)
            elif kind == "quest":
                if what not in book: self.bad.append(f"{self.at}: no quest {what}")
                elif ready(what) is False: self.bad.append(f"{self.at}: quest {what} is not complete: {book[what]}")
                self.quests.add(what); line = (kind, quest_engine.hid("q/" + what), 1, what)
                if line[1] not in self.book_ids(): self.bad.append(f"{self.at}: quest {what} has the id {line[1]}, which is not in the quest files")
                if self.chapters is not None:
                    q = self.chapters.get(what)
                    if not q: self.bad.append(f"{self.at}: no quest {what}")
                    else:
                        self.bad += [f"{self.at}: quest {what} asks for {i}, not in the pocket" for i in q[2] if ":" in i and self.bag[i] < 1]
            elif kind == "close" and self.bag[what] < 1: self.bad.append(f"{self.at}: {what} is not in the pocket")
            self.lines.append(line)
        self.seal(last)
        return self.bad


def misses(route, short):
    """What the Architect's route asks for and the table does not do."""
    bad = []
    for a in short["ages"]:
        name = AGES[a["age"]]; mine = [x[2:] for x in route if x[1] == name]
        if not mine: continue
        for s in a["steps"]:
            how = s["how"]; item = s["item"].split(":")[-1]
            if how.startswith("access:dim:"): ok = any(k == "go" and i.endswith(item) for k, i, *_ in mine)
            elif how.startswith("code:"): ok = any(k == "catch" and CATCH.get(i.partition("@")[2]) == s["item"] for k, i, *_ in mine)
            elif how.startswith("loot:") and ":entities/" in how: ok = any(k == "hunt" and i == how[5:].replace("entities/", "") for k, i, *_ in mine)
            elif how.startswith("world:"): ok = any(k in ("mine", "find") and i.partition("@")[0] in (how[6:], s["item"]) for k, i, *_ in mine)
            else: ok = any(k == "make" and i == how for k, i, *_ in mine)
            if not ok: bad.append(f"age {name}: route.json has {s['item']} by {how}, the table does not")
        if not any(k == "close" and i == a["proof"]["item"] for k, i, *_ in mine): bad.append(f"age {name}: route.json ends with {a['proof']['item']}")
        d = a["deed"]
        if d and not any(k == "kill" and i in [f"{e}@{d['tier']}" for e in d["entities"]] for k, i, *_ in mine): bad.append(f"age {name}: no deed of route.json for tier {d['tier']}")
    return bad


def compare(route, path=SHORT):
    if not os.path.exists(path): return [], "; NOT compared with route.json, which is not here yet"
    with open(path, encoding="utf-8") as f: return misses(route, json.load(f)), "; every milestone of route.json is in it"


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("build"); ap.add_argument("--short", default=SHORT); ap.add_argument("--route", default=ROUTE); ap.add_argument("--chapters"); ap.add_argument("--out")
    a = ap.parse_args()
    if lack := static_check.find_pack(): sys.exit("\n".join(lack))
    import packdata, ways
    pack = packdata.load(a.build); route = read(a.route)
    k = Walker(pack, ways.build(pack), json.load(open(a.chapters, encoding="utf-8")) if a.chapters else None); bad = k.play(route); gap, note = compare(route, a.short); bad += gap
    if a.out: open(a.out, "w", encoding="utf-8", newline="\n").write("".join(" ".join(map(str, l)) + "\n" for l in k.lines))
    for b in bad: print("BAD ", b)
    pages = [k.chapters[q][0] for q in k.quests if q in k.chapters] if k.chapters else []
    pages = {p for p in pages if pages.count(p) > 5}
    if k.chapters: print("quests of these pages that the route leaves out:", *sorted(q for q, v in k.chapters.items() if v[0] in pages and q not in k.quests))
    print(f"{len(route)} steps, {sum(x[2] == 'make' for x in route)} recipes, {len(k.quests)} quests, ages {' '.join(dict.fromkeys(x[1] for x in route))}{note if not gap else ''}")
    print("RESULT:", f"{len(bad)} wrong" if bad else "the route works on paper")
    return 1 if bad else 0


if __name__ == "__main__": sys.exit(main())
