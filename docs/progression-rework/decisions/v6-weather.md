# Decisions: Weather

Format and rules: `RULES.md`, "Decision log".

| No. | Decision | By | Status |
|---|---|---|---|
| WEATHER-001 | Weather on glass lies in front of the pane | this agent | Active |
| WEATHER-002 | Glass sees its weather across chunk borders | this agent | Active |
| WEATHER-003 | Weather shows on the glass of other mods too | this agent | Active |
| WEATHER-004 | Ice that hangs in the air is off | this agent | Active |
| WEATHER-005 | No weather particles in rooms | this agent | Active |
| WEATHER-006 | The shader draws the haze of the weather mod | this agent | Active |
| WEATHER-007 | Heat, bitter cold and grey skies get a look of their own | this agent | Active |
| WEATHER-008 | A storm at noon is grey, not blue | this agent | Active |
| WEATHER-009 | Weather stays where it is | this agent | Active |
| WEATHER-010 | A player does not see his own breath in first person | this agent | Active |
| WEATHER-011 | A shader that does not compile fails the test | this agent | Active |
| WEATHER-012 | Rain gets the normal depth test back after Voxy | this agent | Active |
| WEATHER-013 | No drops before the eye, no rainbow in a storm, night storms not black | this agent | Active |

### WEATHER-001: Weather on glass lies in front of the pane
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: The film sits 3 mm and its rim 5 mm in front of the glass, on both sides, and is drawn with a depth offset that holds at every distance.
- Why: It sat 5 mm behind the front of the pane. The old offset only hid that from about 3 blocks away, so the tint went away when a player came close. Measured with the shader from inside: 16 at 12 blocks, 8.6 at 0.8 on glass and 26 to 1.0 on stained glass. Now 12 to 13 and 12 to 20.
- Instead of: Making the haze stronger, which would have hidden the fault only from afar.
- Where: `shaderfixes`, `WeatherGlassFogMixin`; test `GlassNear`
- To change it: The numbers in the mixin.

### WEATHER-002: Glass sees its weather across chunk borders
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: When the chunk builder has no block at a place, the real world is asked.
- Why: The builder only knows two blocks past its 16-block section. Large windows were foggy in some sections and clear in others.
- Instead of: A smaller search, which would have changed all windows.
- Where: `builderlinks`, `WeatherSeesMixin`; test `GlassNear`, large window
- To change it: Remove the mixin.

### WEATHER-003: Weather shows on the glass of other mods too
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Ten mods whose glass was switched off in Weather Glass are on, and Create's connected glass gets its film from our model wrapper.
- Why: Windows of mixed glass had bare blocks in them. No reason for the switches was logged.
- Instead of: Leaving them off and explaining it.
- Where: `minecraft/config/weatherglass.properties`, `builderlinks` (`Films.outermost`); test `GlassNear`, parts `create` and `mixed`
- To change it: `glass_mods_off` in that file, or the mod's own screen.

### WEATHER-004: Ice that hangs in the air is off
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: The specks of Create: Atmospherics (Deep Freeze, Ice Storm) and of Living Horizons (sunny snow) are off. Mods, Shader Fixes, Config, "Hanging ice crystals" turns them on.
- Why: These are the white orbs: about 119 at once, not moving, solid white balls with the shader, and in Deep Freeze 12 small white squares that sink slowly. Falling and drifting snow is untouched: 879 flakes at once in snow.
- Instead of: Turning snow particles down for everyone.
- Where: `shaderfixes`: `Settings`, `AtmosphericsHangingIceMixin`, `HorizonsHangingIceMixin`; test `Orbs`
- To change it: `hangingIceCrystals` in `config/shaderfixes-client.toml`.

### WEATHER-005: No weather particles in rooms
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: A flake, streak or speck of wind is dropped in a place with a roof over it from which no open air can be reached within 4 blocks. Glass, slabs, leaves and framed blocks are roofs. A room is asked for again after a second, so a new hole in the wall counts.
- Why: Living Wind's specks fly through walls, and Atmospherics' flakes start by the wind, not by the walls. Measured in ten buildings.
- Instead of: Asking for sky light: it is full under a glass roof. Or removing all under any roof: porches and open halls would look cut off.
- Where: `shaderfixes`: `Rooms`, `RoomParticlesMixin`; test `Shelter`
- To change it: `Rooms.REACH`.

