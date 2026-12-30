#!/usr/bin/env python3
"""Frames, ticks, chunk building and memory of the whole pack with a mod and without it, on copies of one world. See OgPerf.java.

    og_perf.py RUNNER [--name P] [--rounds N] [--without offgrid]     first the world, then N times "off, on, on, off"
    og_perf.py report [--name P]                                      judges the numbers of the last run again

RUNNER is the script that queues the games: it is called as "bash RUNNER full NAME AREA ARGS..." from the root of the project.
--small GB --only a,b,c compares in a game with a few mods.
With --quiet DIR (more than once) those folders are made, as the locks they are, while a game measures, so that no other small test starts;
the game waits up to 6 minutes for that. A run during which another java was busy is marked "busy" and not judged.
"slower" is a difference of more than 5% that is also larger than what two runs of the same kind differ by. Numbers: testrun/P-result.tsv"""
import argparse, os, re, shutil, statistics, subprocess, sys, threading, time
HERE = os.path.dirname(os.path.abspath(__file__)); INST = os.path.dirname(os.path.dirname(HERE)); OUT = os.path.join(INST, "testrun")


def javas(): return subprocess.run(["tasklist", "/fi", "imagename eq java.exe", "/fo", "csv", "/nh"], capture_output=True, text=True, errors="replace").stdout.count("java.exe")


def report(name):
    runs = {}
    for l in open(os.path.join(OUT, name + "-result.tsv"), encoding="utf-8").read().splitlines()[1:]:
        n, side, busy, k, v = l.split("\t")
        if busy == "0": runs.setdefault(k, {}).setdefault(side, []).append(float(v))
    for k, s in runs.items():
        a, b = s.get("off", []), s.get("on", [])
        if not a or not b: print(f"{k:<28} only one side: {s}"); continue
        x, y = statistics.mean(a), statistics.mean(b); noise = max(max(a) - min(a), max(b) - min(b)); d = y - x; pct = 100 * d / x if x else 0
        word = "same" if abs(pct) <= 5 or abs(d) <= noise else "MORE" if d > 0 else "less"
        print(f"{k:<28} without {x:9.2f}  with {y:9.2f}  {pct:+6.1f}%  spread {noise:7.2f}  {word}   ({len(a)}/{len(b)} runs)")


def main():
    p = argparse.ArgumentParser(); p.add_argument("runner"); p.add_argument("--name", default="ogperf"); p.add_argument("--rounds", type=int, default=1)
    p.add_argument("--without", default="offgrid"); p.add_argument("--quiet", action="append", default=[]); p.add_argument("--shaders"); p.add_argument("--part"); p.add_argument("--keep", action="store_true", help="go on with the world and the numbers that are there")
    p.add_argument("--small", metavar="GB", help="a game with a few mods and this heap instead of the whole pack; needs --only"); p.add_argument("--only")
    a = p.parse_args()
    if a.runner == "report": return report(a.name)
    world = os.path.join(OUT, a.name + "-world"); result = os.path.join(OUT, a.name + "-result.tsv")
    env = dict(os.environ, RD="10")

    def start(name, area, *more): return subprocess.run([shutil.which("bash"), a.runner, *(["small", name, area, a.small, "--only", a.only] if a.small else ["full", name, area]), "--timeout", "1150", *more], cwd=INST, env=env).returncode
    if not a.keep or not os.path.isdir(world):
        shutil.rmtree(world, ignore_errors=True)
        if start(a.name + "-make", "Perf", "--part", "make"): sys.exit("the world could not be made")
        shutil.copytree(os.path.join(OUT, a.name + "-make", "saves", "nexustest"), world)
        open(result, "w", encoding="utf-8", newline="\n").write("run\tside\tbusy\tname\tvalue\n")
    done = max([int(l.split("\t")[0]) for l in open(result, encoding="utf-8").read().splitlines()[1:]] or [0])
    for n, side in enumerate(["off", "on", "on", "off"] * a.rounds, done + 1):
        name = f"{a.name}-{n}"; home = os.path.join(OUT, name); shutil.rmtree(home, ignore_errors=True)
        over, seen, mine = threading.Event(), [], []

        def watch():
            while not over.is_set() and not os.path.exists(os.path.join(home, "logs", "latest.log")): time.sleep(2)
            left = list(a.quiet)
            # a small game has one of these places itself
            while len(left) > (1 if a.small else 0) and not over.is_set():
                for d in list(left):
                    try: os.mkdir(d); mine.append(d); left.remove(d)
                    except OSError: pass
                time.sleep(1)
            while not over.is_set() and javas() > 1: time.sleep(3)
            if not over.is_set(): open(os.path.join(home, "quiet"), "w").close()
            while not over.is_set(): seen.append(javas()); time.sleep(5)
        t = threading.Thread(target=watch); t.start()
        try: code = start(name, "OgPerf", "--world", world, *(["--without", a.without] if side == "off" else []), *(["--shaders", a.shaders] if a.shaders else []), *(["--part", a.part] if a.part else []))
        finally:
            over.set(); t.join()
            for d in mine:
                try: os.rmdir(d)
                except OSError: pass
        f = os.path.join(home, "ogperf.tsv"); busy = int(not seen or sum(x > 1 for x in seen) > 1)
        print(f"{name} {side}: exit {code}, {'another java was busy' if busy else 'alone'}", flush=True)
        if os.path.exists(f):
            with open(result, "a", encoding="utf-8", newline="\n") as o: o.writelines(f"{n}\t{side}\t{busy}\t{l}\n" for l in open(f, encoding="utf-8").read().splitlines())
    report(a.name)


if __name__ == "__main__": main()
