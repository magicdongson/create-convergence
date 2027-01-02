"""What a processing chain really gives, by running it many times.  python yields.py <build folder> [runs]

Rolls every result of every run by itself, as Create does (one roll per item of a result; at 1 % or less the means are the same), and follows
crushed ore into the fan. Prints the mean of 20 batches with their spread, the sum the chances promise, and how long one lane takes.
Times are the installed ones: a fan needs fanProcessingTime (150 ticks) for each started 16 items of a stack; wheels are left out,
their speed depends on what turns them."""
import math, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import packdata

WORTH = {"minecraft:iron_nugget": ("iron", 1), "create:copper_nugget": ("copper", 1), "minecraft:gold_nugget": ("gold", 1), "create:zinc_nugget": ("zinc", 1)}
ON = {"minecraft:iron_ore": "create:crushing/iron_ore", "create:crushed_raw_iron": "create:splashing/crushed_raw_iron",
      "create:crushed_raw_copper": "create:splashing/crushed_raw_copper", "minecraft:copper_ore": "create:crushing/copper_ore",
      "create:crimsite": "create:crushing/crimsite", "create:veridium": "create:crushing/veridium"}


def outs(d): return [(x["id"], x.get("count", 1), x.get("chance", 1)) for x in d.get("results", []) if isinstance(x.get("id"), str)]


def main():
    p = packdata.load(sys.argv[1]); runs = int(sys.argv[2]) if len(sys.argv) > 2 else 100000
    rnd = random.Random(20261230)

    def roll(rid, into):
        for item, n, c in outs(p.recipes[rid]):
            got = n if c >= 1 else sum(rnd.random() < c for _ in range(n))
            for _ in range(got if item in ON else 0): roll(ON[item], into)
            if item not in ON and got: into[item] = into.get(item, 0) + got

    def mean(rid, memo={}):
        if rid not in memo:
            m = memo[rid] = {}
            for item, n, c in outs(p.recipes[rid]):
                for i, v in (mean(ON[item]) if item in ON else {item: 1}).items(): m[i] = m.get(i, 0) + n * c * v
        return memo[rid]

    old = {r: p.replaced.get(r) for r in p.recipes}
    for title, rid, inputs in (("wash gravel", "create:splashing/gravel", 1), ("wash sand", "create:splashing/sand", 1), ("wash red sand", "create:splashing/red_sand", 1),
                               ("crush tuff", "create:crushing/tuff", 1),
                               ("Crimsite: 2 gravel, 5 iron nuggets, lava", "create_ultimate_factory:compacting_crimsite", 2),
                               ("Veridium: 2 gravel, 7 copper nuggets, lava", "create_ultimate_factory:compacting_veridium", 2)):
        batches = []
        for _ in range(20):
            got = {}
            for _ in range(runs // 20): roll(rid, got)
            batches.append({k: v / (runs // 20) for k, v in got.items()})
        print(f"\n{title}  ({runs} runs, chains followed to the end)")
        for item, want in sorted(mean(rid).items(), key=lambda x: -x[1]):
            v = [b.get(item, 0) for b in batches]; m = sum(v) / 20
            sd = math.sqrt(sum((x - m) ** 2 for x in v) / 19 / 20)
            print(f"   {item:32} {m:.4f} +- {2 * sd:.4f}   promised {want:.4f}", end="")
            if item in WORTH and "Cri" not in title and "Ver" not in title: print(f"   {9 / m:6.1f} runs for an ingot, a fan lane of full stacks makes {64 * m / 9 / (150 * 4 / 20 / 60):.2f} a minute", end="")
            print()
        if old[rid] and title.startswith("wash"):
            print("   before: " + ", ".join(f"{n * c:g} {i.split(':')[1]}" for i, n, c in outs(old[rid])))


main()
