"""What Do You Want to Do?: the pack read backwards. Each card is a wish, with a hint and a few quests that grant it,
easiest on the left. To add a wish, add a line to WISHES; a band holds two cards per row.
Import it after every other qc_*.py: it looks up the quests it links to."""
from quest_engine import *  # noqa
import quest_engine as E

GOLD = (255, 220, 110)
WISHES = [  # band, colour, then: key, icon, title, hint, quests from easiest to most advanced
    ("Getting around", (100, 195, 230), [
        ("travel", "minecraft:leather_boots", "I want to travel faster",
         "A good horse beats walking. Later, wind, wheels and rails can all carry you.",
         "n.horse k.sail k.wheel v.track"),
        ("fly", "minecraft:feather", "I want to fly",
         "A few feathers can carry you down a mountain. A ritual, a balloon or a pair of wings can carry you up.",
         "f.glider ar.flight k.envelope be.elytra x.elytra"),
        ("caves", "minecraft:lantern", "I want to brave the dark",
         "Some bags drop torches at your feet as you walk. Hooks and ropes make a deep hole less scary.",
         "p.augment u.torch th.grapple k.rope f.sculkarmor"),
        ("worlds", "minecraft:ender_eye", "I want to see other worlds",
         "The Nether and the End have grown. There is also a place above the clouds, if you can light the way in.",
         "bn.intro be.intro be.portal uf.key uf.enter"),
    ]),
    ("Staying alive", (120, 205, 110), [
        ("weather", "minecraft:snowball", "I want to stop freezing",
         "Or boiling. Clothes, a warm room and a coat sewn into armor all help. Running machines warm the air too.",
         "an.fur l.desert l.heater l.coat l.ring"),
        ("food", "minecraft:bread", "I want to never go hungry",
         "One good pot feeds you for days. After that, a farm can water, pick and cook for itself.",
         "x.pot x.sprinkler x.vacuum x.arm ar.whirli"),
        ("dying", "minecraft:totem_of_undying", "I want to stop dying",
         "The best hit is the one that misses. For the rest there are bandages, thick shields and extra hearts.",
         "k.roll l.bandage f.shield l.heart s.elixir"),
        ("night", "minecraft:rotten_flesh", "I want to sleep in peace",
         "The dead hit harder here. Your walls can learn to hit back, with spells, wire or lightning.",
         "z.intro ar.turret e.barbed e.tesla"),
    ]),
    ("A better home", (222, 166, 74), [
        ("carry", "minecraft:bundle", "I want to carry more",
         "Your pockets are only the start. Bags can grow, and a horse or a train can haul the rest.",
         "p.pack p.token n.cart v.track oc.remote"),
        ("store", "minecraft:barrel", "I want everything in one place",
         "Picture one screen that knows what is in every chest. Brass can do it, and so can a dragon who loves books.",
         "b.vault t.link t.terminal ar.bookwyrm oc.storage"),
        ("ore", "minecraft:raw_iron", "I want ore without the digging",
         "A machine can dig for you, and so can a car. Crush what comes out and each ore gives more metal.",
         "a.drill a.crush k.rock ie.crusher ie.excavator"),
        ("power", "minecraft:redstone", "I want to power my machines",
         "A river is enough to begin with. Steam, wires, magic and one very busy little animal can do more.",
         "a.wheel e.alt v.steam ar.creo ie.diesel"),
        ("build", "minecraft:brick_stairs", "I want to build pretty things",
         "Some blocks can take any shape and wear any texture. And a cannon can place a whole house for you.",
         "d.cube n.lantern d.copycat v.schem d.window"),
        ("friends", "minecraft:lead", "I want some company",
         "Small animals fit in a sack, horses remember you, and a dinosaur can be ridden. Some friends even do chores.",
         "an.sack n.horse f.totem ar.starby oc.familiar"),
    ]),
    ("Growing stronger", (225, 110, 120), [
        ("armor", "minecraft:iron_chestplate", "I want stronger armor",
         "Every world hides a better metal. Dinosaurs and bosses leave behind armor with powers of its own.",
         "bn.armor f.armor pp.chest x.helm uf.narmor"),
        ("spells", "minecraft:blaze_powder", "I want to cast spells",
         "There are four kinds of magic. You can invent spells, collect them, study for them, or let a spirit do the work.",
         "ar.book th.workbench m.book s.staff oc.djinni"),
        ("enchant", "minecraft:enchanted_book", "I want to enchant properly",
         "You do not have to gamble at a table. Experience can be a liquid, and a Blaze can learn to enchant.",
         "ei.template ar.apparatus be.pedestal ei.enchanter ei.forger"),
        ("bosses", "minecraft:netherite_sword", "I want to fight something big",
         "Some giants roam freely, others wait to be found. What they drop goes into the best gear in the pack.",
         "f.crusher boss.deadking g.intro boss.firelord uf.warden"),
    ]),
]
LABEL = {
    "oc.djinni": "Bound Djinni",    "oc.remote": "Storage Remote", "oc.storage": "Spirit Storage", "oc.familiar": "Familiars", "ie.crusher": "Big Crusher", "ie.excavator": "Excavator", "ie.diesel": "Diesel Power", "pp.chest": "Steam Armor",  # short names under the pictures, where the quest's own title is long or unclear
    "p.augment": "Backpack Upgrades", "p.token": "Bigger Backpack", "n.horse": "Better Horses", "n.cart": "Horse Cart", "k.sail": "Sailing", "k.wheel": "Cars",
    "v.track": "Trains", "ar.flight": "Flight Ritual", "k.envelope": "Airships", "x.elytra": "Ignitium Elytra", "th.grapple": "Grapple Gun",
    "f.sculkarmor": "Silent Armor", "bn.intro": "The Nether", "be.intro": "The End", "be.portal": "Eternal Portal", "uf.enter": "The Upfall",
    "an.fur": "Fur", "l.desert": "Desert Gear", "th.armor": "Thaumium Armor", "l.coat": "Thermal Coat", "l.ring": "Thermal Ring", "x.arm": "Robot Cook", "ar.whirli": "Whirlisprig",
    "l.heart": "Extra Hearts", "z.intro": "Harder Nights", "ar.turret": "Spell Turret", "ar.bookwyrm": "Bookwyrm", "k.rock": "Drill Car",
    "a.crush": "Crushing Wheels", "ar.creo": "Starbuncle Wheel", "d.cube": "Framed Blocks", "n.lantern": "Paper Lantern", "d.copycat": "Copycats",
    "d.window": "Thaumium Window", "v.schem": "Schematic Cannon", "an.sack": "Animal Sack", "f.totem": "Dinosaur Totem", "th.golem": "Golems", "ar.starby": "Starbuncle",
    "bn.armor": "Nether Armor", "x.helm": "Ignitium Armor", "ek.eknife": "Spell Knife", "be.pedestal": "Infusion Ritual",
    "g.intro": "Boss Gauntlet", "f.crusher": "The Crusher", "s.staff": "Wizard Staff", "ei.template": "Enchant Template",
}
U = 26  # art pixels per grid unit
CW, CH_, GAP, BAR = 17.0, 5.2, 0.7, 2.4  # card width and height, space between cards, band title
STEP, TX = 3.1, 2.7  # space between linked quests, where a card's text starts
INTRO = 3.4
HELP = ["Find a wish you share. The pictures in its card are ways to get there.",
        "They are not steps. The left one is the easiest, the right one is the most advanced. Pick any.",
        "Click a picture to open its quest, then work back from what it needs. Tick the wish when it comes true."]


