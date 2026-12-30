"""Writes the boss files of Boss Bags to res/data. One line of TABLE is one boss: look, colour, roll, name if it is not the mob's own. Run it after a change, then build the mod.
usage: python convergence-src/bossbags/data.py"""
import json, os, shutil
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "res", "data")
# bosses in the convention tag c:bosses would get a bag without a line here, only with the plain look
TABLE = """
minecraft:ender_dragon void b04fe0
minecraft:wither undead 8a8f98
minecraft:elder_guardian sea 9fc4b0
minecraft:warden sculk 2fb8c4
ars_nouveau:wilden_boss wild a35cd0
cataclysm:ancient_remnant sand e0b050
cataclysm:ender_guardian void c060ff
cataclysm:ignis flame ff9a30
cataclysm:maledictus undead 58e0a8
cataclysm:netherite_monstrosity flame ff5a20
cataclysm:scylla sea 58b8ff
cataclysm:the_harbinger machine ff4040
cataclysm:the_leviathan sea 8060f0
cataclysm:amethyst_crab wild b080f0
cataclysm:aptrgangr undead 60d8b0
cataclysm:clawdian sea e07850
cataclysm:coral_golem sea f07098
cataclysm:coralssus sea f0a060
cataclysm:ender_golem void a878e0
cataclysm:hippocamtus sea 60d0c8
cataclysm:ignited_revenant flame ffb060
cataclysm:kobolediator sand d0a868
cataclysm:the_prowler machine d86050
cataclysm:wadjet sand 68c080
create_thaumaturgy:brass_colossus machine e8b850
ec_ad:sculksaur sculk 30d8d0
irons_spellbooks:dead_king undead 90b8e8 irons
irons_spellbooks:fire_boss flame ffc040 irons
irons_spellbooks:ice_spider frost a0e0ff
legendary_monsters:cloud_golem sky d8ecff
legendary_monsters:posessed_paladin undead 50c0d8
legendary_monsters:the_obliterator machine c050e8
legendary_monsters:ancient_guardian sea 70b0a0
legendary_monsters:annihilation_pursuer void d048c0
legendary_monsters:beheaded_knight undead a0a8b8
legendary_monsters:dune_sentinel sand f0c878
legendary_monsters:endersent void 80e0b0
legendary_monsters:frostbitten_golem frost 78c8f0
legendary_monsters:lava_eater flame f07030
legendary_monsters:overgrown_colossus wild 78b850
legendary_monsters:resurrected_knight undead 7888c0
legendary_monsters:shulker_mimic void c898c8
legendary_monsters:skeletosaurus sand e8dcc0
legendary_monsters:warped_fungussus wild 40b8a0
legendary_monsters:withered_abomination undead 706860
occultism:afrit_wild flame e04838
occultism:marid_unbound sea 4890e0
throwback:frightener eldritch 9a70d8
throwback:hellmuncher_head flame d83028
throwback:redstone_golem machine e83838
thaumaturge:cultist_leader eldritch d03040
thaumaturge:cultist_portal_greater eldritch f04058
thaumaturge:eldritch_golem eldritch 8878a8
thaumaturge:eldritch_hierophant eldritch c070f0 table
thaumaturge:eldritch_warden eldritch 7060c0
thaumaturge:taintacle_giant eldritch a040b0
undead_revamp2:clogger undead 98a060
undead_revamp2:deadclogger undead 98a060 death Clogger
undead_revamp2:thedungeon undead c0a070
upfall:fold_warden void 60d0f0
"""
# Throwback hands out bags of its own to everybody within 128 blocks, also for the Wither. Ours hold their contents instead: the loot table, and the item that no longer appears
INSTEAD = """
minecraft:wither throwback:gameplay/redstone_golem_bag throwback:treasure_bag
throwback:frightener throwback:frightener_loot throwback:treasure_bag_frightener
throwback:hellmuncher_head throwback:hellmuncher_loot throwback:treasure_bag_hellmuncher
throwback:redstone_golem throwback:gameplay/redstone_golem_bag throwback:treasure_bag
"""
# the elites of worldtiers, known by a word in their saved data
ELITES = """
cinder_herald flame ff8030
gale_tyrant sky b0e0f0
hexbound_cantor eldritch c060d0
hollow_marshal undead b0b8c8
packleader wild c09060
rift_stalker void b050f0
slagback flame e06020
tide_reaver sea 50a0d0
unblinking_guardian sea 90d0b8
"""


def put(path, o):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f: json.dump(o, f, indent=2); f.write("\n")


shutil.rmtree(OUT, ignore_errors=True)
instead = {l.split()[0]: {"loot": [l.split()[1]], "replaces": [l.split()[2]]} for l in INSTEAD.split("\n") if l}
for l in TABLE.split("\n"):
    if not l: continue
    mob, look, color, *more = l.split(); ns, p = mob.split(":"); more += [None] * (2 - len(more))
    put(f"{OUT}/{ns}/bossbags/{p}.json", {**({"name": more[1]} if more[1] else {}), "look": look, "color": color, **({"roll": more[0]} if more[0] else {}), **instead.get(mob, {})})
for l in ELITES.split("\n"):
    if not l: continue
    e, look, color = l.split()
    name = json.load(open(os.path.join(HERE, "..", "build-data", "data", "worldtiers", "worldtiers", "elites", e + ".json"), encoding="utf-8"))["name"]
    put(f"{OUT}/worldtiers/bossbags/{e}.json", {"name": name, "mark": {"key": "worldtiers:elite", "value": e}, "look": look, "color": color})
put(f"{OUT}/bossbags/tags/entity_type/has_bag.json", {"values": [{"id": "#c:bosses", "required": False}]})
print(sum(len(f) for _, _, f in os.walk(OUT)), "files")
