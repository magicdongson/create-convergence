"""Quest chapters for The Upfall, Enchantment Industry, the two magic cooking mods and Naturalist."""
from quest_engine import *  # noqa
U, E, A, F, N, S = "upfall:", "create_enchantment_industry:", "arsdelight:", "farmers_spell:", "naturalist:", "irons_spellbooks:"

art.strip("st_upfall", "Above netherite", [(U + "nimbusite_ingot", "Nimbusite"), (U + "levitite_ingot", "Sky Levitite"), (U + "kairite_gear", "Kairite")], (130, 205, 250))
chapter("upfall", "&bThe Upfall", U + "skyward_key", "world", "Where the sky falls upward", [
    Q("uf.key", f"item:{U}skyward_key", None, "The way up: an elytra, a Nether Star, feathers and a block of &bLevitite&r, the crystal that lifts your airships.\n@card:upfall:skyward_key",
      ["k.levitite", "be.intro"], 0, 0, size=1.25, sh="hexagon", xp=150),
    Q("uf.frame", f"item:{U}halo_frame", None, "Built around an &5Aeternium Ingot&r. One craft gives eight.\n@card:upfall:halo_frame", ["uf.key", "be.aet"], 2, 0, xp=150),
    Q("uf.enter", "dim:upfall:the_upfall", "Fall Upward", "Build the portal in the Overworld &6above Y 200&r and light it with the Skyward Key. Fly the frames up by airship.\n@img:st_upfall",
      "uf.frame", 4, 0, size=1.75, sh="gear", icon=U + "halo_frame", xp=250),
    Q("uf.compass", f"item:{U}updraft_compass", None, "Points to the nearest updraft: a column of mist that carries you up.", "uf.nimb", 8, -3),
    Q("uf.flask", f"item:{U}nimbus_flask", None, "Makes a small cloud under your feet. It has saved many falls.", "uf.enter", 4, -2),
    Q("uf.berry", f"item:{U}cloudberry", None, "Grows on the islands. Farmer's Delight counts it as a berry.", "uf.enter", 4, 2),
    Q("uf.tart", f"item:{U}cloudberry_tart", None, "Cloudberries, sugar, egg and wheat.", "uf.berry", 4, 4, opt=True),
    Q("uf.graze", f"item:{U}cooked_skygrazer_meat", None, "Works in any recipe that takes beef.", "uf.berry", 2, 4, opt=True),
    Q("uf.hamlet", "check", "Cloud Hamlets", "The Loftkin live here and will barter. They may sell a Nimbusite template.", "uf.enter", 2, 2, icon=U + "cloud_lantern", xp=60),
    Q("uf.nimb", f"item:{U}nimbusite_ingot", None, "Needs a &6netherite pickaxe&r. Crushing Wheels give more.\n@card:convergence:crushing/upfall_nimbusite_ore", "uf.enter", 6.5, 0, size=1.25, sh="hexagon", xp=150),
    Q("uf.ntemp", f"item:{U}nimbusite_upgrade_smithing_template", None, "Found in Drifting Ruins and Pearl Aeries, or bought from a Loftkin.", "uf.hamlet", 0, 3, xp=100),
    Q("uf.narmor", f"item:{U}nimbusite_chestplate", "Nimbusite Armor", "The first tier above netherite.", ["uf.nimb", "uf.ntemp"], 6.5, 5.5, size=1.25, sh="gear", xp=250),
    Q("uf.kairite", f"item:{U}kairite_gear", None, "Mine Kairite in the Rustworks &6as it flares&r. Crushing it gives dust, and nine dust make a gear.", "uf.enter", 6, -5, xp=80),
    Q("uf.mask", f"item:{U}veil_mask", None, "Lets you breathe in Veil Gas. The blueprint is in Stalled Engines.", "uf.kairite", 8, -5, xp=80),
    Q("uf.watch", f"item:{U}phase_watch", None, "Tells the Chronospire's time. Its blueprint is in Stalled Engines too.", "uf.kairite", 6, -7),
    Q("uf.glass", f"item:{U}rewinding_hourglass", None, "Solve the Chronospire's puzzles and open its vault.", "uf.watch", 8, -7, xp=150),
    Q("uf.shard", f"item:{U}levitite_shard", None, "Only in the rare Gilded Ridge, and only with a &6Nimbusite pickaxe&r. Not the same as the airship crystal, but a mixer can turn one into the other.\n@card:convergence:mixing/levitite_from_sky_shard",
      "uf.nimb", 9, 0, xp=150),
    Q("uf.lev", f"item:{U}levitite_ingot", None, "Shards and Nimbusite. A superheated mixer needs fewer of both.\n@card:convergence:mixing/sky_levitite", "uf.shard", 11, 0, size=1.25, sh="hexagon", xp=200),
    Q("uf.larmor", f"item:{U}levitite_chestplate", "Sky Levitite Armor", "The strongest set up here. Templates hang in Inverted Observatories.", ["uf.lev", "uf.narmor"], 11, 5.5, size=1.5, sh="gear", xp=400),
    Q("uf.quantum", f"item:{U}quantum_pedestal", None, "Gives Sky Levitite gear new powers. The blueprint is in Shifting Vaults.", "uf.lev", 13, 0, xp=200),
    Q("uf.sceptre", f"item:{U}gravity_sceptre", None, "Walk on the ceiling. Kept in a Pearl Aerie.", "uf.compass", 10, -3, xp=150),
    Q("uf.fold", f"item:{U}fold_shard*4", None, "In the chests of the cubes that float around a Tilted Reliquary.", "uf.lev", 11, -2.5, xp=150),
    Q("uf.warden", f"kill:{U}fold_warden", None, "Set the four shards in their sockets, then hold your nerve. It drops the &dFold Anchor&r.", "uf.fold", 13, -2.5, size=2.0, sh="gear", icon=U + "fold_anchor", xp=600),
    Q("uf.heart", f"item:{U}fold_heart", None, "The still-turning core of the Warden.", "uf.warden", 15.5, -2.5, xp=300),
    Q("uf.source", f"item:{U}lumen_shard", None, "From crystal clusters. The Imbuement Chamber turns one into a &dSource Gem&r.\n@card:convergence:imbuement/source_gem_from_lumen_shard", "uf.enter", 2, -2),
], xp=60, accent=(130, 205, 250), icons=[U + "skyward_key", U + "nimbusite_ingot"])

