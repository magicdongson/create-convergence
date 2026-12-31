"""Field guides for the content mods added after the main book: Create Weaponry, Advanced Netherite, Cataclysm Weaponery,
Oreganized, Alloyed, Legendary Monsters, Kaleidoscope Cookery, TrimsEffects, MmmMmmMmmMmm, Cosmetic Armor Reworked,
YDM's Weapon Master, EMI and its addons, and Ancient Remnants. Facts come from each mod's Modrinth page or wiki and from
its jar (recipes, loot tables, lang, advancements). Recipes that this pack may change are shown as live cards (@card),
so the text does not repeat ingredient lists."""
from quest_engine import *  # noqa
W, AN, CW = "create_wt:", "advancednetherite:", "cataclysm_weaponery:"
OG, AL = "oreganized:", "alloyed:"
LM, KC = "legendary_monsters:", "kaleidoscope_cookery:"
KN, KF = "kaleidoscope_nether:", "kaleidoscope_chinesefood:"

# ================================================================== CAST AND FORGE
art.strip("st_cast", "Tools are cast", [(W + "blank_pattern", "Pattern"), ("create:mechanical_mixer", "Melt"), ("create:spout", "Spout"),
          (W + "iron_pickaxe_head", "Head"), (W + "handle", "Handle"), ("minecraft:iron_pickaxe", "Tool")], (230, 140, 60))
art.strip("st_advnether", "Four more netherites", [(AN + "netherite_iron_ingot", "Iron"), (AN + "netherite_gold_ingot", "Gold"),
          (AN + "netherite_emerald_ingot", "Emerald"), (AN + "netherite_diamond_ingot", "Diamond")], (120, 90, 110))
