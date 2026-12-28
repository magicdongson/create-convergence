"""The balance table of the pack: hits to kill, hits to die and boss times per age, from equipment/*.tsv and combat/mobs.tsv.

    python equipment_balance.py [--protection 1.0]      reads equipment/loadouts.tsv, writes equipment/balance.tsv and boss-times.tsv

Rules used (vanilla 1.21.1 CombatRules, Cataclysm IABoss_monster.hurt):
  armor     left = 1 - clamp(armor - damage / (2 + toughness / 4), armor / 5, 20) / 25; armor counts up to 30, toughness up to 20
  enchants  Sharpness adds 0.5 + 0.5 x level; Protection takes 4% per point, points = pieces x level x --protection, at most 20 points
  Cataclysm a bucket as large as the hit limit fills with raw damage (before armor) and drains by the limit per second
Every hit lands. No critical hits, no potions, no shield, no healing, no attribute of the mob's own held weapon.
"""
import argparse, csv, math, os
HERE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
E = os.path.join(HERE, "equipment")


def table(path):
    with open(path, encoding="utf8", newline="") as f:
        return list(csv.DictReader(f, delimiter="\t", quoting=csv.QUOTE_NONE))


def write(path, rows):
    with open(path, "w", encoding="utf8", newline="\n") as f:
        f.write("\t".join(rows[0]) + "\n")
        for r in rows: f.write("\t".join(str(x) for x in r.values()) + "\n")


def through_armor(dmg, armor, tough):
    armor, tough = min(armor, 30), min(tough, 20)
    cut = min(20, max(armor / 5, armor - dmg / (2 + tough / 4)))
    return dmg * (1 - cut / 25)


def sharp(level): return 0.5 + 0.5 * level if level else 0


def hits_to_kill(dmg, health, armor, tough): return math.ceil(health / through_armor(dmg, armor, tough) - 1e-6)


def taken(dmg, armor, tough, prot, per_level):
    return through_armor(dmg, armor, tough) * (1 - min(20, 4 * prot * per_level) / 25)


def needed_hit(goal, armor, tough, prot, per_level):
    """Damage a mob must do so that a player with 20 health dies in `goal` hits."""
    d = 0.5
    while d < 200 and 20 / taken(d, armor, tough, prot, per_level) > goal: d += 0.5
    return d


def boss_seconds(dmg, speed, health, armor, tough, hit_cap=1e9, dps_cap=1e9):
    """Steady hits. With limits: the leaking bucket of Cataclysm. Hit limits of other mods: dps_cap left out."""
    bucket = t = 0.0
    n = 0
    while health > 0 and n < 20000:
        room = min(hit_cap, dmg, hit_cap - bucket if dps_cap < 1e9 else 1e9)
        if room > 0:
            bucket += room
            health -= through_armor(room, armor, tough)
        n += 1
        if health <= 0: break
        t += 1 / speed
        bucket = max(0.0, bucket - dps_cap / speed)
    return t


# common enemies and elites of each age: ids of combat/mobs.tsv; elites with the numbers of COMBAT.md section 4
COMMON = {0: "minecraft:zombie minecraft:spider minecraft:pillager", 1: "undead_revamp2:theskeeper undead_revamp2:thegliter undead_revamp2:sucker minecraft:pillager",
          2: "undead_revamp2:thebeartamer undead_revamp2:thehunter undead_revamp2:therod irons_spellbooks:necromancer",
          3: "minecraft:blaze minecraft:hoglin minecraft:piglin_brute minecraft:zombified_piglin",
          4: "thaumaturge:eldritch_guardian thaumaturge:inhabited_zombie thaumaturge:giant_brainy_zombie irons_spellbooks:cultist",
          5: "upfall:cragmaw upfall:duskwing legendary_monsters:chorusling legendary_monsters:stratling",
          6: "cataclysm:deepling_brute cataclysm:elite_draugr cataclysm:royal_draugr cataclysm:koboleton"}
COMMON[7] = COMMON[6]
ELITE = {1: [("The Clogger", 210, 10, 0)], 2: [("Slagback", 160, 8, 8), ("Packleader", 90, 7, 0)], 3: [("Cinder Herald", 80, 8, 0), ("Hollow Marshal", 100, 10, 0)],
         4: [("Unblinking Guardian", 140, 10, 4), ("Hexbound Cantor", 90, None, 0)], 5: [("Rift Stalker", 140, 10, 6), ("Gale Tyrant", 120, 10, 4)], 6: [("Tide Reaver", 180, 14, 8)]}