art.strip("st_xp", "Liquid experience", [(E + "experience_bucket", "Experience"), (E + "enchanting_template", "Template"), (E + "experience_cake", "Enchanting Cake")], (150, 225, 70))
chapter("xpworks", "&aEnchantment Industry", E + "blaze_enchanter", "tech", "Liquid experience and enchanting Blazes", [
    Q("ei.grind", f"item:{E}mechanical_grindstone", None, "Grinds experience nuggets into a liquid, and does all a grindstone and sandpaper do.", "b.brass", 0, 0, size=1.25, sh="hexagon"),
    Q("ei.xp", f"item:{E}experience_bucket", None, "Your crushers already make experience nuggets. Grind them and pipe the liquid.\n@img:st_xp", ["ei.grind", "b.tank"], 2, 0, size=1.5, sh="gear", xp=60),
    Q("ei.hatch", f"item:{E}experience_hatch", None, "Puts your own experience into a tank, and gives it back.", "ei.xp", 2, 2),
    Q("ei.lantern", f"item:{E}experience_lantern", None, "Soaks up experience orbs, and yours too if you stand close. Works on moving machines.", "ei.hatch", 4, 2),
    Q("ei.template", f"item:{E}enchanting_template", None, "Pressed from a block of experience. Enchant it once, then use it on gear.", "ei.xp", 4, 0),
    Q("ei.upgrade", "item:create_dragons_plus:blaze_upgrade_smithing_template", None, "Turns a Blaze Burner into something cleverer. Make the first in Mechanical Crafters, then copy it by hand.\n@card:convergence:mechanical_crafting/blaze_upgrade", ["b.burner", "b.crafter", "b.sturdy"], 4, -2, sub="Create: Dragons Plus"),
    Q("ei.enchanter", f"item:{E}blaze_enchanter", None, "A Blaze that enchants for you. Feed it liquid experience.", ["ei.template", "ei.upgrade"], 6, 0, size=1.5, sh="gear", xp=120),
    Q("ei.forger", f"item:{E}blaze_forger", None, "An anvil with no repair cost, built on Iron's &dArcane Anvil&r.", ["ei.enchanter", "m.anvil"], 8, 0, size=1.25, sh="hexagon", xp=150),
    Q("ei.printer", f"item:{E}printer", None, "Copies books, enchanted books, name tags and train schedules. It works on Iron's &dInscription Table&r.\n@card:create_enchantment_industry:crafting/printer", ["ei.xp", "m.table", "b.spout"], 0, 2, xp=80),
    Q("ei.cake", f"item:{E}experience_cake", None, "Feed it to a Blaze Forger to go past the usual enchantment limits. &cPut a Lightning Rod nearby.", "ei.forger", 10, 0, size=1.25, sh="gear", xp=200),
], xp=50, accent=(150, 225, 70), icons=[E + "experience_cake", E + "experience_bucket"])

