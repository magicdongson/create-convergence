package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** Boss Bags: every boss gives each of two fighters a bag and leaves nothing beside it; a bystander gets none; bags outlive lava, fire, explosions, the void, death, absence and a restart; no way of opening one twice.
 *  --part rules is everything but the round of all bosses, --part bosses only that round, --part cataclysm: only the bosses whose id starts so. */
final class LootBags {
    private static final int Y = -60;
    private static volatile ServerPlayer friend;

    static void main() {
        String part = System.getProperty("nexustest.part", "");
        create();
        close();
        srv(p -> {
            p.server.setDifficulty(Difficulty.NORMAL, true);
            p.serverLevel().setDayTime(6000);
            for (var a : List.of(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH)) p.getAttribute(a).setBaseValue(1000);
            p.setHealth(1000);
            p.setInvulnerable(true);
        });
        // nobody sends packets for the second player, so the test lets it live
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) -> { if (friend != null && friend.server == e.getServer() && e.getServer().getPlayerList().getPlayer(friend.getUUID()) == friend) friend.doTick(); });
        friend = server(p -> join(p.server, "Friend"));
        check("a second player is in the world", server(p -> p.server.getPlayerList().getPlayerCount()) == 2);
        if (part.isEmpty() || part.equals("rules")) rules();
        if (!part.equals("rules")) round(part.equals("bosses") ? "" : part);
        if ((part.contains("throwback") || part.equals("bosses")) && BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse("throwback:redstone_golem"))) throwback();
    }

    // ---- tools ----
    static ServerPlayer join(MinecraftServer server, String name) {
        var profile = new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name);
        var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false);
        var q = new ServerPlayer(server, server.overworld(), profile, cookie.clientInformation());
        var c = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        new io.netty.channel.embedded.EmbeddedChannel(c);
        net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(c);
        server.getProfileCache().add(profile);
        server.getPlayerList().placeNewPlayer(c, q, cookie);
        q.setInvulnerable(true);
        q.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
        q.setHealth(1000);
        return q;
    }

    /** All unopened bags, as they are saved. */
    static List<CompoundTag> ledger(MinecraftServer s) {
        try {
            var c = Class.forName("dev.convergence.bossbags.Ledger");
            var m = c.getDeclaredMethod("of", MinecraftServer.class);
            m.setAccessible(true);
            var l = (net.minecraft.world.level.saveddata.SavedData) m.invoke(null, s);
            return l.save(new CompoundTag(), s.registryAccess()).getList("bags", Tag.TAG_COMPOUND).stream().map(t -> (CompoundTag) t).toList();
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    private static List<CompoundTag> of(ServerPlayer p) { return ledger(p.server).stream().filter(b -> b.getUUID("owner").equals(p.getUUID())).toList(); }
    private static Map<String, Integer> inside(CompoundTag bag) {
        var m = new java.util.TreeMap<String, Integer>();
        for (Tag t : bag.getList("items", Tag.TAG_COMPOUND)) m.merge(((CompoundTag) t).getString("id"), ((CompoundTag) t).getInt("count"), Integer::sum);
        return m;
    }
    private static boolean bag(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals("bossbags:boss_bag"); }
    private static List<ItemStack> held(ServerPlayer p) {
        var l = new ArrayList<ItemStack>();
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (bag(p.getInventory().getItem(i))) l.add(p.getInventory().getItem(i));
        return l;
    }
    private static List<ItemEntity> lying(ServerLevel l, boolean bags) { return ((List<ItemEntity>) l.getEntities(EntityType.ITEM, e -> true).stream().map(e -> (ItemEntity) e).collect(Collectors.toList())).stream().filter(e -> bag(e.getItem()) == bags).toList(); }

    /** Nothing lies about, nobody has anything, no bag is open. */
    private static void clean() {
        srv(p -> {
            for (var e : p.serverLevel().getAllEntities()) if (!(e instanceof net.minecraft.world.entity.player.Player)) STALE.add(e);
            STALE.forEach(Entity::discard);
            STALE.clear();
            for (ServerPlayer q : p.server.getPlayerList().getPlayers()) { q.getInventory().clearContent(); q.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); q.removeAllEffects(); }
            try {
                var c = Class.forName("dev.convergence.bossbags.Ledger");
                var of = c.getDeclaredMethod("of", MinecraftServer.class); of.setAccessible(true);
                var f = c.getDeclaredField("bags"); f.setAccessible(true);
                ((Map<?, ?>) f.get(of.invoke(null, p.server))).clear();
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
            p.teleportTo(p.serverLevel(), 6.5, Y, 0.5, 90, 10);
            friend.teleportTo(p.serverLevel(), 6.5, Y, 5.5, 90, 10);
        });
        sleep(150);
    }
    private static final List<Entity> STALE = new ArrayList<>();

    private static LivingEntity spawn(ServerPlayer p, String id, double x, double y, double z) {
        var type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id));
        Mob m = (Mob) type.create(p.serverLevel());
        m.moveTo(x, y, z, 0, 0);
        m.finalizeSpawn(p.serverLevel(), p.serverLevel().getCurrentDifficultyAt(BlockPos.containing(x, y, z)), MobSpawnType.COMMAND, null);
        m.setPersistenceRequired();
        p.serverLevel().addFreshEntity(m);
        return m;
    }
    private static boolean hit(LivingEntity m, DamageSource s, float n) {
        float h = m.getHealth();
        m.invulnerableTime = 0;
        m.hurt(s, n);
        return m.getHealth() < h || m.isDeadOrDying();
    }
    private static DamageSource by(ServerPlayer p) { return p.damageSources().playerAttack(p); }
    private static ServerPlayer back() { return server(p -> p.server.getPlayerList().getPlayer(friend.getUUID())); }

    /** Both hit it, the player kills it. */
    private static LivingEntity together(ServerPlayer p, String id, double x) {
        var m = spawn(p, id, x, Y, 0.5);
        ((Mob) m).setNoAi(true);
        hit(m, by(friend), 8);
        hit(m, by(p), 8);
        hit(m, by(p), 100000);
        return m;
    }
    private static String all(ServerPlayer p) { return ledger(p.server).stream().map(b -> b.getString("owner_name") + " " + b.getString("state") + " " + inside(b)).toList().toString(); }

    // ---- the rules ----
    private static final String BOSS = "minecraft:elder_guardian";

    private static void rules() {
        shares(); credit(); pickup(); hazards(); full(); copies(); away(); death(); machines(); two(); forget(); looks(); restart();
    }

    private static void shares() {
        clean();
        String s = server(p -> {
            ServerPlayer watcher = join(p.server, "Watcher");
            watcher.teleportTo(p.serverLevel(), 4.5, Y, 3.5, 0, 0);
            var m = together(p, "minecraft:wither", 0.5);
            String r = "dead " + m.isDeadOrDying() + " | " + all(p) + " | watcher " + of(watcher).size() + " | loose " + lying(p.serverLevel(), false).size() + " bags lying " + lying(p.serverLevel(), true).size();
            p.server.getPlayerList().remove(watcher);
            return r;
        });
        check("the Wither gives both a nether star, the watcher nothing, and nothing lies beside the bags: " + s, s.contains("dead true") && s.contains("watcher 0") && s.contains("loose 0 bags lying 2") && s.split("minecraft:nether_star=1", -1).length == 3);
        clean();
        s = server(p -> { p.serverLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT).set(false, p.server); together(p, BOSS, 0.5); p.serverLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT).set(true, p.server); return all(p); });
        check("without doMobLoot there are no bags: " + s, s.equals("[]"));
        clean();
        s = server(p -> { var m = spawn(p, "minecraft:zombie", 0.5, Y, 0.5); m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD)); ((Mob) m).setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 2); hit(m, by(p), 1000); return all(p) + lying(p.serverLevel(), false).stream().map(e -> e.getItem().toString()).toList(); });
        check("an ordinary mob drops as ever: " + s, s.startsWith("[]") && s.contains("iron_sword"));
    }

    /** Who counts as a fighter. */
    private static void credit() {
        clean();
        String s = server(p -> {
            var m = spawn(p, BOSS, 0.5, Y, 0.5);
            ((Mob) m).setNoAi(true);
            // an arrow of the friend, and the player's wolf
            var arrow = new Arrow(p.serverLevel(), friend, new ItemStack(Items.ARROW), null);
            boolean a = hit(m, p.damageSources().arrow(arrow, friend), 5);
            var wolf = (net.minecraft.world.entity.animal.Wolf) spawn(p, "minecraft:wolf", 3, Y, 0.5);
            wolf.tame(p);
            boolean b = hit(m, p.damageSources().mobAttack(wolf), 5);
            boolean c = hit(m, p.damageSources().lava(), 100000);
            return a + " " + b + " " + c + " " + all(p) + " credit " + (m.getKillCredit() == null ? "nobody" : m.getKillCredit().getName().getString());
        });
        check("an arrow and a wolf count for their owners, and lava may finish it: " + s, s.startsWith("true true true") && s.contains("Friend") && s.contains(server(p -> p.getGameProfile().getName()) + " ") && !s.contains("credit nobody"));
        if (BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse("irons_spellbooks:summoned_zombie"))) {
            clean();
            s = server(p -> {
                var m = spawn(p, BOSS, 0.5, Y, 0.5);
                ((Mob) m).setNoAi(true);
                var z = spawn(p, "irons_spellbooks:summoned_zombie", 3, Y, 0.5);
                io.redspace.ironsspellbooks.capabilities.magic.SummonManager.setOwner(z, friend);
                hit(m, p.damageSources().mobAttack(z), 5);
                hit(m, by(p), 100000);
                return all(p);
            });
            check("a summon of Iron's Spells counts for its caster: " + s, s.contains("Friend"));
        }
    }

    private static void pickup() {
        clean();
        srv(p -> together(p, BOSS, 0.5));
        sleep(1500);
        shot("loot_two_bags");
        srv(p -> { for (var e : lying(p.serverLevel(), true)) { e.setNoPickUpDelay(); if (e.getItem().toString() != null && of(p).getFirst().getUUID("owner") != null) { e.setNoPickUpDelay(); } } });
        // everybody walks over every bag
        String s = server(p -> {
            for (var e : lying(p.serverLevel(), true)) { friend.moveTo(e.position()); e.playerTouch(friend); }
            int f = held(friend).size(), left = lying(p.serverLevel(), true).size();
            for (var e : lying(p.serverLevel(), true)) e.playerTouch(p);
            return "friend " + f + " left " + left + " player " + held(p).size() + " left " + lying(p.serverLevel(), true).size();
        });
        check("each picks up only their own bag: " + s, s.equals("friend 1 left 1 player 1 left 0"));
        // the player's bag in the friend's pocket, opened by the friend
        s = server(p -> {
            ItemStack mine = held(p).getFirst();
            p.getInventory().clearContent();
            friend.getInventory().clearContent();
            friend.setItemInHand(InteractionHand.MAIN_HAND, mine);
            friend.gameMode.useItem(friend, friend.serverLevel(), mine, InteractionHand.MAIN_HAND);
            return "bags of the player " + of(p).size() + ", friend holds " + friend.getInventory().items.stream().filter(i -> !i.isEmpty()).toList();
        });
        check("a friend cannot open it: " + s, s.contains("player 1") && s.contains("boss_bag"));
        boolean home = until(() -> server(p -> held(p).size() == 1 && held(friend).isEmpty()), 6000);
        check("and it goes back to its owner by itself", home);
    }

    private static void hazards() {
        for (String what : List.of("lava", "fire", "explosion", "cactus", "void", "age", "kill")) {
            clean();
            srv(p -> { together(p, BOSS, 0.5); for (var e : lying(p.serverLevel(), true)) if (e.getItem().toString() != null) e.setPickUpDelay(32767); });
            srv(p -> {
                var l = p.serverLevel();
                var box = new BlockPos(20, Y, 20);
                for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = 0; y < 2; y++) l.setBlockAndUpdate(box.offset(x, y, z), (x == 0 && z == 0 ? Blocks.AIR : Blocks.STONE).defaultBlockState());
                if (what.equals("lava")) l.setBlockAndUpdate(box, Blocks.LAVA.defaultBlockState());
                if (what.equals("fire")) { l.setBlockAndUpdate(box.below(), Blocks.NETHERRACK.defaultBlockState()); l.setBlockAndUpdate(box, Blocks.FIRE.defaultBlockState()); }
                if (what.equals("cactus")) { l.setBlockAndUpdate(box.below(), Blocks.SAND.defaultBlockState()); l.setBlockAndUpdate(box, Blocks.CACTUS.defaultBlockState()); }
                for (var e : lying(l, true)) {
                    e.setDeltaMovement(0, 0, 0);
                    e.teleportTo(20.5, Y + (what.equals("cactus") ? 1.1 : 0.1), 20.5);
                    if (what.equals("void")) e.teleportTo(20.5, l.getMinBuildHeight() - 30, 20.5);
                    if (what.equals("kill")) e.discard();
                }
                if (what.equals("explosion")) for (int i = 0; i < 3; i++) l.explode(null, 20.5, Y + 0.3, 20.5, 6, net.minecraft.world.level.Level.ExplosionInteraction.TNT);
            });
            sleep(what.equals("age") ? 1000 : 6000);
            if (what.equals("age")) srv(p -> { for (var e : lying(p.serverLevel(), true)) for (int i = 0; i < 7000; i++) e.tick(); });
            String s = server(p -> "lying " + lying(p.serverLevel(), true).size() + ", held " + held(p).size() + "+" + held(friend).size() + ", in the ledger " + ledger(p.server).size());
            if (what.equals("void")) check("out of the void the bags come to their owners: " + s, s.equals("lying 0, held 1+1, in the ledger 2"));
            else if (what.equals("kill")) {
                // as if five minutes went by
                srv(p -> { p.serverLevel().setDayTime(18000); ((net.minecraft.world.level.storage.ServerLevelData) p.server.overworld().getLevelData()).setGameTime(p.server.overworld().getGameTime() + 6100); });
                boolean back = until(() -> server(p -> held(p).size() == 1 && held(friend).size() == 1), 8000);
                check("bags somebody deleted from the world come back after five minutes: before " + s, back && s.startsWith("lying 0, held 0+0"));
            } else check("bags outlast " + what + ": " + s, s.equals("lying 2, held 0+0, in the ledger 2"));
        }
        srv(p -> { for (int x = -9; x <= 9; x++) for (int z = -9; z <= 9; z++) for (int y = -3; y < 4; y++) p.serverLevel().setBlockAndUpdate(new BlockPos(20 + x, Y + y, 20 + z), (y < -1 ? Blocks.DIRT : y == -1 ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState()); });
    }

    /** Puts a bag with these items into the player's hand. */
    private static ItemStack inHand(ServerPlayer p) {
        together(p, "minecraft:wither", 0.5);
        for (var e : lying(p.serverLevel(), true)) { e.setNoPickUpDelay(); e.playerTouch(p); e.playerTouch(friend); }
        ItemStack s = held(p).getFirst();
        p.getInventory().items.replaceAll(i -> i == s ? ItemStack.EMPTY : i);
        p.setItemInHand(InteractionHand.MAIN_HAND, s);
        return s;
    }
    private static int stars(ServerPlayer p) { return p.getInventory().countItem(Items.NETHER_STAR); }
    private static void use(ServerPlayer p) { p.gameMode.useItem(p, p.serverLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND); }

    private static void full() {
        clean();
        String s = server(p -> { inHand(p); use(p); return "stars " + stars(p) + " bags " + held(p).size() + " ledger " + of(p).size(); });
        check("opening gives the loot and uses up the bag: " + s, s.equals("stars 1 bags 0 ledger 0"));
        clean();
        s = server(p -> {
            inHand(p);
            int sel = p.getInventory().selected;
            for (int i = 0; i < 36; i++) if (i != sel) p.getInventory().items.set(i, new ItemStack(Items.DIRT, 64));
            use(p);
            return "stars " + stars(p) + " bags " + held(p).size() + " ledger " + of(p).size();
        });
        check("in a full inventory the one item takes the bag's place: " + s, s.equals("stars 1 bags 0 ledger 0"));
        clean();
        // two kinds of loot, one slot
        s = server(p -> {
            inHand(p);
            add(p, new ItemStack(Items.DIAMOND, 5));
            int sel = p.getInventory().selected;
            for (int i = 0; i < 36; i++) if (i != sel) p.getInventory().items.set(i, new ItemStack(Items.DIRT, 64));
            use(p);
            String a = "stars " + stars(p) + " diamonds " + p.getInventory().countItem(Items.DIAMOND) + " bags " + held(p).size() + " ledger " + of(p).size() + " " + of(p).getFirst().getString("state");
            p.getInventory().items.set(sel == 5 ? 6 : 5, ItemStack.EMPTY);
            return a;
        });
        boolean came = until(() -> server(p -> held(p).size() == 1), 6000);
        String t = server(p -> { p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY); ItemStack b = held(p).getFirst(); int at = p.getInventory().items.indexOf(b); p.getInventory().selected = at < 9 ? at : 0; use(p); return "stars " + stars(p) + " diamonds " + p.getInventory().countItem(Items.DIAMOND) + " ledger " + of(p).size(); });
        check("what does not fit stays in the bag, which comes back when there is room: " + s + ", then " + t, s.startsWith("stars 1 diamonds 0 bags 0 ledger 1 WAITING") && came && t.equals("stars 1 diamonds 5 ledger 0"));
        clean();
        s = server(p -> {
            inHand(p);
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            add(p, new ItemStack(Items.DIAMOND, 5));
            int sel = p.getInventory().selected;
            for (int i = 0; i < 36; i++) if (i != sel) p.getInventory().items.set(i, new ItemStack(Items.DIRT, 64));
            use(p);
            return "stars " + stars(p) + " diamonds " + p.getInventory().countItem(Items.DIAMOND) + " left " + of(p).stream().map(LootBags::inside).toList();
        });
        check("in Creative nothing is swallowed: " + s, s.equals("stars 1 diamonds 0 left [{minecraft:diamond=5}]"));
    }

    /** More loot into the player's bag. */
    @SuppressWarnings("unchecked")
    private static void add(ServerPlayer p, ItemStack s) {
        try {
            var c = Class.forName("dev.convergence.bossbags.Ledger");
            var of = c.getDeclaredMethod("of", MinecraftServer.class); of.setAccessible(true);
            var m = c.getDeclaredMethod("of", UUID.class); m.setAccessible(true);
            Object bag = ((List<Object>) m.invoke(of.invoke(null, p.server), p.getUUID())).getFirst();
            var f = bag.getClass().getDeclaredField("items"); f.setAccessible(true);
            ((List<ItemStack>) f.get(bag)).add(s);
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }

    private static void copies() {
        clean();
        String s = server(p -> {
            ItemStack b = inHand(p);
            b.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Dirt"));
            p.getInventory().add(b.copy());
            p.getInventory().add(b.copy());
            p.setItemInHand(InteractionHand.OFF_HAND, b.copy());
            p.gameMode.useItem(p, p.serverLevel(), p.getOffhandItem(), InteractionHand.OFF_HAND);
            use(p);
            return "stars " + stars(p) + " ledger " + of(p).size();
        });
        boolean gone = until(() -> server(p -> held(p).isEmpty()), 4000);
        check("a renamed bag with three copies, two opened in the same tick: " + s + ", the copies fall to dust " + gone, s.equals("stars 1 ledger 0") && gone);
        clean();
        s = server(p -> {
            inHand(p);
            // left in a chest, then called back: the one in the chest is void
            p.serverLevel().setBlockAndUpdate(new BlockPos(10, Y, 10), Blocks.CHEST.defaultBlockState());
            var chest = (net.minecraft.world.Container) p.serverLevel().getBlockEntity(new BlockPos(10, Y, 10));
            chest.setItem(0, p.getMainHandItem().copy());
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withSuppressedOutput(), "bossbags recall");
            String a = "held " + held(p).size();
            use2(p, held(p).getFirst());
            use2(p, chest.getItem(0).copy());
            return a + " stars " + stars(p) + " ledger " + of(p).size();
        });
        check("a recalled bag opens once, the old one in the chest not at all: " + s, s.equals("held 1 stars 1 ledger 0"));
    }
    private static void use2(ServerPlayer p, ItemStack s) { p.getInventory().items.replaceAll(i -> i == s ? ItemStack.EMPTY : i); p.getInventory().selected = p.getInventory().getSuitableHotbarSlot(); p.setItemInHand(InteractionHand.MAIN_HAND, s); use(p); }

    /** The friend is far away, in another dimension, or not there at all. */
    private static void away() {
        clean();
        srv(p -> { var m = spawn(p, BOSS, 0.5, Y, 0.5); ((Mob) m).setNoAi(true); hit(m, by(friend), 8); friend.teleportTo(p.server.getLevel(net.minecraft.world.level.Level.NETHER), 0.5, 100, 0.5, 0, 0); hit(m, by(p), 100000); });
        check("a fighter who left for the Nether gets the bag there: " + server(LootBags::all), until(() -> server(p -> held(friend).size() == 1), 6000));
        clean();
        String s = server(p -> {
            var m = spawn(p, BOSS, 0.5, Y, 0.5);
            ((Mob) m).setNoAi(true);
            hit(m, by(friend), 8);
            p.server.getPlayerList().remove(friend);
            hit(m, by(p), 100000);
            return all(p);
        });
        check("one who logged off before the end has a bag that waits: " + s, s.contains("Friend WAITING {"));
        sleep(3000);
        friend = server(p -> join(p.server, "Friend"));
        check("and gets it at the next login", until(() -> server(p -> held(friend).size() == 1 && of(friend).size() == 1), 6000));
    }

    private static void death() {
        clean();
        srv(p -> { inHand(p); friend.setInvulnerable(false); friend.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(20); });
        String s = server(p -> { friend.hurt(p.damageSources().fellOutOfWorld(), 1e6F); return "dead " + friend.isDeadOrDying() + " bags lying " + lying(p.serverLevel(), true).size() + " " + all(p); });
        check("a bag does not lie by its dead owner: " + s, s.startsWith("dead true bags lying 0") && s.contains("Friend WAITING"));
        sleep(2500);
        check("and does not come to a dead player", server(p -> held(friend).isEmpty()));
        srv(p -> { friend = p.server.getPlayerList().respawn(friend, false, Entity.RemovalReason.KILLED); friend.setInvulnerable(true); });
        check("it is back after the respawn", until(() -> server(p -> held(friend).size() == 1), 6000));
    }

    private static void machines() {
        clean();
        String s = server(p -> {
            var fake = FakePlayerFactory.get(p.serverLevel(), new GameProfile(UUID.nameUUIDFromBytes("m".getBytes()), "Machine"));
            var m = spawn(p, "minecraft:wither", 0.5, Y, 0.5);
            ((Mob) m).setNoAi(true);
            hit(m, by(fake), 100000);
            return all(p) + " loose " + lying(p.serverLevel(), false).stream().map(e -> e.getItem().toString()).toList();
        });
        check("a boss only a machine has hurt drops its loot as before: " + s, s.startsWith("[] loose [1 minecraft:nether_star]"));
        clean();
        s = server(p -> {
            var fake = FakePlayerFactory.get(p.serverLevel(), new GameProfile(UUID.nameUUIDFromBytes("m".getBytes()), "Machine"));
            var m = spawn(p, "minecraft:wither", 0.5, Y, 0.5);
            ((Mob) m).setNoAi(true);
            hit(m, by(friend), 8);
            hit(m, by(fake), 100000);
            return all(p) + " loose " + lying(p.serverLevel(), false).size();
        });
        check("one a player hurt and a machine killed gives the player the bag: " + s, s.contains("Friend") && s.contains("nether_star=1") && s.endsWith("loose 0"));
    }

    private static void two() {
        clean();
        String s = server(p -> {
            var a = spawn(p, "minecraft:wither", 0.5, Y, 0.5); var b = spawn(p, BOSS, 2.5, Y, 0.5);
            for (var m : List.of(a, b)) { ((Mob) m).setNoAi(true); hit(m, by(friend), 8); }
            hit(a, by(p), 100000); hit(b, by(friend), 100000);
            // a block that breaks right beside them in the same tick
            p.serverLevel().setBlockAndUpdate(new BlockPos(1, Y, 2), Blocks.DIRT.defaultBlockState());
            p.serverLevel().destroyBlock(new BlockPos(1, Y, 2), true);
            return all(p) + " loose " + lying(p.serverLevel(), false).stream().map(e -> e.getItem().toString()).toList();
        });
        check("two bosses in one tick keep their loot apart: " + s, s.contains("loose [1 minecraft:dirt]") && server(p -> of(p).size() == 1 && of(friend).size() == 2));
    }

    private static void forget() {
        clean();
        String s = server(p -> {
            var m = spawn(p, BOSS, 0.5, Y, 0.5);
            ((Mob) m).setNoAi(true);
            hit(m, by(friend), 8);
            m.setHealth(m.getMaxHealth());
            m.getPersistentData().getCompound("bossbags").putLong("last", p.serverLevel().getGameTime() - 6100);
            hit(m, by(p), 100000);
            return all(p);
        });
        check("a boss that healed and was left alone for five minutes has forgotten the first fighter: " + s, !s.contains("Friend") && !s.equals("[]"));
    }

    /** The twelve pictures in the inventory, with their descriptions, for a person to look at. */
    private static void looks() {
        clean();
        srv(p -> {
            int i = 9;
            for (String id : List.of("cataclysm:ignis", "cataclysm:scylla", "minecraft:ender_dragon", "minecraft:wither", "cataclysm:the_harbinger", "cataclysm:ancient_remnant", "thaumaturge:eldritch_warden", "ars_nouveau:wilden_boss", "legendary_monsters:frostbitten_golem", "legendary_monsters:cloud_golem", "minecraft:warden", "minecraft:elder_guardian")) {
                if (!BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(id))) continue;
                p.getInventory().setItem(i++, make(p, id));
            }
        });
        sleep(400);
        run(() -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        sleep(800);
        shot("loot_looks");
        close();
    }
    private static ItemStack make(ServerPlayer p, String id) {
        try {
            var L = Class.forName("dev.convergence.bossbags.Ledger"); var K = Class.forName("dev.convergence.bossbags.Kinds"); var k = Class.forName("dev.convergence.bossbags.Kinds$Kind");
            var of = L.getDeclaredMethod("of", MinecraftServer.class); of.setAccessible(true);
            var kind = K.getDeclaredMethod("of", Entity.class); kind.setAccessible(true);
            var add = L.getDeclaredMethod("add", UUID.class, UUID.class, String.class, k, List.class); add.setAccessible(true);
            Object b = add.invoke(of.invoke(null, p.server), UUID.randomUUID(), p.getUUID(), p.getGameProfile().getName(), kind.invoke(null, BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id)).create(p.serverLevel())), List.of(new ItemStack(Items.DIRT)));
            var item = b.getClass().getDeclaredMethod("item"); item.setAccessible(true);
            var st = b.getClass().getDeclaredField("state"); st.setAccessible(true);
            for (Object c : st.getType().getEnumConstants()) if (c.toString().equals("HELD")) st.set(b, c);
            return (ItemStack) item.invoke(b);
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }

    /** Hurt by two, then the world is closed; the friend never comes back to the fight. A bag from before is there, too. */
    private static void restart() {
        clean();
        // Tyros gives his loot eight seconds after his death: the world closes in between
        boolean tyros = BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse("irons_spellbooks:fire_boss"));
        LivingEntity[] t = new LivingEntity[1];
        if (tyros) {
            srv(p -> t[0] = spawn(p, "irons_spellbooks:fire_boss", -8.5, Y, 0.5));
            for (int i = 0; i < 300; i++) { if (server(p -> { if (i0(t[0], friend)) hit(t[0], by(friend), 6); if (i0(t[0], p)) hit(t[0], by(p), 6); else if (!i0(t[0], friend)) { t[0].setHealth(1); hit(t[0], by(p), 1000); } return t[0].isDeadOrDying(); })) break; sleep(100); }
        }
        UUID boss = server(p -> { inHand(p); var m = spawn(p, BOSS, 0.5, Y, 0.5); ((Mob) m).setNoAi(true); hit(m, by(friend), 8); hit(m, by(p), 8); p.server.getPlayerList().remove(friend); return m.getUUID(); });
        String before = server(LootBags::rest);
        run(() -> { mc.level.disconnect(); mc.disconnect(new net.minecraft.client.gui.screens.TitleScreen()); });
        until(() -> mc.getSingleplayerServer() == null, 60000);
        sleep(1500);
        run(() -> mc.createWorldOpenFlows().openWorld("nexustest", () -> {}));
        inWorld("the world opens again");
        String after = server(LootBags::rest);
        check("unopened bags are the same after a restart: " + before + " -> " + after, count(before) == 2 && count(after) == 2 && after.split("nether_star=1", -1).length == 3);
        String s = server(p -> { var m = (LivingEntity) p.serverLevel().getEntity(boss); if (m == null) return "the boss is gone"; hit(m, by(p), 100000); return rest(p); });
        check("and the boss still knows who fought it before: " + s, s.contains("Friend WAITING {") && count(s) == 4);
        if (tyros) {
            boolean came = until(() -> server(p -> ledger(p.server).stream().filter(b -> b.getString("boss").endsWith("fire_boss")).count() == 2), 15000);
            check("Tyros died before the restart and gives his loot after it: " + server(p -> ledger(p.server).stream().filter(b -> b.getString("boss").endsWith("fire_boss")).map(b -> b.getString("owner_name") + " " + inside(b)).toList()), came);
        }
        friend = server(p -> join(p.server, "Friend"));
        check("the friend gets both bags at the next login", until(() -> server(p -> held(friend).size() == (tyros ? 3 : 2)), 6000));
        s = server(p -> { ItemStack b = held(p).stream().filter(i -> i.getHoverName().getString().contains("Wither")).findFirst().orElse(held(p).getFirst()); use2(p, b); return "stars " + stars(p); });
        check("a bag from before the restart opens: " + s, s.equals("stars 1"));
    }
    private static String rest(ServerPlayer p) { return ledger(p.server).stream().filter(x -> !x.getString("boss").endsWith("fire_boss")).map(x -> x.getString("owner_name") + " " + x.getString("state") + " " + inside(x)).toList().toString(); }
    /** Has this player not hurt it yet? */
    private static boolean i0(LivingEntity m, ServerPlayer p) { return m.getPersistentData().getCompound("bossbags").getList("who", Tag.TAG_COMPOUND).stream().noneMatch(x -> ((CompoundTag) x).getUUID("id").equals(p.getUUID())); }
    private static int count(String s) { return s.split("\\{", -1).length - 1; }

    // ---- every boss ----
    private static void round(String only) {
        List<String> ids = server(p -> p.server.getResourceManager().listResources("bossbags", r -> r.getPath().endsWith(".json")).keySet().stream()
                .map(r -> r.getNamespace() + ":" + r.getPath().substring("bossbags/".length(), r.getPath().length() - 5)).filter(i -> java.util.Arrays.stream(only.split(",")).anyMatch(i::startsWith)).sorted().toList());
        List<String> done = new ArrayList<>(), missing = new ArrayList<>();
        for (String id : ids) {
            if (id.endsWith(":deadclogger")) { done.add(id); continue; }  // comes with the Clogger
            boolean elite = id.startsWith("worldtiers:");
            if (!elite && !BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(id))) { missing.add(id); continue; }
            try { if (one(id, elite)) done.add(id); } catch (RuntimeException x) { check(id + " threw " + x, false); x.printStackTrace(); }
        }
        log("not installed here: " + missing);
        check(done.size() + " bosses went through, of " + (ids.size() - missing.size()), done.size() == ids.size() - missing.size());
    }

    private static boolean one(String id, boolean elite) {
        clean();
        LivingEntity[] boss = new LivingEntity[1];
        srv(p -> {
            if (elite) {
                p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withSuppressedOutput(), "worldtiers elite " + id.substring(11) + " 0 " + Y + " 0");
                for (var e : p.serverLevel().getAllEntities()) if (e instanceof LivingEntity l && l.getPersistentData().getString("worldtiers:elite").equals(id.substring(11))) boss[0] = l;
            } else {
                if (id.endsWith(":the_leviathan")) fill(p, "water");  // cannot be hurt on land
                boss[0] = spawn(p, id, 0.5, Y + (id.endsWith("dragon") ? 20 : 0), 0.5);
                // Cataclysm's structures hold some asleep
                if (id.startsWith("cataclysm:")) { var t = boss[0].saveWithoutId(new CompoundTag()); for (String s : List.of("Is_Act", "Act", "has_necklace", "Awaken")) if (t.contains(s)) t.putBoolean(s, true); boss[0].load(t); }
            }
        });
        LivingEntity m = boss[0];
        if (id.startsWith("legendary_monsters:")) srv(p -> { var s = m.saveWithoutId(new CompoundTag()); if (s.contains("is_Sleep")) { s.putBoolean("is_Sleep", false); m.load(s); } });
        if (m == null) { check(id + " did not come", false); return false; }
        sleep(600);
        if (id.endsWith(":fold_warden")) for (int i = 0; i < 60; i++) { srv(p -> m.setHealth(200)); sleep(100); }  // its shield is gone below half its health
        // both hit it, then it falls; many cannot be hurt for some moments
        boolean f = false, me = false;
        for (int i = 0; i < 300 && !(f && me); i++) {
            if (!f) f = server(p -> { keep(p, m); return hit(m, by(friend), 6); });
            if (!me) me = server(p -> hit(m, by(p), 6));
            if (!(f && me)) sleep(100);
        }
        boolean dead = false;
        for (int i = 0; i < (id.startsWith("legendary_monsters:") ? 1200 : 400) && !dead; i++) {
            boolean close = i > 60 && i % 5 == 0;  // some refuse hits from far away or from another height
            dead = server(p -> { keep(p, m); if (close) for (ServerPlayer q : List.of(p, friend)) q.teleportTo(m.getX() + 2, m.getY(), m.getZ()); if (m.getHealth() > 2 && !(m instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon)) m.setHealth(2); hit(m, by(p), 1000); return m.isDeadOrDying() || m.isRemoved(); });
            // those of Legendary Monsters fall asleep and heal when they have nobody to attack, and nobody can attack the test's players
            if (!dead && i > 60 && id.startsWith("legendary_monsters:")) dead = server(p -> {
                var s = m.saveWithoutId(new CompoundTag());
                if (s.getBoolean("is_Sleep")) { s.putBoolean("is_Sleep", false); m.load(s); }
                if (m instanceof net.minecraft.world.entity.Mob mob) mob.setTarget(p);
                m.invulnerableTime = 0;
                m.hurt(new DamageSource(p.damageSources().genericKill().typeHolder(), p, p), 100000);
                return m.isDeadOrDying() || m.isRemoved();
            });
            if (!dead) sleep(100);
        }
        // its loot may come only when it has finished dying
        until(() -> server(p -> m.isRemoved()), 25000);
        sleep(300);
        // the Clogger leaves a corpse, and that holds the loot
        if (id.endsWith(":clogger")) for (int i = 0; i < 100; i++) {
            boolean more = server(p -> { var l = p.serverLevel().getEntitiesOfClass(LivingEntity.class, new AABB(-30, Y - 5, -30, 30, Y + 20, 30), e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals("deadclogger") && e.isAlive()); l.forEach(e -> { e.setHealth(1); hit(e, by(p), 1000); }); return !l.isEmpty(); });
            if (!more && i > 20) break;
            sleep(100);
        }
        String kills = server(p -> String.join(" + ", of(p).stream().map(b -> inside(b).toString()).toList())), other = server(p -> String.join(" + ", of(friend).stream().map(b -> inside(b).toString()).toList()));
        String loose = server(p -> lying(p.serverLevel(), false).stream().filter(e -> !e.getItem().is(net.minecraft.tags.ItemTags.SMALL_FLOWERS) && !e.getItem().is(Items.DIRT) && !e.getItem().is(Items.WHEAT_SEEDS)).map(e -> e.getItem().toString()).toList().toString());
        int n = server(p -> of(p).size()), k = server(p -> of(friend).size());
        boolean nothing = id.endsWith(":eldritch_hierophant");  // its table is empty, the reward comes from the Reliquary of the maze
        boolean ok = f && me && dead && (n == 1 && k == 1 || nothing && n == 0 && k == 0) && loose.equals("[]");
        if (id.endsWith(":the_leviathan")) srv(p -> fill(p, "air"));
        srv(p -> lying(p.serverLevel(), true).stream().findFirst().ifPresent(e -> {
            for (var o : lying(p.serverLevel(), true)) o.setPos(e.getX() + (o == e ? 0 : 1.2), e.getY(), e.getZ());
            p.connection.teleport(e.getX() + 0.6, e.getY() + 0.1, e.getZ() - 2.6, 0, 14);
        }));
        sleep(350);
        shot("loot_boss_" + id.replace(':', '_'));
        check(id + (f && me ? "" : " (hits landed: friend " + f + ", player " + me + ")") + (dead ? "" : " DID NOT DIE at " + m.getHealth()) + ": killer " + kills + " | friend " + other + " | beside the bags " + loose, ok);
        return ok;
    }
    /** Throwback gives treasure bags of its own to everybody around: none may appear, and who only watched gets nothing. */
    private static void throwback() {
        ServerPlayer watcher = server(p -> join(p.server, "Watcher"));
        for (String id : List.of("throwback:redstone_golem", "throwback:frightener", "throwback:hellmuncher_head", "minecraft:wither")) {
            clean();
            LivingEntity[] b = new LivingEntity[2];
            srv(p -> { watcher.teleportTo(5, Y, 5); b[0] = spawn(p, id, 0.5, Y, 0.5); });
            sleep(1500);
            // the worm is hit on its body
            if (id.endsWith("_head")) srv(p -> { for (var e : p.serverLevel().getAllEntities()) if (e.getPersistentData().getString("HeadUUID").equals(b[0].getStringUUID()) && e instanceof LivingEntity l) b[1] = l; });
            LivingEntity at = b[1] == null ? b[0] : b[1];
            for (int i = 0; i < 100 && server(p -> i0(b[0], friend)); i++) { srv(p -> { keep(p, b[0]); hit(at, by(friend), 6); }); sleep(100); }
            for (int i = 0; i < 100 && server(p -> !b[0].isDeadOrDying()); i++) { srv(p -> { b[0].setHealth(1); hit(b[0], by(p), 1000); }); sleep(100); }
            until(() -> server(p -> b[0].isRemoved()), 25000);
            sleep(300);
            String s = server(p -> of(p).stream().map(LootBags::inside).toList() + " | friend " + of(friend).stream().map(LootBags::inside).toList() + " | watcher " + of(watcher).size() + " | treasure bags " + treasure(p.server));
            // the client plays the death with the boss's own code
            int ghosts = client(() -> { int n = 0; for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) if (tb(mc.player.getInventory().getItem(i))) n++; return n; });
            check(id + ": no ghost of a treasure bag on the client: " + ghosts, ghosts == 0);
            check(id + (b[1] == null ? "" : ", hit on its body by the friend") + ", with a watcher: " + s, server(p -> of(p).size() == 1 && of(friend).size() == 1 && of(watcher).isEmpty() && treasure(p.server) == 0) && s.contains("throwback:"));
        }
        clean();
        LivingEntity[] g = new LivingEntity[1];
        srv(p -> { g[0] = spawn(p, "throwback:redstone_golem", 0.5, Y, 0.5); g[0].setHealth(1); });
        sleep(300);
        srv(p -> g[0].hurt(p.damageSources().genericKill(), 10000));
        sleep(600);
        String s = server(p -> "bags " + ledger(p.server).size() + ", on the ground " + lying(p.serverLevel(), false).stream().map(e -> e.getItem().toString()).toList() + ", treasure bags " + treasure(p.server));
        check("a golem nobody fought leaves its loot once, in the open: " + s, s.startsWith("bags 0") && s.endsWith("treasure bags 0") && s.contains("throwback:"));
    }
    private static int treasure(MinecraftServer s) {
        int n = 0;
        for (var p : s.getPlayerList().getPlayers()) for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (tb(p.getInventory().getItem(i))) n++;
        for (var e : s.overworld().getAllEntities()) if (e instanceof ItemEntity i && tb(i.getItem())) n++;
        return n;
    }
    private static boolean tb(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).toString().startsWith("throwback:treasure_bag"); }
    private static void fill(ServerPlayer p, String what) {
        for (int y = 0; y < 14; y += 7) p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withSuppressedOutput(), "fill -24 " + (Y + y) + " -24 24 " + (Y + y + 6) + " 24 " + what);
    }
    /** The two stay near, unhurt. */
    private static void keep(ServerPlayer p, LivingEntity m) {
        for (ServerPlayer q : List.of(p, friend)) { q.setHealth(q.getMaxHealth()); q.fallDistance = 0; if (q.distanceToSqr(m) > 30 * 30 || q.getY() < Y - 2) q.teleportTo(m.getX() + 6, Y, m.getZ()); }
    }
}
