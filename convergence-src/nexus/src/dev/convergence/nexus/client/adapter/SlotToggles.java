package dev.convergence.nexus.client.adapter;

import dev.convergence.nexus.NexusMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

/** Small show/hide switches on accessory and cosmetic slots, and names for empty slots. */
public final class SlotToggles {
    public record Toggle(Slot slot, boolean on, Component tip, Runnable click) {}

    private static final boolean CURIOS = ModList.get().isLoaded("curios"), COSMETIC = ModList.get().isLoaded("cosmeticarmorreworked"),
            ON_BODY = ModList.get().isLoaded("weaponmaster_ydm");

    private SlotToggles() {}

    public static List<Toggle> of(NexusMenu menu) {
        List<Toggle> l = new ArrayList<>();
        NexusMenu.Group c = menu.group(NexusMenu.G_CURIOS), a = menu.group(NexusMenu.G_COSMETIC);
        if (CURIOS && c != null) for (int i = c.start(); i < c.end(); i++) if (menu.slots.get(i).x > -1000) Curios.add(l, menu.slots.get(i));
        NexusMenu.Group b = menu.group(NexusMenu.G_BELT);
        if (CURIOS && ON_BODY && b != null) for (int i = b.start(); i < b.end(); i++) if (menu.slots.get(i).x > -1000) Curios.add(l, menu.slots.get(i));
        NexusMenu.Group t = menu.group(NexusMenu.G_TOOLS);
        if (t != null) for (int i = t.start(); i < Math.min(t.end(), t.start() + dev.convergence.nexus.Tools.Tool.values().length); i++) {
            var tool = dev.convergence.nexus.Tools.Tool.values()[i - t.start()];
            if (menu.slots.get(i).x > -1000) l.add(new Toggle(menu.slots.get(i), dev.convergence.nexus.client.tools.ToolHud.shown(tool),
                    dev.convergence.nexus.client.tools.ToolHud.tip(tool), () -> dev.convergence.nexus.client.tools.ToolHud.toggle(tool)));
        }
        if (COSMETIC && a != null) for (int i = a.start(); i < a.end(); i++) if (menu.slots.get(i).x > -1000) Cosmetic.add(l, menu, menu.slots.get(i));
        return l;
    }

    public static Component name(NexusMenu menu, Slot s) {
        NexusMenu.Group g = menu.groupOf(s.index);
        if (g == null) return null;
        return switch (g.id()) {
            case NexusMenu.G_CURIOS, NexusMenu.G_CURIOS_COSMETIC, NexusMenu.G_TOOLS, NexusMenu.G_BELT, NexusMenu.G_TABLE -> CURIOS ? Curios.name(s) : null;
            case NexusMenu.G_BOOKS -> dev.convergence.nexus.Books.ALL.stream().filter(b -> CURIOS && b.id().equals(Curios.book(s))).findFirst().map(b -> b.sample().getHoverName()).orElse(null);
            case NexusMenu.G_ARMOR -> Component.translatable("nexus.armor");
            case NexusMenu.G_COSMETIC -> Component.translatable("nexus.cosmetic");
            case NexusMenu.G_OFFHAND -> Component.translatable("nexus.offhand");
            case NexusMenu.G_MOUNT -> s instanceof dev.convergence.nexus.module.MountModule.Shown m && !m.hint.isEmpty() ? m.hint.getHoverName() : null;
            case NexusMenu.G_PACK_EQUIP -> Component.translatable("nexus.pack.slot");
            default -> null;
        };
    }

    /** What an empty tool slot is good for, or null. */
    public static Component help(NexusMenu menu, Slot s) {
        NexusMenu.Group g = menu.group(NexusMenu.G_TOOLS), t = menu.group(NexusMenu.G_TABLE);
        return CURIOS && (g != null && g.has(s.index) || t != null && t.has(s.index)) ? Curios.help(s) : null;
    }

    private static final class Curios {
        static String book(Slot s) { return s instanceof top.theillusivec4.curios.common.inventory.CurioSlot c ? c.getIdentifier().substring(dev.convergence.nexus.Books.SLOT.length()) : ""; }
        static Component help(Slot s) {
            return s instanceof top.theillusivec4.curios.common.inventory.CurioSlot c ? Component.translatable("nexus.tool." + c.getIdentifier() + ".help") : null;
        }

        static void add(List<Toggle> l, Slot s) {
            if (!(s instanceof top.theillusivec4.curios.common.inventory.CurioSlot c) || !c.canToggleRender() || !c.hasItem()) return;
            boolean on = c.getRenderStatus();
            l.add(new Toggle(s, on, Component.translatable(on ? "nexus.render.on" : "nexus.render.off"), () -> PacketDistributor.sendToServer(
                    new top.theillusivec4.curios.common.network.client.CPacketToggleRender(c.getIdentifier(), c.getSlotIndex()))));
        }

        static Component name(Slot s) {
            return s instanceof top.theillusivec4.curios.common.inventory.CurioSlot c ? Component.literal(c.getSlotName()) : null;
        }
    }

    private static final class Cosmetic {
        static void add(List<Toggle> l, NexusMenu menu, Slot s) {
            var inv = lain.mods.cos.api.CosArmorAPI.getCAStacksClient(menu.player.getUUID());
            int i = s.getContainerSlot();
            boolean skin = inv.isSkinArmor(i);
            l.add(new Toggle(s, !skin, Component.translatable(skin ? "nexus.cosmetic.hidden" : "nexus.cosmetic.shown"), () -> {
                inv.setSkinArmor(i, !skin);
                PacketDistributor.sendToServer(new lain.mods.cos.impl.network.payload.PayloadSetSkinArmor(i, !skin));
            }));
        }
    }
}
