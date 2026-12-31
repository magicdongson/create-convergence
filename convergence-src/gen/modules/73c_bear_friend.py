"""Bear Armor is for a bear of one's own: an advancement tells the quest that a bear or a black bear of Naturalist was tamed."""
REQUIRES = ["naturalist"]


def build(g):
    g.file("data/convergence/advancement/bear_friend.json", {
        "parent": "minecraft:husbandry/tame_an_animal",
        "display": {"icon": {"id": "naturalist:fur"}, "title": "Bear With Me", "description": "Tame a bear",
                    "show_toast": False, "announce_to_chat": False},
        "criteria": {"bear": {"trigger": "minecraft:tame_animal", "conditions": {"entity": [{
            "condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": ["naturalist:bear", "naturalist:black_bear"]}}]}}}})
