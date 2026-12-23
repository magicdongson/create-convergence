# Quest Items (`questitems`)

Client only. Makes every item in the quest book answer to EMI: left-click shows its recipes, right-click its uses, and EMI's own
keys (R and U) work as well. Closing EMI leads back to the quest that was open.

Works on: tasks, the slots on recipe cards, item names in the text, quest icons on a page, and the art of the Mod Map and the Big Picture.

- FTB Quests has no recipe viewer of its own, and EMI only listens on inventory screens. This mod joins them (`QuestItems`, `EmiApiMixin`).
- Pictures: `quest_art.py` notes where it draws each item and writes `build-data/assets/convergence/quest_items.json`.
- Text: `quest_items.py` finds item names (two words or more, or one coloured word) and gives them the item as hover text.

Build: `bash tools/build.sh questitems`, then copy `questitems/questitems.jar` to `minecraft/mods`.
Test (windowless, needs `gamescope`): `bash tools/build.sh nexus nexustest questitems`, then
`python3 nexustest/run.py quests quests --all --without voxy --without voxelsprout --heap 7`.
