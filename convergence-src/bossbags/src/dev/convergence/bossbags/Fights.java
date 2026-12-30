package dev.convergence.bossbags;

import com.mojang.authlib.GameProfile;
import dev.convergence.bossbags.mixin.LivingEntityAccess;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Who hurt which boss, and at its death a share for each of them.
 *  The drops of a boss come out in three ways, and all three are caught: through the drop event; put into the world by its code while it dies (Dead King); and put into the world by its code
 *  later, while its death still plays (Tyros, Hierophant). What is caught is the share of who killed it. */
final class Fights {
    /** In the boss's own saved data, so it is there again after a restart. */
    private static final String KEY = "bossbags", WHO = "who", LAST = "last", KILLER = "killer", ROLLED = "rolled";
    private static final boolean IRONS = ModList.get().isLoaded("irons_spellbooks");
    private static final GameProfile NOBODY = new GameProfile(UUID.nameUUIDFromBytes("bossbags:absent".getBytes(StandardCharsets.UTF_8)), "[Boss Bags]");

    /** A boss between its death and its drops. */
    private record Dying(LivingEntity boss, List<ItemStack> early) {}

    private static final Map<UUID, Dying> DYING = new HashMap<>();
    /** The dead boss whose tick runs now, and what it put into the world in it. */
    private static LivingEntity ticking;
    private static final List<ItemStack> late = new ArrayList<>();
    /** Bosses that die in this tick and whose code hands out items that a bag replaces. */
    private static final List<LivingEntity> REPLACED = new ArrayList<>();
    /** While the shares of the others are made. */
    private static boolean rolling;

    private Fights() {}

    // ---- the record ----
    private record Fighter(UUID id, String name, float damage) {}

