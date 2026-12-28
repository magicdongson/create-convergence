"""Writes what a running game has to show for a build: the lines Build.java and Restart.java read.
usage: expect.py <build folder of gen/run.py> <file to write>
Recipes: every one our generator wrote and whose conditions hold. Other mods' recipes are lines "model": what the static checks believe. The game only
lists those it does not have, because some depend on settings the checks do not know.
Chances: from docs/progression-rework/renewables.json and the approved recipes in tools/expected.py, not from the build, so a wrong build cannot confirm itself."""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); DOCS = os.path.join(HERE, "..", "..", "docs", "progression-rework")
sys.path.insert(0, os.path.join(DOCS, "tools"))
import expected, packdata, static_check  # noqa: E402
MACHINE = {"create:crushing": "crush", "create:haunting": "haunt", "create:compacting": "basin", "create:mixing": "basin"}


def rows():
    out, off = {}, {x[1] for x in expected.RULES if x[2] == "off"}
    for row in json.load(open(os.path.join(DOCS, "renewables.json"), encoding="utf-8")):
        if row.get("switch_off"): off.add(row["switch_off"])
        for p in (row.get("proposal") or {}).get("recipes", []):
            if p["id"] in expected.NOT_AS_WRITTEN: continue
            if p["action"] == "off": off.add(p["id"])
            else: out[p["id"]] = p["json"]
    out.update(expected.APPROVED)
    return out, off


def roll(i, d):
    res = {}
    for x in d["results"]: res.setdefault(x["id"], []).append(f"{x.get('count', 1)}x{x.get('chance', 1)}")
    return " ".join(["roll", MACHINE[d["type"]], i, next(x["item"] for x in d["ingredients"] if "item" in x), str(d.get("processing_time", 0)), *(f"{k}={'+'.join(v)}" for k, v in res.items())])


if __name__ == "__main__":
    if lack := static_check.find_pack(): sys.exit("\n".join(lack))
    pack = packdata.load(sys.argv[1]); rolls, off = rows()
    lines = ["recipe " + r for r, s in sorted(pack.src.items()) if s == "convergence"] + ["model " + r for r, s in sorted(pack.src.items()) if s != "convergence"] + ["off " + r for r in sorted(off)] + [roll(i, d) for i, d in sorted(rolls.items())]
    open(sys.argv[2], "w", encoding="utf-8", newline="\n").write("\n".join(lines) + "\n")
    print(len(pack.src), "recipes active in the model,", sum(x.startswith("recipe ") for x in lines), "ours,", len(off), "off,", len(rolls), "with chances to measure")
