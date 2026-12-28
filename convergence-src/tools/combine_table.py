#!/usr/bin/env python3
"""Writes docs/progression-rework/COMBINATIONS.md and proves its coverage: every unique weapon and accessory that players can get
must be a part of a combination or stand below with a reason. usage: python tools/combine_table.py [--check]   (from convergence-src)
Source of the item lists: docs/progression-rework/equipment/{gear,guns,curios}.tsv. Exit code 1 when something is not covered."""
import csv, json, os, re, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DOC = os.path.join(ROOT, "../docs/progression-rework")
D = json.load(open(ROOT + "/combine/res/combine_fusions.json", encoding="utf-8"))
W, C = D["weapons"], D["curios"]
rows = lambda f: list(csv.DictReader(open(f"{DOC}/equipment/{f}.tsv", encoding="utf-8"), delimiter="\t"))

# Sets that exist once per metal, with every other tool beside them. They are gear, not finds
PLAIN = re.compile(r"^(minecraft|advancednetherite|alloyed|alloygear|create_wt|oreganized|subterrous|farmersdelight|ends_delight|kaleidoscope_cookery):"
                   r"|^betterend:(aeternium|diamond|golden|iron|netherite|terminite|thallasium)_|^betternether:(cincinnasite|nether_ruby)_"
                   r"|^cataclysm:black_steel_(axe|sword)$|^legendary_monsters:enderitium_|^thaumaturge:(thaumium|void)_(axe|sword)$|^upfall:(levitite|nimbusite)_sword$")
GONE = "nobody can get it in this pack"
NOT = {"cataclysm:khopesh": GONE, "cataclysm:coral_spear": GONE, "cataclysm:coral_bardiche": GONE, "irons_spellbooks:misery": GONE, "irons_spellbooks:claymore": GONE,
       "immersiveengineering:revolver": "a frame for its own upgrades and ammunition, which would be lost",
       # accessories
       "aeronauticswinds:captains_hat": "looks only", "kaleidoscope_cookery:straw_hat": "looks only", "kaleidoscope_cookery:straw_hat_flower": "looks only",
       "farmers_spell:wheat_book": "a spell book", "farmers_spell:lasagnowledge": "a spell book", "farmers_spell:tiramisu": "a spell book",
       "ars_nouveau:alchemists_crown": "a tool that holds potions", "ars_nouveau:belt_of_unstable_gifts": "random effects, which would work against the wearer's plan",
       "ars_nouveau:ring_of_lesser_discount": "a part of the Ring of Greater Discount", "ars_nouveau:shapers_focus": "changes how spells are built", "ars_nouveau:summon_focus": "changes how spells are built",
       "cataclysm:belt_of_beginner": "a starter piece", "cataclysm:draugr_head": "a head to put up", "cataclysm:kobolediator_skull": "a head to put up",
       "immersiveengineering:earmuffs": "a tool with a setting of its own", "immersiveengineering:powerpack": "a battery",
       "irons_spellbooks:affinity_ring": "one ring for each spell, chosen by the player", "irons_spellbooks:conjurers_talisman": "a part of the Greater Conjurer's Talisman",
       "irons_spellbooks:invisibility_ring": "switched by wearing it", "irons_spellbooks:visibility_ring": "switched by wearing it", "irons_spellbooks:silver_ring": "a base material",
       "legendarysurvivaloverhaul:cold_resistance_ring": "a part of the Thermal Resistance Ring", "legendarysurvivaloverhaul:heat_resistance_ring": "a part of the Thermal Resistance Ring",
       "legendarysurvivaloverhaul:first_aid_supplies": "used up", "legendarysurvivaloverhaul:nether_chalice": "a drinking vessel", "legendarysurvivaloverhaul:sponge": "a tool with a store", "legendarysurvivaloverhaul:water_purifier": "a tool with a store",
       "occultism:ender_satchel": "a bag", "occultism:satchel": "a bag", "occultism:familiar_ring": "holds a familiar", "occultism:storage_remote": "linked to a storage", "occultism:true_sight_staff": "a tool held in the hand",
       "thaumaturge:amulet_vis_crafted": "a battery for vis", "thaumaturge:focus_pouch": "a bag", "thaumaturge:thaumostatic_harness": "flight, which belongs to the Convergence armor",
       "thaumaturge:curiosity_band": "for research", "thaumaturge:voidseer_charm": "trades sanity for power, which must stay a choice"}
NOT |= {f"thaumaturge:{x}": "a blank for infusions" for x in ("amulet_fancy", "amulet_mundane", "girdle_fancy", "girdle_mundane", "ring_fancy", "ring_mundane")}

def reason(i):
    if i in NOT: return NOT[i]
    if i.endswith("_spell_book"): return "a spell book: it holds the player's own spells"

used = {i for o in W + C for s in o["slots"] for i in s}
gear = [r["id"] for r in rows("gear") if r["type"] not in ("armor", "pickaxe", "shovel", "hoe", "shield", "type")] + [r["id"] for r in rows("guns") if r["id"] != "id"]
curios = [r["id"] for r in rows("curios")]
unique = [i for i in dict.fromkeys(gear) if not PLAIN.match(i) or i in used]
missing = [i for i in unique + curios if i not in used and not reason(i)]
stale = [i for i in NOT if i in used or i not in gear + curios]
known = set(open(ROOT + "/registered_items.txt", encoding="utf-8").read().split()) | {"combine:" + o["id"] for o in W + C}
wrong = [i for o in W + C for i in [o["metal"], o["extra"], o["heart"], o.get("repair", o["metal"])] + sum(o["slots"], []) if i not in known]
# every step leads on, except the last ones
lead = {i for o in W + C for s in o["slots"] for i in s}
ends = [o["id"] for o in W + C if "combine:" + o["id"] not in lead]
print(f"{len(unique)} unique weapons: {sum(i in used for i in unique)} used, {sum(i not in used for i in unique)} left out with a reason. "
      f"{len(curios)} accessories: {sum(i in used for i in curios)} used, {sum(i not in used for i in curios)} left out. Ends of the tree: {', '.join(ends)}")
