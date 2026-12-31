package dev.convergence.shaderfixes;

import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Without a shader pack, the sea was a calm grey blue from above and a glaring pure blue from below: the game stores a nearly black
 * colour for the water's haze and stretches its strongest channel to the full. Now the haze has the colour that the surface shows in this
 * biome, as light as before by day and darker at night. How far one sees stays the game's.
 */
final class WaterFog {
    /** The mean colour of the pack's water texture (Ashen), which the biome's colour is multiplied with. */
    private static final float[] TEXTURE = {110 / 255F, 124 / 255F, 103 / 255F};
    /** The surface is lighter than the old haze was; this much brings the two together. */
    private static final float LIGHTER = 1.5F;

    private WaterFog() {}

    static void color(ViewportEvent.ComputeFogColor e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.getCamera().getFluidInCamera() != FogType.WATER || mc.level == null || mc.player == null) return;
        if (ModList.get().isLoaded("iris") && Packs.inUse()) return;
        int water = BiomeColors.getAverageWaterColor(mc.level, BlockPos.containing(e.getCamera().getPosition()));
        float r = lin((water >> 16 & 255) / 255F * TEXTURE[0]), g = lin((water >> 8 & 255) / 255F * TEXTURE[1]), b = lin((water & 255) / 255F * TEXTURE[2]);
        float own = light(r, g, b);
        if (own <= 0) return;
        float day = mc.player.hasEffect(MobEffects.NIGHT_VISION) || !mc.level.dimensionType().hasSkyLight() ? 1 : .3F + .7F * mc.level.getSkyDarken((float) e.getPartialTick());
        float to = light(lin(e.getRed()), lin(e.getGreen()), lin(e.getBlue())) * LIGHTER * day / own;
        e.setRed(srgb(r * to));
        e.setGreen(srgb(g * to));
        e.setBlue(srgb(b * to));
    }

    private static float light(float r, float g, float b) { return .2126F * r + .7152F * g + .0722F * b; }
    private static float lin(float c) { return c <= .04045F ? c / 12.92F : (float) Math.pow((c + .055) / 1.055, 2.4); }
    private static float srgb(float c) { return c >= 1 ? 1 : c <= .0031308F ? 12.92F * c : (float) (1.055 * Math.pow(c, 1 / 2.4) - .055); }

    /** Apart, so that the game runs without Iris. */
    private static final class Packs { static boolean inUse() { return IrisApi.getInstance().isShaderPackInUse(); } }
}