chapter("castforge", "&6Cast and Forge", W + "iron_pickaxe_head", "tech", "Create Weaponry, Advanced Netherite, Ignitium", [
    Q("cw.intro", "check", "Tools Are Cast Here", "&6Create Weaponry&r changes how metal tools are made. An iron, gold, diamond or netherite sword, pickaxe, axe, shovel or hoe "
      "is a &6Handle&r plus a &6Head&r, and metal heads are cast from molten metal by a Create &6Spout&r. Wooden and stone tools are crafted as usual.\n@img:st_cast\n"
      "---\nThe mod is Tinkers' Construct done with Create machines. A &6Firebox&r melts the soft metals before you ever see the Nether.",
      (), 0, 0, size=1.5, sh="gear", icon=W + "iron_pickaxe_head", xp=30),
    Q("cw.handle", f"item:{W}handle", None, "A stick bound with string, leather or wool. Every cast tool and weapon takes one. Bamboo, treated wood, copper, brass, steel and arcane handles each add a small bonus.", "cw.intro", 2, -2),
    Q("cw.pattern", f"item:{W}blank_pattern", None, "Press clay (or polished diorite) with a &6Mechanical Press&r. One clay gives three Blank Patterns.",
      ["cw.intro", "a.press"], 2, 2),
    Q("cw.shape", f"item:{W}pickaxe_head_pattern", "Head Patterns", "Cut a Blank Pattern in a &6Stonecutter&r: sword, pickaxe, axe, shovel, hoe, katana, glaive, mace, hammer or ingot. "
      "The cast takes the place of the pattern, so each head uses one.", "cw.pattern", 4, 2),
    Q("cw.molten", f"item:{W}molten_iron_bucket", "Molten Metal", "Melt ingots in a &6Mechanical Mixer&r: one ingot gives 100 mB. "
      "A hot &6Firebox&r or any &6Blaze Burner&r under the Basin melts copper, zinc, iron, gold, silver and bronze. Brass and steel need a &6fed&r Blaze Burner; &cnetherite needs a superheated one&r.\n@img:st_firebox",
      ["cw.intro", "b.mixer", "b.firebox"], 2, 4, size=1.25, sh="hexagon", xp=60),
    Q("cw.ingot", f"item:{W}ingot_pattern", "Ingot Casts", "Fill an Ingot pattern to turn spare molten metal back into ingots.", ["cw.molten", "cw.shape"], 2, 6, opt=True, hide=True),
    Q("cw.head", f"item:{W}iron_pickaxe_head", "Casting a Head", "Put a pattern under a &6Spout&r on a Depot or belt and pipe in molten metal. Pickaxe, axe, katana, glaive, mace and hammer heads take 300 mB, "
      "sword and hoe heads 200 mB, a shovel head 100 mB.", ["cw.shape", "cw.molten", "b.spout"], 6, 3, size=1.25, xp=80),
    Q("cw.tool", "item:minecraft:iron_pickaxe", "Handle plus Head", "Put the head and a Handle in an &6Anvil&r. Only the first iron pickaxe also works in the crafting grid. "
      "Change the handle there whenever you like: the head keeps its enchantments. A diamond tool still becomes netherite at a Smithing Table.\n@card:create_wt:dependencies/minecraft/iron_pickaxe", ["cw.head", "cw.handle"], 8, 3, size=1.5, sh="gear", xp=100),
    Q("cw.repair", "item:create:depot", "Press It Back Into Shape", "Lay the tool on a &6Depot&r, right-click it with ingots of its metal, and let a &6Mechanical Press&r work them in. "
      "Anvils, grindstones and Mending no longer repair cast tools. Mending makes each ingot go further.", "cw.tool", 8, 5),
    Q("cw.broken", "check", "A Broken Head", "A tool that wears out loses its handle, not its head. Repair the head on a Depot and give it a new handle. All enchantments are still on it.", "cw.repair", 8, 7),
    Q("cw.weapons", f"item:{W}iron_katana", "Four New Weapons", "The &6Katana&r, &6Glaive&r, &6Mace&r and &6Hammer&r. Wooden and stone ones are crafted the old way; "
      "metal ones are cast like tools, in every metal from copper to netherite.", "cw.tool", 10, 3, xp=60),
    Q("cw.mace", f"item:{W}diamond_mace", None, "Diamond does not melt. Press three diamonds into the iron head in a Basin.\n@card:convergence:compacting/diamond_mace_head", "cw.weapons", 12, 3, opt=True),

    Q("an.iron", f"item:{AN}netherite_iron_ingot", "Advanced Netherite", "Four more tiers above netherite. Each ingot is the last one plus its material: "
      
      "netherite with iron, then gold, then emerald, then diamond. From gold on, each also takes one ingot of a rarer metal: &dmithril&r, &6iesnium&r, &bnimbusite&r.\n@img:st_advnether\n"
      "---\nEvery tier has tools, armor and a storage block, and repairs with its own ingot.", "e.netherite", 0, -5, size=1.25, sh="hexagon", xp=80),
    Q("an.smith", f"item:{AN}netherite_iron_pickaxe", "Smithing Up", "Upgrade a netherite tool or armor piece at a &6Smithing Table&r with the next ingot and a "
      "&6Netherite Upgrade Smithing Template&r, one tier at a time. Each upgrade uses a template.\n"
      "Netherite-Iron armor keeps &ePhantoms&r calm. The pickaxe has a 20% chance of extra raw iron from iron ore, and the sword gets more phantom membranes.",
      "an.iron", 2, -5, xp=80),
    Q("an.gold", f"item:{AN}netherite_gold_ingot", None, "Netherite-Gold armor keeps &ePiglins&r calm, and piglins want to pick up its items. "
      "The pickaxe finds extra gold, and the sword gets extra gold from piglins.", ["an.smith", "m.mithril"], 4, -5),
    Q("an.emerald", f"item:{AN}netherite_emerald_ingot", None, "Netherite-Emerald armor keeps &eEndermen&r calm. The pickaxe has a 40% chance of an extra emerald, "
      "and the sword gets extra ender pearls.", ["an.gold", "oc.iesnium"], 6, -5),
    Q("an.diamond", f"item:{AN}netherite_diamond_ingot", None, "The top tier. Its armor calms phantoms, piglins and endermen all at once, "
      "and the pickaxe has a 25% chance of an extra diamond.", ["an.emerald", "uf.nimb"], 8, -5, size=1.25, sh="hexagon", xp=150),
    Q("an.armor", f"item:{AN}netherite_diamond_chestplate", "Netherite-Diamond Armor", "Netherite-Iron, Gold and Emerald armor have 3.5 toughness and Netherite-Diamond 4, against netherite's 3. "
      "Any advanced hoe also drops extra wheat, carrots, potatoes and beetroot. Hold Shift over an item to read all its perks.",
      "an.diamond", 10, -5, size=1.5, sh="gear", xp=300),

    Q("cy.pick", f"item:{CW}ignitium_pickaxe", "Ignitium Tools", "&6Cataclysm Weaponery&r turns a netherite tool, an Ignitium Ingot and an Ignitium Upgrade Template into a fire tool. "
      "The &6Underworld Digger&r gives you Haste when you right-click.\n@card:cataclysm_weaponery:ip_craft", "boss.flame.kill", 0, -8, size=1.25, sh="hexagon", xp=150),
    Q("cy.sword", f"item:{CW}ignitium_sword", "Wither's Soul", "Fire Resistance while you hold it, and a right-click fires a wither skull. It needs a &bNether Star&r.",
      ["cy.pick", "ar.wither"], 2, -8, xp=150),
    Q("cy.shovel", f"item:{CW}ignitium_shovel", "Spade of Incandescence", "Right-click dirt or grass to raise a 2x3 wall of dirt at once.", "cy.pick", 0, -10, opt=True),
    Q("cy.hoe", f"item:{CW}ignitium_hoe", "Nether Reaper", "Sneak and right-click to shoot a fireball.", "cy.shovel", 2, -10, opt=True),
    Q("cy.axe", f"item:{CW}ignitium_axe", "Crimson Hammer", "The axe of the set.", "cy.hoe", 4, -10, opt=True),
], xp=40, accent=(230, 140, 60), icons=[W + "iron_pickaxe_head", AN + "netherite_diamond_ingot"])

# ================================================================== LEAD, SILVER AND ALLOYS
art.strip("st_oreg", "Oreganized", [(OG + "lead_bolt", "Lead"), (OG + "silver_mirror", "Silver"), (OG + "electrum_chestplate", "Electrum"),
          (OG + "glance", "Glance"), (OG + "dark_grimstone_bricks", "Grimstone")], (170, 175, 200))
