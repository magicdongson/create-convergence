package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Kills by poison, fire and everything else that hurts over time count for the player who caused it, long after the last hit, and never for one who did not.
 *  Every creature here waits more than five seconds (as long as the game remembers a hit) before it may die. --part effects: only the round of all effects. */
final class DotKills {
    private static final int Y = -60;
    private static final int WAIT = 130;

    enum Who { PLAYER, PET, NOBODY }

    /** One creature and what is to come of it. */
    private static final class Case {
        final String name; final Who want; int id; UUID uuid; boolean ends = true;
        int deaths, drops; String type = ""; Entity by, direct; boolean recent, xpTold; LivingEntity credit; Entity xpFor; int xp;
        Case(String name, Who want) { this.name = name; this.want = want; }
    }
    private static final Map<UUID, Case> CASES = new HashMap<>();
    /** Put on whoever is hurt by this one, with no word about who does it, as many mods do. */
    private static final Map<UUID, MobEffectInstance> ON_HIT = new HashMap<>();
    private static final Map<UUID, MobEffectInstance> ON_SELF = new HashMap<>();
    /** What came out of a damage event while the creature was hurt for others to read. */
    private static int hitsByPlayer;
    private static String words = "";

    static void main() throws Exception {
        String part = System.getProperty("nexustest.part", "");
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> {
            var by = e.getSource().getEntity();
            if (by != null && ON_HIT.get(by.getUUID()) instanceof MobEffectInstance i && CASES.containsKey(e.getEntity().getUUID())) e.getEntity().addEffect(new MobEffectInstance(i));
            if (by instanceof ServerPlayer && CASES.containsKey(e.getEntity().getUUID())) hitsByPlayer++;
        });
        NeoForge.EVENT_BUS.addListener((EntityTickEvent.Post e) -> { if (e.getEntity() instanceof LivingEntity l && ON_SELF.remove(l.getUUID()) instanceof MobEffectInstance i) l.addEffect(i); });
        NeoForge.EVENT_BUS.addListener((LivingDeathEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer f) words = f.getCombatTracker().getDeathMessage().getString();
            if (!(CASES.get(e.getEntity().getUUID()) instanceof Case c) || e.getEntity().level().isClientSide) return;
            c.deaths++; c.type = e.getSource().getMsgId(); c.by = e.getSource().getEntity(); c.direct = e.getSource().getDirectEntity(); c.credit = e.getEntity().getKillCredit();
        });
        NeoForge.EVENT_BUS.addListener((LivingDropsEvent e) -> { if (CASES.get(e.getEntity().getUUID()) instanceof Case c) { c.recent = e.isRecentlyHit(); c.drops++; } });
        NeoForge.EVENT_BUS.addListener((LivingExperienceDropEvent e) -> { if (CASES.get(e.getEntity().getUUID()) instanceof Case c) { c.xpFor = e.getAttackingPlayer(); c.xp = e.getDroppedExperience(); } });
        create();
        close();
        run(() -> { mc.options.renderDistance().set(8); mc.options.simulationDistance().set(8); }); // creatures further away have no turns
        sleep(3000);
        srv(p -> {
            p.server.setDifficulty(Difficulty.NORMAL, true);
            p.serverLevel().setDayTime(18000);
            p.setInvulnerable(true);
            p.teleportTo(p.serverLevel(), 0.5, Y, 0.5, 0, 0);
        });
        if (!part.equals("effects")) { ways(); sweep(); boss(); death(); }
        effects();
        sweep();
        if (ModList.get().isLoaded("ftbquests")) Quests2.kill();
    }

    // ---- tools ----
    private static int column;
    /** A creature in a place of its own that does nothing and has so much health that it does not die yet. */
    private static <T extends Mob> T put(ServerPlayer p, EntityType<T> type, Case c) {
        ServerLevel l = p.serverLevel();
        T m = type.create(l);
        int x, z;
        do { x = -30 + column % 21 * 3; z = -33 + column / 21 * 3; column++; } while (Math.abs(x) < 5 && Math.abs(z) < 5); // all near enough to the player to have their turns
        for (BlockPos b : BlockPos.betweenClosed(x - 1, Y, z - 1, x + 1, Y + 3, z + 1)) l.setBlock(b, b.getX() == x && b.getZ() == z && b.getY() < Y + 3 ? Blocks.AIR.defaultBlockState() : Blocks.GLASS.defaultBlockState(), 2);
        m.moveTo(x + .5, Y, z + .5, 0, 0);
        m.setNoAi(true);
        m.setPersistenceRequired();
        m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        m.setHealth(1000);
        l.addFreshEntity(m);
        if (c != null) { c.id = m.getId(); c.uuid = m.getUUID(); CASES.put(m.getUUID(), c); }
        return m;
    }

    private static LivingEntity of(ServerPlayer p, Case c) { return p.serverLevel().getEntity(c.uuid) instanceof LivingEntity l ? l : null; }
    private static void ticks(int n) { long from = server(p -> p.serverLevel().getGameTime()); for (int i = 0; i < 600 && server(p -> p.serverLevel().getGameTime()) < from + n; i++) sleep(100); }
    private static MobEffectInstance wither(int ticks, int strength) { return new MobEffectInstance(MobEffects.WITHER, ticks, strength); }
    private static Holder<net.minecraft.world.item.enchantment.Enchantment> ench(ServerPlayer p, net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> k) { return p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(k); }

    private static ItemStack brew(net.minecraft.world.item.Item i, MobEffectInstance e) {
        var s = new ItemStack(i);
        s.set(DataComponents.POTION_CONTENTS, new PotionContents(java.util.Optional.empty(), java.util.Optional.empty(), List.of(e)));
        return s;
    }

    /** Now they may die, and what came of it. */
    private static void end(List<Case> list) {
        srv(p -> { for (Case c : list) if (c.deaths == 0 && c.ends && of(p, c) instanceof LivingEntity m && m.isAlive()) m.setHealth(0.4F); });
        for (int i = 0; i < 40 && server(p -> list.stream().anyMatch(c -> c.deaths == 0)); i++) sleep(500);
        ticks(5);
    }

    private static String said(Case c) {
        return c.name + ": died " + c.deaths + "x of " + c.type + ", by " + name(c.by) + ", credit " + name(c.credit) + ", experience " + c.xp + " for " + name(c.xpFor) + ", loot of a player's kill " + c.recent;
    }
    private static String name(Entity e) { return e == null ? "nobody" : e.getName().getString(); }

    private static boolean right(Case c, UUID me) {
        boolean credited = c.credit != null && c.credit.getUUID().equals(me), named = c.by != null && c.by.getUUID().equals(me);
        if (c.deaths != 1 || c.direct != null && c.direct == c.by) return false;
        return switch (c.want) {
            case PLAYER -> named && credited && c.recent && c.xpFor != null && c.xpFor.getUUID().equals(me) && c.xp > 0;
            case PET -> !named && credited && c.recent && c.xpFor != null && c.xpFor.getUUID().equals(me) && c.xp > 0;
            case NOBODY -> !named && !credited && !c.recent && c.xpFor == null;
        };
    }

    // ---- all the ways an effect or a fire gets on a creature ----
    private static void ways() {
        List<Case> all = new ArrayList<>();
        UUID me = server(p -> p.getUUID());
        BiConsumer<Case, BiConsumer<ServerPlayer, Mob>> add = (c, how) -> { all.add(c); srv(p -> how.accept(p, put(p, EntityType.PILLAGER, c))); };
        int[] before = server(p -> new int[]{p.getStats().getValue(Stats.CUSTOM.get(Stats.MOB_KILLS)), p.getStats().getValue(Stats.ENTITY_KILLED.get(EntityType.PILLAGER))});

        add.accept(new Case("an effect with the player named", Who.PLAYER), (p, m) -> m.addEffect(wither(4000, 0), p));
        add.accept(new Case("a weapon that says nothing", Who.PLAYER), (p, m) -> { p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD)); ON_HIT.put(p.getUUID(), wither(4000, 0)); p.attack(m); ON_HIT.clear(); });
        add.accept(new Case("a fire aspect sword", Who.PLAYER), (p, m) -> { var s = new ItemStack(Items.IRON_SWORD); s.enchant(ench(p, Enchantments.FIRE_ASPECT), 2); p.setItemInHand(InteractionHand.MAIN_HAND, s); p.attack(m); m.setRemainingFireTicks(Math.max(1, m.getRemainingFireTicks())); });
        srv(p -> { p.getInventory().clearContent(); if (of(p, all.getLast()) instanceof LivingEntity m) check("the sword set it on fire: " + m.getRemainingFireTicks() + " ticks", m.getRemainingFireTicks() > 40); });
        all.getLast().ends = false; // eight seconds of fire are gone before the wait is over: it gets its end below
        add.accept(new Case("a splash potion", Who.PLAYER), (p, m) -> { var t = new ThrownPotion(p.level(), p); t.setItem(brew(Items.SPLASH_POTION, wither(4000, 0))); t.setPos(m.getX(), m.getY() + 2.5, m.getZ()); t.setDeltaMovement(0, -.5, 0); p.level().addFreshEntity(t); });
        add.accept(new Case("a cloud", Who.PLAYER), (p, m) -> { var c = new AreaEffectCloud(p.level(), m.getX(), m.getY(), m.getZ()); c.setOwner(p); c.setRadius(1); c.setWaitTime(0); c.setDuration(40); c.addEffect(wither(16000, 0)); p.level().addFreshEntity(c); });
        add.accept(new Case("a tipped arrow", Who.PLAYER), (p, m) -> { var a = new Arrow(p.level(), p, new ItemStack(Items.ARROW), new ItemStack(Items.BOW)); a.addEffect(wither(4000, 0)); a.setPos(m.getX(), m.getY() + 2.6, m.getZ()); a.setDeltaMovement(0, -.8, 0); p.level().addFreshEntity(a); });
        add.accept(new Case("a burning arrow", Who.PLAYER), (p, m) -> { var a = new Arrow(p.level(), p, new ItemStack(Items.ARROW), new ItemStack(Items.BOW)); a.igniteForSeconds(100); a.setPos(m.getX(), m.getY() + 2.6, m.getZ()); a.setDeltaMovement(0, -.8, 0); p.level().addFreshEntity(a); });
        all.getLast().ends = false;
        add.accept(new Case("a fireball", Who.PLAYER), (p, m) -> { var a = new SmallFireball(p.level(), p, new Vec3(0, -1, 0)); a.setPos(m.getX(), m.getY() + 2.3, m.getZ()); p.level().addFreshEntity(a); });
        all.getLast().ends = false;
        add.accept(new Case("fire from a click", Who.PLAYER), (p, m) -> { var s = p.damageSources().playerAttack(p); m.invulnerableTime = 0; m.hurt(s, 1); m.igniteForSeconds(200); });
        add.accept(new Case("frost", Who.PLAYER), (p, m) -> { m.hurt(p.damageSources().playerAttack(p), 1); m.setTicksFrozen(100000); });
        add.accept(new Case("the player's strong one over nobody's long one", Who.PLAYER), (p, m) -> { m.addEffect(wither(4000, 0)); m.addEffect(wither(3900, 2), p); });
        add.accept(new Case("nobody's short one over the player's long one", Who.PLAYER), (p, m) -> { m.addEffect(wither(4000, 0), p); m.addEffect(wither(60, 2)); });
        add.accept(new Case("nobody's shorter one changes nothing", Who.PLAYER), (p, m) -> { m.addEffect(wither(4000, 0), p); m.addEffect(wither(100, 0)); });
        add.accept(new Case("a wolf of the player", Who.PET), (p, m) -> {
            Wolf w = EntityType.WOLF.create(p.serverLevel()); w.moveTo(m.getX(), m.getY(), m.getZ()); w.tame(p); w.setNoAi(true); p.level().addFreshEntity(w);
            ON_HIT.put(w.getUUID(), wither(4000, 0)); w.doHurtTarget(m); ON_HIT.clear(); w.discard();
        });
        add.accept(new Case("saved and loaded again", Who.PLAYER), (p, m) -> { m.addEffect(wither(4000, 0), p); });

        add.accept(new Case("an effect of nobody", Who.NOBODY), (p, m) -> m.addEffect(wither(4000, 0)));
        add.accept(new Case("a zombie, named", Who.NOBODY), (p, m) -> { Zombie z = EntityType.ZOMBIE.create(p.serverLevel()); z.moveTo(m.position()); m.addEffect(wither(4000, 0), z); });
        add.accept(new Case("a zombie, not named", Who.NOBODY), (p, m) -> {
            Zombie z = EntityType.ZOMBIE.create(p.serverLevel()); z.moveTo(m.position()); p.level().addFreshEntity(z);
            ON_HIT.put(z.getUUID(), wither(4000, 0)); z.doHurtTarget(m); ON_HIT.clear(); z.discard();
        });
        add.accept(new Case("its own doing", Who.NOBODY), (p, m) -> { m.hurt(p.damageSources().playerAttack(p), 1); ON_SELF.put(m.getUUID(), wither(4000, 0)); });
        add.accept(new Case("a cloud of nobody", Who.NOBODY), (p, m) -> { var c = new AreaEffectCloud(p.level(), m.getX(), m.getY(), m.getZ()); c.setRadius(1); c.setWaitTime(0); c.setDuration(40); c.addEffect(wither(16000, 0)); p.level().addFreshEntity(c); });
        add.accept(new Case("a machine that acts as a player", Who.NOBODY), (p, m) -> m.addEffect(wither(4000, 0), FakePlayerFactory.get(p.serverLevel(), new GameProfile(UUID.nameUUIDFromBytes("m".getBytes()), "[Machine]"))));
        add.accept(new Case("nobody's stronger one over the player's", Who.NOBODY), (p, m) -> { m.addEffect(wither(4000, 0), p); m.addEffect(wither(3900, 2)); });
        add.accept(new Case("the player's is over, then nobody's", Who.NOBODY), (p, m) -> m.addEffect(wither(40, 0), p));
        add.accept(new Case("healed by milk, then nobody's", Who.NOBODY), (p, m) -> { m.addEffect(wither(4000, 0), p); m.removeAllEffects(); m.addEffect(wither(4000, 0)); });
        add.accept(new Case("a fire it stands in", Who.NOBODY), (p, m) -> { m.hurt(p.damageSources().playerAttack(p), 1); m.igniteForSeconds(2);
            ((Mob) m).setNoAi(false); m.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0); m.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1); // without a turn of its own the game does not look at what it stands in
            // on netherrack it does not go out, and wide enough for the knock of the hit
            for (var at : net.minecraft.core.BlockPos.betweenClosed(m.blockPosition().offset(-1, 0, -1), m.blockPosition().offset(1, 0, 1))) { p.level().setBlockAndUpdate(at.below(), Blocks.NETHERRACK.defaultBlockState()); p.level().setBlockAndUpdate(at, Blocks.FIRE.defaultBlockState()); } });
        all.getLast().ends = false;
        add.accept(new Case("drowned with the player's wither on it", Who.NOBODY), (p, m) -> m.addEffect(wither(4000, 0), p));
        all.getLast().ends = false;
        Map<String, Case> by = new HashMap<>();
        for (Case c : all) by.put(c.name, c);

        // fires do not last as long as the wait: soon after they are lit nobody may remember the hit, so it is taken away by hand
        ticks(25);
        srv(p -> { for (String s : List.of("a fire aspect sword", "a burning arrow", "a fireball")) if (of(p, by.get(s)) instanceof LivingEntity m) {
            log(s + ": burns for " + m.getRemainingFireTicks() + ", health " + m.getHealth());
            m.setLastHurtByPlayer(null); forget(m);
            int left = m.getRemainingFireTicks();
            check(s + " burns", left > 0);
            m.setHealth(0.4F);
        } });
        srv(p -> { if (of(p, by.get("a fire it stands in")) instanceof LivingEntity m) { forget(m); check("the fire block burns it: " + m.level().getBlockState(m.blockPosition()).getBlock() + ", health " + m.getHealth(), m.level().getBlockState(m.blockPosition()).is(Blocks.FIRE) && m.getHealth() < 998.5F); m.setHealth(0.4F); } });
        // written to the disk and back
        srv(p -> {
            Case c = by.get("saved and loaded again");
            LivingEntity m = of(p, c);
            CompoundTag tag = new CompoundTag();
            m.save(tag);
            m.discard();
            CASES.put(m.getUUID(), c);
            Entity again = EntityType.loadEntityRecursive(tag, p.serverLevel(), e -> e);
            p.serverLevel().addFreshEntity(again);
        });
        ticks(WAIT);
        srv(p -> {
            of(p, by.get("the player's is over, then nobody's")).addEffect(wither(4000, 0));
            LivingEntity m = of(p, by.get("drowned with the player's wither on it"));
            check("nobody remembers a hit any more", all.stream().filter(c -> c.deaths == 0).allMatch(c -> of(p, c) == null || of(p, c).getKillCredit() == null || of(p, c).getKillCredit() != p));
            m.setHealth(0.4F); m.invulnerableTime = 0; m.hurt(p.damageSources().drown(), 5);
        });
        end(all);
        for (Case c : all) check(said(c), right(c, me));
        long mine = all.stream().filter(c -> c.want == Who.PLAYER).count(), pets = all.stream().filter(c -> c.want == Who.PET).count();
        int[] after = server(p -> new int[]{p.getStats().getValue(Stats.CUSTOM.get(Stats.MOB_KILLS)), p.getStats().getValue(Stats.ENTITY_KILLED.get(EntityType.PILLAGER))});
        check("mobs killed went up by " + (after[0] - before[0]) + ", each counted once", after[0] - before[0] == mine + pets);
        check("pillagers killed went up by " + (after[1] - before[1]) + " (a wolf's kill is the wolf's there, as with its bites)", after[1] - before[1] == mine);
        check("the advancement for the first monster", server(p -> { var a = p.server.getAdvancements().get(ResourceLocation.parse("minecraft:adventure/kill_a_mob")); return a != null && p.getAdvancements().getOrStartProgress(a).isDone(); }));
    }

    /** The game remembers a hit for five seconds; here it forgets it now. */
    private static void forget(LivingEntity m) {
        try { var f = LivingEntity.class.getDeclaredField("lastHurtByPlayerTime"); f.setAccessible(true); f.setInt(m, 0); f = LivingEntity.class.getDeclaredField("lastHurtByPlayer"); f.setAccessible(true); f.set(m, null); m.setLastHurtByMob(null); }
        catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }

    // ---- bosses: bags and world tiers ----
    private static void boss() {
        if (!ModList.get().isLoaded("bossbags")) { log("no Boss Bags here"); return; }
        Case c = new Case("an elder guardian that nobody ever hit", Who.PLAYER), d = new Case("an elder guardian that died of nobody's wither", Who.NOBODY);
        UUID me = server(p -> p.getUUID());
        srv(p -> { put(p, EntityType.ELDER_GUARDIAN, c).addEffect(wither(4000, 1), p); put(p, EntityType.ELDER_GUARDIAN, d).addEffect(wither(4000, 1)); });
        ticks(WAIT);
        double[] share = server(p -> { var w = of(p, c).getPersistentData().getCompound("bossbags").getList("who", Tag.TAG_COMPOUND); return w.size() == 1 && ((CompoundTag) w.get(0)).getUUID("id").equals(me) ? new double[]{((CompoundTag) w.get(0)).getFloat("damage"), 1000 - of(p, c).getHealth()} : new double[]{0, 1}; });
        check("the share of the player is what the wither did: " + share[0] + " of " + share[1], share[0] > 2 && Math.abs(share[0] - share[1]) < 0.01);
        check("nobody has a share in the other one", server(p -> of(p, d).getPersistentData().getCompound("bossbags").getList("who", Tag.TAG_COMPOUND).isEmpty()));
        int bags = server(p -> LootBags.ledger(p.server).size());
        end(List.of(c, d));
        check(said(c), c.deaths == 1 && c.by != null && c.credit != null && c.credit.getUUID().equals(me));
        check(said(d), d.deaths == 1 && d.by == null && d.credit == null);
        var now = server(p -> LootBags.ledger(p.server));
        check("one bag, for the player: " + now.size(), now.size() == bags + 1 && now.getLast().getUUID("owner").equals(me));
        if (!ModList.get().isLoaded("worldtiers")) return;
        sweep();
        // what the world tiers ask for; not everyone of them can wither
        List<Case> all = new ArrayList<>();
        for (String id : List.of("undead_revamp2:clogger", "undead_revamp2:thedungeon", "legendary_monsters:cloud_golem", "legendary_monsters:posessed_paladin", "legendary_monsters:withered_abomination")) {
            var type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)).orElse(null);
            if (type == null) continue;
            Case k = new Case(id, Who.PLAYER);
            all.add(k);
            srv(p -> { @SuppressWarnings("unchecked") var t = (EntityType<? extends Mob>) type; Mob m = put(p, t, k); m.addEffect(wither(4000, 1), p); m.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse("cataclysm:abyssal_burn")).map(h -> (Holder<MobEffect>) h).orElse(MobEffects.WITHER), 4000, 0), p); });
        }
        ticks(WAIT);
        end(all);
        List<Case> fell = all.stream().filter(k -> k.deaths > 0).toList();
        for (Case k : fell) check(said(k), k.deaths == 1 && k.credit != null && k.credit.getUUID().equals(me));
        log("of the bosses for world tiers these fell: " + fell.stream().map(k -> k.name).toList());
        String deeds = server(p -> { try {
            var t = Class.forName("dev.convergence.worldtiers.TierData"); var m = t.getDeclaredMethod("of", net.minecraft.server.MinecraftServer.class); m.setAccessible(true);
            var g = t.getDeclaredMethod("deeds"); g.setAccessible(true); return g.invoke(m.invoke(null, p.server)).toString();
        } catch (ReflectiveOperationException e) { return e.toString(); } });
        check("the deed is noted once, by the player: " + deeds, !ModList.get().isLoaded("convergence") || !fell.isEmpty() && fell.stream().allMatch(k -> deeds.split(k.name, -1).length == 2) && deeds.contains("NexusTester"));
    }

    private static void sweep() { srv(p -> { for (var e : com.google.common.collect.Lists.newArrayList(p.serverLevel().getAllEntities())) if (!(e instanceof net.minecraft.world.entity.player.Player)) e.discard(); column = 0; }); sleep(300); }

    // ---- the words about a player's death ----
    private static void death() {
        String[] said = {""};
        srv(p -> {
            ServerPlayer f = LootBags.join(p.server, "Friend");
            f.setInvulnerable(false);
            f.teleportTo(p.serverLevel(), 3.5, Y, -3.5, 0, 0);
            f.addEffect(wither(4000, 1), p);
            f.setHealth(1);
            // nobody sends packets for it, so its turns come from here
            for (int i = 0; i < 200 && f.isAlive(); i++) { f.invulnerableTime = 0; f.tick(); f.doTick(); }
            said[0] = f.isAlive() ? "alive, health " + f.getHealth() : words + " | credit " + name(f.getKillCredit());
            check("player kills went up", p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAYER_KILLS)) == 1);
            p.server.getPlayerList().remove(f);
        });
        check("a player who dies of it: " + said[0], said[0].contains("withered away") && said[0].contains("NexusTester"));
    }

    // ---- every effect there is ----
    private static void effects() {
        List<Holder.Reference<MobEffect>> todo = BuiltInRegistries.MOB_EFFECT.holders().filter(h -> !h.value().isInstantenous()).toList();
        UUID me = server(p -> p.getUUID());
        List<Case> dead = new ArrayList<>();
        var hurts = new TreeSet<String>();
        hitsByPlayer = 0;
        // some of them hurt who stands near, so the player's and nobody's are never there together
        for (Who who : List.of(Who.PLAYER, Who.NOBODY)) {
            sweep();
            List<Case> round = new ArrayList<>();
            for (var h : todo) {
                Case c = new Case(h.key().location() + (who == Who.PLAYER ? "" : " of nobody"), who);
                round.add(c);
                srv(p -> { try { put(p, EntityType.PILLAGER, c).addEffect(new MobEffectInstance(h, 4000, 0), who == Who.PLAYER ? p : null); } catch (RuntimeException e) { log("cannot put on " + c.name + ": " + e); } });
            }
            ticks(WAIT + 60);
            // which of them hurt at all: those that lost health since they stand here
            srv(p -> { for (Case c : round) { LivingEntity m = of(p, c); if (c.deaths > 0 || m != null && m.getHealth() < 999.9F) hurts.add(c.name); if (m != null && m.isAlive()) m.setHealth(0.4F); } });
            ticks(500);
            round.stream().filter(c -> c.deaths > 0).forEach(dead::add);
        }
        log(todo.size() + " effects; hurt while waiting: " + hurts);
        log("alive although hurt: " + hurts.stream().filter(s -> dead.stream().noneMatch(c -> c.name.equals(s))).toList());
        for (Case c : dead) {
            boolean ok = right(c, me);
            check(said(c), ok);
        }
        check("effects that kill: " + dead.stream().filter(c -> c.want == Who.PLAYER).map(c -> c.name).toList(), dead.stream().filter(c -> c.want == Who.PLAYER).count() >= 5);
        check("no tick of an effect was a player's hit: " + hitsByPlayer, hitsByPlayer == 0);
    }

    /** Loaded only with FTB Quests. */
    private static final class Quests2 {
        static void kill() {
            var f = dev.ftb.mods.ftbquests.quest.ServerQuestFile.INSTANCE;
            Object[] found = server(p -> {
                var data = f.getOrCreateTeamData(p);
                for (var t : f.collect(dev.ftb.mods.ftbquests.quest.task.KillTask.class)) {
                    if (!data.canStartTasks(t.getQuest()) || data.isCompleted(t)) continue;
                    CompoundTag tag = new CompoundTag(); t.writeData(tag, p.registryAccess());
                    var type = EntityType.byString(tag.getString("entity")).orElse(null);
                    if (type != null && type.create(p.serverLevel()) instanceof Mob m && m.canBeAffected(wither(10, 0))) return new Object[]{t, type};
                }
                return null;
            });
            if (found == null) { log("no kill quest is open at the start of a game"); return; }
            var task = (dev.ftb.mods.ftbquests.quest.task.KillTask) found[0];
            @SuppressWarnings("unchecked") var type = (EntityType<? extends Mob>) found[1];
            long before = server(p -> f.getOrCreateTeamData(p).getProgress(task));
            Case c = new Case("a kill quest's " + BuiltInRegistries.ENTITY_TYPE.getKey(type), Who.PLAYER), d = new Case("the same, of nobody", Who.NOBODY);
            srv(p -> { put(p, type, c).addEffect(wither(4000, 1), p); put(p, type, d).addEffect(wither(4000, 1)); });
            ticks(WAIT);
            end(List.of(c, d));
            long after = server(p -> f.getOrCreateTeamData(p).getProgress(task));
            check(said(c) + ": the quest went from " + before + " to " + after, after == before + 1);
        }
    }
}
