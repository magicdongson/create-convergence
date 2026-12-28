#!/usr/bin/env python3
"""Pictures and frame times of the resource packs and the shader's block list, old against new. Nothing starts without --slot, because only one game may run at a time.

    scenes.py check    --old FOLDER            what is missing before a run; starts nothing
    scenes.py pictures --slot --old FOLDER     every scene of Scenes.java with the old and the new look (about 20 minutes, 12 GB)
    scenes.py frames   --slot --old FOLDER     frame times with the old and the new block list in turns, in --runs games one after the other (about 15 minutes each, 12 GB)
    scenes.py compare                          makes the side by side pictures and the table again from the last runs; starts nothing

--old: the minecraft folder of the instance that still has the old packs. It is only read: its packs are copied into testrun/scenes-packs.
Results are in testrun/scenes-out: SCENE.png with old on the left and new on the right, hanging.txt, frames.txt. They show other authors' art, so they stay out of git."""
import argparse, glob, os, shutil, statistics as st, subprocess, sys, zipfile
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.dirname(HERE); INST = os.path.dirname(SRC)
ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
ap.add_argument("what", choices=["check", "pictures", "frames", "compare"]); ap.add_argument("--slot", action="store_true", help="the lead has given the test slot")
ap.add_argument("--old", default=""); ap.add_argument("--heap", default="8"); ap.add_argument("--runs", type=int, default=3); ap.add_argument("--without", action="append", default=[])
a = ap.parse_args()
new = os.path.join(INST, "minecraft"); out = os.path.join(INST, "testrun"); packs = os.path.join(out, "scenes-packs"); res = os.path.join(out, "scenes-out")
ASHEN, FIXES, SHADER = "Ashen Bundle (dino magic).zip", "Convergence Fixes", "Eclipse Convergence.zip"
NEED = 12e9
sys.path.insert(0, os.path.join(INST, "docs", "progression-rework", "tools"))
from static_check import free_memory  # noqa: E402


def shader_differences():
    x, y = (zipfile.ZipFile(os.path.join(f, "shaderpacks", SHADER)) for f in (a.old, new))
    i, j = ({n.filename: n.CRC for n in z.infolist()} for z in (x, y))
    return sorted(n for n in i.keys() | j.keys() if i.get(n) != j.get(n))


def problems():
    e = []
    if not a.old: return ["--old FOLDER is missing"]
    for f, who in ((a.old, "old"), (new, "new")):
        for n in (f"resourcepacks/{ASHEN}", f"resourcepacks/{FIXES}", f"shaderpacks/{SHADER}"):
            if not os.path.exists(os.path.join(f, n)): e.append(f"{who}: no {f}/{n}")
    if not os.path.exists(os.path.join(new, "shaderpacks", SHADER + ".txt")): e.append(f"no settings {SHADER}.txt")
    for m in ("nexus", "nexustest", "questitems"):
        if not os.path.exists(os.path.join(SRC, m, m + ".jar")): e.append(f"{m}.jar is not built: tools/build.sh nexus nexustest questitems")
    if e: return e
    d = shader_differences()
    if not d: e.append("the old and the new shader pack are the same")
    elif any(not n.endswith("block.properties") for n in d): e.append(f"the shader packs differ in more than the block list, frame times would mix two causes: {d[:5]}")
    if os.path.getsize(os.path.join(a.old, "resourcepacks", ASHEN)) == os.path.getsize(os.path.join(new, "resourcepacks", ASHEN)): e.append("the old and the new bundle have the same size: is --old the right folder?")
    if free_memory() < NEED: e.append(f"{free_memory() / 1e9:.1f} GB of memory free, {NEED / 1e9:.0f} needed")
    return e


def prepare():
    """A copy of the old packs under names of their own; the game adds this folder to its list beside the new ones."""
    if os.path.isdir(packs): shutil.rmtree(packs)
    os.makedirs(packs)
    shutil.copy(os.path.join(a.old, "resourcepacks", ASHEN), os.path.join(packs, "Old Ashen Bundle.zip"))
    shutil.copytree(os.path.join(a.old, "resourcepacks", FIXES), os.path.join(packs, "Old " + FIXES))
    conf = os.path.join(out, "scenes.txt")
    with open(conf, "w", encoding="utf-8") as f: f.write("oldshader " + os.path.abspath(os.path.join(a.old, "shaderpacks", SHADER)) + "\noldpacks " + os.path.abspath(packs) + "\n")
    return conf


def play(name, part, conf, limit):
    # voxy and hdr_mod do not run in a hidden window (HANDOFF.md)
    leave = [x for w in ("voxy", "hdr_mod", *a.without) for x in ("--without", w)]
    cmd = [sys.executable, os.path.join(HERE, "run.py"), name, "Scenes", "--all", *leave, "--heap", a.heap, "--packs", "--shaders", os.path.join(new, "shaderpacks", SHADER), "--script", conf, "--part", part, "--timeout", str(limit)]
    text = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace").stdout
    print(text)
    if "DONE passed=" not in text: print("RESULT: the run did not reach its end"); return False
    good = " failed=0" in text
    print("RESULT:", "passed" if good else "finished with failures, see FAIL above")
    return good


