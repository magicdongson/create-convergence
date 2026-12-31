package dev.convergence.classes;

import dev.convergence.classes.mixin.LastHurtAccessor;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Claws make a foe bleed and hurt a bleeding one more. The effect is the Bleeding of Legendary Monsters, which its paladin, its halberd and our Marrowmaw and Worldbreaker give too.
 *  The numbers of each claw are in classes_gear.json. */
public final class Claws {
    /** Health a second for each strength, through armor. Wither I takes as much. */
    static final float A_SECOND = 0.5F;
    private static final ResourceKey<DamageType> TYPE = ResourceKey.create(Registries.DAMAGE_TYPE, Classes.id("bleeding"));

    private record Claw(double chance, int ticks, int strength, double bonus) {}
    private static Map<Item, Claw> claws;
    private static Optional<Holder.Reference<MobEffect>> bleeding;

    private Claws() {}

    private static Claw of(ItemStack s) {
        if (claws == null) {
            var all = new IdentityHashMap<Item, Claw>();
            for (var c : Classes.json("classes_gear.json").getAsJsonObject("claws").entrySet()) {
                var n = c.getValue().getAsJsonObject();
                BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(c.getKey())).ifPresent(i -> all.put(i, new Claw(n.get("chance").getAsDouble(), n.get("ticks").getAsInt(), n.get("strength").getAsInt(), n.get("bonus").getAsDouble())));
            }
            claws = all;
        }
        return claws.get(s.getItem());
    }

    private static Holder<MobEffect> bleeding() {
        if (bleeding == null) bleeding = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("legendary_monsters", "bleeding"));
        return bleeding.orElse(null);
    }

    /** The claw that struck this blow, by a player's own hand. Not its hooks and tentacles, not thorns, not the bleeding itself. */
    private static Claw struck(DamageSource s) {
        return s.is(DamageTypes.PLAYER_ATTACK) && s.getEntity() instanceof Player p && s.getDirectEntity() == p ? of(p.getWeaponItem()) : null;
    }

    /** What this blow is multiplied with. Asked once for each blow, before it hurts, so the wound it makes itself does not count. */
    static double bonus(DamageSource s, LivingEntity hit) {
        Claw c = struck(s);
        return c != null && bleeding() != null && hit.hasEffect(bleeding()) ? 1 + c.bonus : 1;
    }

    @SubscribeEvent
    static void dealt(LivingDamageEvent.Post e) {
        LivingEntity hit = e.getEntity();
        if (hit.level().isClientSide || e.getNewDamage() <= 0 || !hit.isAlive()) return;
        Claw c = struck(e.getSource());
        if (c == null || bleeding() == null) return;
        Player p = (Player) e.getSource().getEntity();
        // a hasty blow does less and wounds less often: clicking faster gains nothing
        double full = Math.min(1, e.getOriginalDamage() / Math.max(1, p.getAttributeValue(Attributes.ATTACK_DAMAGE)));
        if (p.getRandom().nextDouble() >= c.chance * full) return;
        var now = hit.getEffect(bleeding());
        // one stronger with each wound up to the claw's own limit; a weaker claw does not prolong a stronger wound
        int next = now == null ? 0 : Math.min(now.getAmplifier() + 1, c.strength - 1);
        hit.addEffect(new MobEffectInstance(bleeding(), c.ticks, next), p);
    }

    /** At every tick of the effect. The creature's own clock counts, so that a new wound does not bring an extra drop. */
    public static void bleed(LivingEntity e, int amplifier) {
        if (e.level().isClientSide || e.tickCount % 20 != 0) return;
        var type = e.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(TYPE);
        if (type.isEmpty()) return;
        // a drop of blood neither waits for the last blow nor takes anything off the next
        var last = (LastHurtAccessor) e;
        int time = e.invulnerableTime;
        float hurt = last.classes$lastHurt();
        e.invulnerableTime = 0;
        e.hurt(new DamageSource(type.get()), A_SECOND * (amplifier + 1));
        e.invulnerableTime = time;
        last.classes$lastHurt(hurt);
    }

    @SubscribeEvent
    static void tooltip(ItemTooltipEvent e) {
        Claw c = of(e.getItemStack());
        if (c == null || bleeding() == null) return;
        var name = bleeding().value().getDisplayName().copy();
        if (c.strength > 1) name.append(" ").append(Component.translatable("enchantment.level." + c.strength));
        e.getToolTip().add(Component.translatable("tooltip.classes.claws.chance", Math.round(c.chance * 100), c.ticks / 20, name).withStyle(ChatFormatting.RED));
        e.getToolTip().add(Component.translatable("tooltip.classes.claws.bonus", Math.round(c.bonus * 100)).withStyle(ChatFormatting.RED));
    }
}
