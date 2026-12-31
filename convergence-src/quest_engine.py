"""Engine for the Convergence quest book: DSL (chapter/Q), SNBT writer, sanity checks. Content lives in qc_*.py."""
import glob, hashlib, io, json, os, re, sys, zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
if HERE not in sys.path:
    sys.path.insert(0, HERE)
from pack_paths import MODS
import quest_art as art
import quest_items
import quest_rewards

refs = {"items": set(), "entities": set()}
GROUPS, CH = [], []


def hid(key):
    # FTB Quests ids are signed 64-bit: with the top bit set the game swaps in a random id, which drops the
    # quest's text and every link to it. Clearing that bit keeps ids stable and in range.
    n = int(hashlib.sha1(("convergence:" + key).encode()).hexdigest()[:16], 16) & 0x7FFFFFFFFFFFFFFF
    return f"{n or 1:016X}"


class L(int):
    pass


def snbt(v, ind=0):
    t = "\t"
    if isinstance(v, bool):
        return "true" if v else "false"
    if isinstance(v, L):
        return f"{int(v)}L"
    if isinstance(v, float):
        return f"{v}d"
    if isinstance(v, int):
        return str(v)
    if isinstance(v, str):
        return json.dumps(v, ensure_ascii=False)
    if isinstance(v, list):
        if not v:
            return "[ ]"
        if all(isinstance(x, str) for x in v):
            return "[" + ", ".join(snbt(x) for x in v) + "]"
        return "[\n" + "\n".join(t * (ind + 1) + snbt(x, ind + 1) for x in v) + "\n" + t * ind + "]"
    if isinstance(v, dict):
        body = "\n".join(f"{t * (ind + 1)}{k}: {snbt(x, ind + 1)}" for k, x in v.items())
        return "{\n" + body + "\n" + t * ind + "}"
    raise TypeError(v)


def group(key, title):
    GROUPS.append((key, title))


def chapter(key, title, icon, grp, subtitle, quests, xp=25, shape="rsquare", accent=art.BRASS, icons=None, extra_images=(), links=()):
    CH.append(dict(key=key, title=title, icon=icon, group=grp, subtitle=subtitle, quests=quests, xp=xp, shape=shape,
                   accent=accent, icons=icons or [icon, icon], extra_images=list(extra_images), links=list(links)))


def Q(key, task, title=None, desc="", deps=(), x=0.0, y=0.0, size=1.0, sh=None, xp=None, sub=None, opt=False,
      hide=False, hvis=False, rw=None, icon=None, scale=None, nxt=()):
    """nxt: quests to point to under "Next" besides the ones this quest unlocks (keys separated by spaces)."""
    return dict(key=key, task=task, title=title, desc=desc, deps=[deps] if isinstance(deps, str) else list(deps),
                x=float(x), y=float(y), size=float(size), sh=sh, xp=xp, sub=sub, opt=opt, hide=hide, hvis=hvis,
                rw=rw, icon=icon, scale=scale, nxt=nxt.split() if nxt else [])


def esc(v):
    """FTB reads & as the start of a colour code, so a plain "&" (before a space or at the end) must be written \\&."""
    if isinstance(v, list):
        return [esc(x) for x in v]
    if v.startswith('["",'):  # a text component: colours are not written as codes there
        return v
    return re.sub(r"(?<!\\)&(?=\s|$)", r"\\&", v)


def bad_text(s):
    """Why FTB's text parser would reject this line, or None."""
    if s.startswith('["",'):
        return None if isinstance(json.loads(s), list) else "broken text component"
    i = 0
    while i < len(s):
        if s[i] == "\\":
            i += 2
            continue
        if s[i] in "&\u00a7" and not re.match(r"[0-9a-fk-or]|#[0-9A-Fa-f]{6}", s[i + 1:]):
            return "bare & or unknown colour code"
        i += 1
    return None


def strip_codes(s):
    return re.sub(r"&[0-9a-fk-or]", "", s)


_names = {}


