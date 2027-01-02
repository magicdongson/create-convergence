package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import icy.betterhorses.net.IHorseData;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

/** Naturalist's zebra as a breed of Better Horses, and the handbook in its slot. The pictures have to be looked at. */
final class Zebra {
    static final String OLD = "naturalist:zebra", NEW = "icys-better-horses:zebra_horse";

    static Entity make(ServerPlayer p, String type) { return BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(type)).create(p.serverLevel()); }
    static String id(Entity e) { return e == null ? "nothing" : BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(); }
    static void clear() { srv(p -> { p.stopRiding(); for (Entity e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(40), x -> !(x instanceof net.minecraft.world.entity.player.Player))) e.discard(); }); sleep(300); }
    static int count(String type) { return server(p -> p.serverLevel().getEntities(p, p.getBoundingBox().inflate(40), x -> id(x).equals(type)).size()); }
    static IHorseData data(Entity e) { return (IHorseData) e; }

    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); p.serverLevel().setDayTime(6000); });
        clear();
        if (System.getProperty("nexustest.part", "").equals("patterns")) { patterns(); clear(); srv(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)); return; }
        old(); wild(); foal(); stripes(); mount(); book(); look(); patterns();
        clear();
        srv(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)); // the pictures were taken in creative
    }

    /** A tamed one with a chest, a saddle and a name, as an older world has it. */
    static void old() {
        UUID u = server(p -> {
            var z = (AbstractChestedHorse) make(p, OLD);
            z.moveTo(p.getX() + 3, p.getY(), p.getZ(), 90, 0);
            z.tameWithName(p); z.setCustomName(net.minecraft.network.chat.Component.literal("Stripy")); z.setChest(true);
            z.equipSaddle(new ItemStack(Items.SADDLE), null);
            CompoundTag t = z.saveWithoutId(new CompoundTag());
            var l = new net.minecraft.nbt.ListTag();
            for (int i = 0; i < 15; i++) { var c = (CompoundTag) new ItemStack(i == 0 ? Items.DIAMOND : Items.BREAD, i + 1).save(p.registryAccess()); c.putByte("Slot", (byte) i); l.add(c); }
            t.put("Items", l); z.load(t);
            p.serverLevel().addFreshEntity(z);
            return z.getUUID();
        });
        sleep(1200);
        check("an old zebra becomes the breed: " + server(p -> id(p.serverLevel().getEntity(u))), server(p -> id(p.serverLevel().getEntity(u)).equals(NEW)));
        check("and only one of them is there", count(OLD) == 0 && count(NEW) == 1);
        String s = server(p -> {
            var z = (AbstractHorse) p.serverLevel().getEntity(u); var d = data(z); var c = d.bh_getChestContainer(); int n = 0;
            for (int i = 0; i < c.getContainerSize(); i++) n += c.getItem(i).getCount();
            for (Entity e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(40), x -> x instanceof net.minecraft.world.entity.item.ItemEntity)) n += 1000;
            return z.isTamed() + " " + p.getUUID().equals(z.getOwnerUUID()) + " " + p.getUUID().equals(d.bh_getOwner()) + " " + z.isSaddled() + " " + z.getCustomName().getString() + " " + n + " " + d.bh_getBreedKey().location();
        });
        check("it keeps its owner, saddle, name and 120 things: " + s, s.equals("true true true true Stripy 120 icys_better_horses:zebra"));
        clear();
    }

    static void wild() {
        srv(p -> { for (int i = 0; i < 12; i++) { var e = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(OLD)).spawn(p.serverLevel(), p.blockPosition().offset(3, 0, i - 6), MobSpawnType.NATURAL); if (e instanceof Mob m) m.setNoAi(true); } });
        sleep(1200);
        check("twelve wild ones: " + count(NEW) + ", old " + count(OLD), count(NEW) == 12 && count(OLD) == 0);
        String s = server(p -> {
            var coats = new java.util.TreeSet<Integer>(); double lo = 99, hi = 0; boolean ok = true; int temper = 0;
            for (Entity e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(40), x -> id(x).equals(NEW))) {
                var h = (icy.betterhorses.net.entity.BhBreedHorse) e; coats.add(h.bhCoat()); double v = h.getMaxHealth(); lo = Math.min(lo, v); hi = Math.max(hi, v);
                ok &= !h.isTamed() && icy.betterhorses.net.feature.breed.WildTraits.wild(h); temper = h.getMaxTemper();
            }
            return "coats " + coats + " health " + lo + "-" + hi + " wild " + ok + " temper " + temper;
        });
        log(s);
        check("they are wild and hard to tame", s.contains("wild true") && s.endsWith("150"));
        check("their health is the breed's", server(p -> p.serverLevel().getEntities(p, p.getBoundingBox().inflate(40), x -> id(x).equals(NEW)).stream().allMatch(e -> ((LivingEntity) e).getMaxHealth() >= 20 && ((LivingEntity) e).getMaxHealth() <= 30)));
        clear();
        srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, item("naturalist:zebra_spawn_egg", 1)); var pos = p.blockPosition().offset(2, -1, 0);
            p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(pos.getCenter(), net.minecraft.core.Direction.UP, pos, false))); p.getInventory().clearContent(); });
        sleep(900);
        check("Naturalist's egg gives the breed", count(NEW) == 1 && count(OLD) == 0);
        clear();
    }

    static void foal() {
        String s = server(p -> {
            var a = (AbstractHorse) make(p, NEW); var b = (AbstractHorse) make(p, NEW);
            var o = a.getBreedOffspring(p.serverLevel(), b);
            var h = (AbstractHorse) make(p, "icys-better-horses:mustang_horse"); var m = a.getBreedOffspring(p.serverLevel(), h);
            var d = a.getBreedOffspring(p.serverLevel(), (AbstractHorse) make(p, "minecraft:donkey"));
            return id(o) + " " + id(m) + " " + id(d);
        });
        log("foals: " + s);
        check("two zebras have a zebra", s.startsWith(NEW + " "));
        check("other pairs work too", !s.contains("nothing"));
    }

    static void stripes() {
        String s = server(p -> {
            var z = (AbstractHorse) make(p, NEW); z.moveTo(p.getX() + 3, p.getY(), p.getZ()); z.setNoAi(true); p.serverLevel().addFreshEntity(z);
            var by = (Mob) make(p, "minecraft:zombie"); by.moveTo(p.getX() + 4, p.getY(), p.getZ()); by.setNoAi(true); p.serverLevel().addFreshEntity(by);
            int[] n = new int[2];
            for (int k = 0; k < 2; k++) { data(z).bh_setBond(k == 0 ? 0 : 50); for (int i = 0; i < 1000; i++) { z.setHealth(z.getMaxHealth()); z.invulnerableTime = 0; if (!z.hurt(p.serverLevel().damageSources().mobAttack(by), 1)) n[k]++; } }
            return n[0] + " " + n[1];
        });
        int a = Integer.parseInt(s.split(" ")[0]), b = Integer.parseInt(s.split(" ")[1]);
        check("the stripes: of 1000 blows " + a + " miss a stranger, " + b + " a friend", a == 0 && b > 150 && b < 250);
        clear();
    }

    static void mount() {
        Mounts.animal(NEW, false, "icys-better-horses:upgraded_saddle", "minecraft:iron_horse_armor");
        srv(p -> { p.getInventory().clearContent(); var z = (AbstractHorse) Mounts.on(p); data(z).bh_setBond(100); p.startRiding(z, true); });
        sleep(900);
        shot("riding");
        check("it can be ridden", client(() -> id(mc.player.getVehicle()).equals(NEW)));
        clear();
    }

    static void book() {
        srv(p -> p.getInventory().setItem(9, item("icys-better-horses:stable_handbook", 1)));
        settle();
        if (!open()) { check("Nexus opens", false); return; }
        quick(NexusMenuAt.MAIN);
        boolean in = server(p -> smenu(p).slotsOf(dev.convergence.nexus.NexusMenu.G_BOOKS).stream().anyMatch(x -> x.getItem().is(item("icys-better-horses:stable_handbook", 1).getItem())));
        check("the handbook goes to its slot", in);
        close();
        srv(p -> dev.convergence.nexus.Books.read(p, item("icys-better-horses:stable_handbook", 1)));
        run(() -> dev.convergence.nexus.Books.read(mc.player, item("icys-better-horses:stable_handbook", 1)));
        sleep(1500);
        check("the handbook opens: " + Mounts.shown(), client(() -> mc.screen != null && mc.screen.getClass().getName().contains("icy")));
        shot("handbook");
        sleep(5000); // the messages of finished quests go away
        page("tab", "horses", "class", "wild", "breed", "", "page", ""); shot("handbook_wild");
        page("breed", "zebra"); shot("handbook_zebra");
        page("page", "abilities"); shot("handbook_abilities");
        close();
    }

    /** The book keeps its place in a map of words. */
    @SuppressWarnings("unchecked")
    static void page(String... kv) {
        run(() -> { try {
            var f = mc.screen.getClass().getDeclaredField("state"); f.setAccessible(true);
            var m = (java.util.Map<String, String>) f.get(mc.screen);
            for (int i = 0; i < kv.length; i += 2) m.put(kv[i], kv[i + 1]);
        } catch (ReflectiveOperationException x) { log("book: " + x); } });
        sleep(700);
    }

    static final class NexusMenuAt { static final int MAIN = dev.convergence.nexus.NexusMenu.MAIN; }

    /** Brief 6: dozens of patterns, each there, and the same for an animal whenever it is asked. */
    static void patterns() {
        var of = new java.util.TreeMap<String, Integer>(); int[] bad = {0}; var lost = new java.util.TreeSet<String>();
        var ids = server(p -> { var l = new java.util.ArrayList<UUID>(); for (int i = 0; i < 900; i++) l.add(UUID.randomUUID()); return l; });
        run(() -> { for (int i = 0; i < ids.size(); i++) {
            var z = (icy.betterhorses.net.entity.BhBreedHorse) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(NEW)).create(mc.level); z.setUUID(ids.get(i)); z.bhSetCoat(i % 3);
            var r = mc.getEntityRenderDispatcher().getRenderer(z); String t = r.getTextureLocation(z).toString();
            if (!t.equals(r.getTextureLocation(z).toString())) bad[0]++;
            of.merge(t, 1, Integer::sum); if (mc.getResourceManager().getResource(r.getTextureLocation(z)).isEmpty()) lost.add(t);
            z.setBaby(true); var y = r.getTextureLocation(z); if (!y.getPath().endsWith(t.substring(t.lastIndexOf('/') + 1)) || !y.getPath().contains("/baby/")) bad[0]++; if (mc.getResourceManager().getResource(y).isEmpty()) lost.add(y.toString());
        } });
        check("dozens of patterns: " + of.size() + " among 900 zebras, the commonest " + java.util.Collections.max(of.values()) + " times", of.size() >= 60);
        check("each keeps its own, also as a foal: " + bad[0] + " not", bad[0] == 0);
        check("every picture is there: " + lost, lost.isEmpty());
        srv(p -> { p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); p.getInventory().clearContent(); p.teleportTo(p.serverLevel(), p.getX(), p.getY(), p.getZ(), 0, 12);
            for (int i = 0; i < 15; i++) { var z = (icy.betterhorses.net.entity.BhBreedHorse) make(p, NEW); z.moveTo(p.getX() + (i % 5 - 2) * 2.7, p.getY() + i / 5 * 2.1, p.getZ() + 6, 90, 0); z.setNoGravity(true); z.setYBodyRot(90); z.setYHeadRot(90); z.setNoAi(true); p.serverLevel().addFreshEntity(z); z.bhSetCoat(i / 5); } });
        run(() -> mc.options.hideGui = true); sleep(1800); shot("zebra_patterns"); run(() -> mc.options.hideGui = false);
    }

    static void look() {
        srv(p -> { p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); p.getInventory().clearContent(); });
        String[] rows = {"coats", "tack"};
        for (int r = 0; r < 2; r++) {
            int row = r;
            clear();
            srv(p -> {
                p.teleportTo(p.serverLevel(), p.getX(), p.getY(), p.getZ(), 0, 12);
                for (int i = 0; i < 3; i++) for (int young = 0; young < 2; young++) {
                    var z = (icy.betterhorses.net.entity.BhBreedHorse) make(p, NEW);
                    z.moveTo(p.getX() + (i - 1) * 2.6, p.getY(), p.getZ() + (young == 0 ? 4.6 : 2.6), 90, 0); z.setYBodyRot(90 + (i - 1) * 20); z.setYHeadRot(90 + (i - 1) * 20); z.setNoAi(true);
                    if (young == 1) z.setBaby(true);
                    p.serverLevel().addFreshEntity(z); z.bhSetCoat(i);
                    if (row == 1 && young == 0) {
                        z.tameWithName(p); z.equipSaddle(item(i == 0 ? "minecraft:saddle" : "icys-better-horses:upgraded_saddle", 1), null);
                        if (i == 1) z.setBodyArmorItem(item("minecraft:diamond_horse_armor", 1));
                        if (i == 2) { var g = data(z).bh_getGearContainer(); g.setItem(0, new ItemStack(Items.CHEST)); g.setItem(1, item("icys-better-horses:horse_hooves_gear", 1)); g.setItem(4, new ItemStack(Items.RED_CARPET)); }
                    }
                }
            });
            run(() -> { mc.options.hideGui = true; });
            sleep(1800); shot("zebra_" + rows[r]);
            run(() -> { mc.options.hideGui = false; });
        }
    }
}
