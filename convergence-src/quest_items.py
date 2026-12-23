"""Makes item names in quest text act like the items: hovering shows the tooltip, clicking or R/U opens EMI (mod `questitems`).
A name is linked when it is an item's exact English name: always when it has two words or more ("Brass Ingot"), and for one word
only when the text already sets it apart with a colour ("&6Firebox&r"). Names several items share go to the quest's own mod,
then vanilla, then Create; if none of those fits, the name stays plain."""
import collections, contextlib, glob, io, json, os, re, zipfile
import quest_art as art

COLOR = dict(zip("0123456789abcdef", """black dark_blue dark_green dark_aqua dark_red dark_purple gold gray dark_gray blue green aqua red
light_purple yellow white""".split()))
FORMAT = {"k": "obfuscated", "l": "bold", "m": "strikethrough", "n": "underlined", "o": "italic"}
PLAIN = "#E6CF8E"  # an item name in uncoloured text
SKIP = {"Smithing Template", "Banner Pattern", "Music Disc"}  # shared by many different things
_NAMES = _LONG = None
LINKED = collections.Counter()


def _load():
    global _NAMES, _LONG
    lang = {}

    def scan(z):
        for n in z.namelist():
            if n.endswith("/lang/en_us.json") and n.startswith("assets/"):
                with contextlib.suppress(ValueError):
                    lang.update({k: v for k, v in json.loads(z.read(n).decode("utf-8-sig")).items() if isinstance(v, str)})
            elif n.endswith(".jar"):
                with contextlib.suppress(zipfile.BadZipFile):
                    scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
    scan(zipfile.ZipFile(art.VAN))
    for f in sorted(glob.glob(f"{art.MODS}/*.jar")):
        if not os.path.basename(f).startswith("convergence-"):
            scan(zipfile.ZipFile(f))
    for f in sorted(glob.glob(f"{art.BUILD}/assets/*/lang/en_us.json")):  # this pack's own renames
        lang.update(json.load(open(f, encoding="utf-8")))
    hidden = {v["id"] for v in json.load(open(f"{art.BUILD}/data/c/tags/item/hidden_from_recipe_viewers.json", encoding="utf-8"))["values"]}
    names = collections.defaultdict(list)
    for i in sorted(open(f"{art.HERE}/registered_items.txt", encoding="utf-8").read().split()):
        ns, p = i.split(":")
        k = p.replace("/", ".")
        n = lang.get(f"item.{ns}.{k}") or lang.get(f"block.{ns}.{k}")
        if n and i not in hidden and len(n) > 2 and "\u00a7" not in n and "%" not in n and n not in SKIP:
            names[n].append(i)
    _NAMES = names
    # every name of two words or more, found by its first word; longest first
    _LONG = collections.defaultdict(list)
    for n in names:
        if " " in n:
            _LONG[n.split(" ")[0]].append(n)
    for v in _LONG.values():
        v.sort(key=len, reverse=True)


def item_named(name, near):
    """The item with this name (or its plural), or None."""
    for n in (name, name[:-1] if name.endswith("s") else None):
        ids = _NAMES.get(n) if n else None
        if ids:
            for ns in ([ids[0].split(":")[0]] if len(ids) == 1 else [*near, "minecraft", "create"]):
                hit = [i for i in ids if i.startswith(ns + ":")]
                if hit:
                    return hit[0]
    return None


def _cut(text, coloured, near):
    """Split a run of text into (text, item or None)."""
    whole = text.strip()
    if coloured and (i := item_named(whole, near)):
        at = text.index(whole)
        return [(text[:at], None), (whole, i), (text[at + len(whole):], None)]
    out, last = [], 0
    pos = 0
    while m := re.compile(r"[A-Z][\w'-]*").search(text, pos):
        pos = m.end()
        if m.start() and (text[m.start() - 1].isalnum() or text[m.start() - 1] in "'-:_"):
            continue
        for n in _LONG.get(m[0], ()):
            end = m.start() + len(n)
            if text.startswith(n, m.start()):
                if text[end:end + 1] == "s" and not text[end + 1:end + 2].isalnum():
                    end += 1
                if text[end:end + 1].isalnum():
                    continue
                if i := item_named(n, near):
                    out += [(text[last:m.start()], None), (text[m.start():end], i)]
                    last = pos = end
                    break
    return out + [(text[last:], None)]


def link(line, near):
    """A description line with its item names turned into items, as a text component; unchanged when it names none."""
    if _NAMES is None:
        _load()
    if "{" in line or not line.strip():
        return line
    runs, style, buf = [], {}, ""
    i = 0
    while i < len(line):
        c = line[i]
        if c == "\\" and i + 1 < len(line):
            buf += line[i + 1]
            i += 2
            continue
        m = re.match(r"&([0-9a-fk-or])", line[i:])
        if not m:
            buf += c
            i += 1
            continue
        if buf:
            runs.append((buf, style))
            buf = ""
        k = m[1]
        style = {} if k == "r" else {"color": COLOR[k]} if k in COLOR else {**style, FORMAT[k]: True}
        i += 2
    if buf:
        runs.append((buf, style))
    out, hits = [""], 0
    for text, st in runs:
        for t, item in _cut(text, bool(st), near):
            if not t:
                continue
            part = {"text": t, **st}
            if item:
                hits += 1
                LINKED[item] += 1
                part.setdefault("color", PLAIN)
                part["hoverEvent"] = {"action": "show_item", "contents": {"id": item, "count": 1}}
            out.append(part if len(part) > 1 else t)
    return json.dumps(out, ensure_ascii=False, separators=(",", ":")) if hits else line