chapter("metals", "&7Lead, Silver and Alloys", OG + "silver_mirror", "world", "Oreganized and Alloyed", [
    Q("og.intro", "check", "Two New Metals", "Lead and silver each have their own uses, not only tools. Hold &eW&r over one of the items here and a small scene shows you how it works.\n"
      "@img:st_oreg", (), 0, 0, size=1.5, sh="gear", icon=OG + "silver_mirror", xp=30),
    Q("og.dust", "check", "Lead Dust", "Mining lead ore lets out a cloud of toxic dust, unless the ore touches water. Raw lead or lead ore in front of a fan blows a cloud too.\n"
      "The dust gives &cBrain Damage&r, which paralyses you at random moments. Glance, a stone found in surface boulders, holds lead ore; lead dripping onto glance slowly turns it into spotted glance.",
      "og.intro", 2, -2, icon=OG + "lead_ore", xp=30),
    Q("og.bolt", f"item:{OG}lead_bolt", None, "Two lead ingots. Load it in a crossbow. It can knock the Ominous Banner off a pillager.", "og.dust", 4, -2),
    Q("og.bomb", f"item:{OG}shrapnel_bomb", None, "Five gunpowder and four lead nuggets. Light it and get behind something: the lead flies everywhere.", "og.bolt", 6, -2, opt=True),
    Q("og.molten", f"item:{OG}molten_lead_bucket", "Molten Lead", "Put a lead block in a cauldron over a campfire, then take the molten lead out with a bucket. It is a fluid with unusual physics. "
      "Lead blocks also heat up when they touch something hot.", "og.dust", 4, -4, xp=40),
    Q("og.thermo", f"item:{OG}thermometer", None, "Point it at something to see how hot it is. Shake it to reset it. Do not cool it quickly in water, or it breaks.", "og.molten", 6, -4, opt=True),
    Q("og.glass", f"item:{OG}white_crystal_glass", "Crystal Glass", "Lead (or quartz) around stained glass gives Crystal Glass in many colours. A Scribe changes its pattern.", "og.bolt", 4, 0, opt=True),
    Q("og.mirror", f"item:{OG}silver_mirror", None, "Keep it in your hand at night. It glows when the undead come near.", "og.intro", 2, 2, xp=40),
    Q("og.scribe", f"item:{OG}scribe", None, "Use it on Crystal Glass to change the pattern, or on ice to cut lines in it. It mines glass and crystal quickly too.", "og.mirror", 4, 2),
    Q("og.gargoyle", f"item:{OG}gargoyle", None, "Feed it a silver ingot and it scares away nearby undead. A comparator reads a signal when undead are near, stronger the closer they are. "
      "Dispensers and Mechanical Arms can feed it, and a water source lets it spew even without rain.", "og.mirror", 2, 4, xp=60),
    Q("og.grim", "check", "Grimstone", "Use silver on dripstone to turn it into grimstone spyres: a dark and a pale block set for gothic builds.", "og.mirror", 0, 4,
      icon=OG + "dark_grimstone_bricks", opt=True),
    Q("og.electrum", f"item:{OG}electrum_chestplate", "Electrum Gear", "Electrum upgrades &bdiamond&r tools and armor at a Smithing Table, as an alternative to netherite. "
      "The armor makes you faster, and the tools hit harder the faster you move.\n"
      "The &6Electrum Upgrade Template&r has its own quest before this one.",
      ["og.mirror", "og.template"], 4, 4, size=1.5, sh="gear", xp=200),
    Q("og.template", f"item:{OG}electrum_upgrade_smithing_template", None, "Look in the chests of a Woodland Mansion: seven in ten have one. Copy it with seven diamonds, so one is enough for all your gear.", (), 6, 6, xp=80),
    Q("og.speed", f"item:{OG}speedometer", None, "A compass and an electrum ingot. Hold it on a train to see how fast you go.", "og.electrum", 6, 4, opt=True),

    Q("al.forge", f"item:{AL}forge", "Alloy Forge", "&6Alloyed&r adds Bronze and Steel, made in this new workstation. Bronze makes early tools, swords and armor, and instruments too. Steel makes stronger gear and structures.\n"
      "@card:alloyed:crafting/forge", "og.intro", -2.5, 0, size=1.25, sh="hexagon", xp=60),
    Q("al.bronze", f"item:{AL}bronze_ingot", None, "Forge copper with an iron nugget and a fire charge, or mix copper, zinc and cinder flour in a Create Mixer, without any heat. "
      "Bronze blocks weather like copper; wax them to keep their colour.", "al.forge", -4.5, -2, xp=40),
    Q("al.bell", f"item:{AL}bronze_bell", None, "Rings a note when hit or powered by redstone. Tune it with a Wrench, and let a Deployer ring it for you.", "al.bronze", -6.5, -2, opt=True),
    Q("al.casing", f"item:{AL}bronze_casing", None, "Bronze on a stripped log, like Create's own casings. Shafts and cogwheels can be encased in bronze or steel.", "al.bronze", -4.5, -4, opt=True),
    Q("al.steel", "check", "Steel Building Kit", "Steel makes tools, armor, a knife, a fishing rod, horse armor, and blocks like catwalks, bars, mesh fences, scaffolding, ladders and doors. "
      "A redstone torch on a steel door makes a Locked Steel Door. EMI shows which steel recipes this pack allows.", "al.forge", -4.5, 2, icon=AL + "steel_bars", opt=True, xp=30),
    Q("al.bear", "item:beararmor:steel_bear_armor", None, "Work four steel ingots around &6Iron Bear Armor&r in the Alloy Forge. 10 armor, 1 toughness and 560 points before it breaks. A steel plate on the bear mends a quarter.\n"
      "@card:beararmor:steel_bear_armor", ["al.forge", "ie.steel", "an.bearhide"], -2.5, 2, xp=80),
    Q("al.bearnether", "item:beararmor:netherite_bear_armor", None, "Put an upgrade template, the Steel Bear Armor and a netherite ingot in a Smithing Table. 13 armor, 3 toughness, 900 points, and blows push your bear back less. A netherite ingot mends a quarter.\n"
      "@card:beararmor:netherite_bear_armor", ["al.bear", "e.netherite"], -2.5, 4, size=1.25, xp=120),
], xp=30, accent=(170, 175, 200), icons=[OG + "silver_mirror", AL + "bronze_bell"])