ELITE[7] = ELITE[6]
BOSS = {2: "legendary_monsters:cloud_golem legendary_monsters:posessed_paladin", 3: "create_thaumaturgy:brass_colossus",
        4: "irons_spellbooks:dead_king thaumaturge:eldritch_hierophant ars_nouveau:wilden_boss", 5: "legendary_monsters:the_obliterator upfall:fold_warden"}
OTHER_CAP = {"legendary_monsters:cloud_golem": 18, "legendary_monsters:posessed_paladin": 21, "legendary_monsters:the_obliterator": 20}
CATACLYSM = "the_harbinger the_leviathan ignis maledictus scylla ender_guardian ancient_remnant netherite_monstrosity".split()


GOAL_COMMON = {0: 7, 1: 8, 2: 8, 3: 8, 4: 9, 5: 9, 6: 10.5, 7: 12}      # middle of COMBAT.md section 5
GOAL_ELITE = {0: None, 1: 4, 2: 4, 3: 4.5, 4: 4.5, 5: 5, 6: 5.5, 7: 8}


def main():
    a = argparse.ArgumentParser(); a.add_argument("--protection", type=float, default=1.0); a = a.parse_args()
    mobs = {r["id"]: r for r in table(os.path.join(HERE, "combat", "mobs.tsv"))}
    num = lambda s: float(s) if s not in ("-", "", "config") else None
    limits = table(os.path.join(E, "cataclysm-limits.tsv"))
    rows, times = [], []
    for l in table(os.path.join(E, "loadouts.tsv")):
        age = int(l["age"]); per = float(l["protection_per_level"]) * a.protection
        dmg = float(l["damage"]) + sharp(int(l["sharpness"])) + float(l["bonus"])
        speed = min(float(l["speed"]), 2.0)
        armor, tough, prot = float(l["armor"]), float(l["toughness"]), int(l["protection"])
        die = lambda d: 20 / taken(d, armor, tough, prot, per)
        com = [mobs[i] for i in COMMON[age].split()]
        kill = [hits_to_kill(dmg, num(m["health"]), num(m["armor"]) or 0, num(m["toughness"]) or 0) for m in com]
        dead = [die(num(m["attack_damage"])) for m in com]
        el = ELITE.get(age, [])
        ek = [hits_to_kill(dmg, h, ar, 0) for _, h, _, ar in el]; ed = [die(h) for _, _, h, _ in el if h]
        bt, bd = [], []
        if age in BOSS:
            for i in BOSS[age].split():
                m = mobs[i]
                bt.append(boss_seconds(dmg, speed, num(m["health"]), num(m["armor"]), num(m["toughness"]), OTHER_CAP.get(i, 1e9)))
                if num(m["attack_damage"]): bd.append(die(num(m["attack_damage"])))
        if age >= 6:
            for b in limits:
                m = mobs["cataclysm:" + b["boss"]]
                v = l["limits"]
                s = boss_seconds(dmg, speed, float(b["health_" + v]), num(m["armor"]), num(m["toughness"]), float(b["hit_" + v]), float(b["dps_" + v]))
                bt.append(s); bd.append(die(num(m["attack_damage"])))
        r = lambda x: "-" if not x else (f"{min(x):.0f}-{max(x):.0f}" if round(min(x)) != round(max(x)) else f"{min(x):.0f}")
        rows.append(dict(state=l["state"], age=age, weapon=l["weapon"], hit=round(dmg, 1), hits_per_second=speed, dps=round(dmg * speed, 1), armor=l["armor_set"], points=f"{armor:g}/{tough:g}",
                         protection=f"{prot}x{per:g}", kill_common=r(kill), kill_elite=r(ek), boss_seconds=r(bt), die_common=r(dead), die_elite=r(ed), die_boss=r(bd),
                         hit_for_common_goal=needed_hit(GOAL_COMMON[age], armor, tough, prot, per),
                         hit_for_elite_goal=needed_hit(GOAL_ELITE[age], armor, tough, prot, per) if GOAL_ELITE[age] else "-"))
    write(os.path.join(E, "balance.tsv"), rows)
    for w in table(os.path.join(E, "boss-weapons.tsv")):
        for b in limits:
            m = mobs["cataclysm:" + b["boss"]]
            f = lambda v: round(boss_seconds(float(w["damage"]), float(w["speed"]), float(b["health_" + v]), num(m["armor"]), num(m["toughness"]), float(b["hit_" + v]), float(b["dps_" + v])))
            times.append(dict(weapon=w["weapon"], damage=w["damage"], hits_per_second=w["speed"], boss=b["boss"], now=f("now"), combat=f("combat"), equipment=f("equipment")))
    write(os.path.join(E, "boss-times.tsv"), times)
    for x in rows: print(*x.values(), sep=" | ")


if __name__ == "__main__": main()
