"""The Convergence armor: the closing section of chapter VII, below "Pack complete". Recipes: gen/modules/99z_supergear.py,
which also holds the lists of sets, so the pictures here cannot disagree with it. Import after qc_main."""
import importlib.util, os
import quest_engine as E
from quest_engine import Q, art

_spec = importlib.util.spec_from_file_location("supergear_recipes", os.path.join(E.HERE, "gen", "modules", "99z_supergear.py"))
R = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(R)
S = R.S
ACC = (190, 140, 255)
PP = "protection_pixel:"
c = "chestplate"

# ------------------------------------------------------------------ pictures
art.strip("st_sg_way", "One piece, five machines", [(R.ALLOY, "1 Alloy"), (R.CORE, "2 Core"), (R.frame(c), "3 Frame"), ("thaumaturge:infusion_matrix", "4 Infusion"),
          ("ars_nouveau:enchanting_apparatus", "5 Apparatus"), (S + "convergence_" + c, "Done")], ACC)
art.strip("st_sg_metal1", "Metal sets", [(R.METAL[k][c], n) for k, n in zip("AWETRC", ["Netherite Diamond", "Wolfram", "Electrum", "Aeternium", "Fireruby", "Clogger"])], ACC, arrows=False)
art.strip("st_sg_metal2", "More metal sets", [(R.METAL[k][c], n) for k, n in zip("LUSBFD", ["Lushsaur", "Levitite", "Steel", "Brass", "Faraday", "Netherite Backtank"])], ACC, arrows=False)
art.strip("st_sg_mage", "Mage sets", [(m[c], n) for m, n in zip(R.MAGE + R.BOSS[3:], ["Void Thaumaturge", "Thaumium Fortress", "Netherite Battlemage", "Ars Battlemage"])], ACC, arrows=False)
art.strip("st_sg_boss", "Boss sets", [(b[c], n) for b, n in zip(R.BOSS, ["Ignitium Elytra", "Cursium", "Annihilator"])] + [(PP + "breakeras_chestplate", "Any -AS suit")], ACC, arrows=False)
art.flow("st_sg_core", "Convergence Core", "Uphyxes Inverted Tower", [(t, 1) for t in R.TROPHIES + [R.ALLOY]], "create:creative_blaze_cake", "Cake in the middle", [(R.CORE, 1)])
for slot in R.SLOTS:
    base = PP + R.SUITS[slot][0] + "as_" + slot if slot in R.SUITS else PP + "socks_boots"
    art.flow("st_sg_inf_" + slot, "Infused Frame", "Infusion altar", [(m[slot], 1) for m in R.MAGE]
             + [("thaumaturge:eldritch_eye", 1), ("occultism:spirit_attuned_crystal", 1), ("irons_spellbooks:energized_core", 1), (R.ALLOY, 2)],
             R.frame(slot), "Frame in the middle", [(R.frame(slot), 1)])
    art.flow("st_sg_app_" + slot, f"Convergence {slot.title()}", "Enchanting Apparatus", [(R.frame(slot), 1)] + [(b[slot], 1) for b in R.BOSS]
             + [(R.CORE, 1), (R.ALLOY, 1), ("ars_nouveau:source_gem_block", 1)], base, "In the middle", [(f"{S}convergence_{slot}", 1)])


# ------------------------------------------------------------------ quests
def piece(slot, x, does, frame_note, mage_note, base_note):
    plates = " Take armor plates out first, because they do not come back." if slot in R.SUITS else ""  # socks hold none
    return Q("s2." + slot, f"item:{S}convergence_{slot}", None,
             f"{does}\n"
             f"&eStep 1&r: build a &dConvergence {slot.title()} Frame&r with 25 Mechanical Crafters, five by five. {frame_note}\n"
             f"@card:convergence:supergear/{slot}_frame\n"
             f"---\n&eStep 2&r: put the frame on the middle pedestal of an &dInfusion Altar&r. {mage_note} "
             "Add an Eldritch Eye, a Spirit Attuned Crystal, an Energized Core and two Convergent Alloy on the pedestals around it.\n"
             f"@img:st_sg_inf_{slot}\n"
             f"You need the &5Void Thaumaturge Armor&r research and this essentia: {ESSENTIA}. The infusion is unstable, so add plenty of candles and skulls first. A finished frame glows.\n"
             f"---\n&eStep 3&r: fill eight Arcane Pedestals around an &dEnchanting Apparatus&r with what the picture shows. &cOnly a glowing frame works.&r Have 10,000 Source close by, which is one full jar. {base_note}\n"
             f"@img:st_sg_app_{slot}\n"
             f"Enchantments and trims stay on.{plates}",
             "s2.core", x, 14.5, size=1.5, sh="hexagon", xp=2500)


