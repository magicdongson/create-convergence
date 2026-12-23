package dev.convergence.nexus.client.tools;

import dev.convergence.nexus.Nexus;
import dev.convergence.nexus.ServerConfig;
import dev.convergence.nexus.Tools;
import dev.convergence.nexus.Tools.Tool;
import dev.convergence.nexus.client.ClientConfig;
import dev.convergence.nexus.client.NexusClient;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Makes the F3 screen, Diorama's minimap and Immersive Overlays follow the tools the player has. */
public final class ToolHud {
    private static final Set<Tool> have = EnumSet.noneOf(Tool.class);
    private static boolean diorama = ModList.get().isLoaded("diorama"), overlays = ModList.get().isLoaded("immersiveoverlays"),
            survival = ModList.get().isLoaded("legendarysurvivaloverhaul") && ModList.get().isLoaded("curios");

    private ToolHud() {}

    public static void init() { NeoForge.EVENT_BUS.register(ToolHud.class); }

    public static boolean has(Tool t) { return have.contains(t); }

    // ---- switches ----

    /** The player wants to see what this tool draws on the screen. F3 is not affected. */
    public static boolean shown(Tool t) { return ClientConfig.get(ClientConfig.OVERLAYS) && !ClientConfig.has(ClientConfig.OVERLAYS_OFF, t.id); }

    public static void toggleAll() { ClientConfig.set(ClientConfig.OVERLAYS, !ClientConfig.get(ClientConfig.OVERLAYS)); }

    /** While everything is hidden, a click brings just this tool back into view together with the others that are on. */
    public static void toggle(Tool t) {
        dev.convergence.nexus.client.Ui.click();
        if (ClientConfig.get(ClientConfig.OVERLAYS)) { ClientConfig.toggle(ClientConfig.OVERLAYS_OFF, t.id); return; }
        ClientConfig.set(ClientConfig.OVERLAYS, true);
        if (ClientConfig.has(ClientConfig.OVERLAYS_OFF, t.id)) ClientConfig.toggle(ClientConfig.OVERLAYS_OFF, t.id);
    }

    public static Component tip(Tool t) {
        return ClientConfig.get(ClientConfig.OVERLAYS) ? Component.translatable(shown(t) ? "nexus.overlay.on" : "nexus.overlay.off", Readings.name(t))
                : Component.translatable("nexus.overlay.all_off");
    }

    /** Rules apply only where the server runs Nexus: without it there are no tool tags and no slots. */
    private static boolean strict(LocalPlayer p, net.neoforged.neoforge.common.ModConfigSpec.BooleanValue rule) {
        return p != null && !p.isCreative() && !p.isSpectator() && NexusClient.serverHasNexus() && ServerConfig.on(rule);
    }

    /** Last, because Immersive Overlays looks for its items in the same event. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void tick(ClientTickEvent.Post e) {
        LocalPlayer p = Minecraft.getInstance().player;
        have.clear();
        if (p == null) return;
        for (Tool t : Tool.values()) if (Tools.has(p, t)) have.add(t);
        Readings.measure(p);
        if (overlays) try {
            if (ClientConfig.get(ClientConfig.TOOL_OVERLAYS)) Overlays.feed(p, diorama && Minimap.visible());
            Overlays.hide();
        } catch (Throwable x) {
            overlays = false;
            Nexus.LOG.warn("Nexus: Immersive Overlays does not follow the tools", x);
        }
        if (survival && !shown(Tool.THERMOMETER)) try {
            BodyHeat.hide();
        } catch (Throwable x) {
            survival = false;
            Nexus.LOG.warn("Nexus: cannot hide the body temperature", x);
        }
    }

    // ---- F3 ----

    /** Vanilla lines by how they start, and the tool that measures them. */
    private static Tool owner(String line) {
        if (line.startsWith("XYZ: ") || line.startsWith("Block: ") || line.startsWith("Chunk: ") || line.startsWith("Facing: ")) return Tool.COMPASS;
        if (line.startsWith("Biome: ") || line.startsWith("NoiseRouter ") || line.startsWith("Biome builder ")) return Tool.MAP;
        return line.startsWith("Local Difficulty: ") ? Tool.CLOCK : null;
    }

