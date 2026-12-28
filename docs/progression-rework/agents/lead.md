# Report: Lead Coordinator

**Status:** Testing
**Branch:** `convergence-progression-rework`

## What I do
Design and rulings (`DESIGN.md`, `decisions/lead.md`), rules for the agents (`RULES.md`), all merges and builds, generated files, the game test slot, reports to the user.

## Builds
| Build | Commit | Content |
|---|---|---|
| First | `63e28fa` and before | changes 1 to 23, renewables, world tiers, quest steps 1 to 4, textures |
| Second | `66c99ee` to `a7bd170` | changes 24 to 55, equipment, bosses, first two elites |
| Third | `a027099` | maze rewards, kairite, terminite, quest steps 7 to 12 |
| Fourth | `a5c6716` | nine elites (seven off), repairs B10, B13, B15, B16, B18, documents |
| Fifth | `54cd9ad` | repairs after the first game tests, no pyramid in the drylands |
| Sixth | `35d252d` and after | chest effect gone (LEAD-065), elites repaired (LEAD-066 to 068), all nine on |

## Mistakes made here
- The cache `packdata.pickle` was committed with the first build. See "Before pushing" in `TRACKER.md`.
- The checker used that old cache for the second build and showed 29 false failures until it was repaired in `66c99ee`.

## Tests and open points
See `TRACKER.md`.
