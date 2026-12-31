package dev.convergence.beararmor;

import com.crispytwig.naturalist.world.entity.animal.bear.Bear;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The game itself keeps, saves, shows to other players and drops what an animal wears on its body, as with horses and wolves. Here is only who may put it on, how it wears out and how it comes off. */
@Mod(BearArmor.ID)
public final class BearArmor {
    public static final String ID = "beararmor";
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    // a horse wears 3, 5, 7 (steel 9 with Alloyed), 11 by its maker's numbers; a bear fights in the first row, so its armor wears out
    public static final DeferredItem<BearArmorItem> HIDE = ITEMS.register("hide_bear_armor", () -> new BearArmorItem("hide", p(160), 4, 0, 0, SoundEvents.ARMOR_EQUIP_LEATHER, "beararmor:repairs_hide"));
    public static final DeferredItem<BearArmorItem> IRON = ITEMS.register("iron_bear_armor", () -> new BearArmorItem("iron", p(320), 7, 0, 0, SoundEvents.ARMOR_EQUIP_IRON, "c:plates/iron"));
    public static final DeferredItem<BearArmorItem> STEEL = ITEMS.register("steel_bear_armor", () -> new BearArmorItem("steel", p(560), 10, 1, 0, SoundEvents.ARMOR_EQUIP_IRON, "c:plates/steel"));
    public static final DeferredItem<BearArmorItem> NETHERITE = ITEMS.register("netherite_bear_armor", () -> new BearArmorItem("netherite", p(900).fireResistant(), 13, 3, 0.1F, SoundEvents.ARMOR_EQUIP_NETHERITE, "c:ingots/netherite"));

    private static Item.Properties p(int uses) { return new Item.Properties().stacksTo(1).durability(uses); }

    public BearArmor(IEventBus bus) {
        ITEMS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> { if (e.getTabKey().location().getPath().equals("combat")) for (var i : ITEMS.getEntries()) e.accept(i.get()); });
        NeoForge.EVENT_BUS.register(BearArmor.class);
        if (FMLEnvironment.dist.isClient()) dev.convergence.beararmor.client.BearClient.init(bus);
    }

    /** Before the bear's own answers, or shears would take the fur from under the armor. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    static void click(PlayerInteractEvent.EntityInteract e) {
        if (!(e.getTarget() instanceof Bear bear) || !bear.isAlive()) return;
        Player p = e.getEntity();
        ItemStack held = e.getItemStack(), worn = bear.getItemBySlot(EquipmentSlot.BODY);
        boolean mine = bear.isTame() && bear.isOwnedBy(p), done = false;
        if (held.getItem() instanceof BearArmorItem armor) {
            if (!mine || bear.isBaby()) { if (!p.level().isClientSide) p.displayClientMessage(Component.translatable("beararmor.not_yours"), true); }
            else if (!p.level().isClientSide) {
                ItemStack on = held.copyWithCount(1);
                held.consume(1, p);
                bear.setBodyArmorItem(on);
                if (!worn.isEmpty()) give(p, e.getHand(), worn);
                bear.playSound(armor.sound.value(), 1, 0.9F);
            }
            done = true;
        } else if (worn.getItem() instanceof BearArmorItem armor && held.canPerformAction(ItemAbilities.SHEARS_HARVEST)) {
            if (mine && !p.level().isClientSide) {
                bear.setBodyArmorItem(ItemStack.EMPTY);
                held.hurtAndBreak(1, p, LivingEntity.getSlotForHand(e.getHand()));
                give(p, e.getHand(), worn);
                bear.playSound(SoundEvents.ARMOR_UNEQUIP_WOLF, 1, 0.8F);
            }
            done = true; // a stranger's shears do nothing to a bear in armor
        } else if (mine && worn.isDamaged() && worn.getItem() instanceof BearArmorItem armor && armor.isValidRepairItem(worn, held)) {
            if (!p.level().isClientSide) {
                held.consume(1, p);
                worn.setDamageValue(Math.max(0, worn.getDamageValue() - worn.getMaxDamage() / 4)); // what a unit gives on an anvil
                bear.playSound(SoundEvents.WOLF_ARMOR_REPAIR, 1, 0.9F);
            }
            done = true;
        }
        if (!done) return;
        e.setCancellationResult(InteractionResult.sidedSuccess(p.level().isClientSide));
        e.setCanceled(true);
    }

    private static void give(Player p, InteractionHand hand, ItemStack what) { if (p.getItemInHand(hand).isEmpty()) p.setItemInHand(hand, what); else if (!p.addItem(what)) p.drop(what, false); }

    /** As a player's: a quarter of the blow, at least one, and nothing for what goes past armor. */
    @SubscribeEvent
    static void struck(LivingDamageEvent.Post e) {
        if (!(e.getEntity() instanceof Bear bear) || !(bear.level() instanceof ServerLevel) || e.getOriginalDamage() <= 0 || e.getSource().is(DamageTypeTags.BYPASSES_ARMOR)) return;
        ItemStack worn = bear.getItemBySlot(EquipmentSlot.BODY);
        if (!(worn.getItem() instanceof BearArmorItem) || !worn.canBeHurtBy(e.getSource())) return;
        worn.hurtAndBreak(Math.max(1, (int) (e.getOriginalDamage() / 4)), bear, EquipmentSlot.BODY);
    }
}
