package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** The moves of glaive, katana, mace and hammer (mod weaponarts), made with the right mouse button: who is hurt, how much, what each cannot do, and that nothing else strikes meanwhile. Pictures arts_* have to be looked at. */
final class Arts {
    static final Map<Integer, Double> ASKED = new ConcurrentHashMap<>();
    static final Map<Integer, Integer> HITS = new ConcurrentHashMap<>();
    static final List<String> WHEN = new java.util.concurrent.CopyOnWriteArrayList<>();
    static BlockPos o;

    static void main() throws Exception {
        arena();
        numbers(); glaive(); katana(); mace(); hammer(); rules(); pictures();
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        clear();
    }

    static void arena() throws Exception {
        if (mc.player == null) create();
        close();
        // what was asked for before armor, so that the numbers can be compared
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent e) -> { if (!e.getEntity().level().isClientSide()) { ASKED.merge(e.getEntity().getId(), (double) e.getOriginalAmount(), Double::sum); HITS.merge(e.getEntity().getId(), 1, Integer::sum); WHEN.add(e.getEntity().level().getGameTime() % 10000 + " " + e.getSource().getMsgId() + " " + f(e.getOriginalAmount())); } });
        srv(p -> {
            p.server.setDifficulty(Difficulty.NORMAL, true); p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true);
            p.server.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
            p.serverLevel().setDayTime(6000); p.getInventory().clearContent(); o = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-12, 0, -12), o.offset(12, 7, 14))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-12, -1, -12), o.offset(12, -1, 14))) p.serverLevel().setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        });
        run(() -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.player.getInventory().selected = 0; });
        sleep(800);
    }
    static void clear() { srv(p -> { for (var e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(48))) e.discard(); }); ASKED.clear(); HITS.clear(); WHEN.clear(); }
    static void stand(String main, String off) { stand(main, off, 0); }
    /** In the middle, looking along +z, weapon ready, no cooldown left. */
    static void stand(String main, String off, float down) {
        srv(p -> {
            p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, down); p.setDeltaMovement(Vec3.ZERO);
            p.removeAllEffects(); p.getFoodData().setFoodLevel(20); p.setHealth(p.getMaxHealth());
            p.getInventory().selected = 0;
            p.setItemInHand(InteractionHand.MAIN_HAND, main.isEmpty() ? ItemStack.EMPTY : item(main, 1)); p.setItemInHand(InteractionHand.OFF_HAND, off.isEmpty() ? ItemStack.EMPTY : item(off, 1));
        });
        until(() -> BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString().equals(main), 3000);
        sleep(1500);
    }
    static int put(EntityType<? extends Mob> type, double x, double y, double z, boolean still) {
        return server(p -> {
            Mob m = type.create(p.serverLevel());
            m.moveTo(o.getX() + .5 + x, o.getY() + y, o.getZ() + .5 + z, 180, 0);
            m.setPersistenceRequired(); m.setSilent(true);
            // one without a mind does not fall, so "still" ones keep it and are held by their speed
            m.goalSelector.removeAllGoals(g -> true); m.targetSelector.removeAllGoals(g -> true);
            if (y > 0) m.setNoGravity(true);
            m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100); m.setHealth(100);
            m.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(still ? 1 : 0);
            p.serverLevel().addFreshEntity(m);
            return m.getId();
        });
    }
    static double asked(int id) { return ASKED.getOrDefault(id, 0.0); }
    static int hits(int id) { return HITS.getOrDefault(id, 0); }
    static Vec3 at(int id) { return server(p -> p.serverLevel().getEntity(id).position()); }
    static void use() { run(() -> KeyMapping.click(mc.options.keyUse.getKey())); }
    static void attack() { run(() -> KeyMapping.click(mc.options.keyAttack.getKey())); }
    static double damage() { return server(p -> p.getAttributeValue(Attributes.ATTACK_DAMAGE)); }
    static boolean near(double a, double b) { return Math.abs(a - b) < 0.06; }
    static String f(double d) { return String.format(java.util.Locale.ROOT, "%.2f", d); }
    /** The waits are kept by player and move, so the tests forget them through the game's clock: they wait. */
    private static void rest(int ticks) { long end = server(p -> p.serverLevel().getGameTime()) + ticks; for (int i = 0; i < 200 && server(p -> p.serverLevel().getGameTime()) < end; i++) sleep(100); }

    private static void numbers() {
        for (String metal : List.of("iron", "steel", "brass", "netherite")) for (String kind : List.of("glaive", "katana", "mace", "hammer")) {
            String id = "create_wt:" + metal + "_" + kind; stand(id, "");
            double[] s = server(p -> new double[] {p.getAttributeValue(Attributes.ATTACK_DAMAGE), p.getAttributeValue(Attributes.ATTACK_SPEED), p.entityInteractionRange(), net.bettercombat.logic.PlayerAttackHelper.getRangeForItem(p, p.getMainHandItem())});
            double[] c = client(() -> new double[] {mc.player.getAttributeValue(Attributes.ATTACK_DAMAGE), mc.player.getAttributeValue(Attributes.ATTACK_SPEED), mc.player.entityInteractionRange(), net.bettercombat.logic.PlayerAttackHelper.getRangeForItem(mc.player, mc.player.getMainHandItem())});
            double speed = switch (kind) { case "glaive" -> 1; case "katana" -> 1.6; case "mace" -> 1.1; default -> .8; };
            check(id + ": damage " + f(s[0]) + ", " + f(s[1]) + " a second, " + f(s[0] * s[1]) + " per second, reach " + f(s[2]) + " / with Better Combat " + f(s[3]) + "; the player's game says " + java.util.Arrays.toString(c),
                near(s[1], speed) && near(s[1], c[1]) && near(s[2], c[2]) && near(s[3], c[3]) && s[3] < 5.1);
        }
    }

    private static void glaive() {
        clear(); int close = put(EntityType.HUSK, 0, 0, 1.2, true), far = put(EntityType.HUSK, 0, 0, 3.8, false), back = put(EntityType.HUSK, -2.8, 0, -2.8, false), out = put(EntityType.HUSK, 6, 0, 0, true), cow = put(EntityType.COW, 3, 0, 0, true);
        stand("create_wt:iron_glaive", "", 60); double d = damage(); var was = at(far);
        use(); sleep(120); attack(); sleep(900);
        check("wide reap: close " + f(asked(close)) + " (0.4 of " + f(d) + "), ahead " + f(asked(far)) + " and behind " + f(asked(back)) + " (1.1), out of reach " + f(asked(out)), near(asked(close), d * .4) && near(asked(far), d * 1.1) && near(asked(back), d * 1.1) && asked(out) == 0);
        check("wide reap: one blow for each, no swing in between: " + hits(close) + " " + hits(far) + " " + hits(back), hits(close) == 1 && hits(far) == 1 && hits(back) == 1);
        check("wide reap spares the cow: " + f(asked(cow)), asked(cow) == 0);
        double pushed = at(far).z - was.z; check("wide reap pushes away: " + f(pushed), pushed > .8);
        use(); sleep(700); check("not again before the wait is over", near(asked(far), d * 1.1));
        check("the wait shows on the weapon", client(() -> mc.player.getCooldowns().isOnCooldown(mc.player.getMainHandItem().getItem())));
        clear(); int one = put(EntityType.HUSK, 0, 0, 2, true); srv(p -> p.teleportTo(p.serverLevel(), p.getX(), p.getY(), p.getZ(), 0, 10)); sleep(1100); attack(); sleep(1100);
        check("Better Combat swings again afterwards, one blow: " + hits(one), hits(one) == 1);
        rest(110);
    }

    private static void katana() {
        clear(); int a = put(EntityType.HUSK, 0, 0, 1.8, true), b = put(EntityType.HUSK, .8, 0, 3.6, true), side = put(EntityType.HUSK, 4, 0, 2, true), back = put(EntityType.HUSK, 0, 0, -2, true);
        stand("create_wt:iron_katana", ""); double d = damage(); double z = server(p -> p.getZ());
        use(); sleep(1000);
        double way = server(p -> p.getZ()) - z;
        check("passing cut: on the way " + f(asked(a)) + " and " + f(asked(b)) + " (1.5 of " + f(d) + "), beside " + f(asked(side)) + ", behind " + f(asked(back)), near(asked(a), d * 1.5) && near(asked(b), d * 1.5) && asked(side) == 0 && asked(back) == 0);
        check("passing cut: one blow for each, dash of " + f(way) + " blocks", hits(a) == 1 && hits(b) == 1 && way > 3 && way < 7);
        rest(130);
        // the open guard
        clear(); stand("create_wt:iron_katana", ""); float[] lost = {0, 0};
        srv(p -> p.setInvulnerable(false));
        use(); sleep(700);
        for (int i = 0; i < 2; i++) { int n = i; lost[n] = server(p -> { p.setHealth(p.getMaxHealth()); p.invulnerableTime = 0; float h = p.getHealth(); var z1 = EntityType.HUSK.create(p.serverLevel()); z1.setPos(p.position()); p.hurt(p.damageSources().mobAttack(z1), 6); float r = h - p.getHealth(); p.setHealth(p.getMaxHealth()); return r; }); sleep(2000); }
        srv(p -> p.setInvulnerable(true));
        check("open guard: a blow of 6 takes " + f(lost[0]) + " right after, " + f(lost[1]) + " later", near(lost[0], lost[1] * 1.3) && lost[1] > 0);
        // a wall stops it
        clear(); stand("create_wt:iron_katana", ""); rest(100);
        srv(p -> { for (int x = -1; x <= 1; x++) for (int y = 0; y < 3; y++) p.serverLevel().setBlock(o.offset(x, y, 2), Blocks.STONE.defaultBlockState(), 2); });
        int behind = put(EntityType.HUSK, 0, 0, 3.2, true); sleep(200); use(); sleep(900);
        check("passing cut stops at a wall and does not cut through it: " + f(server(p -> p.getZ()) - z) + ", " + f(asked(behind)), server(p -> p.getZ()) - z < 1.5 && asked(behind) == 0);
        srv(p -> { for (int x = -1; x <= 1; x++) for (int y = 0; y < 3; y++) p.serverLevel().setBlock(o.offset(x, y, 2), Blocks.AIR.defaultBlockState(), 2); });
        rest(130);
    }

    private static double armor(int id) { return server(p -> ((LivingEntity) p.serverLevel().getEntity(id)).getAttributeValue(Attributes.ARMOR)); }
    private static void mace() {
        clear(); int a = put(EntityType.HUSK, 0, 0, 2, true), b = put(EntityType.HUSK, 1.2, 0, 2.2, true);
        srv(p -> { for (int id : new int[] {a, b}) ((LivingEntity) p.serverLevel().getEntity(id)).getAttribute(Attributes.ARMOR).setBaseValue(20); });
        stand("create_wt:iron_mace", ""); double d = damage();
        use(); sleep(1000);
        check("crack armor: the one ahead " + f(asked(a)) + " (1.3 of " + f(d) + "), the one beside " + f(asked(b)), near(asked(a), d * 1.3) && asked(b) == 0);
        check("crack armor: armor 20 is now " + f(armor(a)) + ", beside " + f(armor(b)), near(armor(a), 14) && near(armor(b), 20));
        rest(125); check("after six seconds it is " + f(armor(a)) + " again", near(armor(a), 20));
        rest(40); clear(); int far = put(EntityType.HUSK, 0, 0, 6, true); stand("create_wt:iron_mace", ""); use(); sleep(800);
        check("a miss hurts nobody and costs the wait", asked(far) == 0 && client(() -> mc.player.getCooldowns().isOnCooldown(mc.player.getMainHandItem().getItem())));
        rest(150);
        clear(); int boss = put(EntityType.HUSK, 0, 0, 2, true); srv(p -> { var h = (LivingEntity) p.serverLevel().getEntity(boss); h.getAttribute(Attributes.MAX_HEALTH).setBaseValue(400); h.setHealth(400); h.getAttribute(Attributes.ARMOR).setBaseValue(20); });
        use(); sleep(900); check("a big foe loses half of that: " + f(armor(boss)), near(armor(boss), 17));
        rest(150);
    }

    private static void hammer() {
        clear(); int near = put(EntityType.HUSK, 0, 0, 1.6, false), far = put(EntityType.HUSK, 1, 0, 4.6, false), back = put(EntityType.HUSK, 0, 0, -2, false), air = put(EntityType.HUSK, -.5, 1.5, 3, false);
        stand("create_wt:iron_hammer", ""); double d = damage();
        use(); double[] up = {0}; for (int i = 0; i < 28; i++) { sleep(50); up[0] = Math.max(up[0], at(near).y - o.getY()); }
        check("ground slam: near " + f(asked(near)) + " and far " + f(asked(far)) + " (1.3 to 0.7 of " + f(d) + "), behind " + f(asked(back)) + ", in the air " + f(asked(air)), asked(near) > d && asked(near) < d * 1.31 && asked(far) > d * .69 && asked(far) < d * .9 && asked(back) == 0 && asked(air) == 0);
        check("ground slam lifts by " + f(up[0]) + " and slows", up[0] > .3 && up[0] < 1.8 && server(p -> ((LivingEntity) p.serverLevel().getEntity(near)).hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN)));
        rest(180);
        clear(); int a = put(EntityType.HUSK, 0, 0, 2, true); stand("create_wt:iron_hammer", ""); srv(p -> p.setInvulnerable(false)); use(); sleep(350);
        srv(p -> { p.hurt(p.damageSources().mobAttack((LivingEntity) p.serverLevel().getEntity(a)), 2); }); sleep(900);
        srv(p -> p.setInvulnerable(true));
        check("a hit during the wind-up breaks the slam: " + f(asked(a)), asked(a) == 0);
        rest(90); use(); sleep(1000); check("and half of the wait is given back: " + f(asked(a)), asked(a) > 0);
        rest(180);
    }

    private static void rules() {
        clear(); int a = put(EntityType.HUSK, 0, 0, 2, true);
        stand("create_wt:iron_mace", "minecraft:shield"); run(() -> { KeyMapping.set(mc.options.keyUse.getKey(), true); KeyMapping.click(mc.options.keyUse.getKey()); }); sleep(500);
        check("with a shield the right click raises the shield", server(Player::isUsingItem) && asked(a) == 0);
        run(() -> KeyMapping.set(mc.options.keyUse.getKey(), false)); sleep(300);
        run(() -> mc.options.keyShift.setDown(true)); sleep(300); use(); sleep(900); run(() -> mc.options.keyShift.setDown(false));
        check("sneaking makes the move with a shield too: " + f(asked(a)), asked(a) > 0);
        rest(170);
        clear(); int b = put(EntityType.HUSK, 0, 0, 2, true); stand("create_wt:iron_glaive", ""); use(); sleep(150); run(() -> mc.player.getInventory().selected = 3); sleep(800); run(() -> mc.player.getInventory().selected = 0); sleep(300);
        check("another slot breaks the move off: " + f(asked(b)), asked(b) == 0);
        check("and leaves nothing behind", server(p -> net.bettercombat.api.CombatFlags.get(p) == 0 && p.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(ResourceLocation.parse("weaponarts:wind_up")) == null));
        run(() -> mc.options.keyJump.setDown(true)); sleep(180); run(() -> mc.options.keyJump.setDown(false));
        rest(120);
    }

    private static void pictures() {
        for (int view = 0; view < 2; view++) { int v = view; run(() -> mc.options.setCameraType(v == 0 ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK));
            for (String kind : List.of("glaive", "katana", "mace", "hammer")) {
                clear(); put(EntityType.HUSK, 0, 0, 2.6, true); put(EntityType.HUSK, 1.8, 0, 3, true);
                stand("create_wt:steel_" + kind, "", 12);
                use();
                for (int i = 0; i < 4; i++) { sleep(kind.equals("hammer") ? 110 : 0); int n = i; run(() -> net.minecraft.client.Screenshot.grab(mc.gameDirectory, "arts_" + (v == 0 ? "own_" : "back_") + kind + "_" + n + ".png", mc.getMainRenderTarget(), c -> {})); sleep(90); }
                rest(kind.equals("hammer") ? 180 : 150);
            }
        }
    }
}
