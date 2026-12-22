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
