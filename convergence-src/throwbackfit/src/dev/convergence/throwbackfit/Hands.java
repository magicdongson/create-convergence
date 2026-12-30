package dev.convergence.throwbackfit;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.mcreator.throwback.init.ThrowbackModItems;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** A rare zombie or skeleton carries one of Throwback's weapons. Only new mobs, and only with an empty hand or a plain bow. */
public final class Hands {
    private static final float ZOMBIE = .01f, SANDMAN = .008f, SWORD = .002f, DROP = .25f;

    static void join(EntityJoinLevelEvent e) {
        if (e.loadedFromDisk() || e.getLevel().isClientSide()) return;
        if (e.getEntity() instanceof net.minecraft.world.entity.item.ItemEntity i) { Merged.drop(i); return; }
        if (!(e.getEntity() instanceof Mob m) || m.tickCount > 0) return;
        ItemStack held = m.getMainHandItem();
        if (m instanceof Zombie) { if (held.isEmpty() && m.getRandom().nextFloat() < ZOMBIE) give(m, ThrowbackModItems.POLISH_HANDSHAKE.get()); }
        else if (m.getType().is(EntityTypeTags.SKELETONS) && held.is(Items.BOW) && !held.isEnchanted() && !held.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) {
            float r = m.getRandom().nextFloat();
            if (r < SANDMAN) give(m, ThrowbackModItems.SANDMAN.get()); else if (r < SANDMAN + SWORD) give(m, ThrowbackModItems.ENCHANTED_SWORD.get());
        }
    }

    private static void give(Mob m, Item what) { m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(what)); m.setDropChance(EquipmentSlot.MAINHAND, DROP); }
}