def _real_names():
    """Every mod's English names, with the pack's own renames on top."""
    def scan(z):
        for n in z.namelist():
            if n.endswith(".jar"):
                try:
                    scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
                except zipfile.BadZipFile:
                    pass
            elif re.fullmatch(r"assets/[^/]+/lang/en_us\.json", n):
                try:
                    _names.update(json.loads(z.read(n).decode("utf-8-sig", "replace"), strict=False))
                except ValueError:
                    pass
    for f in sorted(glob.glob(os.path.join(glob.escape(MODS), "*.jar"))):
        if not os.path.basename(f).startswith("convergence"):
            scan(zipfile.ZipFile(f))
    if "item.thaumaturge.goggles_revealing" not in _names:
        sys.exit(f"The other mods' names are missing from {MODS}: set PACK_MODS to a folder with all mods, or quests get names made from ids.")
    for f in glob.glob(os.path.join(HERE, "build-data", "assets", "*", "lang", "en_us.json")):
        _names.update(json.load(open(f, encoding="utf-8")))


def nice(rid):
    """The name the game shows for an item, block or creature; made from the id when the mod has none."""
    if not _names:
        _real_names()
    k = rid.replace(":", ".").replace("/", ".")
    name = next((_names[t + k] for t in ("item.", "block.", "entity.") if isinstance(_names.get(t + k), str)), None)
    if name and "%" not in name and name != "Smithing Template":
        return re.sub("\u00a7.", "", name).strip()
    return rid.split(":")[1].replace("_", " ").title()


def quest_title(q):
    kind = q["task"].split(":")[0]
    if q["title"] is None and kind in ("item", "kill"):
        return nice(q["task"].split(":", 1)[1].split("*")[0].split("+")[0])
    return q["title"]


NO_NEXT = {"goals", "web", "flow"}  # pages that show the other chapters


def next_lines():
    """Quest key -> a line with links to the quests that come after it: the same chapter first, side quests only when nothing else follows."""
    where = {q["key"]: (c, q) for c in CH for q in c["quests"]}
    after = {k: list(q["nxt"]) for k, (c, q) in where.items()}
    for k, (c, q) in where.items():
        for d in q["deps"] if c["key"] not in NO_NEXT else ():
            if k not in after.setdefault(d, []):
                after[d].append(k)
    out = {}
    for k, ns in after.items():
        if k not in where or where[k][0]["key"] in NO_NEXT:
            continue
        said = where[k][1]["nxt"]
        ns = sorted(ns, key=lambda n: (n not in said, where[n][0] is not where[k][0], where[n][1]["opt"]))
        main = [n for n in ns if n in said or not where[n][1]["opt"]]
        main = [n for n in main if n in said or where[n][0] is where[k][0]] or main
        line = ["", {"text": "Next: ", "color": "gold"}]
        for i, n in enumerate((main or ns)[:3]):
            line += [", "] * (i > 0) + [{"text": strip_codes(quest_title(where[n][1])), "color": "#9FD8E8", "underlined": True,
                                          "clickEvent": {"action": "change_page", "value": hid("q/" + n)}}]
        if len(line) > 2:
            out[k] = json.dumps(line, ensure_ascii=False, separators=(",", ":"))
    return out


def with_next(desc, line):
    """The line goes at the end of the first page, where everybody sees it."""
    if not line:
        return desc
    at = desc.index("{@pagebreak}") if "{@pagebreak}" in desc else len(desc)
    while at and not desc[at - 1]:
        at -= 1
    return desc[:at] + ["", line] + desc[at:]


def expand_desc(d, near=()):
    """Description lines for the book. near: the mods to look in first when several items share a name."""
    out = []
    lines = d if isinstance(d, list) else d.split("\n")
    lines = [x for ln in lines for x in ln.replace("{@pagebreak}", "\n---\n").split("\n")]
    for ln in lines:
        if ln == "---":
            out.append("{@pagebreak}")
        elif ln.startswith("@card:"):
            r = art.card_recipe(ln[6:])
            if r:
                out += [art.tag(r[0]), ""]
        elif ln.startswith("@recipe:"):
            r = art.card_item(ln[8:])
            if r:
                out += [art.tag(r[0]), ""]
        elif ln.startswith("@img:"):
            out += [art.tag(ln[5:]), ""]
        elif ln.startswith("@div"):
            out.append(art.tag("div_" + (ln[5:] or "brass")))
        else:
            out.append(quest_items.link(ln, near))
    return out