def pairs():
    from PIL import Image, ImageChops, ImageDraw
    shots = os.path.join(out, "scenes-pictures", "screenshots"); n = 0
    for f in sorted(glob.glob(os.path.join(glob.escape(shots), "*_old*.png"))):
        g = f.replace("_old", "_new")
        if not os.path.exists(g): print("no new picture for", os.path.basename(f)); continue
        x, y = Image.open(f).convert("RGB"), Image.open(g).convert("RGB")
        if "_old_" in f and not f.endswith("_00.png"): continue      # of a burst only the first
        im = Image.new("RGB", (x.width + y.width + 6, x.height + 22), (40, 40, 44)); d = ImageDraw.Draw(im)
        im.paste(x, (0, 22)); im.paste(y, (x.width + 6, 22)); d.text((6, 5), "old", fill="white"); d.text((x.width + 12, 5), "new", fill="white")
        im.save(os.path.join(res, os.path.basename(f).replace("_old", ""))); n += 1
    print(n, "pairs in", res)
    lines = []
    for look in ("old", "new"):         # how far each pixel moves during a burst: hanging plants above, standing ones at the bottom
        l = [Image.open(f).convert("L") for f in sorted(glob.glob(os.path.join(glob.escape(shots), f"hanging_{look}_*.png")))]
        if len(l) < 2: continue
        lo = hi = l[0]
        for i in l[1:]: lo, hi = ImageChops.darker(lo, i), ImageChops.lighter(hi, i)
        d = ImageChops.subtract(hi, lo); d.point(lambda v: min(255, v * 4)).save(os.path.join(res, f"hanging_motion_{look}.png"))
        w, h = d.size
        def share(box):
            p = list(d.crop(box).getdata()); return 100 * sum(v > 24 for v in p) / len(p)
        lines.append(f"{look}: moving pixels, hanging plants {share((0, 0, w, int(h * .55))):.2f}%, plants on the ground {share((0, int(h * .8), w, h)):.2f}% ({len(l)} pictures)")
    if lines:
        lines.append("Animated textures and the shader's flicker count as movement too. hanging_motion_*.png shows where it is: a swaying plant has bright edges.")
        open(os.path.join(res, "hanging.txt"), "w", encoding="utf-8").write("\n".join(lines) + "\n"); print("\n".join(lines))


def table(files):
    """Medians per block. The noise is what two blocks of the same look differ by; a difference below twice its error means nothing."""
    keys = ["frame_median", "frame_p95", "frame_p99", "cpu_median", "gpu_median", "gpu_p95"]; rows = []
    for r, f in enumerate(files):
        head, *body = [l.split("\t") for l in open(f, encoding="utf-8").read().splitlines()]
        rows += [dict(zip(head, l), run=r) for l in body]
    if not rows: return ["no frames.tsv"]
    l = [f"{len(files)} games, {len(rows)} blocks, milliseconds", f"{'':14}{'old':>9}{'new':>9}{'new-old':>9}{'percent':>9}{'error':>8}   spread old / new between blocks; new-old in each game"]
    for k in keys:
        v = {w: [float(x[k]) for x in rows if x["look"] == w and float(x[k]) >= 0] for w in ("old", "new")}
        if min(map(len, v.values())) < 2: l.append(f"{k:14}no numbers"); continue
        # old and new are compared inside each game, so that one game being slower as a whole does not count
        per = [st.mean(float(x[k]) for x in rows if x["run"] == r and x["look"] == "new") - st.mean(float(x[k]) for x in rows if x["run"] == r and x["look"] == "old") for r in range(len(files))]
        rest = [st.stdev(q) for r in range(len(files)) for w in ("old", "new") if len(q := [float(x[k]) for x in rows if x["run"] == r and x["look"] == w]) > 1]
        d = st.mean(per); within = st.mean(s * s for s in rest) ** .5; each = len(rows) / len(files) / 2
        err = max(within * (2 / each / len(files)) ** .5, st.stdev(per) / len(per) ** .5 if len(per) > 1 else 0)
        o, n = st.mean(v["old"]), st.mean(v["new"])
        l.append(f"{k:14}{o:9.3f}{n:9.3f}{d:+9.3f}{100 * d / o:+8.1f}%{err:8.3f}   {st.stdev(v['old']):.3f} / {st.stdev(v['new']):.3f}; {', '.join(f'{x:+.3f}' for x in per)}   {'real' if abs(d) > 2 * err else 'within the noise'}")
    means = [st.mean(float(x["frame_median"]) for x in rows if x["run"] == r) for r in range(len(files))]
    l.append("whole games against each other, frame_median: " + ", ".join(f"{x:.3f}" for x in means))
    l.append("The game runs hidden, at idle priority on half of the processors. Compare old with new, not with the frame rate of a normal game. gpu_* is the time on the graphics card.")
    return l


if a.what == "check": print("; ".join(problems()) or "ready"); sys.exit()
os.makedirs(res, exist_ok=True); good = True
if a.what in ("pictures", "frames"):
    bad = problems() + ([] if a.slot else ["no --slot: ask the lead for the test slot first"])
    if bad: sys.exit("not started:\n  " + "\n  ".join(bad))
    conf = prepare()
    if a.what == "pictures": good = play("scenes-pictures", "pictures", conf, 3000)
    else:
        for f in glob.glob(os.path.join(res, "frames-*.tsv")): os.unlink(f)
        for r in range(a.runs):
            good = play("scenes-frames", "frames", conf, 2400) and good
            f = os.path.join(out, "scenes-frames", "frames.tsv")
            if os.path.exists(f): shutil.copy(f, os.path.join(res, f"frames-{r + 1}.tsv"))
if a.what != "frames": pairs()
if a.what != "pictures":
    text = "\n".join(table(sorted(glob.glob(os.path.join(res, "frames-*.tsv"))))); print(text)
    open(os.path.join(res, "frames.txt"), "w", encoding="utf-8").write(text + "\n")
sys.exit(not good)
