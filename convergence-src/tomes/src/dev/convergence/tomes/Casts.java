package dev.convergence.tomes;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.network.SyncManaPacket;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.mcreator.throwback.init.ThrowbackModAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Casting on the server. A right click only asks: the book opens, then shoots in its own rhythm for as long as the player keeps asking, then closes.
 *  A held key asks every 4 ticks. A single click gives one shot. */
public final class Casts {
    static final int OPENING = 4, ASKING = 5, LINGER = 8;
    private static final ResourceKey<Enchantment> THRIFT = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath("throwback", "thrift"));

    private static final class Cast {
        Kind kind; InteractionHand hand; long next, asked, last; boolean owed;
    }
    private static final Map<ServerPlayer, Cast> OPEN = new WeakHashMap<>();
    /** When the next shot may leave: closing and opening again is no way to shoot faster. */
    private static final Map<ServerPlayer, Long> READY = new WeakHashMap<>();

    private Casts() {}

    public static void request(ServerPlayer p, ItemStack s, InteractionHand hand) {
        Kind k = Kind.of(s);
        if (k == null || p instanceof FakePlayer || p.isSpectator() || !p.isAlive()) return;
        long now = p.level().getGameTime();
        Cast c = OPEN.get(p);
        if (c != null && (c.kind != k || c.hand != hand)) { close(p, c); c = null; }
        if (!canPay(p, s, k)) {
            if (c == null && now >= READY.getOrDefault(p, 0L)) { READY.put(p, now + 10); fizzle(p, s); } // a held key says it twice a second
            if (c == null) send(p, k, hand, CastPayload.REFUSED, Vec3.ZERO);
            return;
        }
        if (c == null) {
            c = new Cast(); c.kind = k; c.hand = hand; c.last = now;
            c.next = Math.max(now + OPENING, READY.getOrDefault(p, 0L)); c.owed = true;
            OPEN.put(p, c);
            send(p, k, hand, CastPayload.OPEN, Vec3.ZERO);
            sound(p, SoundEvents.BOOK_PAGE_TURN, 0.9f, 0.8f); sound(p, SoundEvents.ENCHANTMENT_TABLE_USE, 0.25f, k == Kind.SOUL ? 0.7f : 1.4f);
        } else if (now - c.asked > ASKING) c.owed = true; // a new click while the book is still open
        c.asked = now;
    }

    @SubscribeEvent
    static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Cast c = OPEN.get(p);
        if (c == null) return;
        ItemStack s = p.getItemInHand(c.hand);
        long now = p.level().getGameTime();
        if (!c.kind.is(s) || !p.isAlive() || p.isSpectator() || p.isSleeping()) { close(p, c); return; }
        boolean asks = c.owed || now - c.asked <= ASKING;
        if (asks && now >= c.next) {
            if (!canPay(p, s, c.kind)) { fizzle(p, s); READY.put(p, now + 10); close(p, c); send(p, c.kind, c.hand, CastPayload.REFUSED, Vec3.ZERO); return; }
            c.owed = false; c.last = now; c.next = now + ticks(p, c.kind); READY.put(p, c.next);
            pay(p, s, c.kind);
            Vec3 end = c.kind == Kind.SOUL ? burn(p, c.kind) : jet(p, c.kind);
            send(p, c.kind, c.hand, CastPayload.SHOT, end);
        } else if (!asks && now - c.last > LINGER) close(p, c);
    }

    /** A respawned player is a new object; one who left is gone from both maps with it. */
    private static void close(ServerPlayer p, Cast c) {
        OPEN.remove(p);
        send(p, c.kind, c.hand, CastPayload.CLOSE, Vec3.ZERO);
        sound(p, SoundEvents.BOOK_PUT, 0.7f, 0.9f);
    }
    private static void send(ServerPlayer p, Kind k, InteractionHand h, byte what, Vec3 end) { PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new CastPayload(p.getId(), k, h == InteractionHand.OFF_HAND, what, end)); }
    private static void sound(Entity at, SoundEvent s, float volume, float pitch) { at.level().playSound(null, at.getX(), at.getEyeY(), at.getZ(), s, SoundSource.PLAYERS, volume, pitch + (at.level().random.nextFloat() - 0.5f) * 0.1f); }
    private static void fizzle(ServerPlayer p, ItemStack s) {
        p.displayClientMessage(Component.translatable("tomes.no_mana", s.getHoverName()), true);
        sound(p, SoundEvents.FIRE_EXTINGUISH, 0.2f, 1.6f);
    }

    // ---- numbers. What accessories change comes as percent, in whichever hand the book is
    private static double percent(LivingEntity e, Holder<Attribute> attribute) {
        var a = e.getAttribute(attribute);
        if (a == null) return 1;
        double base = 1, total = 1;
        for (var m : a.getModifiers()) {
            if (m.operation() == Operation.ADD_MULTIPLIED_BASE) base += m.amount();
            else if (m.operation() == Operation.ADD_MULTIPLIED_TOTAL) total *= 1 + m.amount();
        }
        return base * total;
    }
    static int ticks(ServerPlayer p, Kind k) { return Math.max(2, (int) Math.round(k.seconds * 20 * Mth.clamp(percent(p, ThrowbackModAttributes.USE_TIME), 0.5, 2))); }
    /** Before what the mod `classes` takes off or adds for every spell. */
    private static double price(ServerPlayer p, ItemStack s, Kind k) {
        int thrift = p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(THRIFT).map(s::getEnchantmentLevel).orElse(0);
        return k.mana * (1 - 0.1 * Math.min(thrift, 5));
    }
    private static boolean canPay(ServerPlayer p, ItemStack s, Kind k) {
        return p.getAbilities().instabuild || MagicData.getPlayerMagicData(p).getMana() + 1e-3 >= price(p, s, k) * Mth.clamp(percent(p, ThrowbackModAttributes.MANA_COST), 0.5, 1.5);
    }
    private static void pay(ServerPlayer p, ItemStack s, Kind k) {
        if (p.getAbilities().instabuild) return;
        MagicData m = MagicData.getPlayerMagicData(p);
        m.setMana((float) Math.max(0, m.getMana() - price(p, s, k)));
        PacketDistributor.sendToPlayer(p, new SyncManaPacket(m));
    }

    // ---- the two shots
    private static boolean target(ServerPlayer p, Entity e) {
        Entity whole = e instanceof PartEntity<?> part ? part.getParent() : e;
        if (whole == p || whole == p.getVehicle() || !e.isAlive() || e.isSpectator() || whole instanceof ArmorStand) return false;
        if (whole instanceof Player o && !p.canHarmPlayer(o) || whole instanceof TamableAnimal t && t.isOwnedBy(p)) return false;
        return (whole instanceof LivingEntity || whole instanceof EndCrystal) && !DamageSources.isFriendlyFireBetween(whole, p);
    }
    private static boolean hurt(ServerPlayer p, Entity e, Kind k, double part) {
        LivingEntity body = e instanceof LivingEntity l ? l : e instanceof PartEntity<?> q && q.getParent() instanceof LivingEntity l ? l : null;
        double amount = k.damage * part * p.getAttributeValue(AttributeRegistry.SPELL_POWER) * p.getAttributeValue(k.power);
        if (body != null) amount *= DamageSources.getResist(body, k.school.get());
        // a stream hits more often than twice a second; afterwards other weapons find the target as they would have without it
        int shield = body == null ? 0 : body.invulnerableTime;
        boolean done = e.hurt(new DamageSource(p.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(k.type), p), (float) amount);
        if (body != null) body.invulnerableTime = shield;
        return done;
    }
    private static BlockHitResult wall(ServerPlayer p, Vec3 eye, Vec3 to) { return p.level().clip(new ClipContext(eye, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)); }

    private static Vec3 burn(ServerPlayer p, Kind k) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle(), to = eye.add(look.scale(k.range));
        List<Entity> all = new ArrayList<>(p.level().getEntities(p, new AABB(eye, to).inflate(2.5), e -> target(p, e)));
        all.removeIf(e -> {
            AABB b = e.getBoundingBox();
            Vec3 near = new Vec3(Mth.clamp(eye.x, b.minX, b.maxX), Mth.clamp(eye.y, b.minY, b.maxY), Mth.clamp(eye.z, b.minZ, b.maxZ));
            if (near.distanceTo(eye) > k.range || !p.hasLineOfSight(e)) return true;
            return b.inflate(0.25).clip(eye, to).isEmpty() && !b.contains(eye) && b.getCenter().subtract(eye).normalize().dot(look) < 0.94;
        });
        all.sort(Comparator.comparingDouble(e -> (e.getBoundingBox().inflate(0.25).clip(eye, to).isPresent() ? 0 : 100) + e.distanceTo(p)));
        int n = 0;
        var bodies = new java.util.HashSet<Entity>();
        for (Entity e : all) {
            if (!bodies.add(e instanceof PartEntity<?> q ? q.getParent() : e)) continue; // one body, one hit
            if (hurt(p, e, k, n == 0 ? 1 : 0.5) && e instanceof LivingEntity) e.igniteForSeconds(4);
            if (++n == 3) break;
        }
        sound(p, SoundEvents.FIRECHARGE_USE, 0.35f, 1.3f); sound(p, SoundEvents.SOUL_ESCAPE.value(), 0.8f, 1);
        return wall(p, eye, to).getLocation();
    }

    private static Vec3 jet(ServerPlayer p, Kind k) {
        ServerLevel level = p.serverLevel();
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        BlockHitResult wall = wall(p, eye, eye.add(look.scale(k.range)));
        Vec3 end = wall.getLocation(), stop = end;
        Entity hit = null;
        double best = eye.distanceToSqr(end);
        for (Entity e : level.getEntities(p, new AABB(eye, end).inflate(1), e -> target(p, e))) {
            AABB b = e.getBoundingBox().inflate(0.3);
            Vec3 at = b.contains(eye) ? eye : b.clip(eye, stop).orElse(null);
            if (at != null && eye.distanceToSqr(at) < best) { best = eye.distanceToSqr(at); hit = e; end = at; }
        }
        if (hit != null) {
            boolean hates = hit instanceof LivingEntity l && l.isSensitiveToWater();
            if (hurt(p, hit, k, hates ? 1.5 : 1) && hit instanceof LivingEntity l) l.knockback(0.35, -look.x, -look.z);
            hit.clearFire();
            sound(hit, SoundEvents.PLAYER_SPLASH, 0.5f, 1.2f);
        }
        for (double t = 0, far = eye.distanceTo(end); p.mayBuild() && t <= far; t += 0.2) { // every fire the jet passes
            BlockPos at = BlockPos.containing(eye.add(look.scale(t)));
            if (level.getBlockState(at).getBlock() instanceof BaseFireBlock && level.mayInteract(p, at)) { level.removeBlock(at, false); level.levelEvent(null, LevelEvent.SOUND_EXTINGUISH_FIRE, at, 0); }
        }
        sound(p, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0.3f, 1.5f);
        return end;
    }
}
