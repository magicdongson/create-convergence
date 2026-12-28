"""Quests that asked for the same thing on two pages, folded into one. The quest that goes leaves a link to the one that stays, so both
pages look complete and one pick-up ticks one quest. Anything only the old text said goes on a second page of the one that stays."""
SPOILS = ("ancient_metal_ingot", "ignitium_ingot", "witherite_ingot", "cursium_ingot", "black_steel_ingot", "abyssal_egg", "gauntlet_of_guard")
MERGE = {  # goes: (stays, what the old quest taught besides)
    "kc.stove": ("x.stove", ""),
    "kc.board": ("x.board", "It also cuts pork belly, lamb chops, offal and small cuts of meat, and turns dough into noodles."),
    "hd.board": ("x.board", "Not only for food: wool, saddles and honeycomb blocks come apart on it as well."),
    "kc.knife": ("x.knife", "Kill pigs, piglins or hoglins with it to get &6Oil&r. Gold, diamond and netherite knives exist."),
    "kc.wok": ("x.skillet", "Oil goes in first: use an Oil Can on the wok, or scoop it from a Grease Crock with the &6Kitchen Shovel&r. Stir with the shovel and serve with a bowl. "
               "Taking a wrong ingredient back out burns your hand."),
    "kc.stockpot": ("x.pot", "The broth base goes in first, then the ingredients in order, then the lid. Opening the lid pauses the cooking, and wrong steps make suspicious stew. "
                    "The lid also works as a shield."),
    "kc.paddy": ("x.rice", "Use a hoe on dirt under water to make a paddy field for rice. Fish swimming in it make the rice grow faster. "
                 "Harvesting lettuce sometimes gives a Caterpillar, which baby chickens love."),
    "l.canteen": ("fs.canteen", ""),
    "l.purified": ("fs.water", "Later a Basin does it faster: heat three glass bottles and 750 mB of water in it for three bottles of clean water at once.\n"
                   "@card:convergence:mixing/purified_water_bottle"),
    "nx.pack": ("p.pack", "Worn, it is also a page of Nexus, next to your own slots. Its extra space, name and augments are unlocked there too. Two backpacks make two pages."),
    "nx.heal": ("l.bandage", "The &6Survival&r tab of Nexus shows each part of your body too: pick up a Bandage there and use it on the part that hurts. Thirst and temperature are on the same page."),
}


def apply(chapters, links):
    """Fold the quests of every chapter; `links` is quest_links.json. Returns goes -> stays."""
    quests = {q["key"]: q for c in chapters for q in c["quests"]}
    pairs = dict(MERGE)
    for t in SPOILS:
        stays = [k for k, q in quests.items() if q["task"] == "item:cataclysm:" + t and not k.startswith("c.trophy.")]
        if len(stays) != 1:
            raise SystemExit(f"quest_merge: {t} is asked for by {stays}")
        pairs["c.trophy." + t] = (stays[0], "The Creative Blaze Cake needs one.")
    to = {k: v[0] for k, v in pairs.items()}
    for goes, (stays, more) in pairs.items():
        a, b = quests[goes], quests[stays]
        if a["task"].split("*")[0] != b["task"].split("*")[0]:
            raise SystemExit(f"quest_merge: {goes} and {stays} ask for different things")
        if more and more.split(".")[0] not in str(b["desc"]):
            page = not goes.startswith("c.trophy.") and "\n---\n" not in str(b["desc"])
            b["desc"] = "\n".join(b["desc"]) if isinstance(b["desc"], list) else b["desc"]
            b["desc"] += ("\n---\n" if page else "\n") + more
        if a["xp"] and (b["xp"] or 0) < a["xp"]:
            b["xp"] = a["xp"]

    def turned(keys, own=None):
        return list(dict.fromkeys(to.get(k, k) for k in keys if to.get(k, k) != own))
    for c in chapters:
        gone = [q for q in c["quests"] if q["key"] in to]
        c["quests"] = [q for q in c["quests"] if q["key"] not in to]
        for q in c["quests"]:
            q["deps"], q["nxt"] = turned(q["deps"], q["key"]), turned(q["nxt"], q["key"])
        c["links"] = [(to.get(l[0], l[0]), *l[1:]) for l in c["links"]]
        c["links"] += [(to[q["key"]], q["x"], q["y"], {"size": q["size"], "shape": q["sh"] or c["shape"]}) for q in gone]
    for k in [k for k in links if k in to]:
        links[to[k]] = links.get(to[k], []) + links.pop(k)
    for k in links:
        links[k] = turned(links[k], k)
    return to
