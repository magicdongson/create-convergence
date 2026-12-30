package dev.convergence.tomes.client;

import dev.convergence.tomes.CastPayload;
import dev.convergence.tomes.Kind;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Iterator;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** The open books this client knows of. Everything moves from the value it has now, so a new click while a book closes just turns it around. */
public final class Books {
    /** Ticks to rise and to come back, and how long a book stays without news: the server is gone or refused. */
    private static final float RISE = 4, FALL = 6;
    private static final int SILENT = 30;
    private static final ParticleOptions WATER = new DustParticleOptions(new Vector3f(0.4f, 0.56f, 0.68f), 0.9f), LIGHT_WATER = new DustParticleOptions(new Vector3f(0.64f, 0.77f, 0.81f), 0.6f);

    public static final class Book {
        public Kind kind; public boolean offhand;
        boolean open; int news, asked = -100;
        float lift, liftBefore, kick, kickBefore, page, pageBefore, turn;
        public float lift(float part) { float t = Mth.lerp(part, liftBefore, lift); return t * t * (3 - 2 * t); }
        /** The covers part once the book has left the hand. */
        float opened(float part) { float t = Mth.clamp((Mth.lerp(part, liftBefore, lift) - 0.3f) / 0.7f, 0, 1); return t * t * (3 - 2 * t); }
        float kick(float part) { return Mth.lerp(part, kickBefore, kick); }
        float page(float part) { return Mth.lerp(part, pageBefore, page); }
    }

    private static final Int2ObjectMap<Book> ALL = new Int2ObjectOpenHashMap<>();
    static int ticks;
    /** After a refusal the own book does not try again at once. */
    private static int waits;

    private Books() {}

    /** The book of this player that belongs in this hand, or null. */
    public static Book of(Entity e, boolean offhand) { Book b = e == null ? null : ALL.get(e.getId()); return b != null && b.offhand == offhand ? b : null; }
    public static Book of(Entity e) { return e == null ? null : ALL.get(e.getId()); }
    static boolean left(Player p, boolean offhand) { return (p.getMainArm() == HumanoidArm.LEFT) != offhand; }

    private static Book get(int player, Kind k, boolean off) {
        Book b = ALL.get(player);
        if (b == null || b.kind != k || b.offhand != off) { b = new Book(); b.kind = k; b.offhand = off; ALL.put(player, b); }
        return b;
    }

    /** The own book does not wait for the server. */
    static void asked(ItemStack s, InteractionHand hand) {
        var p = Minecraft.getInstance().player; Kind k = Kind.of(s);
        if (p == null || k == null || ticks < waits || p.isSpectator() || !p.getAbilities().instabuild && io.redspace.ironsspellbooks.player.ClientMagicData.getPlayerMana() < k.mana * 0.5) return;
        Book b = get(p.getId(), k, hand == InteractionHand.OFF_HAND);
        b.open = true; b.news = b.asked = ticks;
    }

