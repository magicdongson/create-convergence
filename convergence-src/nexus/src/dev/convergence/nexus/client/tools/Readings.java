package dev.convergence.nexus.client.tools;

import dev.convergence.nexus.Nexus;
import dev.convergence.nexus.Tools;
import dev.convergence.nexus.Tools.Tool;
import dev.convergence.nexus.client.page.PageBuilder;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

/** What each tool shows. Used by the Tools page, the minimap lines and the F3 screen. */
public final class Readings {
    private static final String[] WINDS = {"n", "ne", "e", "se", "s", "sw", "w", "nw"};
    private static final Set<Tool> broken = EnumSet.noneOf(Tool.class);
    private static double speed;
    private static Vec3 last;

    private Readings() {}

    private static Component t(String k, Object... a) { return Component.translatable("nexus.tool." + k, a); }

    /** One short text, or null when the tool has nothing to say here. A tool whose mod changed is dropped, never the game. */
    public static Component of(LocalPlayer p, Tool tool) {
        if (broken.contains(tool)) return null;
        try {
            return switch (tool) {
                case COMPASS -> {
                    BlockPos b = p.blockPosition();
                    yield Component.literal(b.getX() + ", " + b.getY() + ", " + b.getZ());
                }
                case MAP -> p.level().getBiome(p.blockPosition()).unwrapKey().map(k -> (Component) Component.translatable(k.location().toLanguageKey("biome"))).orElse(null);
                case CLOCK -> p.level().dimensionType().hasFixedTime() ? t("no_day") : t("clock.value", day(p), clock(p));
                case CALENDAR -> loaded("sereneseasons") ? Season.of(p) : moon(p);
                case THERMOMETER -> loaded("legendarysurvivaloverhaul") ? Heat.of(p)
                        : t("biome_heat", String.format(Locale.ROOT, "%.1f", p.level().getBiome(p.blockPosition()).value().getBaseTemperature()));
                case SPEEDOMETER -> t("speed", String.format(Locale.ROOT, "%.1f", speed));
                case WIND -> loaded("livingwind") ? Wind.of() : null;
            };
        } catch (Throwable e) {
            broken.add(tool);
            Nexus.LOG.warn("Nexus: no reading for the {}", tool.id, e);
            return null;
        }
    }

    public static Component name(Tool tool) { return Component.translatable("curios.identifier." + tool.slot); }

    /** The readings of every tool the player has, the temperature meter first. */
    public static PageBuilder page() {
        LocalPlayer p = net.minecraft.client.Minecraft.getInstance().player;
        PageBuilder b = new PageBuilder();
        if (p == null) return b;
        if (Tools.has(p, Tool.THERMOMETER)) addTo(b, p, Tool.THERMOMETER);
        for (Tool t : Tool.values()) if (t != Tool.THERMOMETER && Tools.has(p, t)) addTo(b, p, t);
        return b;
    }

    static void addTo(PageBuilder b, LocalPlayer p, Tool tool) {
        Component v = of(p, tool);
        if (v == null) { b.pair(name(tool), t("nothing")); return; }
        if (tool == Tool.THERMOMETER && loaded("legendarysurvivaloverhaul") && !broken.contains(tool)) Heat.add(b, p, v);
        else b.pair(name(tool), v);
        if (tool == Tool.COMPASS) {
            b.pair(t("facing"), Component.translatable("nexus.tool.dir." + dir(p.getYRot() + 180)));
            Component goal = goal(p);
            if (goal != null) b.pair(t(Tools.find(p, tool).is(Items.RECOVERY_COMPASS) ? "death" : "lodestone"), goal);
        }
        if (tool == Tool.CLOCK) b.pair(t("weather"), t(p.level().isThundering() ? "weather.thunder" : p.level().isRaining() ? "weather.rain" : "weather.clear"));
        if (tool == Tool.CALENDAR && loaded("sereneseasons") && moon(p) != null) b.pair(t("moon"), moon(p));
    }