def build():
    known = {q["key"]: q for c in E.CH for q in c["quests"]}
    W = 2 * CW + GAP
    H = INTRO + sum(BAR + -(-len(ws) // 2) * (CH_ + GAP) for _, _, ws in WISHES)
    im = art.Image.new("RGBA", (int(W * U), int(H * U)), (0, 0, 0, 0))
    d = art.ImageDraw.Draw(im)
    shade = lambda c, f: tuple(min(255, int(v * f)) for v in c) + (255,)

    def name(k):
        q = known[k]
        return LABEL.get(k) or strip_codes(q["title"] or nice(q["task"].split(":", 1)[1].split("*")[0].split("+")[0])).replace("Defeat the ", "")

    def card(x, y, col, key, icon, title, hint, keys):
        px, py = int(x * U), int(y * U)
        w, h = int(CW * U), int(CH_ * U)
        im.alpha_composite(art.panel(w, h, col), (px, py))
        d.rectangle((px + 8, py + 8, px + w - 9, py + 32), fill=shade(col, 0.28))
        assert art.text_w(title, 2) < w - TX * U - 12, f"wish title too long: {title}"
        art.text(im, px + int(TX * U), py + 13, title, col, 2)
        lines = art.wrap(hint, 62)
        assert len(lines) <= 2 and max(map(art.text_w, lines)) < w - TX * U - 8, f"wish hint too long: {title}"
        for i, t in enumerate(lines):
            art.text(im, px + int(TX * U), py + 39 + 11 * i, t, art.CREAM, 1)
        cy = py + int(3.25 * U)
        cx = [px + int((TX - 0.4 + STEP * i) * U) for i in range(len(keys))]
        for i, (a, b) in enumerate(zip(cx, cx[1:])):  # a rail that gets brighter towards the advanced end
            d.line((a + 17, cy, b - 18, cy), fill=shade(col, 0.4 + 0.15 * i), width=3)
        for x0, k in zip(cx, keys):
            ls = art.wrap(name(k), 13)
            assert len(ls) <= 2, f"label too long: {name(k)}"
            for i, t in enumerate(ls):
                art.text_c(im, x0, cy + 18 + 10 * i, t, tuple(int(v * 0.5 + 128) for v in col), 1)

    im.alpha_composite(art.panel(int(W * U), int((INTRO - 0.6) * U), GOLD), (0, 0))
    for i, t in enumerate(HELP):
        assert art.text_w(t) < W * U - 20
        art.text_c(im, int(W * U / 2), 16 + 16 * i, t, art.CREAM, 1)
    # the title banner sits above the topmost quest, so this one keeps it clear of the first cards
    qs = [Q("goal.help", "check", "Think backwards", [
        "You do not have to follow a questline. Start with something you want, and ask what it takes.", "",
        "Say you want one screen for all your chests. That screen needs a Precision Mechanism. The mechanism needs wolfram, and wolfram is deep underground. So today you go mining.", "",
        "Every card here is a wish like that. Press R on any item to see what it is made from."],
            (), 1.35, (INTRO - 0.6) / 2, sh="gear", size=1.5, xp=0, icon="minecraft:compass", opt=True)]
    links, y = [], INTRO
    for band, col, ws in WISHES:
        cx, cy = int(W * U / 2), int((y + BAR / 2 - 0.2) * U)
        tw = art.text_w(band, 3)
        d.line((0, cy, cx - tw / 2 - 30, cy), fill=shade(col, 0.55), width=3)
        d.line((cx + tw / 2 + 30, cy, W * U, cy), fill=shade(col, 0.55), width=3)
        d.rectangle((cx - tw / 2 - 16, cy - 20, cx + tw / 2 + 15, cy + 19), fill=(24, 20, 16, 255), outline=shade(col, 0.8), width=2)
        art.text_c(im, cx, cy - 11, band, col, 3)
        y += BAR
        for n, (key, icon, title, hint, keys) in enumerate(ws):
            keys = keys.split()
            assert not [k for k in keys if k not in known], f"{key}: unknown quest in {keys}"
            x, yy = (n % 2) * (CW + GAP), y + n // 2 * (CH_ + GAP)
            card(x, yy, col, key, icon, title, hint, keys)
            qs.append(Q("goal." + key, "check", title, [hint, "", "&6Ways to get there, easiest first&r: " + ", ".join(map(name, keys)) + "."],
                        (), x + 1.35, yy + 1.35, sh="gear", size=1.5, xp=0, icon=icon, opt=True))
            for i, k in enumerate(keys):
                links.append((k, x + TX - 0.4 + STEP * i, yy + 3.25, {"shape": "octagon" if known[k]["task"].startswith("kill") else "rsquare", "size": 1.0}))
        y += -(-len(ws) // 2) * (CH_ + GAP)
    art._save(im, "goals")
    chapter("goals", "&6What Do You Want to Do?", "minecraft:nether_star", "guide", "Pick a wish and work back from it", qs,
            accent=GOLD, icons=["minecraft:nether_star", "minecraft:compass"], extra_images=[("goals", 0, 0, W)], links=links)
    E.CH.insert(1, E.CH.pop())  # show it right after the welcome page
    return len(qs) - 1, len(links)