    /** Position lines as the game wrote them: Legendary Survival Overhaul removes them and has no way to get them back. */
    private static List<String> position = List.of();

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void debugFirst(CustomizeGuiOverlayEvent.DebugText e) {
        position = e.getLeft().stream().filter(s -> s != null && owner(s) == Tool.COMPASS).toList();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void debug(CustomizeGuiOverlayEvent.DebugText e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || !mc.getDebugOverlay().showDebugScreen() || !NexusClient.serverHasNexus()) return;
        List<String> left = e.getLeft();
        int at = left.size();
        if (strict(p, ServerConfig.TOOLS_F3)) {
            String refusal = Component.translatable("message.legendarysurvivaloverhaul.warning_use_compass").getString();
            Set<Tool> told = EnumSet.noneOf(Tool.class);
            List<String> out = new ArrayList<>();
            for (String s : left) {
                Tool t = s == null ? null : s.equals(refusal) ? Tool.COMPASS : owner(s);
                if (t == null) { out.add(s); continue; }
                if (!has(t)) { if (told.add(t)) out.add(Component.translatable("nexus.f3.need." + t.id).getString()); }
                else if (t != Tool.COMPASS) out.add(s);
                else if (told.add(t)) out.addAll(position);
                at = out.size();
            }
            left.clear();
            left.addAll(out);
            at = Math.min(at, out.size());
        }
        List<String> mine = new ArrayList<>();
        for (Tool t : new Tool[]{Tool.CLOCK, Tool.CALENDAR, Tool.THERMOMETER, Tool.SPEEDOMETER, Tool.WIND}) {
            Component v = has(t) ? Readings.of(p, t) : null;
            if (v != null) mine.add(Readings.name(t).getString() + ": " + v.getString());
        }
        left.addAll(at, mine);
    }

    // ---- minimap ----

    /** Lowest: if somebody else cancels the layer, this is not called and nothing has to be put back. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void before(RenderGuiLayerEvent.Pre e) {
        if (!diorama || !e.getName().getNamespace().equals("diorama") || !e.getName().getPath().equals("minimap")) return;
        try {
            LocalPlayer p = Minecraft.getInstance().player;
            boolean strict = strict(p, ServerConfig.TOOLS_MINIMAP);
            if (!shown(Tool.MAP) || strict && !has(Tool.MAP)) { e.setCanceled(true); Minimap.gone(); return; }
            Minimap.lend(strict);
        } catch (Throwable x) { drop(x); }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void after(RenderGuiLayerEvent.Post e) {
        if (!diorama || !e.getName().getNamespace().equals("diorama") || !e.getName().getPath().equals("minimap")) return;
        try {
            Minimap.giveBack();
            LocalPlayer p = Minecraft.getInstance().player;
            if (p != null && ClientConfig.get(ClientConfig.TOOL_LINES) && NexusClient.serverHasNexus()) Minimap.lines(e.getGuiGraphics(), p);
        } catch (Throwable x) { drop(x); }
    }

    private static void drop(Throwable x) {
        diorama = false;
        Nexus.LOG.warn("Nexus: the minimap no longer follows the tools", x);
    }

    /** For tests. */
    public static boolean minimapShown() { return diorama && Minimap.visible(); }

    /** Diorama reads its settings while it draws. They are changed only for that moment, so nothing is ever saved. */
    private static final class Minimap {
        private static boolean lent, compass, coordinates;
        private static dev.diorama.Settings.GameTime time;
        private static int[] area;

        static boolean visible() { return area != null; }
        static void gone() { area = null; }

        static void lend(boolean strict) {
            giveBack();
            var s = dev.diorama.Settings.get();
            compass = s.compass; coordinates = s.coordinates; time = s.gameTime;
            lent = true;
            if (!shown(Tool.COMPASS) || strict && !has(Tool.COMPASS)) s.compass = s.coordinates = false;
            if (!shown(Tool.CLOCK) || strict && !has(Tool.CLOCK)) s.gameTime = dev.diorama.Settings.GameTime.OFF;
            else if (has(Tool.CLOCK) && time == dev.diorama.Settings.GameTime.OFF && !Minecraft.getInstance().level.dimensionType().hasFixedTime())
                s.gameTime = dev.diorama.Settings.GameTime.DAY_24H;
        }

        static void giveBack() {
            if (!lent) return;
            lent = false;
            var s = dev.diorama.Settings.get();
            s.compass = compass; s.coordinates = coordinates; s.gameTime = time;
        }

        static void lines(GuiGraphics g, LocalPlayer p) {
            area = dev.diorama.MinimapHud.covered();
            if (area == null) return;
            var f = Minecraft.getInstance().font;
            List<Component> l = new ArrayList<>();
            Component goal = has(Tool.COMPASS) && shown(Tool.COMPASS) ? Readings.goal(p) : null;
            if (goal != null) l.add(goal);
            for (Tool t : new Tool[]{Tool.CALENDAR, Tool.THERMOMETER, Tool.WIND, Tool.SPEEDOMETER}) {
                if (t == Tool.WIND && overlays) continue; // Living Wind adds its own box there
                Component v = has(t) && shown(t) && (t != Tool.SPEEDOMETER || Readings.moving()) ? Readings.of(p, t) : null;
                if (v != null) l.add(v);
            }
            if (l.isEmpty()) return;
            // like Diorama's own lines: shadowed text along the outer edge
            boolean info = area[7] > 0, right = area[0] + area[2] > g.guiWidth();
            int top = area[1], bottom = info ? area[7] : area[3] + 1, h = l.size() * 10;
            int y = bottom + h > g.guiHeight() ? top - h - 1 : bottom;
            for (int i = 0; i < l.size(); i++) g.drawString(f, l.get(i), right ? area[2] - 2 - f.width(l.get(i)) : area[0] + 2, y + i * 10, 0xFFFFFFFF, true);
        }
    }

