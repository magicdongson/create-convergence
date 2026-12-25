"""Quest chapters for the Nether and End overhauls: BetterNether, BetterEnd and their Farmer's Delight cutting add-ons."""
from quest_engine import *  # noqa
N, X = "betternether:", "betterend:"

art.strip("st_nether", "Nether gear", [(N + "cincinnasite_chestplate", "Cincinnasite"), (N + "nether_ruby_chestplate", "Ruby"), (N + "flaming_ruby_chestplate", "Flaming")], (235, 95, 60))
chapter("nether", "&cThe Deep Nether", N + "nether_ruby", "world", "BetterNether: new biomes, ruby and cincinnasite", [
    Q("bn.intro", "check", "A Living Nether", "Go in with fire resistance and water: heat still counts here. Then look around. There are jungles, swamps and grasslands now, with whole cities buried in the rock.\n"
      "@img:st_nether",
      "a.casing", 0, 0, size=1.5, sh="gear", icon="minecraft:netherrack", xp=40),
    Q("bn.cinc", f"item:{N}cincinnasite", None, "Look for yellow ore in the Nether walls. Crushing Wheels give about twice as much.\n"
      "@card:convergence:crushing/cincinnasite_ore", "bn.intro", 2, 0, size=1.25, sh="hexagon", xp=40),
    Q("bn.ingot", f"item:{N}cincinnasite_ingot", None, "Smelt it. You can build tools, lanterns and a whole set of blocks from it.", "bn.cinc", 4, 0),
    Q("bn.forge", f"item:{N}cincinnasite_forge", None, "A furnace that likes ore. Use it while you live in the Nether.", "bn.ingot", 6, -1),
    Q("bn.lantern", f"item:{N}cincinnasite_lantern", None, "Four ingots around glowstone. It looks good next to brass.", "bn.ingot", 6, 1, opt=True),
    Q("bn.armor", f"item:{N}cincinnasite_chestplate", "Cincinnasite Armor", "Eight ingots. Good armor if you have not found diamonds yet.", "bn.ingot", 4, 2, xp=60),
    Q("bn.pick", f"item:{N}cincinnasite_pickaxe", None, "A Cincinnasite head on a &6Handle&r. It breaks Nether blocks quickly.", "bn.ingot", 4, -2, xp=60),
    Q("bn.diamond", f"item:{N}cincinnasite_pickaxe_diamond", "Diamond-tipped Pick", "Add a diamond to your pickaxe at a Smithing Table. You need the Cincinnasite template for it.", "bn.pick", 6, -3, opt=True),
    Q("bn.knife", f"item:{N}cincinnasite_knife", None, "One ingot, one stick. Use it on the Chopping Board, or on Nether plants.", ["bn.ingot", "x.board"], 8, 0, sub="Farmer's Cutting"),
    Q("bn.ruby", f"item:{N}nether_ruby", None, "Mine the deep red ore. The eye that leads to &6Ignis&r needs two of these.\n"
      "@card:convergence:crushing/nether_ruby_ore", "bn.cinc", 2, -3, size=1.25, sh="hexagon", xp=60),
    Q("bn.rubyarmor", f"item:{N}nether_ruby_chestplate", "Ruby Armor", "Eight rubies. Better than Cincinnasite, and the next step makes it burn.", "bn.ruby", 2, -5, xp=80),
    Q("bn.template", f"item:{N}flaming_ruby_upgrade_smithing_template", "Flaming Template", "Search the chests in Nether libraries and wither towers. Copy it with seven diamonds and a ruby so you have one for each piece.", "bn.city", 0, -5, xp=80),
    Q("bn.flame", f"item:{N}flaming_ruby_chestplate", "Flaming Ruby Armor", "Take ruby armor, the template and a netherite ingot to a Smithing Table.", ["bn.rubyarmor", "bn.template"], 0, -7, size=1.5, sh="gear", xp=200),
    Q("bn.city", "check", "Nether Cities", "Follow walls and lights in the rock until you find a city. Its chests hold templates, ruby gear and black apples.", "bn.intro", 0, -3, icon="minecraft:nether_bricks", xp=60),
    Q("bn.apple", f"item:{N}black_apple", None, "Look for it in the wild, or in the chests of a ghast hive. You need it for medicine.", "bn.intro", 0, 2),
    Q("bn.agave", f"item:{N}agave_medicine", None, "Three agave leaves in a stalagnate bowl. Eat it when you are poisoned.", "bn.apple", 2, 3),
    Q("bn.herbal", f"item:{N}herbal_medicine", None, "Agave, a black apple, a cooked mushroom and nether wart in a bowl. Stronger than plain agave.", "bn.agave", 4, 4, xp=40),
    Q("bn.bowl", f"item:{N}stalagnate_bowl_mushroom", "Stalagnate Stew", "Two mushrooms in a Nether bowl. Simple food for a long walk.", "bn.apple", 0, 4, opt=True),
    Q("bn.naga", f"kill:{N}naga", None, "It waits in the swamps and spits poison. Go around it and hit it from the side. Milk helps.", "bn.intro", -2, 0, xp=60),
    Q("bn.jelly", f"kill:{N}hydrogen_jellyfish", None, "It floats, and it explodes when it dies. Use a bow and stay far away.", "bn.intro", -2, 2, opt=True),
    Q("bn.pig", f"kill:{N}flying_pig", None, "A pig with bat wings. It drops pork, so it is still a pig.", "bn.jelly", -2, 4, opt=True),
    Q("bn.skel", f"kill:{N}jungle_skeleton", None, "Skeletons that hunt between the jungle trees. Watch your back and carry a shield.", "bn.naga", -4, 0, opt=True),
], xp=30, accent=(235, 95, 60), icons=[N + "nether_ruby", N + "cincinnasite_ingot"])