# ------------------------------------------------------------------ output
def picture(name, left, top, width):
    """A chapter picture, given its top left corner and width in quest-grid units.
    FTB Quests places pictures by their centre, and draws their size at 6/7 of the grid step (button without its gap)."""
    nw, nh = art.MADE[name]
    height = width * nh / nw
    return {"height": round(height * 7 / 6, 3), "image": f"convergence:textures/quests/{name}.png", "rotation": 0.0,
            "width": round(width * 7 / 6, 3), "x": round(left + width / 2, 3), "y": round(top + height / 2, 3)}


def open_book(OUT):
    """A hidden chapter with one quest and no tasks. The game completes it by itself when a player joins, and every quest that has
    dependencies needs only one of them, with this chapter among them. FTB Quests' "flexible" mode is not enough: it counts
    progress early, but completes a quest (and lets you claim it) only once its dependencies are met. This way every quest
    is open from the start while the lines, the "Next" links and the dependency lists stay. The dependency is the chapter
    and not its quest, because the book lists and draws only quests."""
    cid = hid("c/open")
    ch = {"always_invisible": True, "default_hide_dependency_lines": False, "default_quest_shape": "", "disable_toast": True,
          "filename": "open", "group": "", "icon": {"id": "minecraft:spyglass"}, "id": cid, "order_index": 0, "quest_links": [],
          "quests": [{"disable_toast": True, "id": hid("q/open"), "x": 0.0, "y": 0.0}]}
    open(f"{OUT}/chapters/open.snbt", "w", encoding="utf-8", newline="\n").write(snbt(ch) + "\n")
    return cid


