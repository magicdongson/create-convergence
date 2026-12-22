"""Quest chapter for Create: Protection Pixel, steam-powered armor built on Immersive Engineering's steel."""
import json
from quest_engine import *  # noqa
P = "protection_pixel:"


def card(rid, title):
    """A recipe card with a readable title: the mod's ids run their words together."""
    rid = rid if ":" in rid else P + rid
    r = json.loads(json.dumps(art.recipe(rid)).replace('"fluid": "minecraft:lava"', '"item": "minecraft:lava_bucket"'))  # cards draw every fluid as water
    return "@img:" + art.card_recipe(rid, title=title, rjson=r)[0]


art.strip("st_pixel", "What a suit needs", [(P + "powerengine", "Reactor"), (P + "watertank", "Water"), (P + "flarerod", "Flare Rods"),
          (P + "closed_helmet", "Suit"), (P + "brassarmorplate", "Plates")], (205, 120, 72))
chapter("pixel", "&6Protection Pixel", P + "powerengine", "tech", "Steam-powered armor", [
    Q("pp.intro", "check", "Armor That Runs on Steam", "A suit is a helmet, chestplate and leggings, each with its own power. The suit's reactor drives them all, and armor plates give most of the protection.\n"
      "&cWith no running reactor the powers stop, and the suit slows and weakens you.&r\n@img:st_pixel", "ie.steel", 0, 0, size=1.5, sh="gear", icon=P + "nightdemon_helmet", xp=40),
    Q("pp.link", f"item:{P}linkplate_chestplate", "Link-plate Armor", "The simple start: a full set of four made from iron sheets, andesite alloy and Iron Armor Plates. It needs no reactor and has no powers.\n" + card("linkplatechestloot", "Link-plate Chestplate"),
      ["pp.intro", "b.crafter"], -2.5, 0),
    Q("pp.hanger", f"item:{P}armorhanger", "Armor Hanger", "Shows off a chestplate, leggings and boots. It is also how you put on and take off a &6Steam Exoskeleton&r, a light frame that cannot be worn with a suit.",
      "pp.link", -2.5, 2, opt=True),
    Q("pp.reactor", f"item:{P}powerengine", "Combustion Reactor", "The heart of the suit. Right-click it to load one water tank and up to eight Flare Rods.\n" + card("reactorloot", "Combustion Reactor"),
      ["pp.intro", "b.tank", "b.sheet"], 2.5, 0, size=1.25, sh="hexagon", xp=80),
    Q("pp.flare", f"item:{P}flarerod+item:{P}watertank", "Water and Fire", "Fill an Empty Disposable Water Tank with a Spout. Make Flare Rods from blaze rods, or mix them from blaze powder, coal coke and andesite alloy.\n"
      "You can carry a weight of &610&r, plus &61&r for each Flare Rod. Go over it and you slow down.\n" + card("convergence:mixing/flarerod_from_coke", "Flare Rod"), ["pp.reactor", "b.spout"], 2, -2, xp=60),
    Q("pp.platform", f"item:{P}armorloadplatform", "Armor Load Platform", "Your workshop. Pipe in &6lava&r, stand on it in your suit and press &eRight Shift&r. Here you put in the reactor, one piece of gear and the armor plates. Fitting plates or taking them out uses 100 mB of lava each time.\n"
      + card("platformloot", "Armor Load Platform"), ["pp.reactor", "b.crafter"], 5, 0, size=1.25, sh="hexagon", xp=80),
    Q("pp.plate", f"item:{P}brassarmorplate", "Brass Armor Plate", "A helmet holds 2 plates, a chestplate 5 and leggings 4. Each brass plate gives 1.5 armor and 0.5 toughness but weighs 2, so a full suit weighs 22. Iron plates give 1 armor and weigh 1.",
      "pp.platform", 7.5, 0, xp=60),
    Q("pp.alloyplate", f"item:{P}alloyarmorplate", "Alloy Armor Plate", "Stronger than brass and lighter: 2 armor and 1 toughness for a weight of 1.5. Saw a Netherite Ingot into two small sheets, then add a steel plate and andesite alloy.\n" + card("alloyplate", "Alloy Armor Plate"),
      "pp.plate", 10, 0, size=1.25, sh="hexagon", xp=120),
    Q("pp.kit", f"item:{P}armorplatekit+item:{P}equipmentkit", "Repair Kits", "The Armor Plate Kit mends worn plates. The Equipment Kit mends gear such as wings and hooks. Fix brass suits with brass ingots on an anvil.",
      ["pp.plate", "b.sturdy"], 7.5, 2, opt=True, xp=60),
    Q("pp.lining", f"item:{P}chestplatelining+item:{P}leggingslining", "Linings", "Steel armor from Immersive Engineering, a Precision Mechanism and blaze powder. Every suit chestplate and pair of leggings starts from one.\n" + card("chestplatelingingloot", "Chestplate Lining"),
      ["pp.intro", "b.precision"], 2.5, 2, xp=80),
    Q("pp.helm", f"item:{P}closed_helmet", "Suit Helmets", "Any helmet starts from a &6Steel Helmet&r. Closed can shrug off fire and helps you breathe while you swim. Night Demon sees in the dark, Plague clears bad effects, and Hunter marks what your arrows hit. Those three take &cparts of the undead&r: Somnolence Extract, an Acid Sack and Hunter Eyes. "
      "Hammer, Lancer and Blood Prisoner are made for fighting.\n" + card("closedloot", "Closed Helmet"), ["pp.intro", "b.crafter"], 0, 2, xp=80),
    Q("pp.chest", f"item:{P}breaker_chestplate", "Suit Chestplates", "Breaker adds 3 damage to every hit. Pioneer digs faster, Worker-Hornet reaches farther, Typhoon swings faster and Falconnest sends out drones. "
      "Hellsnake, Magnetic Storm, Wings of Prism and Float Shield are there to try too.\n" + card("breakerloot", "Breaker Chestplate"), ["pp.lining", "b.crafter"], 5, 2, xp=80),
    Q("pp.legs", f"item:{P}slingshot_leggings+item:{P}socks_boots", "Suit Leggings", "Slingshot runs faster and jumps higher. Anchor Point softens falls, and Buoyancy walks on liquids.\n"
      "&cWear Protective Lining Socks with them&r, or you can hardly walk.\n" + card("slingshotloot", "Slingshot Leggings"), ["pp.lining", "b.crafter"], 5, 4, xp=80),
    Q("pp.overlock", f"item:{P}heatoverlockingmechanism", "Heat Overlock Mechanism", "Seven rounds on a sturdy sheet, each with a Precision Mechanism, an &6Advanced Electronic Component&r and a copper sheet. About one in six fails.\n"
      "Gear has three slots for these. Each one makes it work better.\n" + card("heatoverlockmechanismloot", "Heat Overlock Mechanism"), ["pp.helm", "b.sturdy"], 0, 4, size=1.25, sh="hexagon", xp=200),
    Q("pp.alloy", f"item:{P}closedas_helmet", "The Alloy Tier", "Any brass piece can become its &6-AS&r version, with more armor and stronger powers. Helmets take one round of assembly, chestplates and leggings take two. Each round uses an Overlock Mechanism.\n"
      + card("closedasloot", "Closed-AS Helmet"), "pp.overlock", 0, 6, size=1.5, sh="gear", xp=300),
    Q("pp.tosaki", f"item:{P}tosaki_chestplate", "The Tosaki Set", "Made for the Nether. Wear all three pieces to resist fire, and swim well in lava. Piglins leave you alone. The ceramic is clay, quartz and &6aluminium&r pressed in a basin.\n"
      + card("hrcsheetloot", "Heat Resistant Ceramic Sheet") + "\n" + card("tosakichestloot", "Tosaki Chestplate"), "pp.lining", 2.5, 4, size=1.5, sh="gear", xp=300),
    Q("pp.wing", f"item:{P}maneuveringwing", "Maneuvering Wing", "An elytra with propellers. It speeds you up as you glide, with no fireworks. Press Space twice to stop flying.", "pp.platform", 3.5, -2, xp=100),
    Q("pp.jet", f"item:{P}suspjetpack", "Susp-Jetpack", "Hangs you in the air. Crouch and press Space. It uses the air in a &6Backtank&r on your back. The Heat Pulse Thruster pushes you forward instead, but it overheats fast.",
      "pp.platform", 5, -2, xp=80),
    Q("pp.hook", f"item:{P}hookcannon", "Hook Cannon", "Crouch and press Space to fire a hook. It pulls you up a wall, or pulls your prey to you.\n" + card("hookcannonloot", "Hook Cannon"), "pp.platform", 6.5, -2, xp=80),
    Q("pp.cannon", f"item:{P}cannonarm+item:{P}steelcorecannonshell*2", "Cannon Arm", "Crouch and press Space to fire up to two shells. Each pair of shells is built around an &6Armor-Piercing Cartridge&r. The Pneumatic Grenade Launch Arm works the same way and throws up to four grenades.\n"
      + card("cannonshellloot", "Steelcore Cannon Shell"), ["pp.platform", "b.sturdy", "ie.ap"], 8, -2, xp=100),
], xp=50, accent=(205, 120, 72), icons=[P + "powerengine", P + "nightdemon_helmet"])