    private static List<Fighter> fighters(Entity boss) {
        List<Fighter> out = new ArrayList<>();
        for (Tag t : boss.getPersistentData().getCompound(KEY).getList(WHO, Tag.TAG_COMPOUND)) { CompoundTag c = (CompoundTag) t; out.add(new Fighter(c.getUUID("id"), c.getString("name"), c.getFloat("damage"))); }
        out.sort((a, b) -> Float.compare(b.damage, a.damage));
        return out;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void hurt(LivingDamageEvent.Post e) {
        LivingEntity boss = e.getEntity();
        if (!(boss.level() instanceof ServerLevel level) || e.getNewDamage() <= 0 || !Config.ENABLED.get() || Kinds.of(boss) == null) return;
        GameProfile who = player(level.getServer(), e.getSource().getEntity(), 0);
        if (who == null) who = player(level.getServer(), e.getSource().getDirectEntity(), 0);
        if (who == null) who = profile(level.getServer(), Blame.player(boss, e.getSource()));
        if (who == null) return;
        CompoundTag all = boss.getPersistentData().getCompound(KEY);
        long now = level.getGameTime();
        ListTag list = all.getList(WHO, Tag.TAG_COMPOUND);
        if (now - all.getLong(LAST) > Config.FORGET_SECONDS.get() * 20L && boss.getHealth() + e.getNewDamage() >= boss.getMaxHealth() - 0.01F) list = new ListTag();
        CompoundTag mine = null;
        for (Tag t : list) if (((CompoundTag) t).getUUID("id").equals(who.getId())) mine = (CompoundTag) t;
        if (mine == null) { mine = new CompoundTag(); mine.putUUID("id", who.getId()); list.add(mine); }
        mine.putString("name", who.getName());
        mine.putFloat("damage", mine.getFloat("damage") + e.getNewDamage());
        all.put(WHO, list);
        all.putLong(LAST, now);
        boss.getPersistentData().put(KEY, all);
    }

    /** The player behind an attack: themselves, or the owner of the pet, summon or projectile. Machines that act as a player do not count. */
    private static GameProfile player(MinecraftServer server, Entity e, int deep) {
        if (e == null || e instanceof FakePlayer || deep > 4) return null;
        if (e instanceof Player p) return p.getGameProfile();
        if (IRONS && Irons.summoner(e) instanceof Entity o && o != e) return player(server, o, deep + 1);
        if (e instanceof OwnableEntity o) {
            if (o.getOwner() instanceof Entity x && x != e) return player(server, x, deep + 1);
            UUID id = o.getOwnerUUID();  // the owner is elsewhere or away
            return profile(server, id);
        }
        return e instanceof TraceableEntity t && t.getOwner() != e ? player(server, t.getOwner(), deep + 1) : null;
    }

    private static GameProfile profile(MinecraftServer server, UUID id) {
        if (id == null) return null;
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        return p != null ? p.getGameProfile() : server.getProfileCache() == null ? null : server.getProfileCache().get(id).orElse(null);
    }

    @SubscribeEvent
    static void converted(LivingConversionEvent.Post e) {
        if (e.getEntity().getPersistentData().contains(KEY)) e.getOutcome().getPersistentData().put(KEY, e.getEntity().getPersistentData().getCompound(KEY).copy());
    }

    // ---- death ----
    /** First of all, so that others already see who killed it. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void credit(LivingDeathEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel level) || !Config.ENABLED.get() || !(Kinds.of(e.getEntity()) instanceof Kinds.Kind k)) return;
        if (!k.replaces().isEmpty()) REPLACED.add(e.getEntity());
        List<Fighter> who = fighters(e.getEntity());
        if (who.isEmpty()) return;
        var boss = (LivingEntityAccess) e.getEntity();
        Player now = boss.bossbags$creditedPlayer();
        boolean fought = now != null && !(now instanceof FakePlayer) && who.stream().anyMatch(f -> f.id.equals(now.getUUID()));
        UUID killer = who.getFirst().id;
        if (fought && boss.bossbags$creditTime() > 0) killer = now.getUUID();
        else if (Config.KEEP_CREDIT.get()) {
            Player best = null;
            for (Fighter f : who) if (level.getServer().getPlayerList().getPlayer(f.id) instanceof ServerPlayer p) { best = p; killer = f.id; break; }
            boss.bossbags$creditedPlayer(best != null ? best : FakePlayerFactory.get(level, NOBODY));
            boss.bossbags$creditTime(100);
        }
        CompoundTag all = e.getEntity().getPersistentData().getCompound(KEY);
        all.putUUID(KILLER, killer);
        e.getEntity().getPersistentData().put(KEY, all);
    }

    /** Last of all: nobody has called the death off. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void death(LivingDeathEvent e) {
        LivingEntity boss = e.getEntity();
        if (!(boss.level() instanceof ServerLevel) || !Config.ENABLED.get() || killer(boss) == null || !(Kinds.of(boss) instanceof Kinds.Kind k)) return;
        if (k.roll() == Kinds.Roll.IRONS && IRONS) Irons.only(boss, killer(boss));
        DYING.put(boss.getUUID(), new Dying(boss, new ArrayList<>()));
    }

    private static UUID killer(Entity boss) {
        CompoundTag all = boss.getPersistentData().getCompound(KEY);
        return all.hasUUID(KILLER) ? all.getUUID(KILLER) : null;
    }

    /** After every other mod has added, changed or removed drops. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void drops(LivingDropsEvent e) {
        if (rolling) return;
        Dying d = DYING.remove(e.getEntity().getUUID());
        if (d == null) {
            // nobody fought it: what the bags would hold on top lies there once
            if (Config.ENABLED.get() && e.getEntity().level() instanceof ServerLevel level && Kinds.of(e.getEntity()) instanceof Kinds.Kind k && gives(e.getEntity(), level))
                for (ItemStack s : extra(k, e.getEntity(), level, FakePlayerFactory.get(level, NOBODY))) e.getDrops().add(new ItemEntity(level, e.getEntity().getX(), e.getEntity().getY() + 0.5, e.getEntity().getZ(), s));
            return;
        }
        for (ItemEntity i : e.getDrops()) if (!i.getItem().isEmpty()) d.early.add(i.getItem().copy());
        e.getDrops().clear();
        share(d.boss, d.early, true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void join(EntityJoinLevelEvent e) {
        if (!REPLACED.isEmpty() && !e.loadedFromDisk() && e.getEntity() instanceof ItemEntity i && replaced(i.getItem(), i)) { e.setCanceled(true); return; }
        // a boss that comes out of a dying one, as the corpse of the Clogger, was fought by the same players
        if (ticking != null && !e.loadedFromDisk() && e.getEntity() instanceof LivingEntity next && next != ticking && Kinds.of(next) != null && !next.getPersistentData().contains(KEY)) {
            CompoundTag old = ticking.getPersistentData().getCompound(KEY), all = new CompoundTag();
            all.put(WHO, old.getList(WHO, Tag.TAG_COMPOUND).copy());
            all.putLong(LAST, old.getLong(LAST));
            next.getPersistentData().put(KEY, all);
            return;
        }
        if (ticking == null && DYING.isEmpty() || e.loadedFromDisk() || !(e.getEntity() instanceof ItemEntity i) || i.getItem().isEmpty() || i.getItem().has(BossBags.CLAIM.get())) return;
        LivingEntity boss = ticking;
        List<ItemStack> to = late;
        if (boss == null) for (Dying d : DYING.values()) if (near(d.boss, i)) { boss = d.boss; to = d.early; }
        if (boss == null || !near(boss, i) || !dropped(ticking != null)) return;
        to.add(i.getItem().copy());
        e.setCanceled(true);
    }

    /** Does a boss hand this out that dies right now, although our bags hold it already? Without a place: into somebody's inventory. */
    static boolean replaced(ItemStack s, Entity lying) {
        if (REPLACED.isEmpty() || s.isEmpty()) return false;
        var id = BuiltInRegistries.ITEM.getKey(s.getItem());
        for (LivingEntity b : REPLACED) if ((lying == null || near(b, lying)) && Kinds.of(b) instanceof Kinds.Kind k && k.replaces().contains(id)) return true;
        return false;
    }

    private static boolean near(LivingEntity boss, Entity i) { return boss.level() == i.level() && boss.getBoundingBox().inflate(8).intersects(i.getBoundingBox()); }

    /** Did the death itself put this item into the world? A block that breaks in the same moment is not loot. */
    private static boolean dropped(boolean inTick) {
        return StackWalker.getInstance().walk(s -> {
            for (var f : (Iterable<StackWalker.StackFrame>) s::iterator) {
                String m = f.getMethodName();
                if (m.equals("popResource") || m.equals("dropResources")) return false;
                if (m.equals("dropAllDeathLoot")) return true;
            }
            return inTick;
        });
    }

    @SubscribeEvent
    static void before(EntityTickEvent.Pre e) {
        if (e.getEntity() instanceof LivingEntity l && l.isDeadOrDying() && l.level() instanceof ServerLevel && killer(l) != null && Config.ENABLED.get()) { ticking = l; late.clear(); }
    }

    @SubscribeEvent
    static void after(EntityTickEvent.Post e) { if (ticking != null && ticking == e.getEntity()) flush(); }

    private static void flush() {
        LivingEntity boss = ticking;
        ticking = null;
        if (late.isEmpty()) return;
        List<ItemStack> items = List.copyOf(late);
        late.clear();
        share(boss, items, false);
    }

    /** What a boss without a drop event has left, and nothing stays open over a tick. */
    @SubscribeEvent
    static void end(ServerTickEvent.Post e) {
        if (ticking != null) flush();
        REPLACED.clear();
        if (DYING.isEmpty()) return;
        List<Dying> open = List.copyOf(DYING.values());
        DYING.clear();
        for (Dying d : open) if (!d.early.isEmpty()) share(d.boss, d.early, false);
    }

    // ---- the shares ----
    private static void share(LivingEntity boss, List<ItemStack> kills, boolean atDrops) {
        ServerLevel level = (ServerLevel) boss.level();
        Kinds.Kind k = Kinds.of(boss);
        UUID killer = killer(boss);
        if (k == null || killer == null) {  // the data was changed in this moment: as if we were not here
            for (ItemStack s : kills) level.addFreshEntity(new ItemEntity(level, boss.getX(), boss.getY() + 0.5, boss.getZ(), s));
            return;
        }
        List<Fighter> who = fighters(boss);
        Ledger ledger = Ledger.of(level.getServer());
        List<Ledger.Bag> made = new ArrayList<>();
        StringBuilder said = new StringBuilder();
        CompoundTag all = boss.getPersistentData().getCompound(KEY);
        // with the drop event for all that use it; the others when their loot really comes
        boolean others = !all.getBoolean(ROLLED) && (k.roll() == Kinds.Roll.DEATH ? atDrops || !kills.isEmpty() : !kills.isEmpty())
                && gives(boss, level);
        if (others) all.putBoolean(ROLLED, true);
        for (Fighter f : who) {
            boolean first = f.id.equals(killer);
            if (!first && !others) continue;
            List<ItemStack> items = first ? kills : null;
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(f.id) instanceof ServerPlayer q ? q : FakePlayerFactory.get(level, NOBODY);
            if (!first) {
                try { items = roll(k.roll(), boss, level, p); }
                catch (RuntimeException x) {
                    BossBags.LOG.error("The share of {} for {} comes from the loot table alone", k.id(), f.name, x);
                    items = roll(Kinds.Roll.TABLE, boss, level, p);
                }
            }
            if (others && !k.loot().isEmpty()) { items = new ArrayList<>(items); items.addAll(extra(k, boss, level, p)); }
            said.append(said.isEmpty() ? "" : "; ").append(f.name).append(first ? " (killer)" : "").append(" did ").append(Math.round(f.damage)).append(", gets ").append(items);
            if (!items.isEmpty()) made.add(ledger.add(boss.getUUID(), f.id, f.name, k, items));
        }
        if (!said.isEmpty() && !(made.isEmpty() && kills.isEmpty())) BossBags.LOG.info("{} fell: {}", k.id(), said);
        for (Ledger.Bag b : made) Delivery.place(b, boss, who.size() > 1);
    }

    /** The share of somebody who did not kill it, as if they had. */
    private static List<ItemStack> roll(Kinds.Roll how, LivingEntity boss, ServerLevel level, ServerPlayer who) {
        DamageSource source = level.damageSources().playerAttack(who);
        if (how == Kinds.Roll.IRONS && IRONS) return Irons.roll(boss, level, source, who);
        List<ItemStack> out = new ArrayList<>();
        if (how != Kinds.Roll.DEATH) { table(boss.getLootTable(), boss, level, source, who, out); return out; }
        var a = (LivingEntityAccess) boss;
        Player credited = a.bossbags$creditedPlayer();
        int time = a.bossbags$creditTime();
        var caught = new ArrayList<ItemEntity>();
        var outer = boss.captureDrops(caught);
        rolling = true;
        try {
            a.bossbags$creditedPlayer(who);
            a.bossbags$creditTime(100);
            a.bossbags$dropFromLootTable(source, true);
            a.bossbags$dropCustomDeathLoot(level, source, true);
            boss.captureDrops(null);
            if (!NeoForge.EVENT_BUS.post(new LivingDropsEvent(boss, source, caught, true)).isCanceled()) for (ItemEntity i : caught) if (!i.getItem().isEmpty()) out.add(i.getItem().copy());
        } finally {
            rolling = false;
            boss.captureDrops(outer);
            a.bossbags$creditedPlayer(credited);
            a.bossbags$creditTime(time);
        }
        return out;
    }

    private static boolean gives(LivingEntity boss, ServerLevel level) { return level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT) && ((LivingEntityAccess) boss).bossbags$shouldDropLoot(); }

    /** The tables named in the boss's file. */
    private static List<ItemStack> extra(Kinds.Kind k, LivingEntity boss, ServerLevel level, ServerPlayer who) {
        List<ItemStack> out = new ArrayList<>();
        for (var t : k.loot()) table(t, boss, level, level.damageSources().playerAttack(who), who, out);
        return out;
    }

    private static void table(ResourceKey<LootTable> table, LivingEntity boss, ServerLevel level, DamageSource source, ServerPlayer who, List<ItemStack> out) {
        var params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, boss).withParameter(LootContextParams.ORIGIN, boss.position()).withParameter(LootContextParams.DAMAGE_SOURCE, source)
                .withParameter(LootContextParams.ATTACKING_ENTITY, who).withParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, who).withParameter(LootContextParams.LAST_DAMAGE_PLAYER, who).withLuck(who.getLuck()).create(LootContextParamSets.ENTITY);
        level.getServer().reloadableRegistries().getLootTable(table).getRandomItems(params, s -> { if (!s.isEmpty()) out.add(s); });
    }
}
