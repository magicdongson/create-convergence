package dev.convergence.nexus.module;

import dev.convergence.nexus.Nexus;
import dev.convergence.nexus.ServerConfig;
import java.util.ArrayList;
import java.util.List;
import net.neoforged.fml.ModList;

/** Creates the slot modules whose mod is installed. They are named as strings, so a missing mod's classes are never loaded. */
public final class Modules {
    private static final String[][] KNOWN = {
            {"curios", "curios", "dev.convergence.nexus.module.CuriosModule"},
            {"cosmetic_armor", "cosmeticarmorreworked", "dev.convergence.nexus.module.CosmeticArmorModule"},
            {"backpacked", "backpacked", "dev.convergence.nexus.module.BackpackedModule"},
            {"body_healing", "legendarysurvivaloverhaul", "dev.convergence.nexus.module.SurvivalModule"},
            {"mounts", "minecraft", "dev.convergence.nexus.module.MountModule"},
            {"storage", "minecraft", "dev.convergence.nexus.module.StorageModule"},
            {"stations", "minecraft", "dev.convergence.nexus.module.StationModule"},
            {"terminal", "brassterminal", "dev.convergence.nexus.module.TerminalModule"},
    };
    private static List<SlotModule> all, ever = List.of();

    private Modules() {}

    private static synchronized List<SlotModule> loaded() {
        if (all == null) {
            List<SlotModule> l = new ArrayList<>();
            for (String[] k : KNOWN) {
                if (!ModList.get().isLoaded(k[1])) continue;
                try {
                    l.add((SlotModule) Class.forName(k[2]).getConstructor().newInstance());
                } catch (Throwable t) {
                    Nexus.LOG.warn("Nexus: {} integration is not compatible with the installed version: {}", k[0], t.toString());
                }
            }
            all = ever = List.copyOf(l);
        }
        return all;
    }

    public static List<SlotModule> active() {
        return loaded().stream().filter(m -> ServerConfig.moduleOn(m.id())).toList();
    }

    /** Also the ones that were switched off or dropped since: what they hold open still has to be closed. */
    public static List<SlotModule> ever() { loaded(); return ever; }

    public static boolean active(String id) { return ServerConfig.moduleOn(id) && byId(id) != null; }

    public static SlotModule byId(String id) {
        for (SlotModule m : loaded()) if (m.id().equals(id)) return m;
        return null;
    }

    /** A module that throws is dropped for the rest of the session instead of breaking the inventory. */
    public static synchronized void drop(SlotModule m, Throwable t) {
        Nexus.LOG.error("Nexus: {} integration failed and is off until restart", m.id(), t);
        all = loaded().stream().filter(o -> o != m).toList();
    }
}
