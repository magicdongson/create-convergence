"""Tools made of a head and a handle (alloygear/res/alloygear_modular.json): an anvil joins them, so the crafting-table
recipes for "head and handle" go. What those asked for on top (an upgrade template, a precision mechanism) is pressed into
the head instead, as a head on its handle has nothing left to pay for. Handles, the tags, and Occultism's repair ritual
without these tools, which only a Mechanical Press repairs."""
import json, os
REQUIRES = ["alloygear", "create_wt", "create"]
RES = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))), "alloygear", "res")
WOOD = "create_wt:handle"
A = "alloygear:"


def load(name):
    return json.load(open(os.path.join(RES, name), encoding="utf-8"))


def tools(spec, g):
    """(head, tool, handle or None, still made?) of every tool whose mods are here."""
    for t in spec["tools"]:
        shapes = t.get("types", spec["usual"])
        for s in spec[shapes] if isinstance(shapes, str) else shapes:
            head, tool = t.get("heads", {}).get(s, t["head"].format(s)), t["tool"].format(s)
            if g.has(*[x.split(":")[0] for x in (head, tool) if not x.startswith("minecraft:")]):
                g.need(head, tool)
                yield head, tool, t.get("handle"), not t.get("old")


def drop(g, rid):
    """Take back a recipe one of our own modules wrote."""
    ns, path = rid.split(":", 1)
    del g.written[rid]
    os.remove(os.path.join(g.out, f"data/{ns}/recipe/{path}.json"))


def build(g):
    spec = load("alloygear_modular.json")
    handles = [h["id"] for h in spec["handles"]]
    g.need(*handles)
    g.tag("item", A + "handles", handles)

    # ---- head + handle
    all_tools = list(tools(spec, g))
    special = {(head, h) for head, _, h, _ in all_tools if h}
    for head, tool, only, made in all_tools:
        if not made:
            continue
        fits = [only] if only else [h for h in handles if (head, h) not in special]
        g.write(f"convergence:tool_assembly/{tool.replace(':', '/')}", {"type": A + "tool_assembly", "head": g.I(head),
                "handle": {"tag": A + "handles"} if fits == handles else [g.I(h) for h in fits], "result": g.res(tool)})
    names = sorted({t for _, t, _, _ in all_tools})
    g.tag("item", A + "modular_tools", names)

    # ---- the crafting table no longer joins them
    ours = [r for r in g.written if r.startswith("convergence:casting/assembly/")]
    for r in ours:
        drop(g, r)
    theirs = [r for r in g.orig_index if r.startswith(("create_wt:dependencies/minecraft/", "create_wt:dependencies/alloyed/steel/"))
              or r.startswith("create_wt:weapons/") and g.orig(r)["result"]["id"] in names]
    first = "create_wt:dependencies/minecraft/iron_pickaxe"
    for r in theirs:
        if r == first:  # an anvil takes 31 iron, and mining that needs this pickaxe
            o = g.orig(r)
            o["result"]["components"] = {A + "handle": WOOD}
            g.write(r, o)
        else:
            g.disable(r)

    # ---- what the crafting table asked for besides the handle goes into the head
    casting = load("alloygear_casting.json")
    moved = 0
    for m in casting["metals"]:
        extra = m.get("extra", [])
        for t in m.get("only", casting["tools"]) if extra else []:
            rid = f"convergence:casting/filling/{m['id']}_{t}_head"
            if rid not in g.written:
                continue
            old = g.written[rid]
            drop(g, rid)
            solid, fluid = old["ingredients"]
            g.write(f"convergence:casting/pressing/{m['id']}_{t}_head", {"type": "create:compacting",
                    "ingredients": [solid] + [g.I(x) for x in extra] + [fluid], "results": old["results"]})
            moved += 1

    # ---- handles
    g.write("convergence:handles/bamboo", {"type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [g.I("minecraft:bamboo"), g.I("minecraft:bamboo"), g.I("#c:strings")], "result": g.res(A + "bamboo_handle")})
    if g.has("immersiveengineering"):
        g.write("convergence:handles/treated", {"type": "minecraft:crafting_shapeless", "category": "misc",
                "ingredients": [g.I("#c:rods/treated_wood"), g.I("#c:rods/treated_wood"), g.I("#c:strings")], "result": g.res(A + "treated_handle")})
    for metal in ("copper", "brass", "steel"):
        g.write(f"convergence:handles/{metal}", {"type": "create:deploying", "ingredients": [g.I(WOOD), g.I(f"#c:plates/{metal}")],
                "results": [g.res(f"{A}{metal}_handle")]})
    if g.has("ars_nouveau"):
        g.write("convergence:handles/arcane", {"type": "ars_nouveau:imbuement", "input": g.I(WOOD), "output": g.res(A + "arcane_handle") | {"count": 1},
                "pedestalItems": [g.I("#c:gems/source"), g.I("#c:gems/amethyst"), g.I("#c:gems/lapis")], "source": 2000})

    # ---- a ritual that would take the essence and repair nothing
    ritual = "occultism:ritual/repair_tools"
    if g.exists(ritual):
        r = g.orig(ritual)
        r["activation_item"] = {"type": "neoforge:difference", "base": r["activation_item"], "subtracted": g.I(f"#{A}modular_tools")}
        g.write(ritual, r)
    print(f"  modular tools: {sum(made for *_, made in all_tools)} at the anvil, {len(ours) + len(theirs) - 1} crafting recipes gone, {moved} heads pressed")