# ================================================================== LEGENDARY MONSTERS
art.strip("st_legends", "Lairs in three worlds", [(LM + "eye_of_frost", "Overworld"), (LM + "eye_of_soul", "Nether"), (LM + "eye_of_chorus", "The End"),
          (LM + "frozen_rune", "Drops"), (LM + "shulker_helmet", "Gear")], (200, 90, 90))
chapter("legends", "&cLegendary Monsters", LM + "eye_of_moss", "world", "Bosses in lairs, and the gear they drop", [
    Q("lm.intro", "check", "New Challenging Mobs", "&6Legendary Monsters&r puts bosses and tough mobs in lairs all over the Overworld, the Nether and the End. "
      "Each drops a material that crafts into its own weapon, shield or armor piece.\n@img:st_legends\n"
      "---\nEvery lair has an &6Eye&r that flies toward it, like an Eye of Ender. EMI shows each recipe. Read a boss's notes below before you knock on its door.",
      (), 0, 0, size=1.5, sh="gear", icon=LM + "eye_of_moss", xp=40),
    Q("lm.eyes", f"item:{LM}eye_of_frost", "The Eyes", "&bFrost&r: Frostbitten Temple. &aMoss&r: Mossy Temple. &fAir&r: Cloudy Temple. &eSandstorm&r: Ruined Pyramid. "
      "&7Many Ribs&r: Ancient Stronghold. &7Ghost&r: the crypts of the Collapsed Kingdom.\n&cBones&r: Skeletosaurus Nest. &cSoul&r: Soul Fortress Remains. &cMagma&r: Lava Eater's Nest.\n"
      "&5Chorus&r: Ancient Tower Remains. &5Shulker&r: Shulker Tower. &5Annihilation&r: Space Station.", "lm.intro", 2, 0, xp=40),
    # Overworld, above
    Q("lm.frost", f"kill:{LM}frostbitten_golem", "Frostbitten Golem", "A frozen golem in a temple in snowy plains, snowy taiga or ice spikes. Drops the &bFrozen Rune&r, which also works as the trophy of the &bIce orb&r.", "lm.eyes", 4, -2, size=1.25),
    Q("lm.greatfrost", f"item:{LM}the_great_frost", None, "A sword made with the Frozen Rune. The rune and a Primal Ice Shard also make the Frostbitten Shield, and the shard makes the &bFrostward Ring&r.",
      "lm.frost", 4, -4, opt=True),
    Q("lm.moss", f"kill:{LM}overgrown_colossus", "Overgrown Colossus", "Lives deep in the jungle and can poison you. At half and at a quarter of its health it calls a Mossy Golem. Drops the &aNature Crystal&r: the trophy of the &aNature orb&r, and the stone of the Poisonward Ring.",
      "lm.eyes", 6, -2, size=1.25, hide=True),
    Q("lm.totem", f"item:{LM}totem_of_moss", None, "Right-click to summon a Mossy Golem. It is yours from the start, fights beside you and makes young crops grow faster. Right-click it to make it sit, wander or stand guard. It can be called again if it dies. "
      "It takes an Earth Essence from Ars Nouveau. The Nature Crystal also makes the Mossy Hammer and the Mossy Chestplate.", "lm.moss", 6, -4, opt=True),
    Q("lm.cloud", f"kill:{LM}cloud_golem", "Cumulonimbus", "The Cloud Golem of the mountain temples. It drops explosive clouds on you; in its second phase it fights with both arms and calls lightning. "
      "Drops the &fAir Rune&r, also used for the Expulsion Ring, and two or more &fCloud Rods&r. Hovering Hurricanes drop rods too.", "lm.eyes", 8, -2, size=1.25, hide=True),
    Q("lm.boots", f"item:{LM}atmospheric_boots", None, "Air Rune, Cloud Rod and &blevitite&r in Mechanical Crafters. The golem carries a finished pair now and then. The rune also makes the Wand of Clouds and the Axe of Lightning.\n@card:legendary_monsters:atmospheric_boots",
      "lm.cloud", 8, -4, opt=True),
    Q("lm.guardian", f"kill:{LM}ancient_guardian", "Ancient Guardian", "A one-armed monster in the Ancient Stronghold, found in dark forests and taiga. Its blows slow you, and it hurts you back when you hit it. "
      "Drops the &7Anchor Handle&r. Ambushers and Spiky Worms lurk there too.", "lm.eyes", 10, -2, size=1.25, hide=True),
    Q("lm.anchor", f"item:{LM}monstrous_anchor", None, "Built on the Anchor Handle. The rest is &7steel&r. Smelting a handle gives a Molten Metal Ingot instead: Immersive Engineering puts one in the mace head of its Skyhook.", "lm.guardian", 10, -4, opt=True),
    # Overworld, below
    Q("lm.paladin", f"kill:{LM}posessed_paladin", "Possessed Paladin", "A giant living armor in the Collapsed Kingdom, in plains and forests. It stuns and breaks armor; in its golden second phase it makes you bleed. "
      "Drops a &dCorrupted Soul&r and its Soul Great Sword; Occultism binds such a soul into its tier 3 Storage Stabilizer. Haunted Knights and Haunted Guards guard the crypts.", "lm.key", 4, 2, size=1.25),
    Q("lm.key", f"item:{LM}somber_key", None, "The Paladin sleeps behind a &8Somber Trapdoor&r in the Collapsed Kingdom. The &eBeheaded Knight&r drops the key's blade and the &eResurrected Knight&r its ring; both walk the rooms around the door. "
      "Put the parts together and right-click the middle of the door.", "lm.eyes", 2, 2, xp=60),
    Q("lm.knight", f"item:{LM}knight_summoner", "Knights and Guards", "A Haunted Knight drops half a sword blade (Knight's Sword); a Haunted Guard drops half a long stick (Golden Halberd). "
      "Either one with a Corrupted Soul and a Spirit Attuned Gem makes a summoner. Sneak and right-click the summoned Knight or Guard with iron ingots to tame it; one in three works. It fights for you. Sneak and right-click it to make it sit, wander, guard or follow. "
      "Do the same with a gem or ingot to recolour its armor.", "lm.paladin", 4, 4, xp=80),
    Q("lm.sentinel", f"kill:{LM}dune_sentinel", "Dune Sentinel", "An ancient war machine in the Ruined Pyramid, in the desert. Drops the &eCrystal of Sandstorm&r, also a trophy for the &3Cooldown orb&r; Bombers there drop Ancient Sandstone Shards.",
      "lm.eyes", 6, 2, size=1.25, hide=True),
    Q("lm.cannon", f"item:{LM}sand_cannon", None, "Crystal of Sandstorm, sandstone shards and &8Blackpowder&r from Iron's Artifice. The same parts make the Blastproof Helmet.", "lm.sentinel", 6, 4, opt=True),
    # Nether
    Q("lm.nether", "check", "Nether Lairs", "Four lairs wait in the Nether. Bring fire resistance.", ["lm.intro", "bn.intro"], 0, 7, icon=LM + "eye_of_soul", xp=30, hide=True),
    Q("lm.skeleto", f"kill:{LM}skeletosaurus", "Skeletosaurus", "A prehistoric skeleton in its nest in a soul sand valley. Drops at least two &fDinosaur Bones&r: a club, a shield, or an egg.",
      "lm.nether", 2, 7, size=1.25),
    Q("lm.raptor", f"item:{LM}skeletosaurus_egg", "Skeloraptor", "Crafted from Dinosaur Bones. It hatches faster on soul sand. Tame the Skeloraptor with any raw meat, one in three works, and ride it once grown, without a saddle: "
      "very fast, a higher jump than a horse, and it heals by itself.", "lm.skeleto", 2, 9, xp=80),
    Q("lm.fungus", f"kill:{LM}warped_fungussus", "Warped Fungussus", "A walking mushroom of the warped forest that teleports after it attacks. Its cap part makes the &5Entity Warper&r, and goes into Thaumaturge's Hand Mirror.",
      "lm.nether", 4, 7, size=1.25, hide=True),
    Q("lm.lava", f"kill:{LM}lava_eater", "Lava Eater", "A fireproof lizard in the nether wastes that sets you alight. Drops three pieces of skin: the Fiery Jaw, the Fiery Boots and the &6Fireward Ring&r.", "lm.nether", 6, 7, size=1.25, hide=True),
    Q("lm.wither", f"kill:{LM}withered_abomination", "Withered Abomination", "Haunts the Soul Fortress Remains. Drops &8Withered Bones&r for the Withered Scythe and the Withered Ribcage. Occultism asks for its horn in the &5Dimensional Battlefield&r.",
      "lm.nether", 8, 7, size=1.25, hide=True),
    Q("lm.scythe", f"item:{LM}withered_scythe", None, "Withered Bones, a Withered Horn and a gold block.", "lm.wither", 8, 9, opt=True),
    # End
    Q("lm.end", "check", "End Lairs", "Three lairs stand on the outer End islands.", ["lm.intro", "be.intro"], 0, 12, icon=LM + "eye_of_chorus", xp=30, hide=True),
    Q("lm.chorusent", f"kill:{LM}endersent", "Chorusent", "Hits very hard, teleports after attacking and spreads &5Chorus Infection&r. Lives in the Ancient Tower Remains. Drops the &5Chorus Crystal&r; "
      "the smaller Choruslings drop Infected Chorus Fruit.", "lm.end", 2, 12, size=1.25),
    Q("lm.blade", f"item:{LM}chorus_blade", None, "Chorus Crystal and infected fruit. They also make the Chorus Mask, and with a Sand Cannon and Precision Mechanisms the Chorus Cannon. The &dTeleportation Amulet&r needs a crystal too.", "lm.chorusent", 2, 14, opt=True),
    Q("lm.mimic", f"kill:{LM}shulker_mimic", "Shulker Mimic", "A huge shulker in the Shulker Tower. It levitates you, and below half health it adds Gravity Pull. Drops a Large Shulker Shell: "
      "the Shulker Helmet or Shulker Shield, or four Shulker Shells under a Mechanical Saw.", "lm.end", 4, 12, size=1.25, hide=True),
    Q("lm.crystal", f"item:{LM}eye_crystal", None, "The &5Annihilation Pursuer&r of the Space Station drops it. Put it into the &dTeleport Machine&r there to call the station's master. "
      "A spare one makes Occultism's Staff of True Sight.", "lm.end", 6, 12, xp=80, hide=True),
    Q("lm.obliterator", f"kill:{LM}the_obliterator", "The Obliterator", "Master of the Space Station. Drops the &dPortal Shard&r, also a trophy for the &5Ender orb&r. Flameborn warriors, Flame Drifters and Annihilation Pursuers there drop Enderitium Gems.",
      "lm.crystal", 8, 12, size=1.5, sh="octagon", xp=300, hide=True),
    Q("lm.enderitium", f"item:{LM}enderitium_ingot", None, "Made from Enderitium Gems. Crushing the ore gives three gems or more, and a Fortune pickaxe helps as well. It upgrades diamond tools at a Smithing Table with an Enderitium template, "
      "and with a Bottle of Annihilation goes into the Atom Splitter, the Tesseract and the Ender Anchor. A Mirror Gate and a beacon take the ingot too.", "lm.obliterator", 10, 12, xp=100),
    Q("lm.annihilator", f"item:{LM}annihilator_chestplate", "Annihilator Armor", "Netherite armor, a Portal Shard and the Annihilator template at a Smithing Table. The template takes four Levitite.\n@card:legendary_monsters:annihilator_chestplate",
      ["lm.obliterator", "k.levitite"], 8, 14, size=1.25, sh="gear", xp=200),
    Q("lm.voidsword", f"item:{LM}void_sword", None, "Two &5Void Gems&r and a Withered Bone. Ars Nouveau's Enchanting Apparatus makes a gem from an Enderitium Gem, two Void Jaws from Endermaptera, Manipulation Essence and Infected Chorus Fruit.", "lm.enderitium", 10, 14, opt=True),
], xp=60, accent=(200, 90, 90), icons=[LM + "eye_of_moss", LM + "shulker_helmet"])

