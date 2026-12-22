"""Backpacked add-ons: fix Wet Backpacks' broken 'explorer' unlock (empty movement type), tie backpack to leather+brass."""
REQUIRES = ["backpacked"]


def build(g):
    if True:  # wetbackpacks registers no mod id of its own namespace; the override is inert without it
        g.file("data/leans_extra_backpacks/backpacked/explorer.json", {"unlock_challenge": {
            "formatter": "backpacked:travelled_blocks",
            "challenge": {"type": "backpacked:travel_distance", "movement": "walk", "total_distance": 300000}}})
    if g.has("create"):
        r = g.orig("backpacked:backpack")
        assert r["key"]["S"] == {"tag": "c:ingots/iron"}, r["key"]
        r["key"]["S"] = g.I("#c:plates/iron")  # Create pressing: a small first nudge into Create
        g.write("backpacked:backpack", r)
    # The unlock token had no source at all; it opens a backpack slot without paying levels. Treasure, not crafted.
    g.need("backpacked:unlock_token")
    chests = ["simple_dungeon", "abandoned_mineshaft", "stronghold_corridor", "desert_pyramid", "jungle_temple", "end_city_treasure"]
    g.file("data/convergence/loot_table/chests/unlock_token.json", {"type": "minecraft:chest", "pools": [
        {"rolls": 1, "conditions": [{"condition": "minecraft:random_chance", "chance": 0.25}],
         "entries": [{"type": "minecraft:item", "name": "backpacked:unlock_token"}]}]})
    for c in chests:
        g.loot(f"unlock_token_{c}", f"minecraft:chests/{c}", "convergence:chests/unlock_token")
