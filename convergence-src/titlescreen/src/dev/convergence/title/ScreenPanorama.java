package dev.convergence.title;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.PanoramaRenderer;

/** Only here to reach Screen's protected panorama. */
public abstract class ScreenPanorama extends Screen {
    private ScreenPanorama() { super(null); }
    public static PanoramaRenderer get() { return PANORAMA; }
}
