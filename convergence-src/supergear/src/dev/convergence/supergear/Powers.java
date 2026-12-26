package dev.convergence.supergear;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem.Type;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** What the armor does beyond its attributes: flight, night vision and breathing from single pieces, and the full set. */
final class Powers {
    /** Damage the full set stops altogether, next to fire, falls, drowning and cold. */
    private static final TagKey<DamageType> IMMUNE = TagKey.create(Registries.DAMAGE_TYPE, SuperGear.id("set_is_immune_to"));
    private static final TagKey<DamageType> MAGIC = TagKey.create(Registries.DAMAGE_TYPE, SuperGear.id("magic"));
    /** Harmful effects that are the price of another item's power, not an attack. */
    private static final TagKey<MobEffect> LET_THROUGH = TagKey.create(Registries.MOB_EFFECT, SuperGear.id("set_lets_through"));
    private static final int SAFE_TICKS = 60, NIGHT_VISION_TICKS = 400;
    private static final double WAVE = 8;

    /** What the armor remembers about its wearer. The cooldown, the health and whether they were flying are saved with the player. */
    static final class State {
        static final Codec<State> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("ready").forGetter(s -> s.ready),
                Codec.FLOAT.fieldOf("health").forGetter(s -> s.health), Codec.BOOL.optionalFieldOf("flying", false).forGetter(s -> s.flying),
                Codec.STRING.listOf().optionalFieldOf("switched", List.of()).forGetter(s -> List.copyOf(s.switched))).apply(i, State::new));
        /** Game times: when the second life is ready, until when nothing hurts, when healing and the good effects go on, when the current second of damage began. */
        long ready, safe, heal, second;
        float taken, health, restore;
        boolean worn, flying;
        /** Good effects that are not as the config has them at first. */
        Set<String> switched = Set.of();

        State() {}
        State(long ready, float health, boolean flying, List<String> switched) { this.ready = ready; this.health = health; this.flying = flying; this.switched = Set.copyOf(switched); }
    }

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SuperGear.ID);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<State>> STATE = ATTACHMENTS.register("state", () -> AttachmentType.builder(State::new).serialize(State.CODEC).copyOnDeath().build());

    private record Bonus(Holder<Attribute> attribute, AttributeModifier modifier) {
        /** Not saved with the player, so nothing can stay behind. */
        void set(Player p, boolean on) {
            var a = p.getAttribute(attribute);
            if (a == null || a.hasModifier(modifier.id()) == on) return;
            if (on) a.addTransientModifier(modifier); else a.removeModifier(modifier.id());
        }
    }
    private static Bonus flight;
    private static final List<Bonus> SET = new ArrayList<>();

    /** Attributes of other mods are looked up when the first player wears a piece. */
    private static void bonuses() {
        if (flight != null) return;
        var id = SuperGear.id("set");
        SET.add(new Bonus(Attributes.BURNING_TIME, new AttributeModifier(id, -1, Operation.ADD_MULTIPLIED_TOTAL)));
        SET.add(new Bonus(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, new AttributeModifier(id, 1, Operation.ADD_VALUE)));
        BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("legendarysurvivaloverhaul:thermal_resistance"))
                .ifPresent(h -> SET.add(new Bonus(h, new AttributeModifier(id, 100, Operation.ADD_VALUE))));
        flight = new Bonus(NeoForgeMod.CREATIVE_FLIGHT, new AttributeModifier(SuperGear.id("flight"), 1, Operation.ADD_VALUE));
    }

    static void register(IEventBus mod) {
        ATTACHMENTS.register(mod);
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(Powers::tick);
        bus.addListener(Powers::login);
        bus.addListener(Powers::respawn);
        bus.addListener(Powers::breathe);
        bus.addListener(EventPriority.HIGHEST, Powers::disarm);
        bus.addListener(EventPriority.LOWEST, Powers::invulnerable);
        // first, so that mods which wound limbs or fill meters by damage see the small number; last, so that nobody raises it again
        bus.addListener(EventPriority.HIGHEST, Powers::reduce);
        bus.addListener(EventPriority.LOWEST, Powers::cap);
        bus.addListener(EventPriority.HIGHEST, Powers::death);
        bus.addListener(EventPriority.LOWEST, Powers::effect);
        bus.addListener(Powers::tooltip);
    }

    static boolean full(Entity e) { return e instanceof Player p && ConvergenceArmor.count(p) == 4 && Config.get(Config.SET); }

    /** Death that has to work: /kill, the void far below the world, and players in creative mode. Some mods use the void's damage up here for their own attacks. */
    private static boolean absolute(Entity e, DamageSource s) {
        return s.is(DamageTypes.GENERIC_KILL) || s.isCreativePlayer() || s.is(DamageTypes.FELL_OUT_OF_WORLD) && e.getY() < e.level().getMinBuildHeight() - 60;
    }

    /** Another player in the full set: between two of them only the armor itself counts. */
    private static boolean rival(Entity e, DamageSource s) { return s.getEntity() != e && full(s.getEntity()); }

    // ------------------------------------------------------------------ every tick
    private static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        State st = p.getExistingDataOrNull(STATE);
        PacketDistributor.sendToPlayer(p, new Net.Switched(st == null ? List.of() : List.copyOf(st.switched)));
        if (st == null) return;
        // the game cuts health down to 10 hearts before the armor counts again
        st.restore = st.health;
        boolean flew = st.flying;
        update(p, st);
        // the game ends survival players' flight at login: someone who left in the air would fall, over the void to their death
        if (flew && p.mayFly()) {
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
        }
        showCooldown(p, st);
    }

    /** After a death, and on the way back from the End, the player is a new entity: no item cooldowns, and health cut to 10 hearts again. */
    private static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        State st = p.getExistingDataOrNull(STATE);
        if (st == null) return;
        if (e.isEndConquered()) st.restore = st.health;
        showCooldown(p, st);
    }

    private static void showCooldown(ServerPlayer p, State st) {
        long left = st.ready - p.level().getGameTime();
        if (left > 0) p.getCooldowns().addCooldown(SuperGear.CHESTPLATE.get(), (int) left);
    }

    private static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        State st = p.getExistingDataOrNull(STATE);
        boolean any = ConvergenceArmor.count(p) > 0;
        if (any || st != null && st.worn) update(p, st == null ? p.getData(STATE) : st);
        else if (st != null && p.tickCount % 20 == 0) Buffs.stop(p);
    }

    private static void update(ServerPlayer p, State st) {
        bonuses();
        boolean full = full(p), alive = p.isAlive();
        long now = p.level().getGameTime();
        flight.set(p, ConvergenceArmor.worn(p, Type.CHESTPLATE) && Config.get(Config.FLIGHT));
        for (Bonus b : SET) b.set(p, full);
        Buffs.update(p, full && alive && now >= st.heal && Config.get(Config.BUFFS), st.switched);
        nightVision(p, alive && ConvergenceArmor.worn(p, Type.HELMET) && Config.get(Config.NIGHT_VISION) && !(p.hasEffect(Buffs.ALL) && st.switched.contains("minecraft:night_vision")));
        st.worn = ConvergenceArmor.count(p) > 0;
        st.flying = p.getAbilities().flying && ConvergenceArmor.worn(p, Type.CHESTPLATE);
        if (st.restore > 0 && p.tickCount > 1) {
            if (alive && p.getHealth() < st.restore) p.setHealth(Math.min(st.restore, p.getMaxHealth()));
            st.restore = 0;
        }
        if (full && alive) {
            if (p.isOnFire()) p.clearFire();
            if (p.tickCount % 10 == 0 && now >= st.heal && p.getHealth() < p.getMaxHealth()) p.heal((float) (p.getMaxHealth() * Config.get(Config.REGEN) / 2));
            if (p.tickCount % 20 == 0) {
                cleanse(p);
                Thirst.stop(p);
            }
        }
        if (st.restore == 0) st.health = st.worn && alive ? p.getHealth() : 0;
    }

    /** A player switched one of the good effects. */
    static void toggle(ServerPlayer p, String id) {
        State st = p.getData(STATE);
        if (Buffs.known(id)) {
            st.switched = Buffs.flipped(st.switched, id);
            Buffs.switched(p, id, st.switched);
        }
        PacketDistributor.sendToPlayer(p, new Net.Switched(List.copyOf(st.switched)));
    }

    /** The game has no attribute for night vision, so this is a short effect without particles or icon that is renewed. A potion of the player's own stays. */
    private static void nightVision(Player p, boolean on) {
        var now = p.getEffect(MobEffects.NIGHT_VISION);
        boolean ours = now != null && now.isAmbient() && !now.isVisible() && !now.showIcon() && now.endsWithin(NIGHT_VISION_TICKS);
        if (on && (now == null || ours && now.endsWithin(220))) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION_TICKS, 0, true, false, false));
        else if (!on && ours) p.removeEffect(MobEffects.NIGHT_VISION);
    }

    private static boolean unwanted(Holder<MobEffect> e) { return e.value().getCategory() == MobEffectCategory.HARMFUL && !e.is(LET_THROUGH); }

    /** Effects from before the set was complete, or put on without asking. */
    private static void cleanse(Player p) {
        List<Holder<MobEffect>> bad = null;
        for (var e : p.getActiveEffects()) if (unwanted(e.getEffect())) (bad == null ? bad = new ArrayList<>() : bad).add(e.getEffect());
        if (bad != null) bad.forEach(p::removeEffect);
    }

    private static void breathe(LivingBreatheEvent e) {
        if (e.getEntity() instanceof Player p && ConvergenceArmor.worn(p, Type.HELMET)) e.setCanBreathe(true);
    }

    private static void effect(MobEffectEvent.Applicable e) {
        if (e.getEffectInstance() != null && unwanted(e.getEffectInstance().getEffect()) && full(e.getEntity())) e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    // ------------------------------------------------------------------ damage
    /** Some good effects stop every kind of damage, even /kill. They go for 5 seconds when a hit has to work, and between two full sets, where only the armor itself counts. */
    private static void disarm(EntityInvulnerabilityCheckEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !full(p) || !absolute(p, e.getSource()) && !rival(p, e.getSource())) return;
        p.getData(STATE).heal = p.level().getGameTime() + 100;
        Buffs.stop(p);
    }

    private static void invulnerable(EntityInvulnerabilityCheckEvent e) {
        DamageSource s = e.getSource();
        if (e.isInvulnerable() || !full(e.getEntity()) || absolute(e.getEntity(), s)) return;
        State st = e.getEntity().getExistingDataOrNull(STATE);
        if (st != null && e.getEntity().level().getGameTime() < st.safe || s.is(DamageTypeTags.IS_FIRE) || s.is(DamageTypeTags.IS_FALL)
                || s.is(DamageTypeTags.IS_DROWNING) || s.is(DamageTypeTags.IS_FREEZING) || s.is(IMMUNE)) e.setInvulnerable(true);
    }

    /** This runs after armor, for every kind of damage: what ignores armor, enchantments or the pause between hits comes through here too. */
    private static void reduce(LivingDamageEvent.Pre e) {
        LivingEntity p = e.getEntity();
        DamageSource s = e.getSource();
        if (!full(p) || absolute(p, s)) return;
        State st = p.getData(STATE);
        if (rival(p, s)) {
            st.heal = p.level().getGameTime() + 100; // no healing for 5 seconds, or their fight would never end
            return;
        }
        e.setNewDamage(atMost(e.getNewDamage() * (float) (Config.get(Config.TAKEN) * (s.is(MAGIC) ? 0.5 : 1)), room(p, st)));
    }

    private static void cap(LivingDamageEvent.Pre e) {
        LivingEntity p = e.getEntity();
        if (!full(p) || absolute(p, e.getSource()) || rival(p, e.getSource())) return;
        State st = p.getData(STATE);
        float n = atMost(e.getNewDamage(), room(p, st));
        st.taken += n;
        e.setNewDamage(n);
    }

    /** The most this hit can still take: the cap for one hit, and twice that for all hits of one second. */
    private static float room(LivingEntity p, State st) {
        long now = p.level().getGameTime();
        if (now - st.second >= 20 || now < st.second) {
            st.second = now;
            st.taken = 0;
        }
        float cap = (float) (p.getMaxHealth() * Config.get(Config.CAP));
        return Math.min(cap, Math.max(0, 2 * cap - st.taken));
    }

    /** Also turns damage that is not a number into the cap. */
    private static float atMost(float n, float cap) { return n <= cap ? n : cap; }

    private static void death(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !full(p) || absolute(p, e.getSource())) return;
        int wait = Config.get(Config.SECOND_LIFE);
        State st = p.getData(STATE);
        long now = p.level().getGameTime();
        if (wait < 0 || now < st.ready) return;
        e.setCanceled(true);
        st.ready = now + wait * 20L;
        st.safe = now + SAFE_TICKS;
        p.setHealth(p.getMaxHealth() / 2);
        p.clearFire();
        cleanse(p);
        if (wait > 0) p.getCooldowns().addCooldown(SuperGear.CHESTPLATE.get(), wait * 20); // shows on the item
        shockwave(p, e.getSource().getEntity());
    }

    private static void shockwave(ServerPlayer p, Entity killer) {
        ServerLevel level = p.serverLevel();
        for (LivingEntity o : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(WAVE), o -> o != p && (o == killer || o instanceof Enemy || o instanceof Mob m && m.getTarget() == p))) {
            o.knockback(2.5, p.getX() - o.getX(), p.getZ() - o.getZ());
            o.hurtMarked = true;
        }
        level.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1, 0.8F);
        level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.8F, 1.3F);
        level.sendParticles(ParticleTypes.SONIC_BOOM, p.getX(), p.getY(0.5), p.getZ(), 1, 0, 0, 0, 0);
        for (int i = 0; i < 48; i++) { // a ring that runs outwards
            double a = Math.PI * 2 * i / 48;
            level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 0.3, p.getZ(), 0, Math.cos(a), 0.02, Math.sin(a), 0.6);
        }
    }

    // ------------------------------------------------------------------ tooltip
    /** This event only comes on the client, and brings the player along: no client class needed here. */
    private static void tooltip(ItemTooltipEvent e) {
        if (!(e.getItemStack().getItem() instanceof ConvergenceArmor a)) return;
        int worn = e.getEntity() == null ? 0 : ConvergenceArmor.count(e.getEntity());
        var lines = new ArrayList<Component>();
        String piece = a.getType().getName();
        if (a.getType() != Type.CHESTPLATE || Config.get(Config.FLIGHT)) lines.add(line(piece, ChatFormatting.AQUA));
        if (a.getType() == Type.HELMET && Config.get(Config.NIGHT_VISION)) lines.add(line("night_vision", ChatFormatting.AQUA));
        if (Config.get(Config.SET)) {
            lines.add(line("set", worn == 4 ? ChatFormatting.GOLD : ChatFormatting.GRAY, worn));
            var c = worn == 4 ? ChatFormatting.YELLOW : ChatFormatting.DARK_GRAY;
            lines.add(line("cap", c, percent(Config.get(Config.CAP))));
            if (Config.get(Config.REGEN) > 0) lines.add(line("regeneration", c, percent(Config.get(Config.REGEN))));
            if (Config.get(Config.SECOND_LIFE) >= 0) lines.add(line("second_life", c, Config.get(Config.SECOND_LIFE)));
            lines.add(line("immune", c));
            lines.add(line("effects", c));
            if (Config.get(Config.BUFFS)) lines.add(line("buffs", c));
        }
        e.getToolTip().addAll(Math.min(1, e.getToolTip().size()), lines);
    }

    private static MutableComponent line(String key, ChatFormatting color, Object... with) { return Component.translatable("tooltip.supergear." + key, with).withStyle(color); }

    private static String percent(double share) { return String.valueOf(Math.round(share * 1000) / 10.0).replaceAll("\\.0$", ""); }
}