    /** Distance and direction to what this compass points at. */
    static Component goal(LocalPlayer p) {
        ItemStack s = Tools.find(p, Tool.COMPASS);
        Optional<GlobalPos> to = s.is(Items.RECOVERY_COMPASS) ? p.getLastDeathLocation()
                : s.has(DataComponents.LODESTONE_TRACKER) ? s.get(DataComponents.LODESTONE_TRACKER).target() : Optional.empty();
        if (to.isEmpty() || to.get().dimension() != p.level().dimension()) return null;
        Vec3 d = to.get().pos().getCenter().subtract(p.position());
        return t("away", Math.round(d.horizontalDistance()), Component.translatable("nexus.tool.dir." + dir(Math.toDegrees(Math.atan2(d.x, -d.z)))));
    }

    /** 0 is north, 90 is east. */
    private static String dir(double degrees) { return WINDS[Math.floorMod(Math.round(degrees / 45), 8)]; }

    static long day(LocalPlayer p) { return p.level().getDayTime() / 24000 + 1; }

    static String clock(LocalPlayer p) {
        int m = (int) ((p.level().getDayTime() + 6000) % 24000 * 60 / 1000);
        return String.format(Locale.ROOT, "%02d:%02d", m / 60, m % 60);
    }

    static Component moon(LocalPlayer p) { return p.level().dimensionType().hasFixedTime() ? null : t("moon." + p.level().getMoonPhase()); }

    /** Once per client tick: smoothed blocks per second, with a vehicle too. */
    static void measure(LocalPlayer p) {
        Vec3 now = p.position();
        double d = last == null ? 0 : now.distanceTo(last) * 20;
        last = now;
        if (d > 400) return; // teleported
        speed += (d - speed) * 0.25;
        if (speed < 0.05) speed = 0;
    }

    static boolean moving() { return speed > 0; }

    private static boolean loaded(String mod) { return ModList.get().isLoaded(mod); }

    private static final class Season {
        static Component of(LocalPlayer p) {
            var s = sereneseasons.api.season.SeasonHelper.getSeasonState(p.level());
            int length = Math.max(1, s.getSubSeasonDuration() / Math.max(1, s.getDayDuration()));
            return t("season", Component.translatable("desc.sereneseasons." + s.getSubSeason().getSerializedName()), s.getDay() % length + 1, length);
        }
    }

    private static final class Heat {
        static Component of(LocalPlayer p) {
            var a = sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil.getTempAttachment(p);
            return Component.translatable("nexus.temperature.exact", Component.translatable("nexus.temperature." + a.getTemperatureEnum().name().toLowerCase(Locale.ROOT)),
                    Math.round(a.getTemperatureLevel()));
        }

        static void add(PageBuilder b, LocalPlayer p, Component v) {
            var a = sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil.getTempAttachment(p);
            float max = sfiomn.legendarysurvivaloverhaul.api.temperature.TemperatureEnum.getMax();
            b.gauge(name(Tool.THERMOMETER), v, a.getTemperatureLevel() / max, a.getTargetTemperatureLevel() / max,
                    Component.translatable("nexus.temperature.target", Math.round(a.getTargetTemperatureLevel())));
        }
    }

    private static final class Wind {
        static Component of() {
            if (!com.macatmovie.livingwind.api.ClientWindApi.hasWindState()) return null;
            float x = com.macatmovie.livingwind.api.ClientWindApi.localWindX(), z = com.macatmovie.livingwind.api.ClientWindApi.localWindZ();
            float f = com.macatmovie.livingwind.api.ClientWindApi.localStrength();
            if (f < 0.05f) return t("calm");
            return t("wind", String.format(Locale.ROOT, "%.1f", f), Component.translatable("nexus.tool.dir." + dir(Math.toDegrees(Math.atan2(x, -z)))));
        }
    }
}
