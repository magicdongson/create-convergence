"""Washing that is worth a factory (brief 4, section 32). Not more of everything: gravel was the poorest wash in the pack, sand gave
clay and nothing else although it is one machine further on, and five of the nine crushed metals had no second result.

Yields and comparisons: docs/progression-rework/additions/v6-quests.md, measured with docs/progression-rework/tools/yields.py.
The numbers stay below the bigger factories that start from the same gravel: Crimsite (iron) and Veridium (copper)."""
REQUIRES = ["create", "immersiveengineering"]
IE = "immersiveengineering:"
# crushed metal -> what lies beside it in the ground. Iron, copper, gold and zinc have Create's own second result already
BESIDE = {"lead": (IE + "nugget_silver", .25), "silver": (IE + "nugget_lead", .5), "nickel": ("create:copper_nugget", .5),
          "aluminum": ("minecraft:iron_nugget", .5), "uranium": (IE + "nugget_lead", .5)}


def build(g):
    def add(rid, *more, **chances):
        r = g.orig(rid)
        for x in r["results"]:
            x["chance"] = chances.get(x["id"].split(":")[1], x.get("chance", 1))
            if x["chance"] == 1: del x["chance"]
        have = {x["id"] for x in r["results"]}
        assert not have & {x["id"] for x in more} and set(chances) <= {i.split(":")[1] for i in have}, rid
        g.need(*[x["id"] for x in more])
        r["results"] += more
        g.write(rid, r)

    # a whole ore block 50 times rarer than a nugget: crushed and washed it is worth about 16 of them
    add("create:splashing/gravel", g.res("minecraft:iron_ore", chance=.005), iron_nugget=.25)
    add("create:splashing/sand", g.res("create:copper_nugget", chance=.1))
    for metal, (item, chance) in BESIDE.items():
        add(f"create:splashing/immersiveengineering/crushed_raw_{metal}", g.res(item, chance=chance))
