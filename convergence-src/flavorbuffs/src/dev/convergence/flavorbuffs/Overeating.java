package dev.convergence.flavorbuffs;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Eating with a full hunger bar. The food still gives its buffs, but the player is 10% slower and nauseous for 5 seconds per
 * drumstick of that food (2 points, a half counts as one). The bite that fills the bar is always fine, however much is left over. Eating on while still stuffed adds time, never more slowness.
 * Only food the player eats by hand counts, from the hand or from a placed dish: charms and machines that feed ask canEat too.
 */
public final class Overeating {
    /** What FoodDataMixin adds to a player's food data. */
    public interface Stomach {
        void flavorbuffs$sit(Item dish);
        int flavorbuffs$over();
        boolean flavorbuffs$ate();
        Item flavorbuffs$dish();
        void flavorbuffs$clear(boolean leave);
    }

    static final int BAR = 2, TICKS = 100;
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, FlavorBuffs.MODID);
    public static final DeferredHolder<MobEffect, MobEffect> OVEREATEN = EFFECTS.register("overeaten", () -> new MobEffect(MobEffectCategory.HARMFUL, 0x9A7B2F) {}
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, ResourceLocation.fromNamespaceAndPath(FlavorBuffs.MODID, "overeaten"), -0.10, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    /** The tick of a player's last right-click, on each side. */
    private static final Map<Player, Integer> CLICK = Collections.synchronizedMap(new WeakHashMap<>());

    static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (PlayerInteractEvent.RightClickItem e) -> click(e.getEntity(), null));
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (PlayerInteractEvent.RightClickBlock e) -> click(e.getEntity(), e.getLevel().getBlockState(e.getPos()).getBlock().asItem()));
    }

    private static void click(Player p, Item dish) {
        if (p instanceof FakePlayer) return;
        CLICK.put(p, p.tickCount);
        if (p instanceof ServerPlayer) ((Stomach) p.getFoodData()).flavorbuffs$sit(dish);
        if (dish != null && Drinks.consumable(dish)) Stacking.begin(p);  // a dish eaten where it stands
    }

    /** Player.canEat said no because the player is full. */
    public static boolean allow(Player p) {
        return FlavorBuffs.config.overeating && CLICK.getOrDefault(p, -1) == p.tickCount;
    }

    /** Once a tick, before hunger is worked out. */
    public static void tick(Player p) {
        Stomach s = (Stomach) p.getFoodData();
        if (!(p instanceof ServerPlayer sp)) return;
        int over = s.flavorbuffs$over();
        if (over > 0 && FlavorBuffs.config.overeating && !p.isCreative()) stuff(p, (over + BAR - 1) / BAR);
        if (s.flavorbuffs$ate() && s.flavorbuffs$dish() != null) FlavorBuffs.flavor(sp, new ItemStack(s.flavorbuffs$dish()));
        Stacking.end(p);
        s.flavorbuffs$clear(!p.isUsingItem());
    }

    private static void stuff(Player p, int bars) {
        MobEffectInstance now = p.getEffect(OVEREATEN);
        int ticks = bars * TICKS + (now == null ? 0 : now.getDuration());
        p.addEffect(new MobEffectInstance(OVEREATEN, ticks, 0, false, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, ticks, 0, false, false, true));
    }
}