art.strip("st_mcook", "Cook with magic", [(F + "alchemist_pot", "Arcane Pot"), (A + "wilden_meat", "Wilden"), (F + "dragon_pizza", "Dragon Pizza")], (235, 130, 200))
chapter("mcook", "&dThe Enchanted Kitchen", F + "alchemist_pot", "magic", "Magic mods meet Farmer's Delight", [
    Q("ek.intro", "check", "Two Kinds of Magic Food", "To the right, &dArs Nouveau&r: pods, bark and Wilden meat. Below, &5Iron's Spells&r: an arcane pot that unlocks dishes with scrolls.\n@img:st_mcook",
      "x.pot", 0, 0, size=1.5, sh="gear", icon=F + "alchemist_pot", xp=40),
    Q("ek.bark", f"item:{A}flourishing_bark", None, "Cut green archwood on a board with an &6axe&r. Each colour gives its own bark.", ["ek.intro", "ar.gem"], 2, 0),
    Q("ek.jam", f"item:{A}activated_mendosteen_jam", None, "Bark brings out the best in a pod.", "ek.bark", 4, 0),
    Q("ek.jelly", f"item:{A}mendosteen_jelly", None, "Place it to bounce anyone who falls on it.", "ek.jam", 6, 0, opt=True),
    Q("ek.soup", f"item:{A}arch_soup", None, "Four barks in one bowl.", "ek.bark", 2, -2),
    Q("ek.wilden", f"item:{A}wilden_meat", None, "Kill a &6Wilden Hunter&r with a knife in hand.", "ek.bark", 4, -2, xp=60),
    Q("ek.stew", f"item:{A}wilden_stew", None, "More mana, faster mana and stronger spells. Millstones grind twice as much horn powder.\n@card:convergence:milling/wilden_horn", "ek.wilden", 6, -2, xp=80),
    Q("ek.chimera", f"item:{A}chimera_meat", None, "Kill the &cWilden Chimera&r with a knife. Use an axe for its horn.", ["ek.wilden", "ar.ritual"], 4, -4, xp=120),
    Q("ek.honey", f"item:{A}honey_glazed_chimera", None, "A feast for a whole party of mages.", "ek.chimera", 6, -4, size=1.25, sh="gear", xp=200),
    Q("ek.eknife", f"item:{A}enchanters_knife", None, "Casts a spell with every hit. Set the spell at the Scribe's Table.", ["ek.bark", "ar.apparatus"], 0, -2, xp=100),
    Q("ek.pot", f"item:{F}alchemist_pot", None, "Arcane ingots and hogskin around a Cooking Pot. Its mist draws in &dFoodgeists&r.", ["ek.intro", "m.arcaneingot"], 0, 2, size=1.25, sh="hexagon", xp=80),
    Q("ek.season", f"item:{F}foodgeist_seasoning", None, "A gift from a Foodgeist you have fed.", "ek.pot", 2, 2, xp=80),
    Q("ek.cheese", f"item:{F}foodgeist_cheese", None, "Seasoning and milk.", "ek.season", 4, 2),
    Q("ek.mithril", f"item:{F}mithril_cheese", None, "Cheese wrapped in mithril. It makes the best knives.", ["ek.cheese", "m.mithril"], 6, 2, xp=80),
    Q("ek.scrap", f"item:{F}decrepit_scrap", None, "Dropped by Citadel Keepers.", "ek.pot", 4, 4, xp=80),
    Q("ek.mknife", f"item:{F}mithril_knife", None, "Four elemental knives start from this one.", ["ek.mithril", "ek.scrap"], 8, 2, size=1.25, sh="hexagon", xp=120),
    Q("ek.pizza", f"item:{F}dragon_pizza", None, "Dragon breath, cheese and dough, served on dragonskin.", "ek.cheese", 4, 0.75, opt=True, xp=100),
    Q("ek.rune", f"item:{F}glutton_rune", None, "Eight seasonings around a blank rune.", ["ek.season", "m.rune"], 2, 4, xp=100),
    Q("ek.ring", f"item:{F}foodgeist_ring", None, "Eat twice as fast, and good food gives more mana.", "ek.rune", 2, 6, xp=120),
    Q("ek.orb", f"item:{F}upgrade_orb_gluttony", None, "Gluttony is its own school of magic.", ["ek.rune", "m.orb"], 0, 6, size=1.25, sh="gear", xp=200),
    Q("ek.beet", f"item:{F}amethyst_beetroot", None, "Use a Deployer to put an Amethyst Shard on beetroot seeds, then plant them on amethyst or calcite.\n@card:convergence:deploying/amethyst_beetroot_seeds", "ek.pot", -2, 2),
    Q("ek.burger", f"item:{F}amethyst_burger", None, "The butter in it only cooks with a &eHoly&r spell scroll in the pot.", "ek.beet", -2, 4, opt=True),
    Q("ek.egg", f"item:{F}icy_egg", None, "From Ice Spiders and Strays.", "ek.pot", 0, 4),
], xp=40, accent=(235, 130, 200), icons=[F + "alchemist_pot", A + "wilden_meat"])

