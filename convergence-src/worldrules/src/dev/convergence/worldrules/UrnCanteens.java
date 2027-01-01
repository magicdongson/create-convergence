package dev.convergence.worldrules;

import com.leclowndu93150.thaumaturge.content.device.BlockEntityEverfullUrn;
import com.leclowndu93150.thaumaturge.content.device.BlockEverfullUrn;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import sfiomn.legendarysurvivaloverhaul.api.thirst.HydrationEnum;
import sfiomn.legendarysurvivaloverhaul.api.thirst.ThirstUtil;
import sfiomn.legendarysurvivaloverhaul.common.items.drink.CanteenItem;

/** An Everfull Urn fills a canteen to the brim with purified water. Loaded only with Thaumaturge and Legendary Survival Overhaul. */
final class UrnCanteens {
    /** What the urn takes for a glass bottle; a sip of a canteen is as much. */
    private static final int SIP = 333;

    static void register() { NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, UrnCanteens::click); }

    static boolean canteen(ItemStack s) {
        if (!(s.getItem() instanceof CanteenItem)) return false;
        var id = BuiltInRegistries.ITEM.getKey(s.getItem());
        return id.getNamespace().equals("legendarysurvivaloverhaul") && (id.getPath().equals("canteen") || id.getPath().equals("large_canteen"));
    }

    private static void click(PlayerInteractEvent.RightClickBlock e) {
        ItemStack s = e.getItemStack();
        var level = e.getLevel();
        if (!canteen(s) || e.getEntity().isSpectator() || !(level.getBlockState(e.getPos()).getBlock() instanceof BlockEverfullUrn)) return;
        // also when there is nothing to do: otherwise the click would go on to the canteen and be a drink
        e.setCanceled(true);
        int has = ThirstUtil.getCapacityTag(s), most = ((CanteenItem) s.getItem()).getMaxCapacity(s, level);
        if (has >= most && ThirstUtil.getHydrationEnumTag(s) == HydrationEnum.PURIFIED) { e.setCancellationResult(InteractionResult.CONSUME); return; }
        e.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (level.isClientSide) return;
        // only the two values change, on the stack itself: name, enchantments and all else stay
        ThirstUtil.setCapacityTag(s, Math.max(has, most));
        ThirstUtil.setHydrationEnumTag(s, HydrationEnum.PURIFIED);
        if (level.getBlockEntity(e.getPos()) instanceof BlockEntityEverfullUrn urn) {
            int water = Math.min(urn.waterAmount(), Math.max(0, most - has) * SIP);
            if (water > 0) urn.drainWater(water);
        }
        level.playSound(null, e.getPos(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
        level.gameEvent(e.getEntity(), GameEvent.FLUID_PICKUP, e.getPos());
    }

    private UrnCanteens() {}
}