art.strip("st_end", "End metals", [(X + "thallasium_ingot", "Thallasium"), (X + "terminite_ingot", "Terminite"), (X + "aeternium_ingot", "Aeternium")], (170, 110, 230))
chapter("theend", "&5The Far End", X + "aeternium_ingot", "world", "BetterEnd: new islands, three metals and infusion", [
    Q("be.intro", "check", "A New End", "The islands beyond the dragon are alive now: glowing forests, crystal mountains and hot springs. Bring an airship or an elytra, because there is a lot of nothing in between.\n"
      "@img:st_end",
      ["bn.intro", "be.dragon"], 0, 0, size=1.5, sh="gear", icon="minecraft:end_stone", xp=80),
    Q("be.dragon", "kill:minecraft:ender_dragon", "The Ender Dragon", "Shoot the crystals on the towers first, or the dragon keeps healing. Then hit it when it lands. When it dies, a gateway to the outer islands opens. Throw an ender pearl in.",
      "e.motor", -2, -4, size=1.25, xp=200),
    Q("be.raw", f"item:{X}thallasium_raw", None, "Look for ore in end stone. Crushing Wheels give about twice as much.\n"
      "@card:convergence:crushing/thallasium_ore", "be.intro", 2, 0, xp=50),
    Q("be.thal", f"item:{X}thallasium_ingot", None, "Smelt it. This is your first End metal, and the smelter below needs it.", "be.raw", 4, 0),
    Q("be.smelter", f"item:{X}end_stone_smelter", None, "Put two things in and fuel below: it melts them into one metal. A heated Mechanical Mixer does the same job.", "be.thal", 4, -2),
    Q("be.dust", f"item:{X}ender_dust", None, "Grind ender pearls in a Millstone, or hit them with a hammer on an anvil.", "be.intro", 2, 2),
    Q("be.term", f"item:{X}terminite_ingot", None, "Mix iron or thallasium with ender dust over heat. The &5Void Eye&r needs two.\n"
      "@card:convergence:mixing/terminite_from_thallasium", ["be.thal", "be.dust"], 6, 0, size=1.25, sh="hexagon", xp=80),
    Q("be.knife", f"item:{X}terminite_knife", None, "One ingot, one stick. Cut End plants on the Chopping Board with it.", ["be.term", "x.board"], 6, 2, sub="Farmer's Cutting"),
    Q("be.tarmor", f"item:{X}terminite_chestplate", "Terminite Armor", "Hammer ingots into plates on an anvil, then craft eight plates into a chestplate.", "be.term", 6, -2, xp=100),
    Q("be.aet", f"item:{X}aeternium_ingot", None, "Mix a terminite and a netherite ingot over a &6superheated&r burner. You need four for the &6Creative Crate&r.\n"
      "@card:convergence:mixing/aeternium", "be.term", 8, 0, size=1.5, sh="gear", xp=200),
    Q("be.anvil", f"item:{X}aeternium_anvil", None, "Upgrade a terminite anvil at a Smithing Table. Aeternium is too hard for any other anvil.", "be.aet", 10, 0, xp=100),
    Q("be.sword", f"item:{X}aeternium_sword", None, "Forge the blade on your new anvil, then join it to a handle at a Smithing Table or an Anvil.", "be.anvil", 12, 0, xp=150),
    Q("be.aarmor", f"item:{X}aeternium_chestplate", "Aeternium Armor", "Hammer aeternium into a plate and add it to a terminite chestplate at a Smithing Table. Nothing in the End protects you better.", ["be.tarmor", "be.anvil"], 10, -2, size=1.25, sh="gear", xp=250),
    Q("be.amber", f"item:{X}amber_gem", None, "Four raw amber make a gem. It works wherever &6amber&r is asked for, so it also makes Levitite and the Desert Eye.", "be.intro", 0, -2),
    Q("be.crystal", f"item:{X}crystal_shards", None, "Break the aurora crystals in the caves. Take a stack: the next steps all want them.", "be.amber", 0, -4),
    Q("be.pedestal", f"item:{X}infusion_pedestal", None, "Place this one in the middle and eight pedestals in a ring around it. Your item goes in the middle, the extras on the ring. Then wait.", "be.crystal", 2, -4, xp=80),
    Q("be.cryst", f"item:{X}crystalite_chestplate", "Crystalite Armor", "Put a terminite chestplate in the middle, amber on one pedestal and four crystal shards around. Wait, then take it.", ["be.pedestal", "be.tarmor"], 4, -4, xp=200),
    Q("be.elytra", f"item:{X}elytra_crystalite", "Crystalite Elytra", "Put an elytra in the middle, with four crystal shards, three enchanted membranes and amber around it. You get wings that protect you.", "be.cryst", 6, -4, size=1.25, sh="gear", xp=250),
    Q("be.eternal", f"item:{X}eternal_crystal", None, "An End Crystal in the middle, four crystal shards and four ender shards around it. Make one for each pedestal of an Eternal Portal.", "be.pedestal", 2, -6, xp=150),
    Q("be.portal", "check", "The Eternal Portal", "Look for a huge broken ring on the outer islands. Place your crystals on its pedestals and it wakes up.", "be.eternal", 4, -6, icon="minecraft:end_portal_frame", xp=150),
    Q("be.moth", f"kill:{X}silk_moth", None, "It lives in the Blossoming Spires. You want its silk.", "be.intro", -2, 0, opt=True),
    Q("be.silk", f"item:{X}silk_fiber", None, "Silk moths drop it, and their hives hold more.", "be.moth", -4, 0, opt=True),
    Q("be.slime", f"kill:{X}end_slime", None, "Slime balls without a swamp. Useful, as sticky things go.", "be.intro", -2, 2),
    Q("be.walker", f"kill:{X}shadow_walker", None, "It hunts in the shadow forest. Bring light and keep turning around.", "be.slime", -4, 2, xp=60),
    Q("be.fish", f"item:{X}end_fish_cooked", None, "Catch fish in the End's lakes and cook them. The raw ones work in your normal dishes as well.", "be.intro", 0, 2.5),
    Q("be.jelly", f"item:{X}blossom_berry_jelly", None, "Blossom berries, sugar, gelatine and a bottle of water. Sweet, for so far from home.", "be.fish", 0, 4.5),
    Q("be.pie", f"item:{X}cave_pumpkin_pie", None, "Cave pumpkin, blossom berries and sugar. The best reason to go into those caves.", "be.jelly", 2, 4.5, opt=True),
    Q("be.village", "check", "End Villages", "Look for small houses and libraries on the islands. Their chests hold upgrade templates.", "be.intro", -2, -2, icon="minecraft:bell", xp=60),
], xp=40, accent=(170, 110, 230), icons=[X + "aeternium_ingot", X + "amber_gem"])