# ================================================================== KALEIDOSCOPE COOKERY
art.strip("st_kaleido", "Cook by hand", [(KC + "stove", "Stove"), (KC + "pot", "Wok"), (KC + "stockpot", "Stockpot"), (KC + "steamer", "Steamer"), (KC + "teapot", "Teapot")], (240, 180, 80))
chapter("kaleido", "&eKaleidoscope Kitchen", KC + "pot", "world", "The one kitchen: Kaleidoscope Cookery, Nether and Chinese Food", [
    Q("kc.intro", "check", "Cooking by Hand", "&6Kaleidoscope Cookery&r is a hands-on kitchen: you oil the wok, stir, cover the pot and serve. Dishes come out Poor, Standard, Excellent or Superb.\n@img:st_kaleido\n"
      "---\nWrong ingredients or cooking too long gives a Suspicious Stir-Fry or Dark Cuisine. Every Farmer's Delight and add-on dish cooks here too, "
      "and all kitchens share one tomato, one rice and one lettuce.",
      (), 0, 0, size=1.5, sh="gear", icon=KC + "pot", xp=30),
    Q("kc.stove", f"item:{KC}stove", None, "Cobblestone around a campfire. Light it with flint and steel. Every cooking block here needs heat under it; a campfire works too.", "kc.intro", 2, -2),
    Q("kc.knife", f"item:{KC}iron_kitchen_knife", None, "Kill pigs, piglins or hoglins with it to get &6Oil&r. It also cuts meat on the Chopping Board. Gold, diamond and netherite knives exist.", "kc.intro", 2, 2),
    Q("kc.board", f"item:{KC}chopping_board", None, "Use a kitchen knife on food on the board: pork belly, lamb chops, small cuts of meat, offal, and noodles from dough. "
      "Farmer's Delight's knife recipes (pie slices, flowers into dye, kelp rolls and more) run here too.", "kc.knife", 4, 4),
    Q("kc.oil", f"item:{KC}oil", None, "From pigs killed with a kitchen knife, or from seeds on the Millstone. Keep it in an &6Oil Can&r or a &6Grease Crock&r.", "kc.knife", 4, 2),
    Q("kc.wok", f"item:{KC}pot", "The Wok", "Put it on a stove. Add oil (use an Oil Can on it, or scoop oil from a Grease Crock with the Kitchen Shovel), add the ingredients, "
      "stir with the &6Kitchen Shovel&r, and serve with a bowl when it is done. Taking a wrong ingredient back out burns your hand.",
      ["kc.stove", "kc.oil"], 6, 0, size=1.25, sh="hexagon", xp=60),
    Q("kc.shovel", f"item:{KC}kitchen_shovel", None, "Stirs the wok, scoops oil, and digs like a shovel.", "kc.wok", 6, -2),
    Q("kc.rice", f"item:{KC}egg_fried_rice", None, "A first stir-fry. Press R on any dish in EMI to see what goes into it.", "kc.wok", 8, 0, xp=40),
    Q("kc.stockpot", f"item:{KC}stockpot", None, "On heat, add a broth base first, then the ingredients in order, and cover it with the lid. Opening the lid pauses the cooking; wrong steps make suspicious stew. "
      "The lid also works as a shield.", "kc.stove", 4, -2, xp=40),
    Q("kc.borscht", f"item:{KC}borscht", None, "The soup that makes you an Apprentice Chef. Each broth gives soups a different flavour.", "kc.stockpot", 4, -4),
    Q("kc.hat", f"item:{KC}straw_hat", None, "Wear it while breaking grass to find seeds: tomato, chili, lettuce, tea and wild rice, plus a few vanilla ones.", "kc.intro", -2, 0),
    Q("kc.paddy", f"item:{KC}rice_panicle", "Rice Paddies", "Use a hoe on dirt under water to make a paddy field for rice. Fish swimming in the paddy make it grow faster. "
      "Harvesting lettuce sometimes gives a Caterpillar, which baby chickens love.", "kc.hat", -2, -2, xp=40),
    Q("kc.millstone", f"item:{KC}millstone", None, "Certain animals standing on it are harnessed to turn it, a donkey for example. It grinds wheat into flour, seeds into oil and panicles into rice. "
      "Put an Oil Can under it to collect the oil.", "kc.hat", -2, 2, xp=40),
    Q("kc.dough", f"item:{KC}raw_dough", None, "Hold right-click with Raw Dough to pull it into noodles.", "kc.millstone", -2, 4),
    Q("kc.steamer", f"item:{KC}steamer", None, "Stack up to eight layers on a heat source, then sneak and right-click to start steaming: mantou, baozi, bamboo rice. "
      "Sneak and throw a baozi at a wolf to heal it.", "kc.dough", 0, 4, xp=40),
    Q("kc.teapot", f"item:{KC}teapot", None, "On heat, fill it with at least 1000 mB of fluid, then add a tea bag or a tea base. Clay Pot Milk Tea clears harmful effects and keeps good ones.",
      "kc.stove", 0, -2, xp=40),
    Q("kc.bag", f"item:{KC}transmutation_lunch_bag", None, "Holds food and potions. Right-click to eat from it until you are full.", "kc.intro", 0, -4, opt=True, hide=True),
    Q("kc.scarecrow", f"item:{KC}scarecrow", None, "Protects the farmland around it. Right-click it to give it a skull, lantern or tool.", "kc.hat", -4, 0, opt=True),
    Q("kc.farmer", f"item:{KC}farmer_chest_plate", "Farmer's Set", "Wear the whole farmer set to move much faster in water.", "kc.scarecrow", -4, 2, opt=True),
    Q("kc.recipe", "check", "Dish Effects", "Many dishes give new effects. &6Warmth&r heals you near heat. &6Satiated Shield&r spends hunger before health. &6Vigor&r: running costs no hunger. "
      "&6Preservation&r: rotten flesh and raw chicken do no harm. Sulfur scares phantoms, mustard scares creepers, and Tundra Strider keeps you on top of powder snow.",
      "kc.rice", 8, 2, icon=KC + "spicy_chicken", opt=True, xp=30),
    # Kaleidoscope Nether (Nether dishes) -------------------------------------------------------------------
    Q("kn.intro", f"item:{KN}nether_stove", "Kaleidoscope Nether", "&6Kaleidoscope Nether&r brings Nether food to this kitchen: dishes from blazes, magma cubes, piglins, "
      "hoglins, ghasts, striders and wither skeletons. The &6Nether Stove&r is blackstone around a campfire or soul campfire.\n---\n"
      "In this pack every Nether dish needs something from the Nether. Dishes that had none now also take a Nether spice: blaze powder or magma cream.",
      ["kc.rice", "bn.intro"], 10, 0, size=1.25, sh="hexagon", xp=60),
    Q("kn.parts", f"item:{KN}hoglin_tusk", "Knife Drops", "Kill Nether mobs with a kitchen knife for extra parts: hoglin tusks and hides, ghast hides, strider rock shells, "
      "blaze hearts, wither ribs and gilded fragments from piglin brutes. Hides grind into leather on the Millstone.", "kn.intro", 12, -2),
    Q("kn.pepper", f"item:{KN}soul_pepper", None, "A Nether crop with a blue, spicy bite. Look in bastion hoglin stables.", "kn.intro", 12, 0),
    Q("kn.fruit", f"item:{KN}crimson_fruit", "Nether Fruits", "Pick Crimson Fruits and Warped Fruits in crimson and warped forests.", "kn.intro", 12, 2),
    Q("kn.caterpillar", f"item:{KN}nether_caterpillar", None, "Drops when you harvest Nether Wart. Feed it to a baby Strider to grow it up at once, or slice it into sashimi.",
      "kn.fruit", 14, 2, opt=True),
    Q("kn.rice", f"item:{KN}soul_return_rice", None, "Eating it takes you back to where you died.", "kn.pepper", 14, 0, xp=40),
    Q("kn.star", f"item:{KN}star_stew", "Star Food", "Grind a Nether Star on the Millstone into four Star Dust. Star Stew may raise your Star Blessing level. "
      "EMI shows what else Star Dust upgrades.", "kn.parts", 14, -2, opt=True, xp=40),
    Q("kn.pendant", f"item:{KN}ghast_pendant", None, "Ghasts stay friendly while you wear it, in the chest or a curio slot. Found in bastion treasure.", "kn.intro", 10, 2, opt=True),
    # Kaleidoscope Chinese Food -----------------------------------------------------------------------------
    Q("kf.intro", "check", "Kaleidoscope Chinese Food", "&6Kaleidoscope Chinese Food&r adds Cantonese, Sichuan and northwestern dishes: rice noodle rolls, "
      "wonton noodles, maocai, Sichuan boiled fish, dry pots and lamb pilaf. They cook on the same wok, stockpot, steamer and teapot.",
      "kc.board", 2, 6, size=1.25, sh="hexagon", icon=KF + "sichuan_boiled_fish", xp=40),
    Q("kf.salt", f"item:{KF}salt", None, "Smelt a water bucket into a Salt Bucket and craft it into three salt, or grind calcite on the Millstone.", "kf.intro", 0, 6),
    Q("kf.jar", f"item:{KF}pickle_jar", None, "Bricks. Ingredients inside ferment over time: salted duck eggs and century eggs from eggs and salt, "
      "pickled vegetables from lettuce and salt.", "kf.salt", 0, 8, xp=40),
    Q("kf.egg", f"item:{KF}century_egg", None, "An egg, charcoal and salt in the Pickling Jar. Try it in congee.", "kf.jar", -2, 8, opt=True),
    Q("kf.eggplant", f"item:{KF}eggplant", None, "Wear a &eStraw Hat&r and break grass: it now and then drops eggplant seeds. Stuffed eggplant and the three-nightshade stir-fry use it.", "kf.intro", 2, 8),
    Q("kf.fish", f"item:{KF}yellow_croaker", None, "The Large Yellow Croaker swims in schools in ocean, cold ocean and lukewarm ocean. "
      "It makes soups, and sashimi on the Chopping Board.", "kf.intro", 4, 6),
    Q("kf.freezer", f"item:{KF}freezer", None, "Iron and a chest. Freezes ice into packed and blue ice, and water into powder snow. Dye it to change its colour.", "kf.intro", 4, 8, opt=True),
    Q("kf.tea", f"item:{KF}hk_milk_tea", None, "A Dianhong tea bag (dried tea leaves around redstone) in the teapot: with water for Yunnan Dianhong, with milk for Hong Kong milk tea.",
      "kf.fish", 6, 6, opt=True),
], xp=30, accent=(240, 180, 80), icons=[KC + "pot", KC + "teapot"])

