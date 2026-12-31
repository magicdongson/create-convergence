"""Combinations: a chapter that shows the tree of combined weapons and accessories (own mod combine). Proposal: add qc_combine to the
imports in gen_quests.py, after qc_guns. Items, parts and texts come from combine/res/combine_fusions.json, the same file the recipes are made of."""
import json, os
import quest_engine as E
import quest_rewards
from quest_engine import Q, art, chapter

D = json.load(open(os.path.join(E.HERE, "combine", "res", "combine_fusions.json"), encoding="utf-8"))
quest_rewards.CHAPTER.setdefault("combine", ("fight", 4))  # its rewards: food of the "fight" theme, stage 4
ACC = (190, 160, 120)
C = "combine:"
BY = {o["id"]: o for o in D["weapons"] + D["curios"]}
# rows from top to bottom, each second step weapon beside what it is made of
ROWS = [("pyre_sovereign", ["cinderjaw"]), ("tempest_crown", ["galepiercer"]), ("leviathans_due", ["undertow"]), ("soulwinter", ["rimefang", "gravewarden"]),
        ("nightfall", ["riftreaper", "bloodrite"]), ("worldbreaker", ["worldroot", "marrowmaw"]), ("last_light", ["echostring", "spellrender"]), ("doomspeaker", ["fusillade"])]
WHERE = {"gravewarden": "Its parts come from the knights and soldiers of Legendary Monsters.", "marrowmaw": "Teeth and bones from the undead do for this one, so it can be your first.",
         "fusillade": "Any four guns do: two from Gunsmithing and two from Iron's Artifice.", "cinderjaw": "The Nether has all of it: a Fiery Jaw, a flamberge, a ruby sword and a Pyrium Staff.",
         "rimefang": "Look in cold places and in ice spider dens.", "bloodrite": "Cultists, an Athame and two sharp tools of magic.", "spellrender": "Blades that were made to fight mages.",
         "galepiercer": "Desert ruins and storms.", "worldroot": "Thaumaturge's best tools and something green.", "echostring": "Three bows from three mods.",
         "riftreaper": "The End has all three.", "undertow": "The anchor comes from the deep, in two pieces."}


def desc(o):
    lines = [o["hit"], o["use"]] if "hit" in o else o["text"]
    any_ = [s for s in o["slots"] if len(s) > 1]
    more = "Where the picture shows one part, others like it do as well: open the recipe to see them." if any_ else ""
    keep = "Enchantments, spells and upgrade orbs of the parts go into the new weapon." if o["step"] > 1 and "hit" in o else ""
    return "\n".join(x for x in [*lines, WHERE.get(o["id"], ""), f"@card:convergence:combine/{o['id']}", more, keep] if x)


def quest(i, x, y, deps, **k):
    o = BY[i]
    step = o["step"]
    return Q("mix." + i, f"item:{C}{i}", None, desc(o), deps, x, y, size=[1, 1.25, 1.5, 2.25][step], sh=[None, None, "hexagon", "gear"][step], xp=[0, 150, 400, 1000][step], **k)


art.strip("st_cb_way", "Three steps", [("cataclysm:the_incinerator", "A boss weapon"), (C + "cinderjaw", "First step"), (C + "pyre_sovereign", "Second step"), (C + "confluence", "Last step")], ACC)
qs = [Q("mix.intro", "check", "Old Blades, New Blade", "Do not lock your old finds away. &6Mechanical Crafters&r join them into something stronger, step by step.\n@img:st_cb_way\n"
        "The parts are used up, but their enchantments live on in the new weapon. A right click uses its own ability.\n"
        "Accessories join too. The new one does what all its parts did, on one slot. You cannot wear it together with its parts.",
        "b.crafter", 0, 0, size=1.5, sh="gear", icon=C + "confluence", sub="Weapons right, accessories left", xp=100)]
y, second = -8.25, []
for two, ones in ROWS:
    ys = [y + 1.5 * n for n in range(len(ones))]
    qs += [quest(i, 6, yy, "mix.intro") for i, yy in zip(ones, ys)]
    qs.append(quest(two, 10, sum(ys) / len(ys), ["mix." + i for i in ones]))
    y = ys[-1] + 1.5
qs.append(quest("confluence", 14, -3, ["mix." + i for i in ("pyre_sovereign", "tempest_crown", "leviathans_due", "soulwinter", "nightfall", "worldbreaker")] + ["s2.core"], sub="Six become one"))
qs.append(quest("horizon", 14, 6.75, ["mix.last_light", "mix.doomspeaker", "s2.core"], sub="Never load again"))
for two, ones, yy in (("signet_of_accord", ["wardens_band", "archmages_seal"], -4.5), ("reliquary_of_echoes", ["resonant_torc"], -1.5), ("worldwalkers", ["skystride_boots"], 0)):
    ys = [yy + 1.5 * n for n in range(len(ones))]
    qs += [quest(i, -3, v, "mix.intro") for i, v in zip(ones, ys)]
    qs.append(quest(two, -7, sum(ys) / len(ys), ["mix." + i for i in ones]))
qs += [quest(i, -3, v, "mix.intro") for i, v in (("allseeing_visor", 1.5), ("phoenix_heart", 3), ("reavers_grips", 4.5))]
assert {q["key"][4:] for q in qs} - {"intro"} == set(BY), "every combination has a quest"
SLOTS = {g: v["slots"] for g, v in json.load(open(os.path.join(E.HERE, "combine", "res", "gun_modifiers.json"), encoding="utf-8"))["guns"].items()}
assert SLOTS == {"fusillade": 3, "doomspeaker": 4, "horizon": 5}, "the texts below name these numbers"
IA = "irons_artifice:"
qs += [Q("mix.fit", "adv:convergence:fusillade_fitted", "Made to Measure", "Hold the &6Fusillade&r and press &eAlt + X&r. It has three slots for modifiers of Iron's Artifice and some attachments of Gunsmithing. The text of each says what it does in this gun.\n"
         "&6Gun Oil Modifier&r is an easy first one: the gun cools 20% faster when it was too hot.\n@card:" + IA + "gun_oil_modifier\n"
         "---\nA gun takes one modifier of each kind, so two powders do not fit together. The &6Doomspeaker&r has four slots, the &6Horizon&r five. When you join guns, what is fitted in them moves into the new one as far as it fits, and you get the rest back.",
         "mix.fusillade", 6, 9.75, icon=IA + "gun_oil_modifier", sub="Modifiers for the big guns", xp=200),
       Q("mix.fitall", "adv:convergence:horizon_full", "No Vacancy", "Fill all five slots of the &6Horizon&r with &eAlt + X&r. Each modifier has to be of another kind.\n"
         "The most damage comes from &6Overcharged Powder Modifier&r, &6Hair Trigger Modifier&r, &6Gatling: Drum Magazine&r and &6Gun Oil Modifier&r. The fifth is your choice: &6Steel Core Modifier&r shoots through one more foe, a scope sees further and a suppressor keeps you quiet.",
         ["mix.horizon", "mix.fit"], 17, 6.75, size=1.5, sh="hexagon", icon=IA + "overcharged_powder_modifier", sub="All five slots", xp=600)]
chapter("combine", "&6Combinations", C + "confluence", "main", "What becomes of old trophies", qs, xp=400, accent=ACC, icons=[C + "pyre_sovereign", C + "horizon"])
