"""Quests that asked for the same thing on two pages, folded into one. The quest that goes leaves a link to the one that stays, so both
pages look complete and one pick-up ticks one quest. Anything only the old text said goes on a second page of the one that stays.
TOPIC does the same for quests with different tasks that explained the same thing twice; on one page no link is needed."""
SPOILS = ("ancient_metal_ingot", "ignitium_ingot", "witherite_ingot", "cursium_ingot", "black_steel_ingot", "abyssal_egg", "gauntlet_of_guard")
MERGE = {  # goes: (stays, what the old quest taught besides)
    "kc.stove": ("x.stove", ""),
    "kc.board": ("x.board", "It also cuts pork belly, lamb chops, offal and small cuts of meat, and turns dough into noodles."),
    "hd.board": ("x.board", "Not only for food: wool, saddles and honeycomb blocks come apart on it as well."),
    "kc.knife": ("x.knife", "Gold, diamond and netherite knives exist."),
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
    "an.stew": ("x.stew", "Out of beef? Venison, bushmeat and mammoth all work."),
    "th.brass": ("b.brass", "Thaumaturge knows another way: copper in the &6Crucible&r with some Instrumentum. It is the same brass, so every machine takes it."),
    "ar.arm": ("b.arm", "&dAt the apparatus:&r point one at your chests and the Arcane Pedestals of Ars Nouveau. It lays out the ingredients, and a second one takes the result."),
    "x.arm": ("b.arm", "&6In the kitchen:&r it loads the pots, also on the move. Glue the wok, stockpot, stove and seats to a train or a ship and they all keep working."),
    "x.saw": ("a.saw", "It takes the bark off logs, too. For meat and fish, give a &6Deployer&r a knife: it cuts beef, cod and salmon for you."),
    "cw.tool": ("a.pick", "Every cast tool is made like this: head and Handle in an &6Anvil&r. Only the first iron pickaxe also works in the crafting grid. "
                "Change the handle there whenever you like: the head keeps its enchantments. A diamond tool still becomes netherite at a Smithing Table.\n@recipe:minecraft:iron_pickaxe"),
    "cw.repair": ("a.depot", "&6It repairs cast tools:&r lay the tool on it, right-click it with ingots of its metal, and let a &6Mechanical Press&r work them in. "
                  "Anvils, grindstones and Mending no longer do that. Mending makes each ingot go further."),
    "ie.bulk": ("v.track", "Put steel rods on treated wood for the twelve.\n@card:convergence:industry/track"),
    "nx.craft": ("fs.table", "EMI can fill that big grid for you."),
    "hd.sticks": ("fs.wood", "Two logs above each other give sixteen sticks at once, and eight logs in a ring make four chests. No planks in between.\n"
                  "@card:convergence:qol/crafting/sticks_from_logs\n@card:convergence:qol/crafting/chests_from_logs"),
    "nx.heal": ("l.bandage", "The &6Survival&r tab of Nexus shows each part of your body too: pick up a Bandage there and use it on the part that hurts. Thirst and temperature are on the same page."),
}
TOPIC = {
    "n.tree": ("fs.wood", "Chop at the bottom. &eSneak&r if you want only one log."),
    "gx.grave": ("fs.death", "The grave also keeps your curios and your cosmetic armor. After the 15 minutes anyone can open it. The richer the grave, the grander the stone. "
                 "Many graves together become a cemetery, and ghosts may haunt it."),
    "gx.ali": ("w.jei", "&aLoot and ores:&r extra tabs show which blocks, mobs and chests drop an item, and where an ore generates.\n&aGroups:&r similar items are folded into one, such as walls, planks and potions. "
               "Click a group to open or close it. The tabs above the list sort it like the Creative menu.\n&aCrafting tree:&r EMI can plan every step of an item and list the base materials it needs."),
    "gx.cosmetic": ("nx.wardrobe", "Others see what you put there, and your real armor still protects you."),
    "l.cal2": ("l.cal", "The &6Seasonal Calendar&r is the same thing, small enough for your pocket."),
    "u.nugget": ("u.raw", ""),
    "wz.nugget": ("wz.mithril", "Wash it with a fan. With luck a bit of arcane essence comes along."),
    "n.titles": ("n.intro", "When you walk into a new biome, its name appears. How many can you find?"),
    "k.menu": ("k.intro", "Hold Shift over a skill to see what it needs. Some skills shut out others, so read before you click."),
    "k.stats": ("k.intro", "The page &eStatistics&r shows all you have earned, spent and unlocked."),
    "nx.skill": ("k.intro", "The &6Skills&r tab of Nexus does the same without leaving your inventory: buy, refund, switch off or bookmark a skill."),
}


def apply(chapters, links):
    """Fold the quests of every chapter; `links` is quest_links.json. Returns goes -> stays."""
    quests = {q["key"]: q for c in chapters for q in c["quests"]}
    pairs = MERGE | TOPIC
    home = {q["key"]: c for c in chapters for q in c["quests"]}
    for t in SPOILS:
        stays = [k for k, q in quests.items() if q["task"] == "item:cataclysm:" + t and not k.startswith("c.trophy.")]
        if len(stays) != 1:
            raise SystemExit(f"quest_merge: {t} is asked for by {stays}")
        pairs["c.trophy." + t] = (stays[0], "The Creative Blaze Cake needs one.")
    to = {k: v[0] for k, v in pairs.items()}
    for goes, (stays, more) in pairs.items():
        a, b = quests[goes], quests[stays]
        if goes not in TOPIC and a["task"].split("*")[0] != b["task"].split("*")[0]:
            raise SystemExit(f"quest_merge: {goes} and {stays} ask for different things")
        if more and more.split(".")[0] not in str(b["desc"]):
            page = not goes.startswith("c.trophy.") and "\n---\n" not in "\n".join(b["desc"] if isinstance(b["desc"], list) else [b["desc"]])
            b["desc"] = "\n".join(b["desc"]) if isinstance(b["desc"], list) else b["desc"]
            b["desc"] += ("\n---\n" if page else "\n") + more
        if a["xp"] and (b["xp"] or 0) < a["xp"]:
            b["xp"] = a["xp"]

    def turned(keys, own=None):
        return list(dict.fromkeys(to.get(k, k) for k in keys if to.get(k, k) != own))
    for goes in pairs:  # the line of the page goes on behind the link
        for q in home[goes]["quests"]:
            if goes in q["deps"] and home[to[goes]] is not home[goes]:
                q["deps"] += [d for d in quests[goes]["deps"] if home[d] is home[goes] and d not in to and d not in q["deps"]][:1]
    for c in chapters:
        gone = [q for q in c["quests"] if q["key"] in to]
        c["quests"] = [q for q in c["quests"] if q["key"] not in to]
        for q in c["quests"]:
            q["deps"], q["nxt"] = turned(q["deps"], q["key"]), turned(q["nxt"], q["key"])
        c["links"] = [(to.get(l[0], l[0]), *l[1:]) for l in c["links"]]
        c["links"] += [(to[q["key"]], q["x"], q["y"], {"size": q["size"], "shape": q["sh"] or c["shape"]}) for q in gone if home[to[q["key"]]] is not c]
    for k in [k for k in links if k in to]:
        links[to[k]] = links.get(to[k], []) + links.pop(k)
    for k in links:
        links[k] = turned(links[k], k)
    return to