# ================================================================== GEAR EXTRAS
TRIMS = ("&6Sentry&r Resistance, &6Dune&r Speed, &6Coast&r Water Breathing, &6Wild&r Hero of the Village, &6Ward&r Absorption, &6Eye&r Regeneration, "
         "&6Vex&r Invisibility, &6Tide&r Conduit Power, &6Snout&r Fire Resistance, &6Rib&r Haste, &6Spire&r Strength, &6Wayfinder&r Slow Falling, "
         "&6Shaper&r Luck, &6Silence&r Health Boost, &6Raiser&r Saturation, &6Host&r Glowing, &6Flow&r Jump Boost, &6Bolt&r Dolphin's Grace.")
chapter("gearx", "&bGear Extras", "minecraft:sentry_armor_trim_smithing_template", "tech", "Trim effects, dummy, wardrobe, loot info", [
    Q("gx.trim", "check", "Trims Give Effects", "With &6TrimsEffects&r every armor trim pattern grants an effect, whatever its material. "
      "Wear &6three&r pieces with the same pattern for level I, all &6four&r for level II. Mobs wearing trimmed armor get the effects too.\n---\n" + TRIMS,
      (), 0, 0, size=1.5, sh="gear", icon="minecraft:sentry_armor_trim_smithing_template", xp=30),
    Q("gx.dummy", "item:dummmmmmy:target_dummy", None, "Place it like an armor stand, then hit it: it shows the damage of each hit, coloured by type, and your damage per second. "
      "Dress it in armor by right-clicking; click a body part to take a piece off. A mob head makes it count as undead, a turtle helmet as a water mob, "
      "and a pumpkin turns it into a scarecrow. Shift-left-click with an empty hand to pick it up.", "gx.trim", 2, -2),
    Q("gx.cosmetic", "check", "Cosmetic Armor", "Open your inventory and press the &6CosmeticArmor&r button for a second set of armor slots. Others see what you put there; "
      "your real armor still protects you. Cosmetic slots are not kept when you die.", "gx.trim", 2, 2, icon="minecraft:leather_chestplate", xp=10),
    Q("gx.ydm", "check", "Weapons on Your Back", "&6YDM's Weapon Master&r shows the tools and weapons in your hotbar on your character, with their own spots for a shield and banner. "
      "Its settings key (&eV&r) is also Iron's spell-cast key: rebind one in Controls.", "gx.cosmetic", 4, 2, icon="minecraft:iron_sword", xp=10, opt=True),
    Q("gx.ali", "check", "Recipes, Loot and Groups (EMI)", "The item list is &6EMI&r. Press &aR&r on an item for its recipes, &aU&r for its uses. "
      "&6EMI Loot&r adds tabs for the blocks, mobs and chests that drop it; &6EMI Ores&r shows where ores generate.{@pagebreak}"
      "&6EMIxx&r folds similar items into groups (walls, planks, potions and more): click a group to open or close it, and use the tabs at the top "
      "of the list for creative-style categories. EMI can also plan the whole crafting tree for an item and list the base materials it needs.", "gx.trim", -2, 2, icon="minecraft:chest", xp=10),
    Q("gx.mono", "check", "Ancient Monoliths", "&6Ancient Remnants&r hides rare monuments of a forgotten people, each design tied to a biome. Defeat the creatures guarding the "
      "&dElderheart&r at the centre to receive its blessing: Hunter Instincts, Warrior Wrath, Sentinel Aegis, Desperate Vitality, Architect Reach or Bountiful Harvest.\n"
      "---\nResearch Scraps left by a wandering trader fill in the &6Monolith Codex&r page by page.", "gx.trim", -2, -2, icon="ancient_remnants:monolith_codex", xp=30),
    Q("gx.grave", "check", "Death Is Not the End", "When you die, &6Yet Another Gravestone&r builds a grave where you fell and stores everything: "
      "armor, curios, your backpack, cosmetic armor and your XP. Only you can open it for 15 minutes, then anyone can. The richer the "
      "grave, the grander the stone. Many graves together become a cemetery, and ghosts may haunt it.", "gx.trim", 0, 3, icon="yagm:grave_tier_2", xp=10),
    Q("gx.shrine", "item:legendaryshrines:shrine", None, "Find a &6Shrine&r in the wild and use it to bind yourself. When you die you may choose to "
      "respawn at the shrine instead of your bed. Only one bond at a time; if the shrine is broken, the bond breaks.", "gx.grave", -2, 4.5, xp=20),
    Q("gx.waystone", "item:waystones:waystone", None, "&6Waystones&r link places you have visited: use one to teleport to any other you have activated. "
      "Ancient waystones in villages and the wild only break with a &6netherite&r pickaxe. Build your own on a &6Mechanical Crafter&r "
      "from a warp stone, stone and obsidian, plus a Source Gem, Arcane Essence and Salis Mundus.", "gx.grave", 2, 4.5, xp=40),
    Q("gx.scrap", "item:ancient_remnants:research_scrap", None, "Collect them to complete the Monolith Codex.", "gx.mono", -4, -2, opt=True),
], xp=20, accent=(120, 190, 230), icons=["minecraft:sentry_armor_trim_smithing_template", "dummmmmmy:target_dummy"])
