# Crafting Tree
Client only. Shows an item in the middle, every way to make it on the left and everything it is used in on the right. Needs EMI (recipes) and Nexus (look).

- **Open:** `Y` over any item in any screen, the Tree button of Nexus' recipe panel, or a key for the world (not set). Then search, or pick from what you carry.
- Click a slot to open its own recipes, again to fold them. Shift-click opens the whole way down, one recipe per item. Right-click puts that item in the middle; Backspace goes back.
- A branch shows four recipes at a time; the icons below its name filter by kind of recipe. A tag ("any of 12") can be switched to each of its items.
- A slot with the round arrow is already on the way to the middle: the branch stops there, and a click goes to that item.
- Click the title of a recipe for its EMI page. EMI's back button returns here.

`Tree.java` is the tree with its places, `TreeScreen.java` draws it. Recipes come from EMI's own index, so every mod with EMI or JEI pages is in it.
Only opened branches are read, 4 ms per frame. `HIDDEN` in `Tree.java` lists pages that are no recipes, and Create's machine copies of crafting recipes.
Loops are found by item, not by recipe: ingot, block, ingot stops at once. Recipes that only lead back go to the end of the list.
Test: `nexustest/run.py NAME tree --only nexus,nexustest,questitems,craftingtree,emi,jei,curios,create`.
