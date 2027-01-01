"""Checks everyone's decision log (RULES.md, "Decision log") and writes one index of all of them.

    python docs/progression-rework/tools/decisions.py              check every log
    python docs/progression-rework/tools/decisions.py --own qa     only this log; other agents' logs may still be missing on your branch
    python docs/progression-rework/tools/decisions.py --index      check, then write decisions/INDEX.md (the lead does this after a merge)

Wrong: a missing log, a number twice or out of order, a field missing or empty, a date or status nobody can read, "Replaced by" to an entry
that does not exist, an entry that git history knows and the logs no longer hold. Only noted: a title or choice that was changed later.
static_check.py runs this as its check "decisions". Exit 0: fine. 1: something is wrong.
"""
import argparse, datetime, os, re, subprocess, sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", ".."))
AGENTS = ["lead", "progression", "recipes", "combat", "visuals", "qa", "world", "equipment", "quests", "ui", "combine", "loot", "tbworld", "tbclass", "fight", "looks", "nexus", "pipes", "tomes"]
FIELDS = ["Date, status", "Decided by", "Choice", "Why", "Instead of", "Where", "To change it"]
REL = "docs/progression-rework/decisions"
HEAD = re.compile(r"^### ((?:V\d+-)?[A-Z]+-\d+):[ \t]*(.*)$")
STATUS = re.compile(r"(Active|Proposed|Undone|Replaced by ((?:V\d+-)?[A-Z]+-\d+))\b")


def entries(text):
    """[(id, title, {field: text})] in the order of the file. A field goes on until the next one starts."""
    out, field = [], None
    for ln in text.splitlines():
        if m := HEAD.match(ln): out.append((m[1], m[2].strip(), {})); field = None
        elif ln.startswith("#"): field = None; out.append(("", ln, {}))
        elif out and (m := re.match(r"^- (" + "|".join(FIELDS) + r"):[ \t]*(.*)$", ln)): field = m[1]; out[-1][2].setdefault(field, []).append(m[2].strip())
        elif out and field and ln.strip(): out[-1][2][field][-1] += " " + ln.strip()
    return out


def git(root, *a, data=None):
    r = subprocess.run(["git", "-C", root, *a], capture_output=True, input=data)
    if r.returncode: raise RuntimeError(f"git {a[0]}: " + r.stderr.decode("utf-8", "replace")[-300:])
    return r.stdout


def history(root):
    """{id: (time it first appeared, title, choice, file)} over every commit that leads to HEAD, merged branches included."""
    seen, blobs = {}, set()
    log = git(root, "log", "--full-history", "-m", "--reverse", "--date-order", "--format=%H %ct", "HEAD", "--", REL).decode().split("\n")
    for ln in dict.fromkeys(x for x in log if x):
        commit, when = ln.split()
        for f in git(root, "ls-tree", "-r", commit, "--", REL + "/").decode("utf-8").splitlines():
            meta, path = f.split("\t"); blob = meta.split()[2]
            if blob in blobs or not path.endswith(".md") or path.endswith("INDEX.md"): continue
            blobs.add(blob)
            for i, title, d in entries(git(root, "cat-file", "blob", blob).decode("utf-8", "replace")):
                if i: seen.setdefault(i, (int(when), title, " ".join(d.get("Choice", [])), os.path.basename(path)))
    return seen


