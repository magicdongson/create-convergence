package dev.convergence.nexus.module;

import com.mojang.datafixers.util.Pair;
import dev.convergence.nexus.NexusMenu;
import java.util.ArrayList;
import java.util.List;
import lain.mods.cos.api.CosArmorAPI;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Cosmetic Armor Reworked: its four slots, on its own per-player inventory (index 3 is the helmet, as in its own screen). */
public final class CosmeticArmorModule implements SlotModule {
    private static final ResourceLocation[] ICONS = {InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS};

    @Override public String id() { return "cosmetic_armor"; }

    @Override public CompoundTag describe(ServerPlayer p) { return new CompoundTag(); }

    @Override
    public void addSlots(NexusMenu menu, Player p, CompoundTag desc) {
        Container c = (Container) (p.level().isClientSide ? CosArmorAPI.getCAStacksClient(p.getUUID()) : CosArmorAPI.getCAStacks(p.getUUID()));
        List<Slot> l = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            EquipmentSlot es = NexusMenu.ARMOR_SLOTS[i];
            ResourceLocation icon = ICONS[i];
            l.add(new Slot(c, 3 - i, 0, 0) {
                @Override public int getMaxStackSize() { return 1; }
                @Override public boolean mayPlace(ItemStack s) { return s.canEquip(es, p); }
                @Override public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() { return Pair.of(InventoryMenu.BLOCK_ATLAS, icon); }
            });
        }
        menu.addGroup(NexusMenu.G_COSMETIC, l);
    }
}
