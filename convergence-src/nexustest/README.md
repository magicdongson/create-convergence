# Game tests

Owner: QA Engineer. **Only one game may run at a time, and only in the lead's test slot.** Compiling needs no slot.

## Adding a test for your area
1. Write **one new class** in `src/dev/convergence/nexustest/`, for example `Tiers.java`, with `static void main()`. The class name is the test's name, capital letter included.
2. That is all. There is no list to extend: `NexusTest.java` finds the class by its name. Please leave `NexusTest.java`, `Build.java`, `run.py`, `rework.py` and `deps` alone and tell QA what you miss, so that two branches never change the same lines.
3. Compile: `convergence-src/tools/build.sh nexus nexustest questitems` (in a worktree set `PACK_MODS` and `PRISM_DATA` first).
4. In the slot: `python convergence-src/nexustest/run.py tiers Tiers --all --without voxy --without hdr_mod --heap 7`. The first word names the folder in `testrun/`, the second the class. `--jar FILE` adds a jar that is not in the mods folder yet, `--packs` loads the resource packs, `--shaders ZIP` a shader, `--part x` is `System.getProperty("nexustest.part")`.

```java
package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

/** What this test proves, in one sentence. */
final class Tiers {
    static void main() throws Exception {
        create();                                             // a new flat world, survival, peaceful, no mobs, no daylight
        close();
        srv(p -> p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack(), "worldtiers status"));
        check("tier is 0 in a new world", server(p -> /* read it */ 0) == 0);
        shot("tiers_01");                                     // testrun/tiers/screenshots/tiers_01.png
    }
}
```

## Rules
- `check(name, ok)` counts. Put the measured value into the name, so that a failure explains itself. A test without any check fails.
- Your code runs on its own thread. Touch the world only inside `srv(p -> ...)` or `server(p -> value)`, the client only inside `run(...)` or `client(() -> value)`.
- Wait with `until(() -> condition, milliseconds)`, not with a long `sleep`. The game is ended after 900 seconds (`--timeout`).
- A random result needs a tolerance: five standard deviations, as in `Build.java`.
- `create()` makes a flat, peaceful world. For real terrain see `Heat.wild()`, for a console on a server `Lan.dedicated()`.
- Call another mod only if it is in `deps` or loads by reflection. Missing one? Ask QA.
- Pictures prove nothing by themselves. If a person has to judge them, say so in the check list, not with `check(..., true)`.

## What exists
`rework.py` (recipes, machine outputs, server restart) is described in `docs/progression-rework/QA.md` section 3. Older tests are the `case` lines in `NexusTest.java`.

`BookLook` opens every page of the quests in `--part` (hex ids with commas between them), checks that they fit, and takes a picture of each and of every chapter page.
