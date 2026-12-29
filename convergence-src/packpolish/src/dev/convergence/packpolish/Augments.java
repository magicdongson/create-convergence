package dev.convergence.packpolish;

import com.ashrex.augmented.common.registry.ModAugments;
import com.mrcrayfish.backpacked.BackpackHelper;
import com.mrcrayfish.backpacked.common.InventoryAugmentSnapshot;
import com.mrcrayfish.backpacked.common.ItemCollection;
import com.mrcrayfish.backpacked.common.augment.AugmentType;
import com.mrcrayfish.backpacked.common.augment.impl.FunnellingAugment;
import com.mrcrayfish.backpacked.core.ModAugmentTypes;
import com.mrcrayfish.backpacked.inventory.BackpackInventory;
import dev.convergence.alloygear.ModularHooks;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BaseTorchBlock;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * What our augments do. Two ids of Augmented Backpacks have a new effect: "crafting" (its grid is the crafting page of Nexus) fills the
 * hand again, "stealing" (an alarm against other players) drinks. The ids stay, so backpacks that hold them stay valid.
 */
public final class Augments {
    /** Funnelling as it is before anyone sets a filter: everything goes in. */
    public static FunnellingAugment all() { return All.IT; }

    /** Made on first use: its constructor reads Backpacked's config, which is not loaded yet when mods are created. */
    private static final class All { static final FunnellingAugment IT = new FunnellingAugment(ItemCollection.EMPTY, FunnellingAugment.Mode.DISALLOW); }
    /** Set while the drops of a Lootbound backpack go in: it may not need Funnelling. */
    public static final ThreadLocal<Boolean> LOOT = ThreadLocal.withInitial(() -> false);

    private static final ResourceLocation WARMTH = ResourceLocation.parse("legendarysurvivaloverhaul:thermal_resistance"), LINING = ResourceLocation.parse("packpolish:imbued_hide");
    private static final int WAY_BACK = 5 * 60 * 20;

    /** What a player held in each hand when they used it in this tick. */
    private record Used(int tick, int slot, ItemStack main, ItemStack off) {}
    private static final Map<Player, Used> USED = new WeakHashMap<>();

