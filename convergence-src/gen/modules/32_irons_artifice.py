"""Iron's Artifice: firearms are industrial. Ammo comes off a Create press line, guns and their mechanisms from a
Mechanical Crafter. Hand-crafting of bullets is removed."""
REQUIRES = ["irons_artifice", "create"]

MECH = ["simple_mechanical_components", "mechanical_components", "clockwork_components", "flintlock", "musket",
        "arquebus", "blunderbuss", "blackpowder_revolver", "six_shooter", "clockwork_rifle"]
# metal ingots in gun recipes become pressed sheets
SHEETS = {"c:ingots/iron": "c:plates/iron", "c:ingots/copper": "c:plates/copper", "c:ingots/gold": "c:plates/gold"}


def build(g):
    for name in ("bullet_from_copper", "bullet_from_iron"):
        g.disable(f"irons_artifice:{name}")
    # Ammo: deploy black powder onto a pressed sheet (Mechanical Press -> Deployer).
    for sheet, n in (("c:plates/iron", 12), ("c:plates/copper", 4), ("c:plates/brass", 16)):
        g.write(f"convergence:deploying/bullets_{sheet.split('/')[1]}", {"type": "create:deploying",
            "ingredients": [g.I("#" + sheet), g.I("irons_artifice:blackpowder")],
            "results": [g.res("irons_artifice:bullet", n)]})
    # Black powder in a mixer, in bulk.
    g.write("convergence:mixing/blackpowder", {"type": "create:mixing",
        "ingredients": [g.I("minecraft:charcoal"), g.I("minecraft:charcoal"), g.I("minecraft:redstone"), g.I("minecraft:gunpowder")],
        "results": [g.res("irons_artifice:blackpowder", 8)]})
    for name in MECH:
        rid = f"irons_artifice:{name}"
        r = g.orig(rid)
        for k, v in r["key"].items():
            if v.get("tag") in SHEETS:
                r["key"][k] = {"tag": SHEETS[v["tag"]]}
        if name == "clockwork_components":  # late-game: needs a precision mechanism instead of loose redstone
            for k, v in r["key"].items():
                if v.get("item") == "minecraft:redstone":
                    r["key"][k] = g.I("create:precision_mechanism")
        g.write(rid, g.mechify(r))