    static void told(CastPayload c) {
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getEntity(c.player()) instanceof Player p)) return;
        if (c.what() == CastPayload.REFUSED && p == Minecraft.getInstance().player) waits = ticks + 10;
        if (c.what() >= CastPayload.CLOSE) {
            Book b = of(p, c.offhand());
            if (b != null && (c.what() == CastPayload.REFUSED || ticks - b.asked > 3)) b.open = false;
            return;
        }
        Book b = get(c.player(), c.kind(), c.offhand());
        b.open = true; b.news = ticks;
        if (c.what() == CastPayload.SHOT) { b.kick = 1; b.turn += c.kind() == Kind.SOUL ? 0.5f : 1; shot(p, c.kind(), c.end()); }
    }

    static void tick() {
        var mc = Minecraft.getInstance();
        if (mc.level == null) { ALL.clear(); return; }
        if (mc.isPaused()) return;
        ticks++;
        for (Iterator<Int2ObjectMap.Entry<Book>> it = ALL.int2ObjectEntrySet().iterator(); it.hasNext(); ) {
            var en = it.next(); Book b = en.getValue();
            // another item in that hand, dead or out of sight: no book in the air
            if (!(mc.level.getEntity(en.getIntKey()) instanceof Player p) || !p.isAlive() || !b.kind.is(p.getItemInHand(b.offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND))) { it.remove(); continue; }
            if (ticks - b.news > SILENT) b.open = false;
            b.liftBefore = b.lift; b.kickBefore = b.kick; b.pageBefore = b.page;
            b.lift = Mth.clamp(b.lift + (b.open ? 1 / RISE : -1 / FALL), 0, 1);
            b.kick *= 0.55f;
            b.page += (b.turn - b.page) * 0.35f + (b.lift > 0.5f ? 0.02f : 0);
            if (!b.open && b.lift <= 0 && b.liftBefore <= 0) { it.remove(); continue; }
            if (b.open && b.lift > 0.5f) idle(p, b.kind);
        }
    }

    /** Between shots: letters and sparks rise from the pages. */
    private static void idle(Player p, Kind k) {
        RandomSource r = p.getRandom();
        if (p.isInvisible() && p != Minecraft.getInstance().player) return;
        Vec3 at = Kind.mouth(p.getEyePosition(), p.getLookAngle());
        double x = at.x + r.nextGaussian() * 0.12, z = at.z + r.nextGaussian() * 0.12;
        if (r.nextInt(3) == 0) p.level().addParticle(ParticleTypes.ENCHANT, x, at.y + 0.5, z, r.nextGaussian() * 0.15, -0.4, r.nextGaussian() * 0.15);
        if (r.nextInt(3) == 0) p.level().addParticle(k == Kind.SOUL ? ParticleTypes.SOUL_FIRE_FLAME : LIGHT_WATER, x, at.y + 0.08, z, 0, 0.02, 0);
    }

    private static void shot(Player p, Kind k, Vec3 end) {
        RandomSource r = p.getRandom(); var level = p.level();
        Vec3 from = Kind.mouth(p.getEyePosition(), p.getLookAngle()), way = end.subtract(from);
        double length = way.length();
        if (length < 0.2) return;
        Vec3 dir = way.scale(1 / length);
        if (k == Kind.SOUL) {
            for (int i = 0; i < 11; i++) { // a cone that widens and slows down
                double t = 0.25 + r.nextDouble() * Math.max(0, length - 0.25), wide = 0.05 + t * 0.09;
                Vec3 at = from.add(dir.scale(t));
                level.addParticle(i % 6 == 5 ? ParticleTypes.SOUL : ParticleTypes.SOUL_FIRE_FLAME, at.x + r.nextGaussian() * wide, at.y + r.nextGaussian() * wide, at.z + r.nextGaussian() * wide, dir.x * 0.06, dir.y * 0.06 + 0.01, dir.z * 0.06);
            }
        } else {
            for (double t = 0.3; t < length; t += 0.3) { // a thin line
                Vec3 at = from.add(dir.scale(t));
                level.addParticle(r.nextInt(3) == 0 ? LIGHT_WATER : WATER, at.x + r.nextGaussian() * 0.03, at.y + r.nextGaussian() * 0.03, at.z + r.nextGaussian() * 0.03, 0, 0, 0);
                if (r.nextInt(4) == 0) level.addParticle(ParticleTypes.BUBBLE_POP, at.x, at.y, at.z, dir.x * 0.05, dir.y * 0.05, dir.z * 0.05);
            }
            for (int i = 0; i < 10; i++) level.addParticle(ParticleTypes.SPLASH, end.x + r.nextGaussian() * 0.15, end.y + r.nextGaussian() * 0.15, end.z + r.nextGaussian() * 0.15, -dir.x * 0.2, 0.1, -dir.z * 0.2);
        }
    }
}
