"""Coffee and infusions: Wild Orchard's coffee bush and the infused foods of Flavor Buffs. The infusion quests ask for the
advancements flavorbuffs:infused/<id>, which the mod gives when an infused food is eaten."""
import os, sys
from quest_engine import *  # noqa
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "tools"))
from essences import ESSENCES

W, FB = "wildorchard:", "flavorbuffs:"
EAT = "adv:" + FB + "infused/"


def essence_quests():
    """One quest per Essence, in columns below cb.essence; each points to the one below it. Texts: tools/essences.py."""
    columns = ["mighty mending shelled renewing recovering lucky", "swift leaping dashing feathered drowned quenched", "fireproof heatproof shaded sunned frostproof tempered",
               "nocturnal unseen veiled sighted scented cleansing", "flowing spellbound shielded brimming", "sluggish feeble venomous harmful accursed parched chilled", "gusty webbed slimy infested blasted dazed drowsy sticky"]
    assert sorted(" ".join(columns).split()) == sorted(ESSENCES), set(ESSENCES) ^ set(" ".join(columns).split())
    out = []
    for i, column in enumerate(columns):
        above = "cb.essence"
        for j, n in enumerate(column.split()):
            item, name, _, _, _, text = ESSENCES[n]
            out.append(Q("cb." + n, EAT + n, n.capitalize(), f"&dEssence of {name}&r: {text}" if not text.startswith("Made of") else f"&dEssence of {name}&r. {text}", above, (i - 3) * 2, 9.5 + 1.5 * j,
                         icon=FB + item + "_essence", xp=100 if j == 0 and i < 4 else 60, opt=j > 0 or i > 3))
            above = "cb." + n
    return out


art.strip("st_coffee", "From bush to cup", [(W + "coffee_cherries", "Cherries"), (W + "coffee_beans", "Beans"), (W + "roasted_coffee_beans", "Roast"), (W + "ground_coffee", "Grind"), (W + "coffee", "Brew")], (190, 130, 80))
art.strip("st_infuse", "Craft with any food", [("minecraft:bread", "Any food"), ("minecraft:redstone", "Lasting"), ("minecraft:glowstone_dust", "Potent"), ("minecraft:gold_ingot", "Gilded"), ("minecraft:blaze_powder", "Fiery")], (225, 90, 90), arrows=False)