if missing or wrong or stale: print("NOT COVERED:", missing, "\nUNKNOWN ID:", wrong, "\nSTALE REASON:", stale); sys.exit(1)

names = {}
def name(i):
    if i.startswith("combine:"): return "**" + next(o["name"] for o in W + C if "combine:" + o["id"] == i) + "**"
    return i.split(":")[1].replace("_", " ").title() + f" ({i.split(':')[0]})"
AGE = ["0", "I", "II", "III", "IV", "V", "VI", "VII"]
parts = lambda o: " + ".join(" or ".join(name(i) for i in s) for s in o["slots"])
mats = lambda o: f"M `{o['metal']}`, G `{o['extra']}`, X `{o['heart']}`"
sys.path.insert(0, ROOT + "/gen/modules")
import importlib.util
sp = importlib.util.spec_from_file_location("combine_recipes", ROOT + "/gen/modules/99zz_combine.py"); R = importlib.util.module_from_spec(sp); sp.loader.exec_module(R)

def num(w):
    if "gun" in w: g = w["gun"]; return f"{g['bolt']:g} a shot, {20 / g['every']:.1f} shots a second", f"{g['bolt'] * 20 / g['every']:.0f}"
    if "bow" in w: b = w["bow"]; return f"{w['damage'] * 3:g} an arrow, {b['echoes']} echoes of {b['echo_power']:g}, ray {b['beam_power']}", f"{w['damage'] * 3 + b['echoes'] * b['echo_power'] + b['beam_power'] / b['beam_every']:.0f} a full shot"
    return f"{w['damage']:g} at {w['speed']:g} a second, reach +{w['reach']:g}", f"{w['damage'] * w['speed']:.0f}"

out = ["# Combinations", "", "Made by `convergence-src/tools/combine_table.py` from `convergence-src/combine/res/combine_fusions.json`. Do not edit it: change the file and run the script. It stops when a unique item is not covered.", "",
       "The mod `combine` joins the pack's unique weapons and accessories into stronger ones, step by step. Everything is made in Create's **Mechanical Crafters**, so the recipe viewer shows it. The parts are used up. Decisions: `decisions/combine.md`.", "",
       "## Rules",
       "- A combined weapon keeps the enchantments of all its parts (the highest level of each, if they fit together), the best spell upgrade, the spells of the part that holds most, and a name.",
       "- A combined accessory goes on doing what its parts did, and does one thing more. It cannot be worn with its own parts, whichever is put on first.",
       "- First step weapons wear out and can be repaired. From the second step on they do not wear out.",
       "- Waves, blades and abilities only hurt enemies, whatever hunts you and what you struck last. They follow the server's PvP rule and teams, and no ability changes a block.",
       "- `config/combine-server.toml` has factors for damage, effects, waiting times and life steal, and switches for abilities, PvP and teleports.",
       "", "## Weapons", "", "| Step | Age | Weapon | Kind | Damage | Per second | By itself | Ability or trigger |", "|--:|---|---|---|---|--:|---|---|"]
for w in W:
    a, b = num(w); out.append(f"| {w['step']} | {AGE[w['age']]} | **{w['name']}** | {w['kind']} | {a} | {b} | {w['hit']} | {w['use']}{' Waits ' + str(w['ability']['cooldown']) + ' s.' if 'ability' in w else ''} |")
out += ["", "\"Per second\" is the plain swing without effects, enchantments or armor.", "", "## Accessories", "", "| Step | Age | Accessory | Slot | What it does |", "|--:|---|---|---|---|"]
for c in C: out.append(f"| {c['step']} | {AGE[c['age']]} | **{c['name']}** | {c['slot']} | {' '.join(c['text'])} |")
out += ["", "## Recipes", "", "Letters a to g are the parts in the order of the list. \"or\" means one of them is enough.", "", "| Result | Parts | Materials | Crafters |", "|---|---|---|---|"]
for o in W + C: out.append(f"| **{o['name']}** | {parts(o)} | {mats(o)} | {'<br>'.join('`' + r.replace(' ', '.') + '`' for r in R.pattern(o))} |")
where = {}
for o in W + C:
    for s in o["slots"]:
        for i in s: where.setdefault(i, []).append(o["name"])
out += ["", "## Coverage", "", f"{sum(i in used for i in unique)} of {len(unique)} unique weapons and {sum(i in used for i in curios)} of {len(curios)} accessories are parts. Not counted: sets that exist once per metal (swords, axes, knives and so on).", "",
        "| Item | Goes into |", "|---|---|"] + [f"| `{i}` | {', '.join(where[i])} |" for i in sorted(used) if not i.startswith("combine:")]
out += ["", "Left out:", "", "| Item | Why |", "|---|---|"] + [f"| `{i}` | {reason(i)} |" for i in unique + curios if i not in used]
out += ["", "Shields are no weapons here and stay as they are."]
if "--check" not in sys.argv: open(f"{DOC}/COMBINATIONS.md", "w", encoding="utf-8", newline="\n").write("\n".join(out) + "\n")