art.strip("st_animals", "Wild things", [(N + "antler", "Antler"), (N + "fur", "Fur"), (N + "butterfly", "Butterfly")], (150, 200, 90))
chapter("animals", "&2Naturalist", N + "antler", "world", "47 animals: what they give, and what it is for", [
    Q("an.intro", "check", "Wild Neighbours", "Deer in the woods, lions on the savanna, whales at sea. Most leave you alone. Bears, tigers and hippos may not.\n@img:st_animals",
      "w.start", 0, 0, size=1.5, sh="gear", icon=N + "butterfly", xp=30),
    Q("an.net", f"item:{N}capture_net", None, "Catches butterflies, birds and other small things.", "an.intro", 2, 0),
    Q("an.fly", f"item:{N}butterfly", None, "Caught with a net.", "an.net", 4, 0, opt=True),
    Q("an.goop", f"item:{N}glow_goop", None, "From fireflies or baked glow berries. Mix with ink for glow ink.\n@card:convergence:mixing/glow_ink", "an.net", 4, 2),
    Q("an.hide", f"item:{N}hide", None, "Wash it with a fan for leather.\n@card:convergence:splashing/hide", "an.intro", 0, 2),
    Q("an.sack", f"item:{N}knapsack", None, "Three hides sewn together. It carries a small animal, so you can bring one home.", "an.hide", 2, 2),
    Q("an.fur", f"item:{N}fur", None, "Bears, lions and mammoths. Four pieces of &bSnow Gear&r can be made from it, no wool needed.\n@card:convergence:snow_chestplate_from_fur", "an.hide", 0, 4, size=1.25, sh="hexagon", xp=40),
    Q("an.antler", f"item:{N}antler", None, "Shed by deer. A Millstone turns it into bone meal.\n@card:convergence:milling/antler", "an.intro", -2, 0),
    Q("an.venison", f"item:{N}cooked_venison", None, "Any recipe that takes beef takes venison too.", "an.antler", -4, 0),
    Q("an.stew", "item:farmersdelight:beef_stew", "Hunter's Stew", "Make a beef stew. Venison, bushmeat or mammoth will do.", ["an.venison", "x.pot"], -4, 2, sub="Farmer's Delight"),
    Q("an.mammoth", f"item:{N}cooked_mammoth_meat", None, "A mammoth feeds a village. Cold places only.", "an.venison", -4, -2, xp=60),
    Q("an.fat", f"item:{N}fat", None, "From boars, mammoths and whales. Heat it with string to make candles.\n@card:convergence:mixing/fat_candle", "an.intro", -2, 2),
    Q("an.gland", f"item:{N}scorpion_poison_gland", None, "A scorpion's sting. It works as a focus for Iron's &2Nature Rune&r.", "an.intro", 0, -2, xp=40),
    Q("an.tooth", f"item:{N}tooth", None, "From big cats, sharks and alligators.", "an.gland", 2, -2, opt=True),
    Q("an.whistle", f"item:{N}whistle", None, "Tells a tamed animal to follow you or to wander.", "an.intro", 2, -3.5, opt=True),
], xp=25, accent=(150, 200, 90), icons=[N + "antler", N + "butterfly"])