chapter("brew", "&6Coffee & Infusions", W + "coffee", "world", "Wake up, dig faster, and mind your heart", [
    Q("cb.intro", "check", "Spike Your Lunch", "Put &6any food or drink&r in a crafting grid with the right extra and it becomes &dinfused&r. It keeps its own buffs and gets more.\n@img:st_infuse\n---\n"
      "Hover an item to see whether it can infuse food. An infused food shows a small sign in its corner, and its tooltip lists every effect.\n"
      "A food holds one infusion. Adding another one replaces it, except coffee and washed redstone: those two add up.",
      "w.flavor", 0, 0, size=1.5, sh="gear", icon="minecraft:bread", xp=25),
    # coffee ------------------------------------------------------------------------------------------------
    Q("cb.cherry", f"item:{W}coffee_cherries", "Red Cherries", "Coffee bushes grow wild in &ajungles&r and &asavannas&r. Right-click a bush with red cherries to pick them; the bush stays and bears again.\n"
      "Wandering Traders sometimes sell the beans.\n@img:st_coffee", "cb.intro", 2, -2, xp=30),
    Q("cb.bean", f"item:{W}coffee_beans*4", "Your Own Plantation", "Craft a cherry into a green bean. Plant beans on dirt or farmland to grow your own bushes. Bone meal works. They like 16 to 38 degrees: summer is best, and in winter they only grow in a warm greenhouse.", "cb.cherry", 4, -2),
    Q("cb.roast", f"item:{W}roasted_coffee_beans", None, "Roast green beans in a furnace, a smoker or on a campfire.", "cb.bean", 6, -2),
    Q("cb.ground", f"item:{W}ground_coffee", None, "Grind roasted beans on Kaleidoscope's Millstone. Create's Millstone does it too and sometimes gives a second one.", "cb.roast", 8, -2, xp=40),
    Q("cb.coffee", f"item:{W}coffee", "First Cup", "Three ground coffee in a stockpot of water, then a Glass Bottle for each cup. It gives Speed, Haste and &6Quick Hands&r: faster attacks and faster block placing.",
      "cb.ground", 10, -2, size=1.25, sh="hexagon", xp=60),
    Q("cb.espresso", f"item:{W}espresso", None, "Four ground coffee for two small cups. Stronger, but it does not last as long.", "cb.coffee", 12.5, -4.25),
    Q("cb.latte", f"item:{W}latte", None, "Fill the stockpot with milk instead of water, and add sugar. Not stronger, but it lasts the longest.", "cb.coffee", 12.5, -2.75),
    Q("cb.mocha", f"item:{W}mocha", None, "A latte with cocoa. It adds a few extra hearts.", "cb.coffee", 12.5, -1.25),
    Q("cb.iced", f"item:{W}iced_coffee", None, "Coffee, ice and sugar, in the crafting grid. Keeps the heat off you too.", "cb.coffee", 12.5, 0.25),
    Q("cb.sweets", f"item:{W}tiramisu+item:{W}chocolate_coffee_beans", "Dessert Counts", "Coffee you can chew. Both hold caffeine, so be careful with washed redstone.", "cb.coffee", 10, -4, opt=True),
    Q("cb.chai", f"item:{W}iraqi_chai", None, "Three dried tea leaves and a lot of sugar (tea seeds drop from grass while you wear a &eStraw Hat&r), in a stockpot of water or a heated Create mixer. Strong, sweet and served in a small glass. Offer one to every guest.", "cb.intro", 0, -2.5, opt=True),
    # infusions without a price --------------------------------------------------------------------------------
    Q("cb.lasting", EAT + "lasting", "Lasting", "Eat a food infused with &credstone&r. Its own effects last almost twice as long.", "cb.intro", -2.5, -1.5, icon="minecraft:redstone"),
    Q("cb.potent", EAT + "potent", "Potent", "Eat a food infused with &eglowstone dust&r. Its own effects are one level stronger, for half the time.", "cb.intro", -2.5, 1.5, icon="minecraft:glowstone_dust"),
    Q("cb.gilded", EAT + "gilded", "Gilded", "A &6gold ingot&r brings luck and extra hearts.", "cb.lasting", -5, -3, icon="minecraft:gold_ingot"),
    Q("cb.frosted", EAT + "frosted", "Frosted", "&bPacked ice&r keeps off heat, and fire for a short while.", "cb.lasting", -5, -1.5, icon="minecraft:packed_ice"),
    Q("cb.fiery", EAT + "fiery", "Fiery", "&6Blaze powder&r gives strength and keeps you warm.", "cb.potent", -5, 0, icon="minecraft:blaze_powder"),
    Q("cb.vital", EAT + "vital", "Vital", "A &dGhast Tear&r heals you and adds health for a while.", "cb.potent", -5, 1.5, icon="minecraft:ghast_tear"),
    Q("cb.arcane", EAT + "arcane", "Arcane", "A &5Source Gem&r from Ars Nouveau makes your mana return faster.", "cb.potent", -5, 3, icon="ars_nouveau:source_gem"),
    # stimulants --------------------------------------------------------------------------------------------
    Q("cb.caffeinated", EAT + "caffeinated", "Caffeinated", "Eat a food infused with &6ground coffee&r. A steak that makes you dig faster.", "cb.ground", 8, 0, icon=W + "ground_coffee", xp=40),
    Q("cb.washed", f"item:{FB}washed_redstone*4", "Clean Redstone", "Use redstone on a &9water cauldron&r: each level of water washes four. A Bamboo Tray in the wetting stage works too, and so does Create's fan blowing through water.\n"
      "Washed redstone works like coffee, only much harder.", "cb.intro", 3, 1.5, xp=30),
    Q("cb.energized", EAT + "energized", "Energized", "Eat a food infused with &cwashed redstone&r: Speed II, Haste II and Quick Hands II for two minutes.\n---\nThen comes the &4Energy Crash&r: one minute of slow steps, slow swings and slow digging. Milk does not help.",
      "cb.washed", 5.5, 1.5, icon=FB + "washed_redstone", xp=50),
    Q("cb.over", EAT + "overcharged", "Overcharged", "Put ground coffee &6and&r washed redstone on one food, together or one after the other. A coffee drink needs only the redstone.\n"
      "Level III of everything for more than two and a half minutes, and a stronger food on top.\n---\n&4This is dangerous.&r Your heart takes one heart of damage every ten seconds. Another energized or overcharged food before it ends can kill you. "
      "The crash is twice as bad and brings nausea and darkness. Bring healing.",
      ["cb.caffeinated", "cb.energized"], 8, 2.5, size=1.5, sh="gear", icon=FB + "washed_redstone", xp=150),
    # infusions with a price ----------------------------------------------------------------------------------
    Q("cb.price", "check", "Everything Has a Price", "Some infusions want something back when they end. Their mark stays among your effects until then, and milk does not remove it. The red line in the tooltip tells you what is coming.", "cb.intro", 0, 3, icon="minecraft:wither_rose", xp=20),
    Q("cb.phased", EAT + "phased", "Phased", "An &3Ender Pearl&r gives high jumps and soft landings. When it ends you are thrown somewhere nearby.", "cb.price", -3, 5.5, icon="minecraft:ender_pearl", xp=40),
    Q("cb.hushed", EAT + "hushed", "Hushed", "An &3Echo Shard&r makes you invisible and lets you see at night. When it ends, darkness closes in.", "cb.price", -1, 5.5, icon="minecraft:echo_shard", xp=50),
    Q("cb.withered", EAT + "withered", "Withered", "A &8Wither Rose&r gives Strength II and Resistance. Then you wither.", "cb.price", 1, 5.5, icon="minecraft:wither_rose", xp=50),
    Q("cb.volatile", EAT + "volatile", "Volatile", "&6Blaze powder and gunpowder&r: Strength III for a minute, then you go off like a small bomb. Blocks are safe. Friends are not.", "cb.price", 3, 5.5, icon="minecraft:gunpowder", xp=60),
    # essences: the strongest infusions ------------------------------------------------------------------------
    Q("cb.essence", "check", "Bottled Power", "Potions can do more than be drunk. Craft an &6upgraded potion&r (level II or long) with &dDragon's Breath&r and a &8Netherite Scrap&r, and you get &6six&r &dEssences&r. There is one for every potion.\n---\n"
      "Each infuses one food. The food's own effects get two levels stronger and last twice as long, and the power of the potion comes on top, one level above the best you can brew. There is no price to pay later, but some potions were never meant to be eaten.", "cb.price", 0, 7.5, size=1.25, sh="hexagon", icon=FB + "strength_essence", xp=40),
    *essence_quests(),
], xp=25, accent=(190, 130, 80), icons=[W + "coffee", FB + "washed_redstone"])