def check(root=ROOT, own=None):
    """({key: what is wrong}, note, [(id, title, fields, file, time)])"""
    bad, logs, all_, changed = {}, {}, [], []
    folder = os.path.join(root, REL)
    for f in sorted(os.listdir(folder)) if os.path.isdir(folder) else []:
        if f.endswith(".md") and f != "INDEX.md": logs[f[:-3]] = entries(open(os.path.join(folder, f), encoding="utf-8").read())
    for a in [own] if own else AGENTS:
        if a not in logs: bad[f"{a} file"] = f"decisions/{a}.md is missing"
        elif not any(i for i, *_ in logs[a]): bad[f"{a} empty"] = f"decisions/{a}.md holds no entry"
    for a in logs:
        if a not in AGENTS and not re.match(r"v\d+-[a-z]+$", a) and not own:   # v6-quests.md: the logs of the sixth round
            bad[f"{a} file"] = f"decisions/{a}.md belongs to no agent; expected: " + ", ".join(AGENTS)
    past = history(root); known = {i for log in logs.values() for i, *_ in log}; titles = {t for log in logs.values() for _, t, _ in log}
    for a, log in logs.items():
        if own and a != own: continue
        last, had = 0, set()
        for i, title, d in log:
            if not i:
                if title.startswith("###"): bad[f"{a} {title}"] = f"decisions/{a}.md: not a heading of the form '### {a.upper()}-001: Title': {title[:80]}"
                continue
            name, no = i.rsplit("-", 1); no = int(no)
            short = re.sub(r"^v\d+-", "", a)   # v6-mobs.md may call its entries MOBS-001, as long as there is no mobs.md
            if name != a.upper() and (short in logs or name != short.upper()): bad[i + " name"] = f"{i} stands in decisions/{a}.md, whose entries are called {a.upper()}-..."
            if i in had: bad[i + " twice"] = f"{i} is there twice in decisions/{a}.md"
            elif no <= last: bad[i + " order"] = f"{i} comes after {name}-{last:03}: numbers must rise"
            had.add(i); last = max(last, no)
            e = [f for f in FIELDS if not any(d.get(f, []))]
            if not title: e.insert(0, "title")
            if e: bad[i + " fields"] = f"{i} lacks: " + "; ".join(e)
            e = [f for f in FIELDS if len(d.get(f, [])) > 1]
            if e: bad[i + " double"] = f"{i} has a field twice: " + "; ".join(e)
            if any(d.get("Date, status", [])):
                date, _, status = d["Date, status"][0].partition(","); m = STATUS.match(status.strip())
                try: datetime.date.fromisoformat(date.strip())
                except ValueError: bad[i + " date"] = f"{i}: '{date}' is no date like 2026-12-27"
                if not m: bad[i + " status"] = f"{i}: status '{status.strip()[:60]}' is not Active, Proposed, Replaced by ID or Undone"
                elif m[2] == i: bad[i + " replaced"] = f"{i} is replaced by itself"
                elif m[2] and m[2] not in known: bad[i + " replaced"] = f"{i} is replaced by {m[2]}, which no log holds"
            old = past.get(i)
            if old and (old[1] != title or old[2] != " ".join(d.get("Choice", []))): changed.append(i)
            all_.append((i, title, d, a + ".md", old[0] if old else 9e18))
    for i, (_, title, _, f) in past.items():
        if i not in known and title not in titles and (not own or f == own + ".md"): bad[i + " deleted"] = f"{i} ({title}) was in decisions/{f} and is gone: entries are never deleted, set the status instead"
    note = f"{len(all_)} decisions in {len(logs) if not own else 1} logs"
    if changed: note += "; title or choice changed after the first commit, look if that should have been a new entry: " + ", ".join(sorted(changed))
    return bad, note, all_


def index(all_, path):
    """Newest first: by date, then by when the entry was first committed, then by number."""
    def cell(x): return x.replace("|", "\\|").strip()

    def status(d): return m[0] if (m := STATUS.search(d.get("Date, status", [""])[0])) else "?"

    def who(d):                                        # without the quotes and remarks, which stay in the log
        t = re.sub(r"\s*\([^()]*\)", "", d.get("Decided by", ["?"])[0])
        return re.split(r"[:;]|\. ", t)[0].strip(" .") or "?"

    def date(d): return d.get("Date, status", [""])[0].partition(",")[0].strip()
    rows = sorted(all_, key=lambda e: (date(e[2]), e[4], int(e[0].split("-")[-1]), e[0]), reverse=True)
    n = {}
    for e in rows: k = status(e[2]).split(" by ")[0]; n[k] = n.get(k, 0) + 1
    text = ["# All decisions", "", "Made by `tools/decisions.py --index` from the logs in this folder. Do not edit it: change the log.", "",
            f"{len(rows)} decisions: " + ", ".join(f"{v} {k.lower()}" for k, v in sorted(n.items())) + ". Newest first.", "",
            "| No. | Date | Decision | Decided by | Status |", "|---|---|---|---|---|"]
    text += [f"| [{i}]({f}) | {date(d)} | {cell(t)} | {cell(who(d))} | {status(d)} |" for i, t, d, f, _ in rows]
    open(path, "w", encoding="utf-8", newline="\n").write("\n".join(text) + "\n")


if __name__ == "__main__":
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--own", choices=AGENTS); ap.add_argument("--index", action="store_true"); ap.add_argument("--root", default=ROOT, help=argparse.SUPPRESS)
    a = ap.parse_args()
    if a.own and a.index: sys.exit("an index needs every log: leave out --own")
    bad, note, all_ = check(a.root, a.own)
    for x in bad.values(): print("WRONG ", x)
    print(note)
    if a.index: p = os.path.join(a.root, REL, "INDEX.md"); index(all_, p); print("wrote", p)
    print("RESULT:", f"{len(bad)} wrong" if bad else "fine"); sys.exit(bool(bad))