    static void init() {
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock e) -> used(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickItem e) -> used(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract e) -> used(e.getEntity()));
        // the last tick of eating or drinking; Finish comes when the stack is already smaller
        NeoForge.EVENT_BUS.addListener((LivingEntityUseItemEvent.Tick e) -> { if (e.getDuration() <= 1) used(e.getEntity()); });
        NeoForge.EVENT_BUS.addListener(Augments::tick);
    }

    /** The backpacks a player wears that have this augment switched on. */
    static List<BackpackInventory> packs(Player p, AugmentType<?> type) { return one(p, type); }

    private static <T extends com.mrcrayfish.backpacked.common.augment.Augment<T>> List<BackpackInventory> one(Player p, AugmentType<?> type) {
        @SuppressWarnings("unchecked") AugmentType<T> t = (AugmentType<T>) type;
        return BackpackHelper.getBackpackInventoriesWithAugment(p, t).stream().map(InventoryAugmentSnapshot.One::inventory).toList();
    }

    private static void used(LivingEntity who) {
        if (!(who instanceof ServerPlayer p)) return;
        Used u = USED.get(p);
        // two clicks may arrive in one tick: the first one knows what was in the hand
        if (u == null || u.tick != p.tickCount) USED.put(p, new Used(p.tickCount, p.getInventory().selected, p.getMainHandItem().copy(), p.getOffhandItem().copy()));
    }

    private static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
        Used u = USED.remove(p);
        if (u != null && p.isAlive() && !p.getAbilities().instabuild) {
            if (u.slot == p.getInventory().selected) refill(p, InteractionHand.MAIN_HAND, u.main);
            refill(p, InteractionHand.OFF_HAND, u.off);
        }
        if (p.tickCount % 20 != 0) return;
        warm(p);
        if (!p.isAlive()) return;
        if (PackPolish.loaded("legendarysurvivaloverhaul")) for (BackpackInventory pack : packs(p, ModAugments.STEAL_AUGMENT.get())) if (Waterskin.drink(p, pack)) break;
        wayBack(p);
    }

    /** Restock: the last one of a stack was used, so the next stack comes from the backpack. A whole stack laid on a depot is not used up. */
    private static void refill(ServerPlayer p, InteractionHand hand, ItemStack was) {
        ItemStack now = p.getItemInHand(hand);
        if (was.getCount() != 1 || was.getMaxStackSize() == 1 || !now.isEmpty()) return;
        // moved to the other hand
        if (ItemStack.isSameItemSameComponents(was, p.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND))) return;
        for (BackpackInventory pack : packs(p, ModAugments.CRAFTING_AUGMENT.get())) for (int i = 0; i < pack.getContainerSize(); i++) {
            ItemStack s = pack.getItem(i);
            if (!ItemStack.isSameItemSameComponents(s, was)) continue;
            pack.setItem(i, ItemStack.EMPTY);
            pack.setChanged();
            p.setItemInHand(hand, s);
            p.level().playSound(null, p.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 0.8F);
            return;
        }
    }

    /** Imbued Hide: a lined backpack keeps heat and cold off its wearer. */
    private static void warm(ServerPlayer p) {
        BuiltInRegistries.ATTRIBUTE.getHolder(WARMTH).map(p::getAttribute).ifPresent(a -> {
            if (packs(p, ModAugmentTypes.IMBUED_HIDE.get()).isEmpty()) a.removeModifier(LINING);
            else if (!a.hasModifier(LINING)) a.addTransientModifier(new AttributeModifier(LINING, 2, AttributeModifier.Operation.ADD_VALUE));
        });
    }

    /** Walkthrough: speed on the way back to the place of death. "died" is the mark that mod keeps on a player until they get there. */
    private static void wayBack(ServerPlayer p) {
        if (!p.getTags().contains("died") || p.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH)) > WAY_BACK) return;
        if (p.getLastDeathLocation().filter(d -> d.dimension() == p.level().dimension()).isEmpty()) return;
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 50, 1, true, false, true));
    }

    /** Reforge for what has no Mending: each orb mends one thing, a point of wear for a point of experience. */
    public static void mend(Player p, ExperienceOrb orb) {
        if (!(p.level() instanceof ServerLevel)) return;
        List<ItemStack> worn = new ArrayList<>();
        for (BackpackInventory pack : packs(p, ModAugmentTypes.REFORGE.get())) for (int i = 0; i < pack.getContainerSize(); i++) {
            ItemStack s = pack.getItem(i);
            if (s.isDamaged() && s.getCount() == 1 && s.isRepairable() && !hasMending(s) && mayMend(s)) worn.add(s);
        }
        if (worn.isEmpty()) return;
        ItemStack s = worn.get(p.getRandom().nextInt(worn.size()));
        s.setDamageValue(Math.max(0, s.getDamageValue() - orb.getValue()));
    }

    private static boolean hasMending(ItemStack s) {
        return net.minecraft.world.item.enchantment.EnchantmentHelper.has(s, net.minecraft.world.item.enchantment.EnchantmentEffectComponents.REPAIR_WITH_XP);
    }

    /** Our metal tools are repaired by a Mechanical Press and nothing else. */
    public static boolean mayMend(ItemStack s) { return !PackPolish.loaded("alloygear") || !ModularHooks.onlyPress(s); }

    /** Lightweaver: every torch that gives light, from any mod. */
    public static boolean torch(ItemStack s) {
        return s.getItem() instanceof BlockItem b && b.getBlock() instanceof BaseTorchBlock t && t.defaultBlockState().getLightEmission() > 7;
    }

    /** Uses an item from a backpack slot as if the player had used it up in the hand. */
    static void consume(ServerPlayer p, BackpackInventory pack, int slot) {
        ItemStack s = pack.getItem(slot), before = s.copy();
        ItemStack left = EventHooks.onItemUseFinish(p, before, 0, s.finishUsingItem(p.level(), p));
        pack.setItem(slot, left);
        pack.setChanged();
    }
}
