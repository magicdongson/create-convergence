"""Heat before the Nether, and diamond that does not melt.

The Firebox (own mod, convergence-src/firebox) melts the soft metals. Its recipes ask for no heat, and the mod lets them
run only over a hot Firebox: firebox:melts lists the fluids. The heated Blaze Burner recipes for the same metals stay.
Diamond: Create Weaponry's molten diamond is gone. A Mechanical Press sets diamonds into the cast iron head instead, as
many as the head took before.
No Tiny Pickaxe: the first iron pickaxe comes from the press as well, before anything can be melted. It takes a sheet more than casting."""
import re
REQUIRES = ["create_wt", "create", "firebox"]
W = "create_wt:"
SOFT = {"copper": W + "molten_copper", "zinc": W + "molten_zinc", "gold": W + "molten_gold", "iron": W + "molten_iron",
        "silver": "alloygear:molten_silver", "bronze": "alloygear:molten_bronze"}


def build(g):
    for metal, fluid in SOFT.items():
        if g.has(fluid.split(":")[0]):
            g.write(f"convergence:firebox/{metal}", {"type": "create:mixing", "ingredients": [g.I(f"#c:ingots/{metal}")],
                    "results": [{"id": fluid, "amount": 100}]})
    g.disable(W + "melting/diamond")
    g.disable(W + "filling/gems/diamond")
    g.disable(W + "pattern/gem_pattern")
    n = 0
    for rid in sorted(g.orig_index):
        m = re.fullmatch(W + r"filling/head/diamond/(\w+)", rid)
        if not m:
            continue
        r = g.orig(rid)
        amount = next(i["amount"] for i in r["ingredients"] if "amount" in i)
        head = f"{W}iron_{m[1]}_head"
        g.need(head)
        g.disable(rid)
        g.write(f"convergence:compacting/diamond_{m[1]}_head", {"type": "create:compacting",
                "ingredients": [g.I(head)] + [g.I("#c:gems/diamond")] * (amount // 100), "results": r["results"]})
        n += 1
    g.write("convergence:compacting/iron_pickaxe_head", {"type": "create:compacting",
            "ingredients": [g.I("#c:plates/iron")] * 4, "results": [{"id": W + "iron_pickaxe_head"}]})
    g.disable(W + "weapons/tiny_pickaxe/iron")
    g.disable(W + "weapons/tiny_pickaxe/diamond")
    g.tag("item", "c:hidden_from_recipe_viewers", [W + "tiny_iron_pickaxe", W + "tiny_diamond_pickaxe"])
    # nothing left to pour into it: the other gems belong to mods this pack does not have
    g.tag("item", "c:hidden_from_recipe_viewers", [W + "gem_pattern", W + "molten_diamond_bucket"])
    print(f"  firebox: {len(SOFT)} soft metals, {n} pressed diamond heads")
