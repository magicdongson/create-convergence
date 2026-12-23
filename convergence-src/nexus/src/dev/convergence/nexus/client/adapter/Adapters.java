package dev.convergence.nexus.client.adapter;

import dev.convergence.nexus.Nexus;
import dev.convergence.nexus.client.ClientConfig;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.Ui;
import dev.convergence.nexus.client.page.PageBuilder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;

/** Which panel belongs to which tab and mod. A tab exists when at least one of its panels can be shown. */
public final class Adapters {
    /** mod == "" means built in. */
    public record Entry(String tab, String id, String mod, String type) {}

    private static final String P = "dev.convergence.nexus.client.adapter.";
    public static final List<Entry> ALL = List.of(
            new Entry("character", "attributes", "", "CoreAdapters$Attributes"),
            new Entry("character", "trimeffects", "trimeffects", "TrimEffectsAdapter"),
            new Entry("magic", "irons_spellbooks", "irons_spellbooks", "IronsAdapter"),
            new Entry("magic", "ars_nouveau", "ars_nouveau", "ArsAdapter"),
            new Entry("magic", "ars_n_spells", "ars_n_spells", "ArsNSpellsAdapter"),
            new Entry("magic", "thaumaturge", "thaumaturge", "ThaumaturgeAdapter"),
            new Entry("magic", "create_thaumaturgy", "create_thaumaturgy", "CreateThaumaturgyAdapter"),
            new Entry("magic", "occultism", "occultism", "OccultismAdapter"),
            new Entry("skills", "tyzs_skills", "tyzs_skills", "TyzAdapter"),
            new Entry("survival", "legendarysurvivaloverhaul", "legendarysurvivaloverhaul", "SurvivalAdapter"),
            new Entry("storage", "carried", "", "CoreAdapters$Carried"),
            new Entry("quests", "ftbquests", "ftbquests", "QuestsAdapter"),
            new Entry("travel", "waystones", "waystones", "WaystonesAdapter"),
            new Entry("travel", "legendaryshrines", "legendaryshrines", "ShrinesAdapter"),
            new Entry("reference", "modonomicon", "modonomicon", "ModonomiconAdapter"),
            new Entry("reference", "recipes", "", "CoreAdapters$Recipes"),
            new Entry("reference", "packview", "packview", "CoreAdapters$PackViewSettings"));

    private static final java.util.Map<String, Adapter> live = new java.util.HashMap<>();
    private static final Set<String> failed = new HashSet<>();

    private Adapters() {}

    public static boolean installed(Entry e) { return e.mod.isEmpty() || ModList.get().isLoaded(e.mod); }

    public static boolean available(String tab) {
        for (Entry e : ALL) if (e.tab.equals(tab) && installed(e) && !ClientConfig.has(ClientConfig.OFF, e.id)) return true;
        return false;
    }

    public static Component name(Entry e) {
        return e.mod.isEmpty() ? Component.translatable("nexus.panel." + e.id)
                : Component.literal(ModList.get().getModContainerById(e.mod).map(c -> c.getModInfo().getDisplayName()).orElse(e.mod));
    }

    public static void build(String tab, PageBuilder out, NexusScreen s) {
        var p = Minecraft.getInstance().player;
        if (p == null) return;
        for (Entry e : ALL) {
            if (!e.tab.equals(tab) || !installed(e) || ClientConfig.has(ClientConfig.OFF, e.id)) continue;
            PageBuilder part = new PageBuilder();
            if (!failed.contains(e.id)) {
                try {
                    Adapter a = live.get(e.id);
                    if (a == null) live.put(e.id, a = (Adapter) Class.forName(P + e.type).getConstructor().newInstance());
                    a.build(part, p, s);
                } catch (Throwable t) {
                    failed.add(e.id);
                    Nexus.LOG.error("Nexus: the {} panel does not work with the installed version and is off until restart", e.id, t);
                }
            }
            if (failed.contains(e.id)) {
                part = new PageBuilder();
                part.text(Component.translatable("nexus.panel.failed", name(e)), Ui.bad());
            }
            out.addAll(part);
        }
    }

    public static List<String> failures() { return new ArrayList<>(failed); }
}
