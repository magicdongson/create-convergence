# Title screen (`titlescreen`, mod id `convergencetitle`)
Client only. The pack's own title screen; the same scene is behind the options and the world list.

- **Art:** `python3 tools/title_art.py [preview.png]` paints every layer into `res/`. Nothing is taken from another mod or pack. Positions it shares with `TitleArt.java`: portal, windmill, chimneys.
- **`TitleArt.java`** moves the layers with the mouse and draws what is alive: streams, smoke, stars, fireflies, airship. One art pixel is always a whole number of screen pixels.
- **`ConvergenceTitle.java`** keeps Minecraft's `TitleScreen` and only rearranges it. A button of a mod it does not know gets a place in the column.
- **Icon:** `python tools/app_icon.py` draws the gear for the window, the taskbar and Prism. `IconMixin` puts it on the window; if a size is missing, Minecraft's own icon stays.
- **Splash texts:** `res/assets/convergencetitle/texts/splashes.txt`.
- Blend with the `blend()` helper, not `defaultBlendFunc`: that one changes the picture's alpha, and the blur behind other screens then shows black.
- Test: `nexustest/run.py NAME title --only nexus,questitems,emi,curios,create,iris,sodium,blurperfected --jar titlescreen/titlescreen.jar` (21 checks, pictures in `testrun/NAME/screenshots`).
