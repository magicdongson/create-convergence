package dev.convergence.combine;

import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;
import com.simibubi.create.content.equipment.goggles.GogglesItem;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import io.redspace.ironsspellbooks.network.SyncManaPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** What each combined accessory does beyond its parts. */
final class CurioPowers {
    /** When something of a player's is ready again, in game time. The Phoenix Heart keeps its time in the player's save. */
    private static final Map<UUID, Map<String, Long>> READY = new HashMap<>();
    private static final String PHOENIX = "combine_phoenix_ready";
    private static final ResourceLocation FRENZY = Combine.id("frenzy");

    static void setup(FMLCommonSetupEvent e) { e.enqueueWork(() -> GogglesItem.addIsWearingPredicate(p -> Worn.has(p, s -> s.getItem() instanceof GogglesItem))); }

    static void register(IEventBus game) {
        game.addListener(CurioPowers::equip);
        game.addListener(EventPriority.LOW, CurioPowers::incoming);
        game.addListener(CurioPowers::damaged);
        game.addListener(EventPriority.LOW, CurioPowers::death);
        game.addListener(CurioPowers::fall);
        game.addListener(EventPriority.LOWEST, CurioPowers::teleported);
        game.addListener(CurioPowers::walk);
        game.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { READY.remove(e.getEntity().getUUID()); });
    }

    /** True once, then only after this many ticks. */
    private static boolean ready(Player p, String what, int ticks) {
        var m = READY.computeIfAbsent(p.getUUID(), u -> new HashMap<>());
        long now = p.level().getGameTime();
        if (m.getOrDefault(what, Long.MIN_VALUE) > now) return false;
        m.put(what, now + ticks);
        return true;
    }

    /** Nothing stacks with what it is made of, whichever is put on second. */
    private static void equip(CurioCanEquipEvent e) {
        if (e.getEntity() != null && !Worn.clash(e.getEntity(), e.getSlotContext(), e.getStack()).isEmpty()) e.setEquipResult(TriState.FALSE);
    }

    // ------------------------------------------------------------ worn
    static void tick(SlotContext slot, ItemStack stack) {
        if (!(slot.entity() instanceof ServerPlayer p) || p.tickCount % 10 != 0) return;
        var c = ((FusedCurio) stack.getItem()).spec;
        // speed and step height: not on top of the same boots worn as armor
        boolean twice = Worn.kinds(stack).contains(p.getItemBySlot(EquipmentSlot.FEET).getItem());
        c.attributes().forEach((id, bonus) -> BuiltInRegistries.ATTRIBUTE.getHolder(id).ifPresent(h -> {
            var a = p.getAttribute(h);
            if (a == null) return;
            var m = new AttributeModifier(Combine.id("worn/" + c.id()), bonus.amount(), bonus.operation().equals("add_value") ? AttributeModifier.Operation.ADD_VALUE : AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            if (twice) a.removeModifier(m.id()); else a.addOrUpdateTransientModifier(m);
        }));
        if (Worn.power(p, "phoenix")) {
            boolean cured = p.removeEffect(MobEffects.POISON) | p.removeEffect(MobEffects.WITHER);
            if (cured) p.serverLevel().sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 1, p.getZ(), 8, 0.3, 0.5, 0.3, 0.02);
        }
        var speed = p.getAttribute(Attributes.ATTACK_SPEED);
        if (speed != null && speed.hasModifier(FRENZY) && READY.getOrDefault(p.getUUID(), Map.of()).getOrDefault("frenzy_ends", 0L) < p.level().getGameTime()) speed.removeModifier(FRENZY);
    }
    static void off(LivingEntity e, FusedCurio item) {
        if (e == null || e.level().isClientSide) return;
        for (var id : item.spec.attributes().keySet()) BuiltInRegistries.ATTRIBUTE.getHolder(id).ifPresent(h -> { var a = e.getAttribute(h); if (a != null) a.removeModifier(Combine.id("worn/" + item.spec.id())); });
        var speed = e.getAttribute(Attributes.ATTACK_SPEED);
        if (speed != null) speed.removeModifier(FRENZY);
    }

    // ------------------------------------------------------------ hits taken
    private static boolean magic(LivingIncomingDamageEvent e) { var s = e.getSource(); return s instanceof SpellDamageSource || s.is(Tags.DamageTypes.IS_MAGIC) || s.is(DamageTypeTags.WITCH_RESISTANT_TO); }
    private static void incoming(LivingIncomingDamageEvent e) {
        if (e.isCanceled() || !(e.getEntity() instanceof ServerPlayer p) || e.getAmount() < 1 || !magic(e) || !Worn.power(p, "absorb") || !ready(p, "absorb", 600)) return;
        e.setCanceled(true);
        Fx.send(p.serverLevel(), Fx.BURST, 0xC08AD0, 1.6, 9, p.position().add(0, 1, 0));
        Hits.sound(p.serverLevel(), p.position(), SoundEvents.AMETHYST_BLOCK_RESONATE, 1.2F, 0.7F);
    }

    private static void damaged(LivingDamageEvent.Post e) {
        if (e.getNewDamage() <= 0) return;
        if (e.getEntity() instanceof ServerPlayer p && p.isAlive()) {
            if (e.getSource().getEntity() instanceof LivingEntity && Worn.power(p, "guard") && ready(p, "guard", 300)) {
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 0));
                Hits.sound(p.serverLevel(), p.position(), SoundEvents.SHIELD_BLOCK, 0.6F, 1.4F);
            }
            if (p.getHealth() < p.getMaxHealth() * 0.3F && Worn.power(p, "accord") && ready(p, "accord", 1200)) {
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 1));
                Fx.send(p.serverLevel(), Fx.RING, 0xD8B0F0, 2.2, 12, p.position().add(0, 1, 0));
                Hits.sound(p.serverLevel(), p.position(), SoundEvents.BEACON_ACTIVATE, 0.8F, 1.7F);
            }
        }
        if (e.getSource().getEntity() instanceof ServerPlayer p && e.getEntity() != p) {
            if (Worn.power(p, "sight") && Harm.foe(p, e.getEntity())) e.getEntity().addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0, false, false));
            if (e.getSource().getDirectEntity() == p && !e.getSource().is(Combine.DAMAGE) && Worn.power(p, "frenzy")) {
                var speed = p.getAttribute(Attributes.ATTACK_SPEED);
                if (speed != null) {
                    var old = speed.getModifier(FRENZY);
                    speed.addOrUpdateTransientModifier(new AttributeModifier(FRENZY, Math.min(0.2, (old == null ? 0 : old.amount()) + 0.04), AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
                    READY.computeIfAbsent(p.getUUID(), u -> new HashMap<>()).put("frenzy_ends", p.level().getGameTime() + 60);
                }
            }
        }
    }

    // ------------------------------------------------------------ deaths
    private static void death(LivingDeathEvent e) {
        if (e.isCanceled()) return;
        if (e.getEntity() instanceof ServerPlayer p) { if (phoenix(p, e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))) e.setCanceled(true); return; }
        if (e.getSource().getEntity() instanceof ServerPlayer p && Worn.power(p, "soulmana")) {
            MagicData m = MagicData.getPlayerMagicData(p);
            m.addMana(40);
            PacketDistributor.sendToPlayer(p, new SyncManaPacket(m));
            var ars = CapabilityRegistry.getMana(p);
            if (ars != null) ars.addMana(40);
        }
    }
    private static boolean phoenix(ServerPlayer p, boolean certain) {
        if (certain || !Worn.power(p, "phoenix")) return false;
        var saved = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        long now = p.server.overworld().getGameTime();
        if (saved.getLong(PHOENIX) > now) return false;
        saved.putLong(PHOENIX, now + Config.get(Config.PHOENIX) * 20L);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, saved);
        p.setHealth(p.getMaxHealth() * 0.5F);
        p.removeEffect(MobEffects.POISON);
        p.removeEffect(MobEffects.WITHER);
        p.clearFire();
        p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0));
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1));
        ServerLevel l = p.serverLevel();
        Vec3 c = p.position().add(0, 1, 0);
        for (LivingEntity t : Harm.near(p, c, 6)) { Harm.hurt(p, p, t, 16, "fire"); Harm.push(t, t.position().subtract(p.position()).normalize().scale(0.9).add(0, 0.35, 0)); }
        Fx.send(l, Fx.BURST, 0xE89050, 4.5, 16, c);
        Fx.send(l, Fx.RING, 0xE89050, 6, 16, p.position().add(0, 0.15, 0));
        l.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 90, 0.6, 0.9, 0.6, 0.18);
        Hits.sound(l, c, SoundEvents.TOTEM_USE, 0.9F, 0.8F);
        p.displayClientMessage(Component.translatable("combine.phoenix"), true);
        return true;
    }
    private static void fall(LivingFallEvent e) { if (e.getEntity() instanceof Player p && Worn.power(p, "stride")) e.setCanceled(true); }

    // ------------------------------------------------------------ ways
    private static void teleported(EntityTeleportEvent e) {
        if (e.isCanceled() || !(e.getEntity() instanceof ServerPlayer p) || e instanceof EntityTeleportEvent.TeleportCommand || e instanceof EntityTeleportEvent.SpreadPlayersCommand) return;
        if (!Worn.power(p, "echo") || !ready(p, "echo", 40)) return;
        Vec3 at = p.position().add(0, 1, 0);
        ServerLevel l = p.serverLevel();
        Fx.send(l, Fx.RING, 0xA070D0, 1.4, 16, at.add(0, -0.9, 0));
        l.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, 40, 0.3, 0.7, 0.3, 0.05);
        Later.in(l, 15, () -> {
            if (!p.isAlive() || p.level() != l) return;
            for (LivingEntity t : Harm.near(p, at, 4)) Harm.hurt(p, p, t, 14, "void");
            Fx.send(l, Fx.BURST, 0xA070D0, 3.6, 12, at);
            Hits.sound(l, at, SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.0F, 0.7F);
        });
    }

    /** Stands on water and lava unless the player sneaks, swims, flies or rides. Runs on both sides: the client moves, the server agrees. */
    private static void walk(PlayerTickEvent.Post e) {
        Player p = e.getEntity();
        if (p.isShiftKeyDown() || p.isSwimming() || p.isPassenger() || p.isSpectator() || p.getAbilities().flying || p.isFallFlying() || p.getDeltaMovement().y > 0) return;
        double from = Math.max(p.yo, p.getY());
        BlockPos at = BlockPos.containing(p.getX(), p.getY() - 0.05, p.getZ());
        for (int i = 0; i < 4; i++, at = at.above()) {
            var f = p.level().getFluidState(at);
            if (f.isEmpty()) return;
            if (!p.level().getFluidState(at.above()).isEmpty()) continue; // under the surface
            double top = at.getY() + f.getHeight(p.level(), at) + 0.01;
            if (from < top - 0.12 || p.getY() > top + 0.06) return;
            if (!Worn.power(p, "walker") || !p.level().noCollision(p, p.getBoundingBox().move(0, top - p.getY(), 0))) return;
            p.setPos(p.getX(), top, p.getZ());
            p.setDeltaMovement(p.getDeltaMovement().multiply(1, 0, 1));
            p.setOnGround(true);
            p.resetFallDistance();
            return;
        }
    }

    private CurioPowers() {}
}
