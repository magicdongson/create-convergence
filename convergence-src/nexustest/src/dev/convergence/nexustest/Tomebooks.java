package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** The two tomes: mana instead of wear, real clicks on real mobs, the open book in both views, and (-part recipes, or full in the whole pack) their translations. Pictures tome_* have to be looked at.
 *  -part before measures only what a held click does, for a run without the mod `tomes`. */
final class Tomebooks {
    private static final String S = "throwback:soul_tome", W = "throwback:tidal_tome";
    private static final Map<Integer, Double> HURT = new ConcurrentHashMap<>();
    private static final Map<Integer, Integer> TIMES = new ConcurrentHashMap<>();
    private static BlockPos o;

    static void main() throws Exception {
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> { if (e.getSource().getEntity() == null) return; HURT.merge(e.getEntity().getId(), (double) e.getNewDamage(), Double::sum); TIMES.merge(e.getEntity().getId(), 1, Integer::sum); });
        if (mc.player == null) create(); close();
        String part = System.getProperty("nexustest.part", "");
        if (part.equals("recipes")) { TomeWays.main(); return; }
        srv(p -> {
            p.server.setDifficulty(Difficulty.NORMAL, true); p.setInvulnerable(true); p.serverLevel().setDayTime(6000); p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent();
            o = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, 0, -9), o.offset(9, 7, 24))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, -1, -9), o.offset(9, -1, 24))) p.serverLevel().setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            var c = p.getAttribute(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("throwback:critical_strike_chance")).orElseThrow());
            if (c != null) c.setBaseValue(0);
        });
        run(() -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.player.getInventory().selected = 0; });
        sleep(1500);
        if (part.equals("looks")) { looks(""); Seen.main(o); return; }
        if (part.equals("full")) { stream(S, 4); stream(W, 11); old(); clicks(); looks(""); TomeWays.main(); return; }
        stream(S, 4); stream(W, 4);
        if (part.equals("before")) return;
        stream(W, 11);
        old(); clicks(); shapes(); stops(); numbers(); looks("");
        if (net.neoforged.fml.ModList.get().isLoaded("punchy")) { Hands.api = Class.forName("punchy.api.PunchyApi"); log("hands with a tome: " + Hands.owner(true)); Hands.on(false); sleep(600); looks("_nopunchy"); Hands.on(true); }
        Seen.main(o);
    }

    // ---- helpers
    private static void clear() { srv(p -> { for (var e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(48))) e.discard(); p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY); }); HURT.clear(); TIMES.clear(); }
    private static int put(EntityType<? extends Mob> t, double x, double z) {
        return server(p -> {
            Mob m = t.create(p.serverLevel()); m.setNoAi(true); m.setPersistenceRequired(); m.setSilent(true);
            m.moveTo(o.getX() + .5 + x, o.getY(), o.getZ() + .5 + z, 180, 0); m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); m.setHealth(1000); m.getAttribute(Attributes.ARMOR).setBaseValue(0);
            if (m.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null) m.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
            p.serverLevel().addFreshEntity(m); return m.getId();
        });
    }
    private static MagicData magic(ServerPlayer p) { return MagicData.getPlayerMagicData(p); }
    static void hold(String id, float mana) {
        srv(p -> { p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 8); p.getInventory().selected = 0; p.setItemInHand(InteractionHand.MAIN_HAND, id.isEmpty() ? ItemStack.EMPTY : item(id, 1)); magic(p).setMana(mana); });
        run(() -> mc.player.getInventory().selected = 0);
        sleep(900); srv(p -> magic(p).setMana(mana));
    }
    static void use(boolean on) { run(() -> { KeyMapping.set(mc.options.keyUse.getKey(), on); if (on) KeyMapping.click(mc.options.keyUse.getKey()); }); }
    private static void click() { use(true); sleep(60); use(false); }
    private static double hurt(int id) { return HURT.getOrDefault(id, 0.0); }
    private static int times(int id) { return TIMES.getOrDefault(id, 0); }
    private static double mana() { return server(p -> (double) magic(p).getMana()); }

    /** A held click for four seconds. */
    static void stream(String id, double z) {
        clear(); int m = put(EntityType.HUSK, 0, z); hold(id, 100);
        double[] a = server(p -> new double[]{p.getAttributeValue(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("irons_spellbooks:max_mana")).orElseThrow()), p.level().getGameTime()});
        double before = mana(); use(true); sleep(4000); use(false); double after = mana(); long t = server(p -> p.level().getGameTime()) - (long) a[1];
        sleep(900);
        log(String.format("%s at %.0f blocks, %d ticks: %.1f damage in %d hits, %.1f a second; mana %.0f to %.0f of %.0f", id, z, t, hurt(m), times(m), hurt(m) * 20 / t, before, after, a[0]));
        check(id + " hurts at " + z + " blocks", hurt(m) > 0);
    }

    private static void old() {
        for (String id : List.of(S, W)) {
            String got = server(p -> { var s = item(id, 1); return s.getMaxDamage() + " " + s.isDamageableItem() + " " + s.has(DataComponents.DAMAGE) + " " + s.getMaxStackSize() + " " + s.isEnchantable(); });
            check(id + " cannot wear out, stays single, can be enchanted: " + got, got.equals("0 false false 1 true"));
            check(id + ": Thrift fits, Unbreaking and Mending do not", server(p -> { var r = p.registryAccess().registryOrThrow(Registries.ENCHANTMENT); var s = item(id, 1);
                java.util.function.Predicate<String> fits = n -> r.get(ResourceLocation.parse(n)).canEnchant(s);
                return fits.test("throwback:thrift") && !fits.test("minecraft:unbreaking") && !fits.test("minecraft:mending"); }));
            srv(p -> { var r = p.registryAccess().registryOrThrow(Registries.ENCHANTMENT); var s = item(id, 1); s.set(DataComponents.DAMAGE, 1500);
                s.enchant(r.getHolderOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("minecraft:unbreaking"))), 3);
                s.enchant(r.getHolderOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("throwback:thrift"))), 2);
                p.getInventory().clearContent(); p.getInventory().setItem(3, s); });
            sleep(1500);
            String now = server(p -> { var s = p.getInventory().getItem(3); var books = p.getInventory().items.stream().filter(x -> x.is(Items.ENCHANTED_BOOK)).toList();
                return s.has(DataComponents.DAMAGE) + " " + s.getEnchantments().size() + " " + books.size() + " " + (books.isEmpty() ? 0 : books.get(0).get(DataComponents.STORED_ENCHANTMENTS).size()) + " " + s.isBarVisible(); });
            check("an old " + id + " is whole, keeps Thrift, gives Unbreaking back as a book: " + now, now.equals("false 1 1 1 false"));
        }
        srv(p -> p.getInventory().clearContent());
    }

    private static void clicks() {
        for (String id : List.of(S, W)) {
            clear(); int m = put(EntityType.HUSK, 0, 4); hold(id, 100); click(); sleep(1500);
            double one = id == S ? 3 : 4;
            check(id + ": one click is one shot, " + hurt(m) + " in " + times(m), times(m) == 1 && Math.abs(hurt(m) - one) < 0.01);
            for (int i = 0; i < 6; i++) { click(); sleep(170); } sleep(1500);
            check(id + ": six quick clicks, " + times(m) + " hits in all", times(m) >= 3 && times(m) <= 9);
            clear(); int n = put(EntityType.HUSK, 0, 4); hold(id, 1); click(); sleep(900);
            check(id + ": nothing without mana", times(n) == 0 && !client(() -> Seen.open()));
            clear(); int q = put(EntityType.HUSK, 0, 4); hold("minecraft:stick", 100); srv(p -> p.setItemInHand(InteractionHand.OFF_HAND, item(id, 1))); sleep(500); click(); sleep(1200);
            check(id + " works in the other hand: " + hurt(q), Math.abs(hurt(q) - one) < 0.01);
        }
    }

    private static void shapes() {
        clear(); int[] row = {put(EntityType.HUSK, 0, 3), put(EntityType.HUSK, -.9, 3.6), put(EntityType.HUSK, .9, 3.6), put(EntityType.HUSK, 0, 5.5)}; int far = put(EntityType.HUSK, 0, 9), back = put(EntityType.HUSK, 0, -3);
        hold(S, 100); click(); sleep(1200);
        check(String.format("soul fire: %.1f, %.1f, %.1f, %.1f; at 9 blocks %.1f, behind %.1f", hurt(row[0]), hurt(row[1]), hurt(row[2]), hurt(row[3]), hurt(far), hurt(back)),
            hurt(row[0]) == 3 && row.length - java.util.Arrays.stream(row).filter(i -> hurt(i) == 0).count() == 3 && hurt(far) == 0 && hurt(back) == 0);
        check("it burns", server(p -> p.level().getEntity(row[0]).isOnFire()));
        clear(); int a = put(EntityType.HUSK, 0, 5), b = put(EntityType.HUSK, 0, 8); srv(p -> p.level().getEntity(a).igniteForSeconds(30)); hold(W, 100); click(); sleep(1000);
        check("the jet hits the first only: " + hurt(a) + ", " + hurt(b) + ", and puts it out", times(a) >= 1 && hurt(b) == 0 && !server(p -> p.level().getEntity(a).isOnFire()));
        clear(); int z = put(EntityType.BLAZE, 0, 5); hold(W, 100); click(); sleep(1000); check("a blaze takes half more: " + hurt(z), Math.abs(hurt(z) - 6) < 0.01);
        clear(); int l = put(EntityType.HUSK, 0, 5); srv(p -> ((LivingEntity) p.level().getEntity(l)).getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0)); srv(p -> ((Mob) p.level().getEntity(l)).setNoAi(false)); hold(W, 100);
        srv(p -> p.level().getEntity(l).moveTo(o.getX() + .5, o.getY(), o.getZ() + 5.5)); double z0 = server(p -> p.level().getEntity(l).getZ()); click(); sleep(500);
        log("pushed by " + (server(p -> p.level().getEntity(l).getZ()) - z0));
        for (String id : List.of(S, W)) {
            clear(); int w = put(EntityType.HUSK, 0, 5); srv(p -> { for (int x = -4; x <= 4; x++) for (int y = 0; y < 5; y++) p.serverLevel().setBlock(o.offset(x, y, 3), Blocks.STONE.defaultBlockState(), 3); });
            hold(id, 100); click(); sleep(1000); check(id + " stops at a wall", hurt(w) == 0);
            srv(p -> { for (int x = -4; x <= 4; x++) for (int y = 0; y < 5; y++) p.serverLevel().setBlock(o.offset(x, y, 3), Blocks.AIR.defaultBlockState(), 3); });
        }
        clear(); srv(p -> p.serverLevel().setBlock(o.offset(0, 0, 4), Blocks.NETHERRACK.defaultBlockState(), 3)); srv(p -> p.serverLevel().setBlock(o.offset(0, 1, 4), Blocks.FIRE.defaultBlockState(), 3)); hold(W, 100);
        srv(p -> p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY() + 1, o.getZ() + .5, 0, 22)); srv(p -> p.serverLevel().setBlock(o, Blocks.STONE.defaultBlockState(), 3)); sleep(400); click(); sleep(900);
        check("the jet puts a fire out: " + server(p -> p.level().getBlockState(o.offset(0, 1, 4)).toString()), server(p -> p.level().getBlockState(o.offset(0, 1, 4)).isAir()));
        srv(p -> { p.serverLevel().setBlock(o.offset(0, 0, 4), Blocks.AIR.defaultBlockState(), 3); p.serverLevel().setBlock(o, Blocks.AIR.defaultBlockState(), 3); });
        clear(); int dog = server(p -> { var d = EntityType.WOLF.create(p.serverLevel()); d.setNoAi(true); d.moveTo(o.getX() + .5, o.getY(), o.getZ() + 3.5, 0, 0); d.tame(p); p.serverLevel().addFreshEntity(d); return d.getId(); });
        for (String id : List.of(S, W)) { hold(id, 100); click(); sleep(900); }
        check("the own dog is spared", hurt(dog) == 0);
    }

    /** Whatever comes between, the book is gone and nothing shoots any more. */
    private static void stops() {
        for (String id : List.of(S, W)) {
            clear(); int m = put(EntityType.HUSK, 0, 4); hold(id, 100); use(true); sleep(900);
            boolean open = client(Seen::open); run(() -> mc.player.getInventory().selected = 5); sleep(200); int n = times(m); sleep(900); use(false);
            check(id + ": another slot closes it (open " + open + ", hits " + n + " and " + times(m) + ")", open && !client(Seen::open) && times(m) - n <= 0);
            run(() -> mc.player.getInventory().selected = 0); sleep(700); use(true); sleep(700); use(false); sleep(1300);
            check(id + ": and it opens again, then closes by itself", times(m) > n && !client(Seen::open));
            use(true); sleep(500); srv(p -> { p.drop(p.getMainHandItem(), false); p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); }); sleep(300); n = times(m); sleep(700); use(false);
            check(id + ": dropped while open", !client(Seen::open) && times(m) == n);
            hold(id, 100); use(true); sleep(500); run(() -> KeyMapping.click(mc.options.keyInventory.getKey())); sleep(1300); use(false);
            check(id + ": the inventory closes it", !client(Seen::open)); close();
            hold(id, 100); use(true); sleep(500); run(() -> KeyMapping.click(mc.options.keyAttack.getKey())); sleep(200); pic(id.substring(10) + "_with_blow"); use(false); sleep(900);
            hold(id, 100); use(true); sleep(500);
            srv(p -> { p.server.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY).set(true, p.server); p.setInvulnerable(false); p.kill(); }); sleep(500); use(false);
            run(() -> mc.player.respawn()); boolean back = until(() -> mc.player != null && mc.player.isAlive(), 8000); run(() -> mc.setScreen(null)); sleep(400);
            check(id + ": death closes it", back && !client(Seen::open)); srv(p -> p.setInvulnerable(true));
        }
    }

    private static void numbers() {
        for (String id : List.of(S, W)) {
            double one = id == S ? 3 : 4, cost = id == S ? 3 : 5; clear(); int m = put(EntityType.HUSK, 0, 4); hold(id, 60);
            double[] d = server(p -> { double a = magic(p).getMana(); return new double[]{a}; }); click(); sleep(320); double left = mana();
            check(String.format("%s: a shot takes %.1f mana (%.0f, some comes back meanwhile)", id, d[0] - left, cost), d[0] - left <= cost + 0.01 && d[0] - left >= cost - 4);
            srv(p -> p.getAttribute(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("irons_spellbooks:spell_power")).orElseThrow()).setBaseValue(2)); sleep(900); HURT.clear(); TIMES.clear(); click(); sleep(1100);
            check(id + " grows with spell power: " + hurt(m), Math.abs(hurt(m) - 2 * one) < 0.01);
            srv(p -> p.getAttribute(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("irons_spellbooks:spell_power")).orElseThrow()).setBaseValue(1));
            log("tooltip " + client(() -> String.join(" | ", item(id, 1).getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player, net.minecraft.world.item.TooltipFlag.NORMAL).stream().map(x -> x.getString()).toList())));
        }
        srv(p -> p.setGameMode(GameType.CREATIVE)); hold(S, 50); use(true); sleep(1500); double left = mana(); use(false); sleep(800); check("free in creative: " + left, left >= 50); srv(p -> { p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true); });
    }

    static void pic(String n) { run(() -> { mc.getToasts().clear(); mc.gui.getChat().clearMessages(false); Screenshot.grab(mc.gameDirectory, "tome_" + n + ".png", mc.getMainRenderTarget(), c -> {}); }); }
    static void looks(String more) {
        for (String id : List.of(S, W)) for (CameraType view : List.of(CameraType.FIRST_PERSON, CameraType.THIRD_PERSON_BACK, CameraType.THIRD_PERSON_FRONT)) {
            clear(); put(EntityType.HUSK, 0, id == S ? 4.5 : 7); run(() -> mc.options.setCameraType(view)); hold(id, 100); sleep(500);
            String n = id.substring(10) + "_" + view.ordinal() + more; pic(n + "_a_held");
            use(true); sleep(90); pic(n + "_b_rising"); sleep(90); pic(n + "_c_opening"); sleep(700); pic(n + "_d_open"); sleep(130); pic(n + "_e_open");
            use(false); sleep(620); pic(n + "_f_closing"); sleep(100); pic(n + "_g_closing"); sleep(100); pic(n + "_h_closing"); sleep(700); pic(n + "_i_after");
        }
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        clear(); hold("", 100); srv(p -> p.setItemInHand(InteractionHand.OFF_HAND, item(S, 1))); sleep(900); pic("offhand" + more + "_held"); use(true); sleep(900); pic("offhand" + more + "_open"); use(false); sleep(900);
    }

    /** What needs the mod itself. */
    static final class Seen {
        static boolean open() { return dev.convergence.tomes.client.Books.of(mc.player) != null; }

        /** Another player, as this game is told by the server. */
        static void main(BlockPos o) {
            clear(); hold("minecraft:stick", 100); int id = -77002;
            for (var k : dev.convergence.tomes.Kind.values()) {
                run(() -> {
                    var r = new net.minecraft.client.player.RemotePlayer(mc.level, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes(new byte[]{1, 3}), "Onlooker"));
                    r.setId(id); r.moveTo(o.getX() + 1.2, o.getY(), o.getZ() + 3.2, 100, 0); r.yHeadRot = r.yHeadRotO = r.yBodyRot = r.yBodyRotO = 100; r.setItemInHand(InteractionHand.MAIN_HAND, item(k == dev.convergence.tomes.Kind.SOUL ? S : W, 1)); mc.level.addEntity(r);
                });
                sleep(500); pic("other_" + k + "_a");
                send(new dev.convergence.tomes.CastPayload(id, k, false, dev.convergence.tomes.CastPayload.OPEN, net.minecraft.world.phys.Vec3.ZERO)); sleep(350); pic("other_" + k + "_b");
                for (int i = 0; i < 4; i++) { send(new dev.convergence.tomes.CastPayload(id, k, false, dev.convergence.tomes.CastPayload.SHOT, new net.minecraft.world.phys.Vec3(o.getX() - 4, o.getY() + 1.4, o.getZ() + 2.2))); sleep(200); }
                pic("other_" + k + "_c");
                check("another player's book is open", client(() -> dev.convergence.tomes.client.Books.of(mc.level.getEntity(id)) != null));
                sleep(2600); check("and closes when no news comes", client(() -> dev.convergence.tomes.client.Books.of(mc.level.getEntity(id)) == null));
                run(() -> mc.level.removeEntity(id, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED));
            }
        }
        private static void send(dev.convergence.tomes.CastPayload c) {
            run(() -> { var b = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), mc.level.registryAccess()); dev.convergence.tomes.CastPayload.CODEC.encode(b, c); dev.convergence.tomes.Tomes.onClientCast.accept(dev.convergence.tomes.CastPayload.CODEC.decode(b)); });
        }
    }
}
