# Nexus Inventory (`nexus`)

Original mod. Replaces the inventory screen with one that also holds accessories, backpacks, healing, skills and shortcuts to the
other mods. Client and server; a client that has it can still join a server without it and gets the normal inventory.

- Which mod is used how, and what stays in its own screen: `INTEGRATIONS.md`.
- Settings: gear button in the screen. Per player: `config/nexus-client.toml`. Rules of the server: `nexus-server.toml`
  (`disabledSlotIntegrations` turns an integration off for everyone).
- Nexus stores no items. Everything stays in the player inventory, Curios, Backpacked and so on, so it can be removed at any time;
  only the item locks are its own data.
- Art comes from `tools/nexus_art.py`. Build: `bash tools/build.sh nexus`, then copy `nexus/nexus.jar` to `minecraft/mods`.

## Tests
`nexustest` is a driver mod that plays the screen with real clicks in a windowless game (needs `gamescope`). Never install it.

    bash tools/build.sh nexustest
    python3 nexustest/run.py <name> main --part a|b|c|d --all --without voxy --without voxelsprout --heap 7

a: items, equipment, accessories, backpacks, crafting, locks. b: themes, pages, settings, other mods' screens, random clicks, save and
reload. c: backpack options and looks. d: body and skills. f: recipe book, crafting table slot, level, every theme and GUI scale. `lanhost` and `lanjoin` with the same `--sync` folder: two players. `server.py` with `dedicated` (Nexus on the server) or `without`: a dedicated server. Results are the
`NXT` lines of `<instance>/testrun/<name>/out.txt`. Leave Voxy out: it stops at a warning on the windowless display.