def write_all(OUT, REFS):
    bad = quest_rewards.problems(CH)
    if bad:
        raise SystemExit("rewards:\n  " + "\n  ".join(bad))
    os.makedirs(f"{OUT}/chapters", exist_ok=True)
    os.makedirs(f"{OUT}/lang", exist_ok=True)
    for f in os.listdir(f"{OUT}/chapters"):
        if f.endswith(".snbt"):
            os.remove(f"{OUT}/chapters/{f}")
    art.divider("div_brass", art.BRASS)
    art.divider("div_magic", (170, 110, 220))
    art.divider("div_green", (110, 190, 100))
    alias = {}
    for c in CH:
        for q in c["quests"]:
            if q["key"] in alias:
                raise SystemExit("duplicate quest key " + q["key"])
            alias[q["key"]] = hid("q/" + q["key"])
    gid = {k: hid("group/" + k) for k, _ in GROUPS}
    data = {"default_autoclaim_rewards": "disabled", "default_consume_items": False, "default_quest_disable_jei": False,
            "default_quest_shape": "circle", "default_reward_team": False, "detection_delay": 20, "disable_gui": False,
            "drop_loot_crates": False, "emergency_items_cooldown": 300, "grid_scale": 0.5,
            "icon": {"id": "create:creative_blaze_cake"}, "lock_message": "",
            "loot_crate_no_drop": {"boss": 0, "monster": 600, "passive": 4000}, "pause_game": False,
            "progression_mode": "flexible", "show_lock_icons": True, "version": 13}
    open(f"{OUT}/data.snbt", "w", encoding="utf-8", newline="\n").write(snbt(data) + "\n")
    open(f"{OUT}/chapter_groups.snbt", "w", encoding="utf-8", newline="\n").write(snbt({"chapter_groups": [{"id": gid[k]} for k, _ in GROUPS]}) + "\n")
    LANG = {"file.0000000000000001.title": "Create: Convergence"}
    for k, t in GROUPS:
        LANG[f"chapter_group.{gid[k]}.title"] = t
    nq = nimg = 0
    stats = []
    follow = next_lines()
    always = open_book(OUT)
    LANG[f"chapter.{always}.title"] = "Open"
    LANG[f"quest.{hid('q/open')}.title"] = "Open"
    for order, c in enumerate(CH):
        cid = hid("c/" + c["key"])
        LANG[f"chapter.{cid}.title"] = c["title"]
        LANG[f"chapter.{cid}.chapter_subtitle"] = [c["subtitle"]]
        refs["items"].add(c["icon"])
        quests = []
        for q in c["quests"]:
            qid = alias[q["key"]]
            tasks = []
            kinds = set()
            for i, spec in enumerate(q["task"].split("+")):
                kind, _, arg = spec.partition(":")
                kinds.add(kind)
                n = 1
                if "*" in arg:
                    arg, n = arg.split("*")
                    n = int(n)
                tid = hid(f"t/{q['key']}/{i}")
                if kind == "item":
                    # the amount belongs to the task: FTB Quests does not look at the count of the item
                    tasks.append({**({"count": L(n)} if n > 1 else {}), "id": tid, "item": {"count": 1, "id": arg}, "type": "item"})
                    refs["items"].add(arg)
                elif kind == "kill":
                    arg, _, data = arg.partition("~")   # "kill:<creature>~{data}": only one that carries this data
                    tasks.append({"entity": arg, "id": tid, **({"nbt_filter": data} if data else {}), "type": "kill", "value": L(n)})
                    refs["entities"].add(arg)
                elif kind == "dim":
                    tasks.append({"dimension": arg, "id": tid, "type": "dimension"})
                elif kind == "adv":
                    tasks.append({"advancement": arg, "criterion": "", "id": tid, "type": "advancement"})
                elif kind == "check":
                    tasks.append({"id": tid, "type": "checkmark"})
                else:
                    raise SystemExit("bad task " + spec)
            kind = q["task"].split(":")[0]
            e = {}
            deps = []
            for d in q["deps"]:
                if d not in alias:
                    raise SystemExit(f"{q['key']}: unknown dependency {d}")
                deps.append(alias[d])
            if deps:
                e["dependencies"] = deps + [always]
                e["dependency_requirement"] = "one_completed"
            if q["hide"]:
                e["hide_dependency_lines"] = True
            if q["hvis"]:
                e["hide_until_deps_visible"] = True
            icon = q["icon"] or (c["icon"] if kind == "check" else None)
            if icon:
                e["icon"] = {"id": icon}
                refs["items"].add(icon)
            if q["scale"]:
                e["icon_scale"] = float(q["scale"])
            e["id"] = qid
            if q["opt"]:
                e["optional"] = True
            rewards = []
            for j, (rid, cnt) in enumerate(quest_rewards.rewards(c, q)):
                rewards.append({"count": cnt, "id": hid(f"r/{q['key']}/{j}"), "item": {"count": 1, "id": rid}, "type": "item"})
                refs["items"].add(rid)
            xp = quest_rewards.xp(c, q)
            if xp:
                rewards.append({"id": hid("r/" + q["key"]), "type": "xp", "xp": int(xp)})
            e["rewards"] = rewards
            shape = q["sh"]
            if not shape:
                if kind == "kill":
                    shape = "octagon" if q["size"] >= 1.25 else "pentagon"
                elif q["opt"]:
                    shape = "diamond"
                elif q["size"] >= 1.5:
                    shape = "gear"
            if shape:
                e["shape"] = shape
            if q["size"] != 1.0:
                e["size"] = q["size"]
            e["tasks"] = tasks
            e["x"], e["y"] = q["x"], q["y"]
            quests.append(e)
            title = quest_title(q)
            if title:
                LANG[f"quest.{qid}.title"] = title
            if q["sub"]:
                LANG[f"quest.{qid}.quest_subtitle"] = q["sub"]
            if q["desc"]:
                desc = expand_desc(q["desc"], list(dict.fromkeys(re.findall(r"item:(\w+):", q["task"]))))
                LANG[f"quest.{qid}.quest_desc"] = with_next(desc, follow.get(q["key"]))
            nq += 1
        # banner above the quests
        xs = [q["x"] for q in c["quests"]] + [l[1] for l in c["links"]]
        ys = [q["y"] - q["size"] / 2 for q in c["quests"]] + [l[2] - 1 for l in c["links"]]
        bn = "bn_" + c["key"]
        art.banner(bn, strip_codes(c["title"]).replace("\u00b7", "-"), strip_codes(c["subtitle"]).replace("\u00b7", "-"), c["icons"], c["accent"])
        bw = 8.25
        # clear of the page's own art as well, and centred on it when the art is the page
        mid, top = (min(xs) + max(xs)) / 2, min([min(ys) - 2.6] + [iy - 2.2 for _, _, iy, _ in c["extra_images"]])
        for _, ix, _, iw in c["extra_images"]:
            if len(c["extra_images"]) == 1 and iw > max(xs) - min(xs):
                mid = ix + iw / 2
        images = [picture(bn, mid - bw / 2, top, bw)]
        for name, ix, iy, iw in c["extra_images"]:
            images.append(picture(name, ix, iy, iw))
        nimg += len(images)
        # the same quest shown on a second page, with its live progress; lines are drawn on the page's own art instead
        links = [{"hide_dependency_lines": True, "id": hid(f"l/{c['key']}/{k}/{n}"), "linked_quest": alias[k], "x": float(x), "y": float(y), **more}
                 for n, (k, x, y, more) in enumerate(((*l, {})[:4] for l in c["links"]))]
        ch = {"default_hide_dependency_lines": False, "default_quest_shape": c["shape"], "filename": c["key"],
              "group": gid[c["group"]], "icon": {"id": c["icon"]}, "id": cid, "images": images, "order_index": order,
              "progression_mode": "flexible", "quest_links": links, "quests": quests}
        open(f"{OUT}/chapters/{c['key']}.snbt", "w", encoding="utf-8", newline="\n").write(snbt(ch) + "\n")
        stats.append((c["key"], len(quests)))
    LANG = {k: esc(v) for k, v in LANG.items()}
    open(f"{OUT}/lang/en_us.snbt", "w", encoding="utf-8", newline="\n").write(snbt(LANG) + "\n")
    json.dump({k: sorted(v) for k, v in refs.items()}, open(REFS, "w", encoding="utf-8", newline="\n"), indent=1)
    return nq, nimg, stats


