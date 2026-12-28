"""Crimson patrols by day and tier, on a dedicated server without a player. First ../../nexustest/server.py, as in server_test.py, then: python patrol_test.py <sync folder>
A real patrol needs a player and ten minutes, so /worldtiers patrol sends the same mob for the same reason."""
import os, re, sys, time
sync, bad = sys.argv[1], 0
CAP, AT = "thaumaturge:cultist_ranger_captain", "4 201 4"

def ask(name, commands):
    with open(f"{sync}/tmp-{name}", "w") as f: f.write("\n".join(commands))
    os.rename(f"{sync}/tmp-{name}", f"{sync}/cmd-{name}")
    end = time.time() + 90
    while not os.path.exists(f"{sync}/ok-{name}"):
        if time.time() > end: sys.exit(f"no answer to {name}")
        time.sleep(.2)
    return open(f"{sync}/ok-{name}", errors="replace").read()

def is_(what, ok, seen):
    global bad
    bad += not ok; print("ok " if ok else "BAD", what, "|", seen)

def came(name, tier, day, times):
    log = ask(name, [f"worldtiers set {tier}", f"time set {day * 24000 + 1000}"] + [f"worldtiers patrol {CAP} {AT}"] * times + ["kill @e[type=!player]"])
    a, b = log.count("patrol=CAME"), log.count("patrol=HELD_BACK")
    if a + b != times: sys.exit(f"{name}: {a} + {b} answers of {times}\n{log[-3000:]}")
    return a

while not os.path.exists(sync + "/hosting"): time.sleep(1)
ask("build", ["forceload add 0 0", "fill 0 200 0 15 200 15 stone", "gamerule doDaylightCycle false", "gamerule doMobSpawning false"])
for tier, day, times, low, high in ((0, 40, 10, 0, 0), (1, 40, 10, 0, 0), (6, 19, 10, 0, 0), (4, 20, 10, 10, 10), (6, 40, 10, 10, 10), (2, 20, 60, 8, 32), (3, 20, 60, 28, 52)):
    n = came(f"t{tier}d{day}", tier, day, times); is_(f"tier {tier}, day {day}: {low} to {high} of {times} come", low <= n <= high, n)
stands = [f"summon armor_stand {x} 201 8" for x in range(4)]
seen = []
for i in range(12):
    log = ask(f"group{i}", (["worldtiers set 2"] if not i else []) + stands + [f"execute as @e[type=armor_stand] run worldtiers patrol {CAP} {AT}", "kill @e[type=!player]"])
    seen.append(len(re.findall("a patrol of .*(comes|is held back)", log)))
is_("four in one tick share one roll", set(seen) == {1}, seen)
log = ask("summon", ["worldtiers set 0", f"summon {CAP} {AT}", f"execute if entity @e[type={CAP}]", "kill @e[type=!player]"])
is_("summoned by command it comes at any tier", "Test passed" in log, "")
open(sync + "/left", "w").close()
print("all good" if not bad else f"{bad} bad"); sys.exit(bool(bad))
