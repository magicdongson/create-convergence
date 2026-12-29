"""Writes how the combined weapons are swung with Better Combat (res/data/combine/weapon_attributes), and names the sounds for subtitles.

    python combine/tools/attacks.py

Each weapon has its own row of blows. A row's damage factors average about 1, so a weapon stays as strong as its tooltip says.
The movements come from animations.py, the sounds from sounds.py."""
import json, os
RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "res")
DATA = json.load(open(os.path.join(RES, "combine_fusions.json"), encoding="utf8"))["weapons"]

# movement: hitbox, angle, trail (kind, turn, pitch, roll as the like movements of Better Combat have)
MOVES = {
    "cleave": ("VERTICAL_PLANE", 140, ("slash180", 0, 0, -55)), "rising": ("VERTICAL_PLANE", 130, ("slash180", 0, 0, 125)),
    "crush": ("VERTICAL_PLANE", 90, ("slash90", 45, 0, -90)), "whirl": ("HORIZONTAL_PLANE", 360, ("slash360", 0, 0, 180)),
    "reap": ("HORIZONTAL_PLANE", 170, ("slash180", 0, 0, -5)), "reap_back": ("HORIZONTAL_PLANE", 170, ("slash180", 0, 0, 180)),
    "thrust": ("FORWARD_BOX", 0, ("stab", 0, 0, 0))}
POSES = {"sword": "sword", "axe": "heavy", "hammer": "heavy", "anchor": "heavy", "spear": "polearm", "scythe": "scythe"}
# weapon: sound, and (movement, damage) for each blow of the row
ROWS = {
    "gravewarden": ("heavy", [("cleave", .95), ("reap_back", .85), ("crush", 1.2)]),
    "marrowmaw": ("saw", [("reap", .9), ("rising", .95), ("cleave", 1.15)]),
    "cinderjaw": ("blade", [("cleave", .9), ("rising", .95), ("reap", .95), ("crush", 1.2)]),
    "rimefang": ("heavy", [("crush", 1.05), ("rising", .95)]),
    "bloodrite": ("blade", [("reap", .85), ("reap_back", .85), ("thrust", 1.1), ("cleave", 1.2)]),
    "spellrender": ("blade", [("rising", .9), ("cleave", .9), ("thrust", 1.2)]),
    "galepiercer": ("spear", [("thrust", 1), ("thrust", 1), ("reap", .95)]),
    "worldroot": ("heavy", [("crush", 1.1), ("reap_back", .9)]),
    "riftreaper": ("scythe", [("reap", .95), ("reap_back", .95), ("rising", 1.1)]),
    "undertow": ("anchor", [("crush", 1.1), ("reap_back", .85)]),
    "pyre_sovereign": ("heavy", [("cleave", .9), ("rising", .95), ("whirl", .95), ("crush", 1.25)]),
    "tempest_crown": ("spear", [("thrust", .95), ("reap", .9), ("thrust", 1), ("whirl", 1.1)]),
    "leviathans_due": ("anchor", [("crush", 1.1), ("reap_back", .85), ("whirl", 1)]),
    "soulwinter": ("heavy", [("reap", .9), ("rising", .95), ("crush", 1.2)]),
    "nightfall": ("scythe", [("reap", .9), ("reap_back", .9), ("rising", .95), ("whirl", 1.2)]),
    "worldbreaker": ("heavy", [("crush", 1.1), ("rising", .9), ("crush", 1.1)]),
    "confluence": ("blade", [("cleave", .85), ("rising", .85), ("thrust", 1), ("reap_back", .95), ("whirl", 1.3)]),
}

out = os.path.join(RES, "data", "combine", "weapon_attributes")
os.makedirs(out, exist_ok=True)
sounds = json.load(open(os.path.join(RES, "assets", "combine", "sounds.json"), encoding="utf8"))
for w in DATA:
    if w["kind"] in ("gun", "bow"):
        assert w["id"] not in ROWS
        continue
    sound, row = ROWS[w["id"]]
    colour = int(w["color"].lstrip("#"), 16) if isinstance(w["color"], str) else w["color"]
    bright = 0
    for s in (16, 8, 0): bright = bright << 8 | round(((colour >> s) & 255) * .45 + 255 * .55)
    rgba = lambda c, a: c << 8 | a
    attacks = []
    for n, (move, dmg) in enumerate(row):
        box, angle, (trail, yaw, pitch, roll) = MOVES[move]
        assert os.path.exists(os.path.join(RES, "assets", "combine", "player_animations", move + ".json")), move
        assert "swing." + sound in sounds
        attacks.append({"hitbox": box, "damage_multiplier": dmg, "angle": angle, "upswing": .5, "animation": "combine:" + move,
                        "swing_sound": {"id": "combine:swing." + sound, "volume": .8, "pitch": round(.94 + .06 * n, 2), "randomness": .08},
                        "trail_particles": [{"particle_type": trail, "x_addition": 0, "y_addition": -.15 if trail == "stab" else -.1, "z_addition": 0,
                                             "local_yaw": yaw, "pitch_addition": pitch, "roll_set": roll}]})
    a = {"two_handed": True, "pose": "bettercombat:pose_two_handed_" + POSES[w["kind"]], "category": w["kind"], "attacks": attacks,
         "trail_appearance": {"default_appearance": {"primary": {"color_rgba": rgba(bright, 235), "glows": True}, "secondary": {"color_rgba": rgba(colour, 200), "glows": True}},
                              "conditional": {}}}  # Better Combat 2.4.0 crashes at the first blow if this list is missing
    with open(os.path.join(out, w["id"] + ".json"), "w", encoding="utf8", newline="\n") as f: json.dump({"attributes": a}, f, indent=1)
assert len(ROWS) == len(os.listdir(out)), "a weapon has no row"

SUBS = {"swing": "Combined weapon swings", "impact": "Combined weapon hits", "wave": "Wave of light rushes", "blades": "Spirit blades whirl", "fire": "Fire bursts", "ice": "Ice cracks",
        "bleed": "Wound bleeds", "spark": "Sparks jump", "thunder": "Thunder strikes", "earth": "Ground breaks", "water": "Water crashes", "void": "Void hums", "bone": "Bones shatter",
        "ability": "Weapon awakens", "saw": "Saw grinds", "blood": "Heart pounds", "wind": "Wind howls", "slam": "Ground shakes", "teleport": "Someone steps through a rift", "explosion": "Explosion",
        "shot": "Combined gun fires", "beam": "Beam burns", "steam": "Steam vents", "bow": "Combined bow", "ward": "Ward rings"}
used = {s["subtitle"].rsplit(".", 1)[1] for s in sounds.values() if "subtitle" in s}
assert used <= SUBS.keys(), used - SUBS.keys()
p = os.path.join(RES, "assets", "combine", "lang", "en_us.json")
lang = json.load(open(p, encoding="utf8"))
lang.update({"subtitles.combine." + k: SUBS[k] for k in sorted(used)})
with open(p, "w", encoding="utf8", newline="\n") as f: json.dump(lang, f, indent=1, ensure_ascii=False)
print(len(ROWS), "weapons")
