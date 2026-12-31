package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Fire of mobs, the messages about bosses, their marks on the map, bear armor and the lantern on the belt. -Dnexustest.part or run.py --part picks some: "facts,herald,icons,bear,lantern,fire". */
final class Mobs {
    static BlockPos home;

    static void main() {
        String part = System.getProperty("nexustest.part", "");
        home = Elites.arena();
        command("gamerule doMobSpawning false");
        command("gamerule doDaylightCycle false");
        for (String s : new String[]{"facts", "herald", "icons", "bear", "lantern", "fire"}) if (part.isEmpty() || part.contains(s)) {
            log("---- " + s);
            clear();
            switch (s) { case "facts" -> MobFacts.list(); case "fire" -> fire(); case "herald" -> herald(); case "bear" -> bear(); case "icons" -> icons(); default -> lantern(); }
        }
    }

    static void command(String c) { srv(p -> p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSuppressedOutput(), c)); }
    static void clear() { command("kill @e[type=!player]"); command("tp @s " + home.getX() + " " + home.getY() + " " + home.getZ() + " 180 10"); sleep(1500); }
    static EntityType<?> type(String id) { return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)).orElse(null); }

    static int spawn(String id, int dx, int dz, MobSpawnType how, Consumer<Entity> then) {
        return server(p -> {
            var t = type(id);
            if (t == null) return -1;
            Entity e = t.spawn(p.serverLevel(), home.offset(dx, 0, dz), how);
            if (e == null) return -1;
            if (then != null) then.accept(e);
            return e.getId();
        });
    }
    static Consumer<Entity> still() { return e -> { if (e instanceof Mob m) { m.setNoAi(true); m.setPersistenceRequired(); } }; }

    // ---------------------------------------------------------------- icons on the map
    /** What Diorama puts on a map of 200 by 200 around the player for this creature: null if nothing. */
    private static dev.diorama.render.Radar.Blip icon(int id) {
        return client(() -> {
            var at = mc.player.position();
            var view = new dev.diorama.render.MapViewport.View(0, 0, 200, 200, dev.diorama.Projection.u(at.x, at.z), dev.diorama.Projection.v(at.x, at.y, at.z), 1, 0);
            var all = dev.diorama.render.Radar.collect(view, 1, false);
            return all == null ? null : all.stream().filter(b -> b.entity().getId() == id).findFirst().orElse(null);
        });
    }
    private static String kind(int id) { var b = icon(id); return b == null ? "none" : b.kind().name(); }
    private static void to(int id, double dx, double dz) { srv(p -> p.serverLevel().getEntity(id).teleportTo(home.getX() + 0.5 + dx, home.getY(), home.getZ() + 0.5 + dz)); sleep(900); }

    private static void icons() {
        srv(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE));
        BlockPos over = home;
        for (var where : java.util.List.of(Level.OVERWORLD, Level.NETHER, Level.END)) {
            String in = where.location().getPath() + ": ";
            if (where != Level.OVERWORLD) {
                home = new BlockPos(1000, where == Level.NETHER ? 140 : 100, 1000);
                srv(p -> {
                    ServerLevel l = p.server.getLevel(where);
                    for (BlockPos b : BlockPos.betweenClosed(home.offset(-20, -1, -20), home.offset(20, -1, 20))) l.setBlock(b, Blocks.STONE.defaultBlockState(), 2);
                    p.teleportTo(l, home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 180, 10);
                });
                until(() -> mc.level.dimension() == where && mc.screen == null, 20000);
                sleep(3000);
            }
            check(in + "the player is there", client(() -> mc.level.dimension() == where));
            int cow = spawn("minecraft:cow", 5, -5, MobSpawnType.COMMAND, still()), husk = spawn("minecraft:husk", -5, -5, MobSpawnType.COMMAND, still()), wolf = spawn("minecraft:wolf", 5, 5, MobSpawnType.COMMAND, still()), boss = spawn("cataclysm:ignis", 0, -10, MobSpawnType.COMMAND, still()), gone = spawn("minecraft:pig", -5, 5, MobSpawnType.COMMAND, still());
            sleep(1500);
            check(in + "each has its kind: " + kind(cow) + " " + kind(husk) + " " + kind(wolf) + " " + kind(boss), (kind(cow) + kind(husk) + kind(wolf) + kind(boss)).equals("PASSIVEHOSTILENEUTRALHOSTILE"));
            shot("icons_" + where.location().getPath());
            var a = icon(cow);
            to(cow, -8, -5);
            var b = icon(cow);
            check(in + "it moves with the mob: " + a + " -> " + b, a != null && b != null && Math.hypot(b.x() - a.x(), b.y() - a.y()) > 3);
            srv(p -> ((Mob) p.serverLevel().getEntity(wolf)).setAggressive(true));
            sleep(500);
            String angry = kind(wolf);
            srv(p -> { var w = (net.minecraft.world.entity.animal.Wolf) p.serverLevel().getEntity(wolf); w.setAggressive(false); w.tame(p); });
            sleep(500);
            check(in + "a wolf that attacks, then tamed: " + angry + ", " + kind(wolf), angry.equals("HOSTILE") && kind(wolf).equals("PASSIVE"));
            srv(p -> p.serverLevel().getEntity(husk).setInvisible(true));
            sleep(500);
            String unseen = kind(husk);
            srv(p -> p.serverLevel().getEntity(husk).setInvisible(false));
            sleep(500);
            log(in + "invisible: " + unseen + ", creative sees it: " + client(() -> !mc.level.getEntity(husk).isInvisibleTo(mc.player)));
            check(in + "back in sight: " + kind(husk), kind(husk).equals("HOSTILE"));
            srv(p -> { ((LivingEntity) p.serverLevel().getEntity(husk)).kill(); p.serverLevel().getEntity(gone).discard(); });
            sleep(300);
            check(in + "dead or gone, off the map: " + kind(husk) + " " + kind(gone), kind(husk).equals("none") && kind(gone).equals("none"));
            to(boss, 0, -150);
            check(in + "far away, off the map or at its edge: " + kind(boss), icon(boss) == null || icon(boss).y() < 10);
            command("execute in " + where.location() + " run kill @e[type=!player]");
            sleep(1200);
            check(in + "nothing is left of any: " + kind(cow) + kind(wolf) + kind(boss), (kind(cow) + kind(wolf) + kind(boss)).equals("nonenonenone"));
        }
        home = over;
        srv(p -> p.teleportTo(p.server.overworld(), home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 180, 10));
        sleep(3000);
    }

    // ---------------------------------------------------------------- fire
    /** A floor and a hedge that burn well, 9 blocks east. */
    private static void wood() {
        int x = home.getX() + 4, y = home.getY(), z = home.getZ() - 8;
        command("fill %d %d %d %d %d %d air".formatted(x - 12, y, z, x + 16, y + 12, z + 16));
        command("fill %d %d %d %d %d %d oak_planks".formatted(x, y - 1, z, x + 16, y - 1, z + 16));
        command("fill %d %d %d %d %d %d oak_leaves[persistent=true]".formatted(x + 10, y, z, x + 11, y + 5, z + 16));
        sleep(300);
    }
    static int burning() {
        return server(p -> { int n = 0; for (BlockPos b : BlockPos.betweenClosed(home.offset(-30, -4, -30), home.offset(34, 14, 30))) if (p.serverLevel().getBlockState(b).is(BlockTags.FIRE)) n++; return n; });
    }
    private static int most(int ms) { int m = 0; for (long end = System.currentTimeMillis() + ms; System.currentTimeMillis() < end; sleep(200)) m = Math.max(m, burning()); return m; }

    /** Eight shots straight down on the planks. */
    private static int shots(String id, String owner) {
        wood();
        Integer by = owner == null || owner.equals("player") ? null : spawn(owner, -10, 0, MobSpawnType.EVENT, still());
        boolean ok = server(p -> {
            ServerLevel l = p.serverLevel();
            for (int i = 0; i < 8; i++) {
                Entity e = type(id).create(l);
                if (!(e instanceof Projectile s)) return false;
                s.setOwner(by != null ? l.getEntity(by) : owner == null ? null : p);
                s.moveTo(home.getX() + 6.5 + i, home.getY() + 5, home.getZ() + (i % 3) * 2 + 0.5);
                s.shoot(0, -1, 0, 1, 0);
                l.addFreshEntity(s);
            }
            return true;
        });
        if (!ok) { log("WARN " + id + " is no projectile"); return -1; }
        int n = most(4000);
        command("kill @e[type=!player]");
        return n;
    }

    private static void fire() {
        for (String[] s : new String[][]{{"minecraft:small_fireball", "minecraft:blaze"}, {"minecraft:fireball", "minecraft:ghast"}, {"irons_spellbooks:small_magic_fireball", "irons_spellbooks:pyromancer"}}) {
            if (type(s[0]) == null) continue;
            int mob = shots(s[0], s[1]), player = shots(s[0], "player"), none = shots(s[0], null);
            log("FIRE " + s[0] + " by " + s[1] + ": " + mob + ", by a player: " + player + ", by a dispenser: " + none);
            check(s[0] + " of a mob sets nothing on fire", mob == 0);
            check(s[0] + " of a player or dispenser does as before", Math.max(player, none) > 0);
        }
        wood();
        int cow = spawn("minecraft:cow", 8, 0, MobSpawnType.EVENT, still());
        int blaze = spawn("minecraft:blaze", -10, 0, MobSpawnType.EVENT, still());
        float[] was = {0};
        srv(p -> {
            ServerLevel l = p.serverLevel();
            LivingEntity c = (LivingEntity) l.getEntity(cow);
            was[0] = c.getHealth();
            Projectile s = (Projectile) EntityType.SMALL_FIREBALL.create(l);
            s.setOwner(l.getEntity(blaze));
            s.moveTo(c.getX(), c.getY() + 5, c.getZ());
            s.shoot(0, -1, 0, 1, 0);
            l.addFreshEntity(s);
        });
        sleep(1200);
        String hit = server(p -> { LivingEntity c = (LivingEntity) p.serverLevel().getEntity(cow); return c == null ? "dead" : c.getHealth() < was[0] && c.isOnFire() ? "hurt and burning" : c.getHealth() + " " + c.isOnFire(); });
        check("a blaze's fireball still hurts and burns a creature: " + hit, hit.equals("hurt and burning"));

        wood();
        srv(p -> { var b = EntityType.LIGHTNING_BOLT.create(p.serverLevel()); b.moveTo(home.getX() + 10, home.getY(), home.getZ()); p.serverLevel().addFreshEntity(b); });
        check("lightning of a storm still lights fires", most(1500) > 0);
        wood();
        command("setblock %d %d %d fire".formatted(home.getX() + 13, home.getY(), home.getZ()));
        command("gamerule randomTickSpeed 100");
        int spread = most(9000);
        command("gamerule randomTickSpeed 3");
        check("a fire that burns still spreads: " + spread, spread > 1);

        // the real thing: they fight a player among wood
        srv(p -> { p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.setHealth(p.getMaxHealth()); });
        for (String id : new String[]{"minecraft:blaze", "minecraft:ghast", "irons_spellbooks:pyromancer", "irons_spellbooks:fire_boss", "cataclysm:ignis", "cataclysm:netherite_monstrosity", "legendary_monsters:lava_eater", "undead_revamp2:clogger"}) {
            if (type(id) == null) { log("WARN no " + id); continue; }
            wood();
            command("tp @s " + (home.getX() + 6) + " " + home.getY() + " " + home.getZ());
            spawn(id, 13, 2, MobSpawnType.EVENT, e -> { if (e instanceof Mob m) m.setPersistenceRequired(); });
            srv(p -> { for (Mob m : p.serverLevel().getEntitiesOfClass(Mob.class, new AABB(home).inflate(40))) m.setTarget(p); });
            float took = Elites.took = 0;
            int n = most(14000);
            log("FIGHT " + id + ": fire blocks " + n + ", last hit " + Elites.took);
            check(id + " fights among wood without lighting it", n == 0);
            if (id.endsWith("ignis")) shot("fire_ignis");
            command("kill @e[type=!player]");
            srv(p -> { p.setHealth(p.getMaxHealth()); p.clearFire(); });
            sleep(300);
        }
        command("fill %d %d %d %d %d %d air".formatted(home.getX() - 8, home.getY(), home.getZ() - 8, home.getX() + 20, home.getY() + 12, home.getZ() + 8));
        command("fill %d %d %d %d %d %d grass_block".formatted(home.getX() + 4, home.getY() - 1, home.getZ() - 8, home.getX() + 20, home.getY() - 1, home.getZ() + 8));
    }

    // ---------------------------------------------------------------- messages
    /** "name|BOSS|CAME" of what is on the screen, or null. */
    private static String banner() {
        return client(() -> {
            try {
                Object n = Class.forName("dev.convergence.heralds.client.Banner").getMethod("now").invoke(null);
                if (n == null) return null;
                Class<?> c = n.getClass();
                return ((net.minecraft.network.chat.Component) c.getMethod("name").invoke(n)).getString() + "|" + c.getMethod("rank").invoke(n) + "|" + c.getMethod("way").invoke(n);
            } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
        });
    }
    private static String wait(int ms) { String[] s = {null}; until(() -> (s[0] = banner()) != null, ms); return s[0]; }
    private static void quiet() { until(() -> banner() == null, 40000); }

    private static void herald() {
        try {
            var point = Class.forName("dev.convergence.heralds.client.Banner").getMethod("point", double.class, double.class);
            String s = "";
            for (int[] d : new int[][]{{0, -9}, {9, -9}, {9, 0}, {9, 9}, {0, 9}, {-9, 9}, {-9, 0}, {-9, -9}}) s += point.invoke(null, (double) d[0], (double) d[1]) + " ";
            check("the eight directions: " + s, s.equals("north north_east east south_east south south_west west north_west "));
        } catch (ReflectiveOperationException x) { check("the messages are there: " + x, false); return; }
        srv(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE));
        spawn("minecraft:cow", 5, -5, MobSpawnType.NATURAL, still());
        spawn("minecraft:zombie", 6, -5, MobSpawnType.NATURAL, still());
        check("a cow and a zombie are no news", wait(2500) == null);
        int id = spawn("undead_revamp2:clogger", 12, -14, MobSpawnType.NATURAL, still());
        String b = wait(4000);
        check("a clogger of the night is: " + b, b != null && b.endsWith("|BOSS|CAME") && b.toLowerCase().contains("clogger"));
        sleep(700);
        shot("herald_boss");
        command("tp @s ~ ~ ~ 90 10");
        shot("herald_boss_turned");
        quiet();
        command("tp @s ~ ~ ~ 180 10");
        check("and only once", wait(4000) == null);
        shot("map_boss");
        spawn("legendary_monsters:beheaded_knight", -8, -12, MobSpawnType.NATURAL, still());
        b = wait(4000);
        check("a miniboss: " + b, b != null && b.contains("|MINIBOSS|CAME"));
        sleep(700);
        shot("herald_miniboss");
        spawn("minecraft:cow", 3, -9, MobSpawnType.NATURAL, still());
        spawn("minecraft:zombie", -3, -9, MobSpawnType.NATURAL, still());
        quiet();
        shot("map_all");
        clear();
        spawn("cataclysm:ignis", 5, -9, MobSpawnType.COMMAND, still());
        check("a command is not told of", wait(2500) == null);
        clear();
        spawn("cataclysm:ignis", 5, -9, MobSpawnType.TRIGGERED, still());
        b = wait(4000);
        check("one from an altar awakens: " + b, b != null && b.endsWith("|BOSS|AWOKE"));
        quiet();
        clear();
        spawn("thaumaturge:taintacle_giant", 5, -9, MobSpawnType.MOB_SUMMONED, still());
        spawn("thaumaturge:taintacle_giant", 9, -9, MobSpawnType.MOB_SUMMONED, still());
        b = wait(4000);
        quiet();
        check("two of a kind together are one message: " + b, b != null && wait(2000) == null);
        clear();
        spawn("cataclysm:ender_guardian", 90, 0, MobSpawnType.STRUCTURE, still());
        check("one that waits in its arena far away is not told of", wait(3000) == null);
        command("tp @s " + (home.getX() + 65) + " " + home.getY() + " " + home.getZ() + " -90 5");
        b = wait(5000);
        check("but when a player comes near: " + b, b != null && b.endsWith("|BOSS|WAITS"));
        sleep(700);
        shot("herald_arena");
        quiet();
        clear();
        srv(p -> {
            ServerLevel nether = p.server.getLevel(Level.NETHER);
            Entity e = type("cataclysm:ignis").create(nether);
            nether.getChunkAt(home);
            e.moveTo(home.getX(), 100, home.getZ());
            nether.addFreshEntity(e);
        });
        check("nothing about another dimension", wait(3000) == null);
        // an elite of World Tiers: an ordinary mob with a word in its data
        spawn("minecraft:husk", 6, -10, MobSpawnType.EVENT, e -> { e.getPersistentData().putString("worldtiers:elite", "test"); e.setCustomName(net.minecraft.network.chat.Component.literal("The Hollow Marshal")); if (e instanceof Mob m) m.setNoAi(true); });
        log("ELITE marked after it joined: " + wait(2500));
        srv(p -> {
            var e = (Mob) type("minecraft:husk").create(p.serverLevel());
            e.getPersistentData().putString("worldtiers:elite", "test");
            e.setCustomName(net.minecraft.network.chat.Component.literal("The Hollow Marshal"));
            e.setNoAi(true);
            e.moveTo(home.getX() - 6, home.getY(), home.getZ() - 10);
            p.serverLevel().addFreshEntity(e);
        });
        b = wait(4000);
        check("an elite: " + b, b != null && b.startsWith("The Hollow Marshal|MINIBOSS"));
        shot("herald_elite");
        quiet();
        clear();
        String[] bare = {"irons_spellbooks:pyromancer", "cataclysm:ignis", "naturalist:elephant", "cataclysm:deepling", "irons_spellbooks:dead_king", "naturalist:giraffe", "legendary_monsters:beheaded_knight", "occultism:foliot", "thaumaturge:wisp"};
        for (int i = 0; i < bare.length; i++) spawn(bare[i], i % 3 * 9 - 9, i / 3 * 9 - 9, MobSpawnType.COMMAND, still());
        sleep(2500);
        shot("map_faces");
    }

    // ---------------------------------------------------------------- bears
    private static void hand(String id, int n) { srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, id.isEmpty() ? ItemStack.EMPTY : item(id, n)); p.inventoryMenu.broadcastChanges(); }); sleep(400); }
    private static void use(int id) { run(() -> { Entity e = mc.level.getEntity(id); if (e != null) mc.gameMode.interact(mc.player, e, InteractionHand.MAIN_HAND); }); sleep(400); }
    private static String worn(int id) { return server(p -> p.serverLevel().getEntity(id) instanceof LivingEntity e ? BuiltInRegistries.ITEM.getKey(e.getItemBySlot(EquipmentSlot.BODY).getItem()).getPath() : "gone"); }
    private static int has(String id) { return server(p -> { int n = 0; for (int i = 0; i < p.getInventory().getContainerSize(); i++) { var s = p.getInventory().getItem(i); if (BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals(id)) n += s.getCount(); } return n; }); }
    private static boolean sheared(int id) { return server(p -> { var t = new net.minecraft.nbt.CompoundTag(); p.serverLevel().getEntity(id).saveWithoutId(t); return t.getBoolean("Sheared"); }); }
    private static int bearAt(String id, int dx, int dz, boolean mine) {
        return spawn(id, dx, dz, MobSpawnType.EVENT, e -> { still().accept(e); if (e instanceof TamableAnimal t && mine) { t.setTame(true, true); t.setOwnerUUID(((ServerLevel) e.level()).players().getFirst().getUUID()); } e.setYRot(-60); e.setYBodyRot(-60); e.setYHeadRot(-60); });
    }

    private static void bear() {
        srv(p -> { p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.getInventory().clearContent(); });
        command("time set noon");
        for (String kind : new String[]{"naturalist:bear", "naturalist:black_bear"}) {
            clear();
            srv(p -> p.getInventory().clearContent());
            int wild = bearAt(kind, 2, -2, false);
            sleep(600);
            hand("beararmor:iron_bear_armor", 1);
            use(wild);
            check(kind + ": a wild one takes no armor, and it stays in the hand", worn(wild).equals("air") && has("beararmor:iron_bear_armor") == 1);
            clear();
            int id = bearAt(kind, 2, -2, true);
            sleep(600);
            double bare = server(p -> (double) ((LivingEntity) p.serverLevel().getEntity(id)).getArmorValue());
            use(id);
            double iron = server(p -> (double) ((LivingEntity) p.serverLevel().getEntity(id)).getArmorValue());
            check(kind + ": its owner puts armor on: " + worn(id) + ", armor " + bare + " -> " + iron, worn(id).equals("iron_bear_armor") && iron == bare + 7 && has("beararmor:iron_bear_armor") == 0);
            check(kind + ": this side sees it", client(() -> mc.level.getEntity(id) instanceof LivingEntity e && !e.getItemBySlot(EquipmentSlot.BODY).isEmpty()));
            hand("beararmor:steel_bear_armor", 1);
            use(id);
            check(kind + ": better armor, and the old one comes back", worn(id).equals("steel_bear_armor") && has("beararmor:iron_bear_armor") == 1 && has("beararmor:steel_bear_armor") == 0);
            srv(p -> { var e = (LivingEntity) p.serverLevel().getEntity(id); e.hurt(e.damageSources().mobAttack(e), 8); });
            sleep(200);
            int wear = server(p -> ((LivingEntity) p.serverLevel().getEntity(id)).getItemBySlot(EquipmentSlot.BODY).getDamageValue());
            check(kind + ": a blow of 8 wears it by 2: " + wear, wear == 2);
            srv(p -> { var e = (LivingEntity) p.serverLevel().getEntity(id); e.getItemBySlot(EquipmentSlot.BODY).setDamageValue(300); });
            hand("immersiveengineering:plate_steel", 2);
            if (has("immersiveengineering:plate_steel") > 0) {
                use(id);
                int after = server(p -> ((LivingEntity) p.serverLevel().getEntity(id)).getItemBySlot(EquipmentSlot.BODY).getDamageValue());
                check(kind + ": a steel plate mends a quarter: 300 -> " + after, after == 160 && has("immersiveengineering:plate_steel") == 1);
            }
            hand("", 0);
            hand("minecraft:shears", 1);
            use(id);
            boolean sheared = sheared(id);
            check(kind + ": shears take it off and leave the fur", worn(id).equals("air") && has("beararmor:steel_bear_armor") == 1 && !sheared);
            use(id);
            check(kind + ": the next cut takes the fur as always", sheared(id));
            hand("beararmor:netherite_bear_armor", 1);
            use(id);
            srv(p -> p.getInventory().clearContent());
            srv(p -> { var e = (LivingEntity) p.serverLevel().getEntity(id); e.setHealth(1); e.hurt(e.damageSources().playerAttack(p), 12); });
            check(kind + ": it died", server(p -> !(p.serverLevel().getEntity(id) instanceof LivingEntity e) || e.isDeadOrDying()));
            sleep(1500);
            int drops = server(p -> p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(home).inflate(12), i -> BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).getPath().equals("netherite_bear_armor")).size()) + has("beararmor:netherite_bear_armor");
            check(kind + ": a dead bear leaves its armor, once: " + drops, drops == 1);
            clear();
            srv(p -> p.getInventory().clearContent());
            int cub = bearAt(kind, 2, -2, true);
            srv(p -> ((TamableAnimal) p.serverLevel().getEntity(cub)).setBaby(true));
            hand("beararmor:hide_bear_armor", 1);
            use(cub);
            check(kind + ": a cub wears none", worn(cub).equals("air") && has("beararmor:hide_bear_armor") == 1);
        }
        clear();
        srv(p -> { p.getInventory().clearContent(); p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR); });
        String[] tiers = {"hide", "iron", "steel", "netherite"};
        for (int i = 0; i < 4; i++) for (int k = 0; k < 2; k++) {
            int id = bearAt(k == 0 ? "naturalist:bear" : "naturalist:black_bear", i * 3 - 5, k == 0 ? -6 : -3, true), n = i;
            srv(p -> ((Mob) p.serverLevel().getEntity(id)).setBodyArmorItem(item("beararmor:" + tiers[n] + "_bear_armor", 1)));
        }
        command("tp @s %d %d %d 180 25".formatted(home.getX(), home.getY() + 1, home.getZ() + 2));
        sleep(1500);
        run(() -> mc.options.hideGui = true);
        shot("bears_front");
        command("tp @s %d %d %d 0 25".formatted(home.getX(), home.getY() + 1, home.getZ() - 11));
        sleep(800);
        shot("bears_back");
        command("tp @s %d %d %d 180 30".formatted(home.getX() - 4, home.getY(), home.getZ()));
        sleep(800);
        shot("bears_near");
        run(() -> mc.options.hideGui = false);
        srv(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL));
        int real = server(p -> { int n = 0; for (var r : p.server.getRecipeManager().getRecipes()) if (r.id().getNamespace().equals("beararmor")) n++; return n; });
        check("the armor is drawn on both bears", client(() -> drawn("bear") && drawn("black_bear")));
        check("recipes of bear armor: " + real, real == 4);
        command("time set midnight");
    }

    /** The game has our layer on this bear's renderer. */
    private static boolean drawn(String bear) {
        try {
            var f = net.minecraft.client.renderer.entity.LivingEntityRenderer.class.getDeclaredField("layers");
            f.setAccessible(true);
            Entity e = type("naturalist:" + bear).create(mc.level);
            for (Object l : (java.util.List<?>) f.get(mc.getEntityRenderDispatcher().getRenderer(e))) if (l.getClass().getName().contains("BearArmor")) return true;
            return false;
        } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
    }

    // ---------------------------------------------------------------- lantern
    static void belt(String id) {
        srv(p -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).ifPresent(c -> c.getStacksHandler("belt").ifPresent(h -> h.getStacks().setStackInSlot(0, id.isEmpty() ? ItemStack.EMPTY : item(id, 1)))));
        sleep(1500);
    }
    /** How bright the ground before the player is on the screen, 0 to 255. */
    private static double ground() {
        return client(() -> {
            try (var i = net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
                long sum = 0; int n = 0;
                for (int y = i.getHeight() * 6 / 10; y < i.getHeight() * 8 / 10; y += 4) for (int x = i.getWidth() / 5; x < i.getWidth() * 3 / 5; x += 4) { int c = i.getPixelRGBA(x, y); sum += (c & 255) + (c >> 8 & 255) + (c >> 16 & 255); n += 3; }
                return Math.round(10.0 * sum / n) / 10.0;
            }
        });
    }
    private static int light() { return client(() -> mc.level.getBrightness(LightLayer.BLOCK, mc.player.blockPosition().above())); }

    private static void lantern() {
        srv(p -> { p.getInventory().clearContent(); p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); });
        command("time set midnight");
        belt("");
        int dark = light();
        double night = ground();
        shot("lantern_none");
        log("BELT slots " + server(p -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).flatMap(c -> c.getStacksHandler("belt")).map(h -> h.getSlots()).orElse(-1)));
        check("one belt slot", server(p -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).flatMap(c -> c.getStacksHandler("belt")).map(h -> h.getSlots()).orElse(-1)) == 1);
        String odd = server(p -> {
            var tag = net.minecraft.tags.ItemTags.create(ResourceLocation.parse("curios:belt"));
            var l = new java.util.TreeSet<String>();
            for (var b : BuiltInRegistries.BLOCK) if (b instanceof net.minecraft.world.level.block.LanternBlock && b.asItem() != net.minecraft.world.item.Items.AIR && !new ItemStack(b).is(tag)) l.add(BuiltInRegistries.BLOCK.getKey(b) + " light " + b.defaultBlockState().getLightEmission());
            return l.toString();
        });
        log("LANTERNS not for the belt: " + odd);
        if (BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse("occultism:spirit_lantern"))) { belt("occultism:spirit_lantern"); check("a lantern of another mod lights the ground on the screen: " + night + " -> " + ground(), ground() > night + 5); shot("lantern_spirit"); }
        boolean shader = net.neoforged.fml.ModList.get().isLoaded("iris") && client(() -> net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse());
        log("SHADER " + shader);
        for (String l : new String[]{"minecraft:lantern", "occultism:spirit_lantern"}) {
            if (!BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(l))) continue;
            belt(l);
            var worn = client(() -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(mc.player).orElseThrow().writeTag());
            belt("");
            run(() -> {
                var other = new net.minecraft.client.player.RemotePlayer(mc.level, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes(l.getBytes()), "Other"));
                other.setId(-4242);
                var ahead = net.minecraft.world.phys.Vec3.directionFromRotation(0, mc.player.getYRot()).scale(4).add(mc.player.position());
                other.moveTo(ahead.x, mc.player.getY(), ahead.z, mc.player.getYRot() + 180, 0);
                top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(other).orElseThrow().readTag(worn);
                mc.level.addEntity(other);
            });
            sleep(2000);
            double by = ground();
            shot("lantern_other_" + l.substring(l.indexOf(':') + 1));
            run(() -> mc.level.removeEntity(-4242, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED));
            sleep(1500);
            check("another player's " + l + " lights the ground on the screen: " + night + " -> " + by, by > night * 1.5 + 2);
        }
        for (String l : new String[]{"minecraft:lantern", "minecraft:soul_lantern"}) {
            boolean fits = server(p -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).map(c -> top.theillusivec4.curios.api.CuriosApi.isStackValid(new top.theillusivec4.curios.api.SlotContext("belt", p, 0, false, true), item(l, 1))).orElse(false));
            check(l + " belongs on the belt", fits);
            belt(l);
            int lit = light(), there = server(p -> p.serverLevel().getBrightness(LightLayer.BLOCK, p.blockPosition().above()));
            log("LIGHT " + l + ": " + dark + " -> " + lit + ", on the server " + there);
            check(l + (shader ? " leaves the light to the shader" : " lights the player's own screen"), (shader ? lit == dark : lit > dark + 5) && there == dark);
            shot("lantern_" + l.substring(10));
        }
        run(() -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
        sleep(500);
        shot("lantern_worn");
        run(() -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
        command("tp @s ~30 ~ ~");
        sleep(1500);
        int left = client(() -> mc.level.getBrightness(LightLayer.BLOCK, home.above()));
        check("the light walks along: old place " + left + ", here " + light(), left == dark && (shader || light() > dark + 5));
        belt("");
        check("taken off, it is dark again: " + light(), light() == dark);
    }
}
