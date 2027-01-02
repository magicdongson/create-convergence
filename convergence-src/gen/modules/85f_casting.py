"""Create Weaponry casting for every metal tool, from alloygear/res/alloygear_casting.json (see alloygear/DESIGN.md):
ingots melt in a Basin (100 mB each; heated or superheated by tier), the Spout fills a head pattern with as many ingots
as crafting uses (or tops up the lower-tier head for upgrade gear: electrum on diamond, Advanced Netherite and
nimbusite on netherite, levitite on nimbusite), or an ingot pattern for the ingot, and the head plus a handle makes the tool. BetterEnd's own head items
are cast and then assembled the BetterEnd way. Also: Oreganized's silver, lead and electrum trim materials take the
pack's ingots (Oreganized's own are hidden by 85b_metals)."""
import glob, io, json, os, zipfile
REQUIRES = ["create_wt", "create", "alloygear"]
SPEC = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))), "alloygear", "res")
PATTERN = "create_wt:{tool}_head_pattern"
TRIM_REDIRECT = {"silver": "immersiveengineering:ingot_silver", "lead": "immersiveengineering:ingot_lead", "electrum": "createaddition:electrum_ingot"}


def build(g):
    spec = json.load(open(os.path.join(SPEC, "alloygear_casting.json"), encoding="utf-8"))
    amounts = spec["tools"]
    n = 0
    for m in spec["metals"]:
        mid = m["id"]
        tools = m.get("only", list(amounts))
        out = m.get("tools")
        result = (lambda t: out.format(tool=t)) if isinstance(out, str) else (lambda t: (out or {}).get(t))
        mods = {x.split(":")[0] for t in tools for x in filter(None, [result(t), m.get("ingot")])}
        mods |= {v.split(":")[0] for v in (m["heads"].values() if isinstance(m["heads"], dict) else [])}
        if not all(g.has(x) for x in mods if x not in ("minecraft", "c")):
            continue
        fluid = m.get("wt_fluid", f"alloygear:molten_{mid}")
        if "melt" in m and "wt_fluid" not in m:
            g.write(f"convergence:casting/melting/{mid}", {"type": "create:mixing", "heat_requirement": m["heat"],
                    "ingredients": [g.I(m["melt"])], "results": [{"id": fluid, "amount": 100}]})
            # and back: what one ingot gave makes one ingot again, no more and no less, as with Create Weaponry's own metals
            g.need(m["ingot"])
            g.write(f"convergence:casting/filling/{mid}_ingot", {"type": "create:filling", "ingredients": [
                g.I("create_wt:ingot_pattern"), {"type": "fluid_stack", "amount": 100, "fluid": fluid}], "results": [g.res(m["ingot"])]})
        for t in tools:
            heads = m["heads"]
            head = (f"alloygear:{mid}_{t}_head" if heads == "own" else f"create_wt:{mid}_{t}_head" if heads == "wt" else heads[t])
            g.need(head)
            if heads != "wt":  # Create Weaponry already casts its own metals
                base = m["upgrade"].format(tool=t) if "upgrade" in m else PATTERN.format(tool=t)
                g.need(base)
                g.write(f"convergence:casting/filling/{mid}_{t}_head", {"type": "create:filling", "ingredients": [
                    g.I(base), {"type": "fluid_stack", "amount": 100 if "upgrade" in m else amounts[t], "fluid": fluid}], "results": [g.res(head)]})
            tool = result(t)
            if tool:
                g.need(tool, *[x for x in m.get("extra", []) if not x.startswith("#")])
                g.write(f"convergence:casting/assembly/{tool.replace(':', '_')}", {"type": "minecraft:crafting_shapeless", "category": "equipment",
                        "ingredients": [g.I(head), g.I("create_wt:handle")] + [g.I(x) for x in m.get("extra", [])], "result": g.res(tool)})
                n += 1

    # Oreganized's trim materials: same look, the pack's ingot
    if g.has("oreganized"):
        for jar in glob.glob(os.path.join(g.mods_dir, "Oreganized*.jar")):
            outer = zipfile.ZipFile(jar)
            for inner in outer.namelist():
                if not inner.endswith(".jar"):
                    continue
                z = zipfile.ZipFile(io.BytesIO(outer.read(inner)))
                for metal, item in TRIM_REDIRECT.items():
                    p = f"data/oreganized/trim_material/{metal}.json"
                    if p in z.namelist():
                        t = json.loads(z.read(p))
                        t["ingredient"] = item
                        g.file(p, t)
    print(f"  casting: {n} tools")
