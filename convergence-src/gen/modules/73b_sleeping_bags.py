"""Comforts: sleeping bags cost a little more than a bed's wool, so a bed stays the first thing to make, but need no metal
and no machine. The hammock keeps its own recipe. The quest counts a bag of any colour, through an advancement."""
REQUIRES = ["comforts"]
COLOURS = "white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black".split()


def build(g):
    for c in COLOURS:
        rid = f"comforts:sleeping_bag_{c}"
        g.need(rid)
        r = g.orig(rid)  # keeps the group and the mod's own on/off condition
        assert r["key"] == {"#": {"item": f"minecraft:{c}_wool"}}, r["key"]
        r["pattern"] = ["###", "SLS"]
        r["key"].update(S=g.I("#c:strings"), L=g.I("#c:leathers"))
        g.write(rid, r)
    g.file("data/convergence/advancement/sleeping_bag.json", {
        "parent": "minecraft:adventure/sleep_in_bed",
        "display": {"icon": {"id": "comforts:sleeping_bag_red"}, "title": "Home Is Elsewhere", "description": "Make a Sleeping Bag",
                    "show_toast": False, "announce_to_chat": False},
        "criteria": {"bag": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "#comforts:sleeping_bags"}]}}}})
