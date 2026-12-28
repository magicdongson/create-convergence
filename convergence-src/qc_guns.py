"""Quest chapter for Create: Gunsmithing: steam-age guns fed by Iron's Artifice bullets and Immersive Engineering steel."""
from quest_engine import *  # noqa
C = "cgs:"


def card(rid, title):
    return "@img:" + art.card_recipe(rid if ":" in rid else C + rid, title=title)[0]


art.strip("st_rounds", "From bullet to round", [("irons_artifice:blackpowder", "Powder"), ("irons_artifice:bullet", "Bullet"), (C + "round_revolver_blank", "Blank"),
          (C + "round_revolver", "Round"), (C + "round_revolver_piercing", "Piercing")], (200, 165, 90))
chapter("guns", "&6Create: Gunsmithing", C + "gatling", "tech", "Steam-age guns, from flintlock to rocket launcher", [
    Q("cg.intro", "check", "The Gunsmith's Trade", "Heavy guns with parts you can swap. They fire ammo loaded in Create.\n"
      "&eX&r reloads, &eAlt + X&r opens the attachments, &eHome&r changes how it fires and &eEnd&r changes the ammo. &eCtrl + X&r strikes with a bayonet.\n@img:st_rounds", "ia.parts", 0, 0, size=1.5, sh="gear", icon=C + "revolver", xp=40),
    Q("cg.flint", f"item:{C}flintlock", None, "One heavy shot, then a long reload. Built from &6Simple Mechanical Components&r.\n" + card("flintlock", "Flintlock"), "cg.intro", 2, -2),
    Q("cg.paper", f"item:{C}paper_cartridge*4", None, "Powder and lead wrapped in paper. A Deployer line makes four from one sheet of paper, one more than by hand.", ["cg.flint", "ia.powder"], 4, -2),
    Q("cg.barrel", f"item:{C}flintlock_long_barrel", "Musket Barrel", "Your first attachment. Hold the gun and press &eAlt + X&r to fit it. Blunderbuss barrels, extra chambers and a bayonet fit too.", "cg.flint", 4, -3.5, opt=True),
    Q("cg.form", f"item:{C}press_form_revolver", "Press Forms", "Cut one from a &6steel plate&r in a Stonecutter. There is one each for revolver, gatling and shotgun shells. A Deployer holds it and never uses it up.", ["cg.intro", "ie.steel"], 2, 0),
    Q("cg.blank", f"item:{C}round_revolver_blank*8", "Blank Rounds", "Send brass sheets past two Deployers: one holds the press form, the next adds Blackpowder. One sheet gives eight revolver blanks, or four of the other kinds.",
      ["cg.form", "ia.powder", "b.deployer"], 4, 0),
    Q("cg.round", f"item:{C}round_revolver*8", "Loaded Rounds", "Deploy an &6Iron's Artifice Bullet&r onto a blank and it is ready to fire. Gatling rounds take a copper nugget as well. Shotgun rounds take Lead Balls instead.\n"
      + card("sequenced_assembly/revolver_round", "Revolver Round"), ["cg.blank", "ia.bullet"], 6, 0, size=1.25, sh="hexagon", xp=80),
    Q("cg.pierce", f"item:{C}round_revolver_piercing*8", "Piercing Rounds", "Deploy a &6steel nugget&r onto a loaded round. It hits half again as hard and goes through a target to hit what is behind it.", "cg.round", 8, 1.5, opt=True, xp=60),
    Q("cg.revolver", f"item:{C}revolver", None, "Six quick shots. Its works are &6Mechanical Components&r from Iron's Artifice, in a Mechanical Crafter.\n" + card("mechanical_crafting/revolver", "Gunsmith's Revolver"),
      ["cg.round", "ia.mech", "b.crafter"], 8, 0, size=1.25, xp=80),
    Q("cg.auto", f"item:{C}auto_fire", "Auto Fire", "Makes the revolver fire on its own while you hold the button. Add a Chamber Belt for more rounds, a Scope or a Stock.", ["cg.revolver", "b.precision"], 8, -1.7, opt=True, xp=60),
    Q("cg.shotgun", f"item:{C}shotgun", None, "Two barrels for close range. Load it with lead, nails or blaze powder.\n" + card("mechanical_crafting/shotgun", "Gunsmith's Shotgun"), "cg.revolver", 10, 1.5, xp=80),
    Q("cg.nailgun", f"item:{C}nailgun+item:{C}nail*16", "Nailgun", "Fast and quiet. It throws nails, which you saw from iron or steel nuggets. Its works are an &6Iron Mechanical Component&r and an air tank.\n"
      + card("mechanical_crafting/nailgun", "Nailgun"), ["cg.intro", "ie.parts", "b.precision"], 2, 2, size=1.25, xp=100),
    Q("cg.tank", f"item:{C}tank_water", "Fluid Container", "Steam needs water. Fill one with a Spout, then right-click it on the gun in your inventory to top the gun up. Fuel goes in the same way.", ["cg.nailgun", "b.spout"], 4, 3.2, opt=True),
    Q("cg.engine", f"item:{C}steam_engine", None, "A small Steam Engine for a gun. It fits the Nailgun, the Gatling Gun and the Blazegun, and it burns fuel and water.\n" + card("mechanical_crafting/steam_engine", "Weapon Steam Engine"),
      ["cg.nailgun", "v.steam"], 6, 2.2, xp=100),
    Q("cg.gatling", f"item:{C}gatling", None, "Give it a moment to spin up, then hold on. It takes four &6Steel Mechanical Components&r and eight steel plates.\n" + card("mechanical_crafting/gatling", "Gatling Gun"),
      ["cg.revolver", "ie.parts", "b.precision"], 10, 0, size=1.5, sh="gear", xp=200),
    Q("cg.drum", f"item:{C}gatling_drum", "Drum Magazine", "More rounds before you have to reload.", "cg.gatling", 12, 1, opt=True, xp=80),
    Q("cg.hammer", f"item:{C}hammer", None, "A piston on a stick, driven by the air in a Backtank. Fit a stone, iron, diamond or netherite head, as a hammer or an axe.\n" + card("mechanical_crafting/hammer", "Pneumatic Hammer"),
      ["cg.intro", "b.brass", "b.crafter"], 0, 2, xp=80),
    Q("cg.blaze", f"item:{C}blazegun", None, "A caged Blaze that spits fire. It runs on fuel and water, and &6Cinder Essence&r from Iron's Spells keeps it angry.\n" + card("mechanical_crafting/blazegun", "Blazegun"),
      ["cg.intro", "b.burner", "b.crafter"], -2, 0, size=1.25, xp=120),
    Q("cg.sulfur", "item:immersiveengineering:dust_sulfur+item:immersiveengineering:dust_saltpeter", "Homemade Gunpowder", "Sulfur ore is in the Nether. Saltpeter comes from rotten flesh, or from the guano under sleeping bats, mixed with water over heat. "
      "With charcoal they make gunpowder.\n" + card("immersiveengineering:crafting/gunpowder_from_dusts", "Gunpowder"), ["cg.intro", "b.mixer"], -2, 2, opt=True, xp=60),
    Q("cg.nade", f"item:{C}frag_grenade", None, "Pull the pin, count, throw.", ["cg.intro", "ia.powder", "b.sheet"], -2, -2, opt=True),
    Q("cg.rocket", f"item:{C}rocket", None, "A pipe, a block of TNT and a steel nose.\n&cRockets break blocks.&r Mind your base.", ["cg.gatling", "b.deployer"], 12, -1, xp=80),
    Q("cg.launcher", f"item:{C}launcher", None, "Four rockets, one at a time or all at once. The biggest gun there is. It takes two Precision Mechanisms.\n" + card("mechanical_crafting/launcher", "Rocket Launcher"), ["cg.rocket", "b.precision"], 14, 0, size=1.5, sh="gear", xp=300),
], xp=50, accent=(200, 165, 90), icons=[C + "gatling", C + "revolver"])
