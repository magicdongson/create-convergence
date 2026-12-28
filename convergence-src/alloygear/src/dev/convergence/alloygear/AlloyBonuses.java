package dev.convergence.alloygear;

import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/** Alloy identities: 2- and 4-piece set bonuses and tool perks. See DESIGN.md section 2; families in alloygear_bonuses.json. */
final class AlloyBonuses {
    static final Map<String, Pattern> FAMILIES = new LinkedHashMap<>();
    private static final Map<Item, String> FAMILY_OF = new IdentityHashMap<>();
    private static final EquipmentSlot[] ARMOUR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final ResourceLocation SET_ID = AlloyGear.rl("set_bonus");
    private static final ResourceLocation STORM_ID = AlloyGear.rl("set_storm");
    private static final ResourceLocation THAUM4_ID = AlloyGear.rl("set_bonus_4");
    private static final ResourceLocation HARDENED_ID = AlloyGear.rl("work_hardened");
    private static final ResourceLocation LSO_THERMAL = ResourceLocation.parse("legendarysurvivaloverhaul:thermal_resistance");
    private static final ResourceLocation IRONS_MANA = ResourceLocation.parse("irons_spellbooks:max_mana");
    private static final ResourceLocation IRONS_REGEN = ResourceLocation.parse("irons_spellbooks:mana_regen");
    private static final ResourceLocation IRONS_POWER = ResourceLocation.parse("irons_spellbooks:spell_power");

    static void load(JsonObject root) {
        root.getAsJsonObject("families").entrySet().forEach(e ->
                FAMILIES.put(e.getKey(), Pattern.compile(e.getValue().getAsJsonObject().get("items").getAsString())));
    }

