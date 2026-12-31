"""Breaks a copy of the finished quest book in one place after another and asks quest_audit.py to find each.
    python test_quest_audit.py <build folder> <quests folder>"""
import os, re, shutil, sys, tempfile
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import quest_audit, quest_paths

VOID = "2837CD6FF6BA2B79"
# (what, file, the text to look for, what to put there, a word of the answer)
BREAKS = [
    ("an item that is not there", "thaum", '"thaumaturge:ingot_void"', '"thaumaturge:void_metal_ingot"', "no such item"),
    ("an item taken out of use", "collect", '"create:hand_crank"', '"immersiveengineering:windmill"', "taken out"),
    ("a creature that is not there", "artifice", '"irons_artifice:illificer"', '"irons_artifice:illifcer"', "no jar has a name"),
    ("a creature that never comes", "artifice", '"irons_artifice:illificer"', '"irons_artifice:gunslinger"', "where does it come from"),
    ("an advancement that is not there", "tiers", '"worldtiers:tier_3"', '"worldtiers:tier_9"', "no such advancement"),
    ("a quest before it that is not there", "thaum", 'dependencies: ["', 'dependencies: ["00000000DEADBEEF", "', "does not exist"),
    ("a dimension that is not there", None, '"upfall:the_upfall"', '"upfall:upfall"', "no such dimension"),
    ("an amount the game does not read", "thaum", 'count: 1\n\t\t\t\t\t\tid: "thaumaturge:ingot_void"', 'count: 2\n\t\t\t\t\t\tid: "thaumaturge:ingot_void"', "one is enough"),
    ("more than a bag holds", "thaum", "tasks: [\n\t\t\t\t{\n\t\t\t\t\tid: \"42BF1ED889E872FF\"", "tasks: [\n\t\t\t\t{\n\t\t\t\t\tcount: 5000\n\t\t\t\t\tid: \"42BF1ED889E872FF\"", "more than fits"),
]

# the same for quest_paths.py: the answer starts with the word
PATHS = [
    ("a chapter cut off", "beasts", "dependencies: [", "was: [", "cut off"),
    ("a thing asked for twice", "thaum", '"thaumaturge:ingot_void"', '"minecraft:crafting_table"', "twice"),
    ("a reward that finishes another quest", "first", 'id: "minecraft:oak_planks"', 'id: "create:precision_mechanism"', "finishes"),
    ("a reward that skips a step", "first", 'id: "minecraft:oak_planks"', 'id: "create:rotation_speed_controller"', "skips"),
]


def main():
    build, book = sys.argv[1:3]; seen = {(i, what) for i, _, what, _, _ in quest_audit.audit(build, book)[0]}; bad = 0
    keep = quest_audit.jars(build); quest_audit.jars = lambda _: keep     # read the jars once
    clean = {x[:2] for x in quest_paths.look(build, book)[0]}
    for what, chapter, a, b, word in BREAKS + PATHS:
        d = tempfile.mkdtemp(prefix="book-"); shutil.copytree(book, d, dirs_exist_ok=True)
        done = False
        for f in sorted(os.listdir(os.path.join(d, "chapters"))):
            p = os.path.join(d, "chapters", f); t = open(p, encoding="utf-8").read()
            if done or chapter and f != chapter + ".snbt" or a not in t: continue
            open(p, "w", encoding="utf-8").write(t.replace(a, b, 1)); done = True
        if (what, chapter, a, b, word) in PATHS:
            new = [x for x in quest_paths.look(build, d)[0] if x[:2] not in clean] if done else []; ok = any(x[0] == word for x in new)
        else:
            new = [x for x in quest_audit.audit(build, d)[0] if (x[0], x[2]) not in seen] if done else []; ok = any(word in x[3] for x in new)
        bad += not ok
        print("ok  " if ok else "FAIL", what, "" if ok else f"{'the book has no ' + a if not done else new}"); shutil.rmtree(d)
    print("RESULT:", f"{bad} of {len(BREAKS + PATHS)} not found" if bad else f"all {len(BREAKS + PATHS)} found"); sys.exit(bool(bad))


if __name__ == "__main__": main()