### WEATHER-006: The shader draws the haze of the weather mod
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Create: Atmospherics' own haze (how thick, which colour) goes to the Eclipse shader as two uniforms. The shader's own storm fog, snow storms and sand storms are off, so there is one fog. Under a roof the air is clear for 14 blocks around the camera.
- Why: The mod gave its haze only to vanilla's fog, which the shader does not use: fog, mist, sandstorm and heat looked like fair weather. Fog was 10 apart from clear weather and is 34, sandstorm 6 and is 66.
- Instead of: A second weather system in the shader.
- Where: `shaderfixes` (`PackWeather`, `IrisEclipseUniformMixin`), `tools/packs/eclipse.patch` (overworld_fog, settings, volumetricClouds, composite11); test `Skies`
- To change it: "Weather haze with the shader" in Shader Fixes' config, 0 to 1.2; `SNOW_STORMS` and `SAND_STORMS` in the shader's menu.

### WEATHER-007: Heat, bitter cold and grey skies get a look of their own
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: With the shader, heatwave is dusty, scorcher reddish and deep freeze pale; cloudy, windy, gale and overcast close the sky more and more, and a breeze opens it. Thunderstorm, squall, monsoon and hurricane have a tint and a thickness each.
- Why: The mod has no haze for these three, and the shader's clouds did not know the first two. They could not be told from clear weather.
- Instead of: More particles.
- Where: `PackWeather.tick`; the shader's own lean of 2 blocks for rain is off (all_particles.vsh), it pushed sheets through walls
- To change it: The numbers there.

### WEATHER-008: A storm at noon is grey, not blue
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: The shader's night vision keeps its brightness by day but loses its blue, as far as a storm covers the day. The heaviest storms get more light.
- Why: The shader makes storms so dark that its night colours came on at noon: rain, squalls and blizzards were deep blue.
- Instead of: Switching night vision off: storms were then nearly black (tried).
- Where: `tools/packs/eclipse.patch`, composite11
- To change it: `Purkinje_strength` in the shader's menu.

### WEATHER-009: Weather stays where it is
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Nothing was changed.
- Why: Without the shader, the player was moved 3 blocks at once in 24 kinds of weather: 0 of up to 2031 particles went along. The sheets of rain and snow use world columns.
- Instead of: Converting effects that are right.
- Where: test `Skies`, part `p`
- To change it: Nothing to change.

### WEATHER-010: A player does not see his own breath in first person
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: Subtle Effects' frosty breath shows in third person only and at half its strength (0.25).
- Why: With the shader it was a solid white cloud in front of the eyes every few seconds in cold land: the largest of the white orbs.
- Instead of: Switching it off for everyone.
- Where: `minecraft/config/subtle_effects/entities.toml`, `humanoids.frostyBreath`; test `Orbs`
- To change it: `displayType` and `alpha` there, or the mod's own screen.

### WEATHER-011: A shader that does not compile fails the test
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: `run.py` ends with an error when the log has a shader compile error or Voxy falls back to its normal pipeline.
- Why: A define of ours was missing for Voxy. It drew far land without the pack, and all checks still passed.
- Instead of: Reading logs by hand.
- Where: `convergence-src/nexustest/run.py`, end of the file
- To change it: The pattern `SHADER` there.

### WEATHER-012: Rain gets the normal depth test back after Voxy
- Date, status: 2026-12-31, Active, does not repair the fault it was made for
- Decided by: this agent
- Choice: After Voxy has drawn, the depth test is set back to the game's own.
- Why: By its code Voxy leaves it reversed, which would hide rain before the sky and far land.
- Result: The whole pack was run with it (sky3, mixin applied by the log). Rain and snow are still clear only before near blocks and faint or missing before the sky and Voxy's land. So this is not the cause, or not the only one. The depth test in use was never measured; test `Drops` does that but has not run. The shader passes the rain buffer on as it should, by reading. Kept because nothing in sky3 looked worse, but no gain is shown.
- Instead of: Changing the haze or the brightness of rain.
- Where: `shaderfixes`, `VoxyDepthMixin`; test `Drops`
- To change it: Remove the mixin.

### WEATHER-013: No drops before the eye, no rainbow in a storm, night storms not black
- Date, status: 2026-12-31, Active, seen in the whole pack (sky3): no rainbow in rain, fog or storm, midnight thunderstorm dark blue instead of black, no huge blots, one medium flake
- Decided by: this agent
- Choice: Weather particles within 2.5 blocks of the camera are not drawn. The shader's rainbow needs weather without haze. The heavier a storm at night, the more light, up to seven times.
- Why: Single drops were large white blots, a rainbow stood in fog and thunderstorm, and a thunderstorm at midnight was 1 of 255.
- Instead of: Smaller drops everywhere, or no rainbow at all.
- Where: `shaderfixes` (`NearDropsMixin`, `PackWeather.night`), `tools/packs/eclipse.patch` (composite4, composite11)
- To change it: The numbers there.