    // ---- Immersive Overlays ----

    /** The survival mod sets this twice a second; without it the plain symbol above the hotbar comes back. */
    private static final class BodyHeat {
        static void hide() { sfiomn.legendarysurvivaloverhaul.common.integration.curios.CuriosUtil.isThermometerEquipped = false; }
    }

    private static final class Overlays {
        /** Takes away the boxes the player turned off. */
        static void hide() {
            if (!shown(Tool.COMPASS)) cc.cassian.immersiveoverlays.overlay.CompassOverlay.showX = cc.cassian.immersiveoverlays.overlay.CompassOverlay.showY =
                    cc.cassian.immersiveoverlays.overlay.CompassOverlay.showZ = false;
            if (!shown(Tool.MAP)) cc.cassian.immersiveoverlays.overlay.BiomeOverlay.showBiome = false;
            if (!shown(Tool.CLOCK)) cc.cassian.immersiveoverlays.overlay.ClockOverlay.showTime = cc.cassian.immersiveoverlays.overlay.ClockOverlay.showWeather =
                    cc.cassian.immersiveoverlays.overlay.ClockOverlay.showDayCount = false;
            if (!shown(Tool.CALENDAR)) cc.cassian.immersiveoverlays.overlay.ClockOverlay.showSeason = cc.cassian.immersiveoverlays.overlay.MoonOverlay.showMoon = false;
            if (!shown(Tool.THERMOMETER)) cc.cassian.immersiveoverlays.overlay.TemperatureOverlay.showTemperature = false;
            if (!shown(Tool.SPEEDOMETER)) cc.cassian.immersiveoverlays.overlay.SpeedOverlay.showSpeed = false;
            if (!shown(Tool.WIND)) {
                cc.cassian.immersiveoverlays.overlay.WindOverlay.showWind = false;
                if (ModList.get().isLoaded("livingwind")) LivingWind.hide();
            }
        }

        /** Living Wind keeps its own list of wind instruments for that box; an empty scan clears it until the next tick. */
        private static final class LivingWind {
            static void hide() { com.macatmovie.livingwind.client.compat.ImmersiveOverlaysWind.beginScan(false); }
        }

        /** Its own check only looks at the inventory. Adds the equipped tools (and every carried one Nexus knows), then takes away what the minimap already says. */
        static void feed(LocalPlayer p, boolean minimap) {
            if (has(Tool.COMPASS)) {
                cc.cassian.immersiveoverlays.overlay.CompassOverlay.showX = true;
                cc.cassian.immersiveoverlays.overlay.CompassOverlay.showY = true;
                cc.cassian.immersiveoverlays.overlay.CompassOverlay.showZ = true;
                cc.cassian.immersiveoverlays.overlay.OverlayHelpers.tryReadAnchor(Tools.find(p, Tool.COMPASS));
            }
            if (has(Tool.MAP)) cc.cassian.immersiveoverlays.overlay.BiomeOverlay.showBiome = true;
            if (has(Tool.CLOCK)) cc.cassian.immersiveoverlays.overlay.ClockOverlay.showTime = true;
            if (has(Tool.CALENDAR)) cc.cassian.immersiveoverlays.overlay.ClockOverlay.showSeason = true;
            if (has(Tool.THERMOMETER)) cc.cassian.immersiveoverlays.overlay.TemperatureOverlay.showTemperature = true;
            if (has(Tool.SPEEDOMETER)) cc.cassian.immersiveoverlays.overlay.SpeedOverlay.showSpeed = true;
            if (!minimap || !ClientConfig.get(ClientConfig.TOOL_LINES)) return;
            cc.cassian.immersiveoverlays.overlay.CompassOverlay.showX = cc.cassian.immersiveoverlays.overlay.CompassOverlay.showY =
                    cc.cassian.immersiveoverlays.overlay.CompassOverlay.showZ = false;
            cc.cassian.immersiveoverlays.overlay.BiomeOverlay.showBiome = false;
            cc.cassian.immersiveoverlays.overlay.ClockOverlay.showTime = cc.cassian.immersiveoverlays.overlay.ClockOverlay.showSeason =
                    cc.cassian.immersiveoverlays.overlay.ClockOverlay.showWeather = cc.cassian.immersiveoverlays.overlay.MoonOverlay.showMoon = false;
            cc.cassian.immersiveoverlays.overlay.WindOverlay.showWind = false;
            cc.cassian.immersiveoverlays.overlay.TemperatureOverlay.showTemperature = false;
            cc.cassian.immersiveoverlays.overlay.SpeedOverlay.showSpeed = false;
        }
    }
}
