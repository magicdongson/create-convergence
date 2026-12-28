"""Test 3 of worldtiers: the console commands on a dedicated server with all mods. No player and no window. NOT RUN YET.
1. python ../../nexustest/server.py <server folder> <sync folder> <java>     (its server has worldtiers.jar and the generated data; new world)
2. python server_test.py <sync folder> first      3. start the server again, then: python server_test.py <sync folder> second"""
import os, re, sys, time
sync, part = sys.argv[1:3]
bad = 0

def ask(name, commands, *want):
    """Hand the server a list of commands; its log since then must hold every pattern of `want`, in this order."""
    global bad
    with open(f"{sync}/tmp-{name}", "w") as f: f.write("\n".join(commands))
    os.rename(f"{sync}/tmp-{name}", f"{sync}/cmd-{name}")
    end = time.time() + 60
    while not os.path.exists(f"{sync}/ok-{name}"):
        if time.time() > end: sys.exit(f"no answer to {name}")
        time.sleep(.2)
    log, at = open(f"{sync}/ok-{name}", errors="replace").read(), 0
    for w in want:
        m = re.compile(w).search(log, at)
        if not m: bad += 1; print(f"BAD {name}: wanted {w}\n{log}"); return
        at = m.end()
    print("ok ", name)

while not os.path.exists(sync + "/hosting"): time.sleep(1)
HEAVY, DRAUGR = "worldtiers check undead_revamp2:theheavy ", "worldtiers check cataclysm:draugr "
if part == "first":
    # a dark box at 12 201 12 and an open floor in a snowy biome at 4 201 4
    ask("build", ["forceload add 0 0", "fill 0 200 0 15 200 15 stone", "fill 10 200 10 14 205 14 stone hollow", "fillbiome 0 196 0 15 212 15 minecraft:snowy_plains", "time set noon", "gamerule doDaylightCycle false"])
    ask("new", ["worldtiers", "worldtiers deed", HEAVY + "12 201 12"], "World tier 0: Quiet Nights", "Next: defeat .+ or ", "No deeds yet", "verdict=TIER_TOO_LOW .*tier=0 blocklight=0")
    ask("summon", ["summon undead_revamp2:theheavy 12 201 12", "execute if entity @e[type=undead_revamp2:theheavy]", "kill @e[type=undead_revamp2:theheavy]"], "Test passed")
    ask("noplayer", ["summon undead_revamp2:clogger 12 201 12", "kill @e[type=undead_revamp2:clogger]", "worldtiers deed"], "No deeds yet")
    ask("early", ["worldtiers deed add kill:legendary_monsters:withered_abomination", "worldtiers"], "before its time", "World tier 0")
    ask("order", ["worldtiers deed add kill:undead_revamp2:clogger", HEAVY + "12 201 12"], "World tier 1: The Dead Wake", "verdict=ALLOWED")
    ask("light", ["setblock 13 201 12 torch", HEAVY + "12 201 12", "setblock 13 201 12 air", HEAVY + "12 201 12"], "verdict=TOO_BRIGHT .*blocklight=13", "verdict=ALLOWED")
    ask("unknown", ["worldtiers deed add kill:minecraft:cow", "worldtiers set 9"], "No tier asks for", "The highest tier is 6")
    ask("draugr", ["worldtiers set 5", DRAUGR + "12 201 12", DRAUGR + "4 201 4", DRAUGR + "4 208 4"], "1 -> 5", "verdict=ALLOWED", r"verdict=TOO_BRIGHT .*guests=\[.*snow_draugr", "verdict=NO_GROUND")
    ask("lower", ["worldtiers set 0", "worldtiers deed", "worldtiers check cataclysm:draugr 4 201 4"], "5 -> 0", "No deeds yet", r"verdict=TIER_TOO_LOW .*guests=\[\]")
    ask("jump", ["worldtiers deed add kill:legendary_monsters:withered_abomination", "worldtiers deed add kill:legendary_monsters:cloud_golem", "worldtiers deed add kill:undead_revamp2:thedungeon", "reload"], "World tier 3: The Watched Hour")
else:
    ask("kept", ["worldtiers", "worldtiers deed", HEAVY + "12 201 12"], "World tier 3: The Watched Hour", "cloud_golem", "withered_abomination", "thedungeon", "verdict=ALLOWED .*tier=3")
open(sync + "/left", "w").close()
print("all good" if not bad else f"{bad} bad"); sys.exit(bool(bad))
