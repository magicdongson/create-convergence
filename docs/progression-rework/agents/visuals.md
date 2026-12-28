# Visual Designer

**Status:** Build merged. The scene test and the frame time test are compiled, not run; they wait for the test slot

## Result
- Flagged textures: 1,628 before, 1,054 after. Table: `VISUAL-AUDIT.md`, "After the build".
- 129 ores, mossy sides, traps and stoves stand on Ashen's own rock. Ender ore and iesnium ore have the right ground.
- One copper: Create, its addons and Immersive Engineering use Ashen's orange, also in the weathered stages.
- Folders that were never opened are recoloured: Undead Revamped's mobs, cooking boards and stockpots, guns, backpacks, Lootr's chests, tainted mobs. Waystones and graves too.
- Items have at most 12 tones, metals 8. End and Nether plants stay below Ashen's colour limit.
- Barrels, bookshelves and crafting tables of 23 End and Nether woods follow Ashen's drawing in their own colours.
- Shader: light passes through 453 blocks (149 before), 54 of 62 modded ores glow (2 before).
- Fixed: 14 gloss maps of BetterEnd, three grey menus, the missing texture of the eaten coffin bread, the missing model of Ars Nouveau's Planarium projector. The 26 missing pictures that are left meet no player; reasons in `VISUAL-AUDIT.md`.

## How it works
`convergence-src/tools/ashen_rules.py` holds the rules, both build scripts use it. `tools/packs/ashen.patch` brings the result to other players. It holds colour numbers and names, no pictures. Steps: `HANDOFF.md`, "Ashen on modded content".

## For the integration
1. Merge this branch.
2. With the game closed, run `python tools/build_packs.py --offline`. It rebuilds the bundle and the shader pack from the patches.
3. `Convergence Fixes` comes with git.

## Decisions
`decisions/visuals.md`, 016 to 037 are from the build and the test. Open: 015 (soft edges for modded stones, needs a speed test).

## Needs from others
- Equipment Designer and Recipe Engineer: a list of new items with their material, before anyone draws.
- QA Engineer: the game test below.
- Recipe Engineer: hide `ars_nouveau:planarium_projector` in `gen/hidden_items.json` ("technical block of the Planarium, no name, no source").

## Tests
- Before any change, the installed bundle was rebuilt from the 12 source packs pixel for pixel.
- The new patch was built the way a player does it and compared with the finished bundle.
- Iris's own preprocessor was run on the shader list: 734 more entries take effect, none are lost.
- Contact sheets of ores, ground, copper, furniture, mobs, graves, plants, items and food were looked at.

## Test in the game (compiled, not run)
Needs the branches `claude/rework-visuals-388141` and `claude/rework-qa-6e560c` merged (QA's makes tests start by class name), the packs rebuilt with `python tools/build_packs.py --offline`, the three test jars built, and 12 GB of free memory.
```
python convergence-src/nexustest/scenes.py check --old "OLD"             starts nothing, says what is missing
python convergence-src/nexustest/scenes.py pictures --slot --old "OLD"   one game
python convergence-src/nexustest/scenes.py frames --slot --old "OLD"     three games, one after the other
```
OLD is the `minecraft` folder of the instance `Create Convergence`. It is only read.
Results: `testrun/scenes-out/`. `SCENE.png` has old on the left and new on the right, `hanging.txt` says how much the hanging plants move, `frames.txt` holds the frame times with their error. The pictures show other authors' art and stay out of git.
The mobs, Lootr's chests and the ores have to be judged by eye. The test itself checks that both packs and both block lists are really in use, that the camera stands still and that the forest has grown.

## Only the game can show
- Modded ore beside Ashen's ore in day, night and cave light; whether the ore glow is too strong.
- Forests of Nature's Spirit at sunset, and hanging plants, which must not sway.
- Tanks, pipes and copper roofs in the new orange, and connected textures.
- Undead Revamped's mobs, Lootr's chests, the eaten coffin bread.
- Frame rate with the longer shader list. It was not measured.

## Open points
- Modded ores have one picture, Ashen's own have two.
- 66 textures still count as a copied vanilla background. All were looked at and stay: 33 are furniture, the others have a drawing of their own (VISUALS-034).
- Particles: 65 animations calmed; their size and movement were not judged.
- Elites: the Combat Designer has built all wishes (Slagback's slab outside the body and glowing when open, light blue banner, short lines, shining rods of the Cinder Herald). Checked by calculation, not in the game. Sounds were not checked.