ESSENTIA = ", ".join(f"{n} {a.title()}" for a, n in R.ASPECTS.items())
SUIT = "Last, put in any Protection Pixel {} with &6-AS&r in its name."
quests = [
    Q("s2.goal", "check", "The Last Armor", "One armor is left, and it is made from all the others. Every piece takes the matching piece of &eeach set below&r: the helmet takes helmets, the boots take boots. Wear it whole and almost nothing can kill you.\n"
      "@img:st_sg_way\n"
      "Make one piece at a time. Each costs one kill of every big boss, so the set takes four rounds.\n"
      "---\n&6Metal sets&r, for the frame:\n@img:st_sg_metal1\n@img:st_sg_metal2\n"
      "Create has no leggings. Use a Gyroscopic Mechanism in their place.\n"
      "---\n&dMage sets&r, for the infusion and the apparatus:\n@img:st_sg_mage\n"
      "The boots are Void Boots and Boots of the Traveller, because the two Thaumaturge sets have none.\n"
      "&cBoss sets&r, for the apparatus:\n@img:st_sg_boss\n"
      "For the chestplate, take the &eIgnitium Elytra Chestplate&r. Protection Pixel has no -AS boots, so its Protective Lining Socks take that place.",
      "c.done", 0, 8.5, size=1.75, sh="gear", icon=S + "convergence_chestplate", sub="After the end", xp=500),
    Q("s2.alloy", f"item:{R.ALLOY}*8", None, "Nine metals from seven mods, melted in a &cSuperheated&r Mechanical Mixer. Feed the Blaze Burner a Blaze Cake first. &cPut in all nine before the mixer turns&r, or it melts some of them one by one.\n"
      "@card:convergence:supergear/convergent_alloy\nYou get eight. That is exactly enough for one piece: one for the core, four for the frame, two for the infusion and one for the apparatus.",
      "s2.goal", 0, 10.5, size=1.25, sub="One batch per piece", xp=1000),
    Q("s2.core", f"item:{R.CORE}", None, "The heart of every piece, made in an Occultism ritual. Draw the &5Uphyxes Inverted Tower&r, which is the Marid infusion circle. Put the ten trophies and one Convergent Alloy in sacrificial bowls within 8 blocks of the middle. "
      "Then right-click the golden bowl in the middle with a &6Creative Blaze Cake&r. The ritual uses it up, so the full set takes four cakes. The Boss Gauntlet tells you how to call a boss again.\n@img:st_sg_core\n"
      "---\nWho has what:\n"
      "Nether Star: the Wither. Dragonskin: the Ender Dragon. Sandstorm in a Bottle: the Ancient Remnant.\n"
      "Portal Shard: The Obliterator. Corrupted Soul: the Possessed Paladin. Withered Bone: the Withered Abomination.\n"
      "Fold Heart: the Fold Warden in The Upfall.\n"
      "Primordial Pearl: beat the boss of the maze in the Outer Lands and open the Eldritch Reliquary there. Everyone who fought gets one.\n"
      "Wilden Tribute: the Wilden Chimera. Marid Essence: the Unbound Marid.",
      "s2.alloy", 0, 12.5, size=1.5, sh="octagon", sub="One per piece", xp=2000),
    piece("helmet", -3.75, "See in the dark and breathe under water.", "It takes the twelve metal helmets.", "It takes the Void Thaumaturge Hood, the Thaumium Fortress Helm and the Netherite Battlemage Hat.", SUIT.format("helmet")),
    piece("chestplate", -1.25, "Fly as you do in Creative.", "It takes eleven metal chestplates and a Netherite Backtank.", "It takes the Void Thaumaturge Robe, the Thaumium Fortress Cuirass and the Netherite Battlemage Robes.", SUIT.format("chestplate")),
    piece("leggings", 1.25, "Run faster than anything that hunts you.", "It takes eleven metal leggings and a Gyroscopic Mechanism.", "It takes the Void Thaumaturge Leggings, the Thaumium Fortress Thigh Guards and the Netherite Battlemage Leggings.", SUIT.format("leggings")),
    piece("boots", 3.75, "Jump higher, step up full blocks and never take fall damage.", "It takes the twelve metal boots.", "It takes the Void Boots, the Boots of the Traveller and the Netherite Battlemage Boots.",
          "Last, put in &6Protective Lining Socks&r."),
    Q("s2.set", "+".join(f"item:{S}convergence_{s}" for s in R.SLOTS), "Unkillable", "Put on all four. A single hit now takes only a sliver of your health, you heal every second, and a deadly blow leaves you standing once every two minutes.\n"
      "Hold the mouse over a piece in your inventory and press &eAlt + C&r to paint the plates, the trim and the glow as you like.\nThe extra cake is for one more Creative item. You earned it.",
      ["s2." + s for s in R.SLOTS], 0, 17, size=2.5, sh="gear", icon=S + "convergence_chestplate", sub="Every mod in one armor", xp=10000,
      rw=[("create:creative_blaze_cake", 1), ("minecraft:enchanted_golden_apple", 8)]),
]
next(ch for ch in E.CH if ch["key"] == "convergence")["quests"].extend(quests)