# ------------------------------------------------------------------ sanity
def strip_strings(s):
    return re.sub(r'"(?:[^"\\]|\\.)*"', '""', s)


def check(OUT):
    errs = []
    ids, deps = {}, []
    for f in sorted(os.listdir(f"{OUT}/chapters")):
        s = open(f"{OUT}/chapters/{f}", encoding="utf-8").read()
        t = strip_strings(s)
        for a, b in ("{}", "[]"):
            if t.count(a) != t.count(b):
                errs.append(f"{f}: unbalanced {a}{b}")
        for m in re.finditer(r'\bid: "([0-9A-F]{16})"', s):
            if m.group(1) in ids:
                errs.append(f"duplicate id {m.group(1)} in {f} and {ids[m.group(1)]}")
            ids[m.group(1)] = f
            if m.group(1)[0] in "89ABCDEF":
                errs.append(f"{f}: id {m.group(1)} is out of FTB Quests' range")
        deps += [(f, d) for d in re.findall(r'linked_quest: "([0-9A-F]{16})"', s)]
        for m in re.finditer(r"dependencies: \[([^\]]*)\]", s):
            deps += [(f, d) for d in re.findall(r'"([0-9A-F]{16})"', m.group(1))]
    for f, d in deps:
        if d not in ids:
            errs.append(f"{f}: dependency {d} does not exist")
    always = hid("c/open")
    for f in sorted(os.listdir(f"{OUT}/chapters")):  # nothing may wait for another quest, and everything gives something
        s = open(f"{OUT}/chapters/{f}", encoding="utf-8").read()
        waits = s.count("dependencies: [")
        if not waits == s.count(f'"{always}"]') == s.count('dependency_requirement: "one_completed"'):
            errs.append(f"{f}: a quest can only be done after another one")
        if f != "open.snbt" and s.count("rewards: [") != s.count("tasks: ["):
            errs.append(f"{f}: a quest without a reward")
    lang = open(f"{OUT}/lang/en_us.snbt", encoding="utf-8").read()
    if strip_strings(lang).count("{") != strip_strings(lang).count("}"):
        errs.append("lang unbalanced")
    for m in re.finditer(r'^\t([\w.]+): (.*)$', lang, re.M):
        for t in re.findall(r'"(?:[^"\\]|\\.)*"', m.group(2)):
            why = bad_text(json.loads(t))
            w = re.search(r"\{image:\S+ width:(\d+)", t)
            if w and int(w.group(1)) > art.PANEL:
                why = f"image is {w.group(1)} wide, the quest window fits {art.PANEL}"
            if why:
                errs.append(f"{m.group(1)}: {why}: {t[:60]}")
    return errs, len(ids), len(deps)


def overlaps():
    out = []
    for c in CH:
        qs = c["quests"]
        for i, a in enumerate(qs):
            for b in qs[i + 1:]:
                lim = (a["size"] + b["size"]) / 2 * 0.95
                if abs(a["x"] - b["x"]) < lim and abs(a["y"] - b["y"]) < lim:
                    out.append((c["key"], a["key"], b["key"]))
    return out