    static void register() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(AlloyBonuses::tick);
        bus.addListener(AlloyBonuses::incoming);
        bus.addListener(AlloyBonuses::afterArmour);
        bus.addListener(AlloyBonuses::crit);
        bus.addListener(AlloyBonuses::breakSpeed);
        bus.addListener(AlloyBonuses::broke);
        bus.addListener(AlloyBonuses::drops);
        bus.addListener(AlloyBonuses::lightning);
        bus.addListener(AlloyBonuses::pearl);
        bus.addListener(AlloyBonuses::toolModifiers);
    }

    /** Family of an item, or "" when none. */
    static String family(Item item) {
        synchronized (FAMILY_OF) {
            return FAMILY_OF.computeIfAbsent(item, i -> {
                String id = BuiltInRegistries.ITEM.getKey(i).toString();
                if (Modular.isHandle(new ItemStack(i))) return ""; // a brass handle is no brass tool
                for (var e : FAMILIES.entrySet()) if (e.getValue().matcher(id).find()) return e.getKey();
                return "";
            });
        }
    }

    static int pieces(LivingEntity e, String fam) {
        if (e == null) return 0;
        int n = 0;
        for (EquipmentSlot s : ARMOUR) if (family(e.getItemBySlot(s).getItem()).equals(fam)) n++;
        return n;
    }

    static boolean tool(LivingEntity e, String fam) {
        return e != null && family(e.getMainHandItem().getItem()).equals(fam);
    }

    private static boolean weapon(ItemStack s) { return s.getItem() instanceof SwordItem || s.getItem() instanceof AxeItem; }

    private static boolean digger(ItemStack s) {
        return s.getItem() instanceof PickaxeItem || s.getItem() instanceof ShovelItem || s.getItem() instanceof AxeItem;
    }

    private static CompoundTag data(Entity e) { return e.getPersistentData(); }

    // ---------------------------------------------------------------- transient set modifiers, flywheel, aeternium repair
    private static void tick(PlayerTickEvent.Post e) {
        Player p = e.getEntity();
        if (p.level().isClientSide) return;
        long now = p.level().getGameTime();
        // flywheel: sprinting charges it
        if (p.isSprinting()) data(p).putInt("ag_sprint", data(p).getInt("ag_sprint") + 1);
        else if (data(p).getInt("ag_sprint") > 0 && (now + p.getId()) % 4 == 0) data(p).putInt("ag_sprint", Math.max(0, data(p).getInt("ag_sprint") - 4));
        flywheel(p);
        // work-hardened: the client works out mining speed too, and the game tells it about attributes
        boolean mining = tool(p, "bronze") && now - data(p).getLong("ag_mine_time") <= 60;
        set(p, Attributes.BLOCK_BREAK_SPEED, HARDENED_ID, mining ? 0.08 * data(p).getInt("ag_mine") : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if ((now + p.getId()) % 10 != 0) return;

        set(p, Attributes.MOVEMENT_SPEED, SET_ID, pieces(p, "brass") >= 2 ? 0.05 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        TrimData.attribute(LSO_THERMAL).ifPresent(h -> set(p, h, SET_ID, pieces(p, "constantan") >= 2 ? 1.5 : 0, AttributeModifier.Operation.ADD_VALUE));
        int th = pieces(p, "thaumium");
        TrimData.attribute(IRONS_MANA).ifPresent(h -> set(p, h, SET_ID, th >= 2 ? 50 : 0, AttributeModifier.Operation.ADD_VALUE));
        TrimData.attribute(IRONS_REGEN).ifPresent(h -> set(p, h, THAUM4_ID, th >= 4 ? 0.15 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        TrimData.attribute(IRONS_POWER).ifPresent(h -> set(p, h, THAUM4_ID, th >= 4 ? 0.10 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        boolean storm = pieces(p, "electrum") >= 4 && p.level().isThundering() && p.level().canSeeSky(p.blockPosition());
        set(p, Attributes.MOVEMENT_SPEED, STORM_ID, storm ? 0.15 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

        if ((now + p.getId()) % 200 == 0) // aeternium tools repair themselves
            for (ItemStack s : p.getInventory().items) if (s.isDamaged() && family(s.getItem()).equals("aeternium") && !(s.getItem() instanceof net.minecraft.world.item.ArmorItem))
                s.setDamageValue(s.getDamageValue() - 1);
    }

    private static void set(Player p, net.minecraft.core.Holder<Attribute> attr, ResourceLocation id, double amount, AttributeModifier.Operation op) {
        AttributeInstance a = p.getAttribute(attr);
        if (a == null) return;
        AttributeModifier old = a.getModifier(id);
        if (amount == 0) a.removeModifier(id);
        else if (old == null || old.amount() != amount) // an equal but new modifier would be sent to the client again
            a.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
    }

    // ---------------------------------------------------------------- damage in and out
    private static void incoming(LivingIncomingDamageEvent e) {
        LivingEntity self = e.getEntity();
        DamageSource src = e.getSource();
        float amount = e.getAmount();
        long now = self.level().getGameTime();
        if (self instanceof Player p) {
            if (pieces(p, "bronze") >= 2 && p.isInWater()) amount *= 0.8f;
            if (src.is(DamageTypeTags.IS_LIGHTNING) && pieces(p, "electrum") >= 2) {
                e.setCanceled(true);
                p.heal(amount);
                return;
            }
            if ((src.is(DamageTypeTags.IS_FIRE) || src.is(DamageTypeTags.IS_FREEZING)) && pieces(p, "constantan") >= 4)
                data(p).putLong("ag_thermo", now);
            if (pieces(p, "terminite") >= 4 && (src.is(DamageTypeTags.IS_PROJECTILE) || src.getDirectEntity() instanceof Projectile)
                    && now >= data(p).getLong("ag_phase") && p.getRandom().nextDouble() < 0.3) {
                for (int i = 0; i < 8; i++) {
                    double a = p.getRandom().nextDouble() * Math.PI * 2;
                    if (p.randomTeleport(p.getX() + Math.cos(a) * 3, p.getY(), p.getZ() + Math.sin(a) * 3, true)) break;
                }
                data(p).putLong("ag_phase", now + 120);
                e.setCanceled(true);
                return;
            }
            if (src.is(DamageTypes.FELL_OUT_OF_WORLD) && pieces(p, "aeternium") >= 4 && p instanceof ServerPlayer sp && now >= data(p).getLong("ag_anchor")
                    && p.getY() < p.level().getMinBuildHeight()) {
                data(p).putLong("ag_anchor", now + 12000);
                e.setCanceled(true);
                anchor(sp);
                return;
            }
        }
        if (src.getEntity() instanceof Player p && TrimEffects.melee(src)) {
            ItemStack held = p.getMainHandItem();
            String fam = family(held.getItem());
            if (pieces(p, "brass") >= 4 && data(p).getBoolean("ag_flywheel")) {
                amount *= 1.5f;
                data(p).putBoolean("ag_flywheel", false);
                self.knockback(1.0, p.getX() - self.getX(), p.getZ() - self.getZ());
            }
            if (pieces(p, "constantan") >= 4 && now - data(p).getLong("ag_thermo") <= 100) {
                amount += 4;
                data(p).putLong("ag_thermo", -1000);
            }
            if (pieces(p, "void_metal") >= 4 && !p.level().isDay() && now >= data(p).getLong("ag_void")) {
                p.heal(1);
                data(p).putLong("ag_void", now + 20);
            }
            switch (fam) {
                case "bronze" -> {
                    CompoundTag d = data(p);
                    int stacks = d.getInt("ag_hits_target") == self.getId() && now - d.getLong("ag_hits_time") <= 60 ? Math.min(3, d.getInt("ag_hits") + 1) : 0;
                    d.putInt("ag_hits", stacks);
                    d.putInt("ag_hits_target", self.getId());
                    d.putLong("ag_hits_time", now);
                    amount += stacks;
                }
                case "constantan" -> { if (self.isOnFire() || self.getTicksFrozen() > 0) amount *= 1.3f; }
                case "steel" -> { if (weapon(held) && self instanceof Player target && target.isBlocking()) target.disableShield(); }
                case "black_steel" -> {
                    var cur = self.getEffect(AlloyGear.RENDED);
                    int amp = cur == null ? 0 : Math.min(4, cur.getAmplifier() + 1);
                    self.addEffect(new MobEffectInstance(AlloyGear.RENDED, 100, amp), p);
                }
                default -> {}
            }
        }
        e.setAmount(amount);
    }

    private static void anchor(ServerPlayer sp) {
        var server = sp.getServer();
        BlockPos pos = sp.getRespawnPosition();
        ServerLevel level = server.getLevel(sp.getRespawnDimension());
        if (pos == null || level == null) {
            level = server.overworld();
            pos = level.getSharedSpawnPos();
        }
        sp.teleportTo(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, sp.getYRot(), sp.getXRot());
        sp.fallDistance = 0;
        sp.setDeltaMovement(Vec3.ZERO);
        level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), sp.getSoundSource(), 1f, 1.2f);
    }

    /** After armour: steel plating, bronze bell, thaumium's armour-piercing bit. */
    private static void afterArmour(LivingDamageEvent.Pre e) {
        LivingEntity self = e.getEntity();
        float d = e.getNewDamage();
        if (self instanceof Player p) {
            if (d > 8 && pieces(p, "steel") >= 4) d = 8 + (d - 8) * 0.7f;
            long now = p.level().getGameTime();
            if (d >= 4 && pieces(p, "bronze") >= 4 && now >= data(p).getLong("ag_bell") && e.getSource().getEntity() instanceof LivingEntity) {
                data(p).putLong("ag_bell", now + 160);
                p.level().playSound(null, p.blockPosition(), SoundEvents.BELL_BLOCK, p.getSoundSource(), 1.5f, 0.8f);
                for (LivingEntity le : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(4), x -> x instanceof Enemy && x.isAlive()))
                    le.knockback(1.2, p.getX() - le.getX(), p.getZ() - le.getZ());
            }
        }
        if (e.getSource().getEntity() instanceof Player p && TrimEffects.melee(e.getSource()) && tool(p, "thaumium")) d += 2;
        e.setNewDamage(d);
    }

    /** Brass crits ignore a quarter of the target's armour. */
    private static void crit(CriticalHitEvent e) {
        if (!e.isCriticalHit() || !tool(e.getEntity(), "brass") || !(e.getTarget() instanceof LivingEntity t)) return;
        double a = t.getArmorValue();
        double full = Math.min(20, a) * 0.04, part = Math.min(20, a * 0.75) * 0.04;
        if (full > 0) e.setDamageMultiplier((float) (e.getDamageMultiplier() * (1 - part) / (1 - full)));
    }

    // ---------------------------------------------------------------- mining
    private static void breakSpeed(PlayerEvent.BreakSpeed e) {
        Player p = e.getEntity();
        String fam = family(p.getMainHandItem().getItem());
        if (fam.equals("steel") && p.getMainHandItem().getItem() instanceof PickaxeItem) {
            BlockPos pos = e.getPosition().orElse(p.blockPosition());
            if (e.getState().getDestroySpeed(p.level(), pos) >= 5) e.setNewSpeed(e.getNewSpeed() * 1.5f);
        }
    }

    /** Counts blocks mined in a row, on the server only; tick() makes the speed of it. */
    private static void broke(BlockEvent.BreakEvent e) {
        Player p = e.getPlayer();
        if (!tool(p, "bronze")) return;
        long now = p.level().getGameTime();
        CompoundTag d = data(p);
        d.putInt("ag_mine", now - d.getLong("ag_mine_time") <= 60 ? Math.min(5, d.getInt("ag_mine") + 1) : 1);
        d.putLong("ag_mine_time", now);
    }

    private static void drops(BlockDropsEvent e) {
        if (!(e.getBreaker() instanceof Player p)) return;
        ItemStack tool = e.getTool();
        String fam = family(tool.getItem());
        if (fam.equals("constantan") && digger(tool)) {
            Level level = e.getLevel();
            for (ItemEntity ie : e.getDrops()) {
                ItemStack s = ie.getItem();
                Optional<ItemStack> out = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(s), level)
                        .map(r -> r.value().getResultItem(level.registryAccess()));
                if (out.isPresent() && !out.get().isEmpty()) ie.setItem(out.get().copyWithCount(Math.min(out.get().getMaxStackSize(), out.get().getCount() * s.getCount())));
            }
        } else if (fam.equals("brass")) {
            List<ItemEntity> drops = e.getDrops();
            drops.removeIf(ie -> {
                ItemStack s = ie.getItem().copy();
                p.getInventory().add(s);
                if (s.isEmpty()) return true;
                ie.setItem(s);
                return false;
            });
        }
    }

    // ---------------------------------------------------------------- electrum, terminite, flywheel charge
    private static void lightning(EntityStruckByLightningEvent e) {
        if (e.getEntity() instanceof Player p && pieces(p, "electrum") >= 4) {
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1));
            p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1));
        }
    }

    private static void pearl(EntityTeleportEvent.EnderPearl e) {
        if (pieces(e.getPlayer(), "terminite") >= 2) e.setAttackDamage(e.getAttackDamage() * 0.5f);
    }

    /** Terminite tools reach one block further. */
    private static void toolModifiers(ItemAttributeModifierEvent e) {
        Item item = e.getItemStack().getItem();
        if (item instanceof net.minecraft.world.item.ArmorItem || !family(item).equals("terminite")) return;
        e.addModifier(Attributes.BLOCK_INTERACTION_RANGE, new AttributeModifier(AlloyGear.rl("terminite_reach"), 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        e.addModifier(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(AlloyGear.rl("terminite_reach"), 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
    }

    /** Called from the player tick: sets the flywheel flag once sprinting lasted 3 s. */
    static void flywheel(Player p) {
        if (pieces(p, "brass") >= 4 && data(p).getInt("ag_sprint") >= 60 && !data(p).getBoolean("ag_flywheel")) {
            data(p).putBoolean("ag_flywheel", true);
            p.level().playSound(null, p.blockPosition(), SoundEvents.PISTON_EXTEND, p.getSoundSource(), 0.4f, 1.6f);
        }
    }

    private AlloyBonuses() {}
}
