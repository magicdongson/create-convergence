package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.common.NeoForgeMod;

/** The Convergence armor: numbers, every kind of damage, the second life, flight, effects and colors. The colors and the config are reached by ids and reflection. */
final class SuperArmor {
    static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    static final String[] PIECES = {"helmet", "chestplate", "leggings", "boots"};

    static void wear(int pieces) {
        srv(p -> { for (int i = 0; i < 4; i++) p.setItemSlot(SLOTS[i], (pieces >> i & 1) == 1 ? item("supergear:convergence_" + PIECES[i], 1) : ItemStack.EMPTY); });
        sleep(600);
    }
    static DamageSource source(ServerPlayer p, String type) {
        return new DamageSource(p.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse(type))));
    }
    /** What one hit takes from full health. The server is not ticking meanwhile, so nothing heals. */
    static float hit(Function<ServerPlayer, DamageSource> s, float n) {
        sleep(1100); // the damage of one second counts together
        return server(p -> {
            p.setHealth(p.getMaxHealth());
            p.setAbsorptionAmount(0);
            p.invulnerableTime = 0;
            p.hurt(s.apply(p), n);
            return p.getMaxHealth() - p.getHealth();
        });
    }
    static float hit(String type, float n) { return hit(p -> source(p, type), n); }
    static double attr(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a) { return server(p -> p.getAttributeValue(a)); }
    static String effects() { return server(p -> p.getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName()).sorted().toList().toString()); }
    static void respawn() {
        until(() -> mc.player != null && mc.player.isDeadOrDying(), 5000);
        run(() -> { mc.player.respawn(); mc.setScreen(null); });
        until(() -> mc.player != null && mc.player.isAlive(), 10000);
        sleep(1500);
    }
    @SuppressWarnings("unchecked")
    static DataComponentType<Object> colors() { return (DataComponentType<Object>) BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.parse("supergear:colors")); }
    static String shown(ItemStack s) { return String.valueOf(s.get(colors())); }

    static void main() throws Exception {
        create();
        close();
        String part = System.getProperty("nexustest.part", "");
        buffs(false); // the checks below measure the armor itself
        srv(p -> {
            var s = p.server;
            s.setDifficulty(Difficulty.NORMAL, true); // peaceful heals and stops attacks by itself
            s.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true, s);
            p.getInventory().clearContent();
            p.removeAllEffects();
        });
        sleep(1000);
        double bareHealth = attr(Attributes.MAX_HEALTH), bareSpeed = attr(Attributes.MOVEMENT_SPEED), bareStep = attr(Attributes.STEP_HEIGHT), bareJump = attr(Attributes.JUMP_STRENGTH);
        check("no flight without the armor", !server(p -> p.mayFly()));

        if (part.equals("buffs")) { allBuffs(); return; }
        if (part.equals("buffsrelog")) { buffsRelog(); return; }
        if (part.equals("buffsgone")) { buffsGone(bareHealth, bareStep, bareJump); return; }

        // ---- numbers and attributes
        wear(15);
        check("armor " + attr(Attributes.ARMOR), attr(Attributes.ARMOR) >= 30);
        check("toughness " + attr(Attributes.ARMOR_TOUGHNESS), attr(Attributes.ARMOR_TOUGHNESS) >= 20);
        check("knockback resistance " + attr(Attributes.KNOCKBACK_RESISTANCE), attr(Attributes.KNOCKBACK_RESISTANCE) >= 1);
        check("health " + attr(Attributes.MAX_HEALTH), attr(Attributes.MAX_HEALTH) == bareHealth + 40);
        check("speed " + attr(Attributes.MOVEMENT_SPEED), attr(Attributes.MOVEMENT_SPEED) > bareSpeed * 1.3);
        check("step height " + attr(Attributes.STEP_HEIGHT), attr(Attributes.STEP_HEIGHT) >= 1);
        for (String id : List.of("irons_spellbooks:max_mana", "irons_spellbooks:spell_power", "irons_spellbooks:cooldown_reduction", "ars_nouveau:ars_nouveau.perk.max_mana", "legendarysurvivaloverhaul:thermal_resistance")) {
            var a = BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(id)).orElse(null);
            if (a == null) log("no attribute " + id);
            else check(id + " " + attr(a), server(p -> !p.getAttribute(a).getModifiers().isEmpty()));
        }
        for (String piece : PIECES) {
            var s = item("supergear:convergence_" + piece, 1);
            check(piece + " is enchantable, unbreakable and fireproof", server(p -> s.isEnchantable() && !s.isDamageableItem() && s.has(DataComponents.FIRE_RESISTANT)));
        }
        check("night vision only: " + effects(), effects().equals("[minecraft:night_vision]"));
        check("night vision without particles", server(p -> !p.getEffect(MobEffects.NIGHT_VISION).isVisible() && !p.getEffect(MobEffects.NIGHT_VISION).showIcon()));
        shot("super_worn");

        // ---- damage
        float max = server(p -> p.getMaxHealth()), cap = max * 0.04F + 0.01F;
        for (String type : List.of("in_fire", "lava", "fall", "drown", "freeze", "in_wall", "wither", "starve", "cactus", "lightning_bolt")) {
            float d = hit("minecraft:" + type, 50);
            check(type + " takes " + d, d == 0);
        }
        for (String type : List.of("minecraft:mob_attack", "minecraft:generic", "minecraft:magic", "minecraft:indirect_magic", "minecraft:sonic_boom", "minecraft:explosion", "minecraft:out_of_world", "irons_spellbooks:blood_magic", "irons_spellbooks:heartstop",
                "cataclysm:deathlaser", "cataclysm:maledictio_anima", "cataclysm:shredder", "cataclysm:flame_strike", "legendary_monsters:void", "legendary_monsters:laser", "thaumaturge:dissolve", "create:crush")) {
            if (!server(p -> p.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).containsKey(ResourceLocation.parse(type)))) { log("no damage type " + type); continue; }
            float small = hit(type, 10), huge = hit(type, 1e6F);
            check(type + " takes " + small + " of 10, " + huge + " of a million", small <= cap && huge > 0 && huge <= cap);
        }
        float endless = hit("minecraft:generic", Float.MAX_VALUE), nan = hit("minecraft:generic", Float.NaN);
        check("endless damage takes " + endless + ", damage that is no number " + nan, endless <= cap && nan <= cap && server(p -> !Float.isNaN(p.getHealth())));
        sleep(1100);
        float many = server(p -> { p.setHealth(p.getMaxHealth()); for (int i = 0; i < 100; i++) { p.invulnerableTime = 0; p.hurt(source(p, "minecraft:generic"), 1000); } return p.getMaxHealth() - p.getHealth(); });
        check("100 big hits at once take " + many, many <= cap * 2);
        srv(p -> p.setHealth(10));
        sleep(3000);
        float healed = server(p -> p.getHealth()) - 10;
        check("heals " + healed + " in 3 seconds", healed > max * 0.08);
        srv(p -> { p.igniteForSeconds(10); });
        check("does not burn", server(p -> !p.isOnFire()));

        // ---- effects
        srv(p -> { for (var e : List.of(MobEffects.POISON, MobEffects.WITHER, MobEffects.MOVEMENT_SLOWDOWN, MobEffects.LEVITATION, MobEffects.BLINDNESS)) p.addEffect(new MobEffectInstance(e, 200)); p.addEffect(new MobEffectInstance(MobEffects.LUCK, 200)); });
        check("only the good effect stays: " + effects(), effects().equals("[minecraft:luck, minecraft:night_vision]"));
        srv(p -> { p.removeEffect(MobEffects.LUCK); p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 6000)); });
        sleep(500);
        check("a night vision potion keeps its time and icon", server(p -> { var e = p.getEffect(MobEffects.NIGHT_VISION); return e.getDuration() > 5000 && e.showIcon(); }));
        srv(p -> p.removeAllEffects());

        // ---- second life
        wear(15);
        boolean[] second = server(p -> {
            var z = EntityType.ZOMBIE.create(p.level());
            z.moveTo(p.getX() + 2, p.getY(), p.getZ());
            p.level().addFreshEntity(z);
            p.setHealth(0.5F);
            p.invulnerableTime = 0;
            for (int i = 0; i < 3 && p.getHealth() <= 1; i++) { p.invulnerableTime = 0; p.hurt(p.damageSources().generic(), 1000); }
            boolean saved = p.isAlive() && p.getHealth() == p.getMaxHealth() / 2;
            float before = p.getHealth();
            p.invulnerableTime = 0;
            p.hurt(p.damageSources().generic(), 1000);
            boolean safe = p.getHealth() == before, pushed = z.getDeltaMovement().horizontalDistance() > 0.3;
            z.discard();
            return new boolean[]{saved, safe, pushed, p.getCooldowns().isOnCooldown(p.getItemBySlot(EquipmentSlot.CHEST).getItem())};
        });
        check("a deadly hit leaves half the health", second[0]);
        check("nothing hurts right after", second[1]);
        check("foes are pushed away", second[2]);
        check("the chestplate shows the cooldown", second[3]);
        shot("super_second_life");
        sleep(3500);
        check("no second time during the cooldown", server(p -> { p.setHealth(0.5F); p.invulnerableTime = 0; p.hurt(p.damageSources().generic(), 1000); return p.isDeadOrDying(); }));
        respawn();
        sleep(500);
        check("the cooldown still shows after dying", client(() -> mc.player.getCooldowns().isOnCooldown(item("supergear:convergence_chestplate", 1).getItem())));
        check("health is right after dying: " + attr(Attributes.MAX_HEALTH), attr(Attributes.MAX_HEALTH) == bareHealth + 40);

        // ---- many hits at once, for the body and for the limbs of Legendary Survival Overhaul
        wear(15);
        sleep(3000);
        float burst = server(p -> {
            p.setHealth(p.getMaxHealth());
            for (int i = 0; i < 100; i++) { p.invulnerableTime = 0; p.hurt(p.damageSources().generic(), 50); }
            return p.getMaxHealth() - p.getHealth();
        });
        check("a hundred hits in one tick take " + burst, burst > 0 && burst <= cap * 2 + 0.01F);
        sleep(1200);

        // ---- flight
        check("the chestplate flies after dying too", server(p -> p.mayFly()) && client(() -> mc.player.mayFly()));
        wear(2);
        check("the chestplate alone flies", server(p -> p.mayFly()));
        srv(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); });
        sleep(300);
        wear(13);
        check("no flight without the chestplate", !server(p -> p.mayFly() || p.getAbilities().flying) && !client(() -> mc.player.mayFly()));
        float three = hit("minecraft:generic", 1000);
        check("three pieces are no set: " + three, three > cap || server(p -> p.isDeadOrDying()));
        if (server(p -> p.isDeadOrDying())) respawn();

        // ---- death that has to work. The cooldown would hide a second life here, so it is set back first
        for (String how : List.of("kill", "void", "creative")) {
            wear(15);
            forget();
            sleep(3000); // the game protects whoever has just come back
            srv(p -> {
                p.setHealth(p.getMaxHealth());
                p.invulnerableTime = 0;
                switch (how) {
                    case "kill" -> p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack(), "kill " + p.getScoreboardName());
                    case "void" -> p.teleportTo(p.getX(), p.level().getMinBuildHeight() - 5000, p.getZ());
                    default -> {
                        var other = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(p.serverLevel());
                        other.getAbilities().instabuild = true;
                        p.hurt(p.damageSources().playerAttack(other), 1e9F);
                    }
                }
            });
            boolean died = false;
            for (int i = 0; i < 200 && !died; i++) { died = server(p -> p.isDeadOrDying()); sleep(100); }
            check(how + " still works", died);
            if (died) respawn();
            else srv(p -> { var at = p.serverLevel().getSharedSpawnPos(); p.teleportTo(at.getX(), at.getY(), at.getZ()); });
        }

        // ---- taken off
        wear(15);
        wear(0);
        check("no effects left: " + effects(), effects().replace("legendarysurvivaloverhaul:temperature_immunity", "").equals("[]")); // that one comes with dying
        check("no attributes left", server(p -> BuiltInRegistries.ATTRIBUTE.holders().noneMatch(a -> p.getAttributes().hasAttribute(a) && p.getAttribute(a).getModifiers().stream().anyMatch(m -> m.id().getNamespace().equals("supergear")))));
        check("health, speed, step and jump as before", attr(Attributes.MAX_HEALTH) == bareHealth && attr(Attributes.MOVEMENT_SPEED) == bareSpeed && attr(Attributes.STEP_HEIGHT) == bareStep && attr(Attributes.JUMP_STRENGTH) == bareJump);
        check("health is not above its maximum", server(p -> p.getHealth() <= p.getMaxHealth()));
        check("no flight left", attr(NeoForgeMod.CREATIVE_FLIGHT) == 0);

        // ---- colors
        wear(15);
        var type = Class.forName("dev.convergence.supergear.GearColors");
        var make = type.getConstructor(int.class, int.class, int.class);
        var send = Class.forName("dev.convergence.supergear.Net").getMethod("color", EquipmentSlot.class, type);
        Object red = make.newInstance(0xFF0000, 0x00FF00, 0x0000FF);
        run(() -> { try { send.invoke(null, EquipmentSlot.CHEST, red); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
        settle();
        check("colors arrive on the server: " + server(p -> shown(p.getItemBySlot(EquipmentSlot.CHEST))), server(p -> red.equals(p.getItemBySlot(EquipmentSlot.CHEST).get(colors()))));
        check("and come back to the client", client(() -> red.equals(mc.player.getItemBySlot(EquipmentSlot.CHEST).get(colors()))));
        check("other pieces keep theirs", server(p -> !p.getItemBySlot(EquipmentSlot.HEAD).has(colors())));
        Object wild = make.newInstance(0x7FABCDEF, -1, 0);
        run(() -> { try { send.invoke(null, EquipmentSlot.LEGS, wild); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
        settle();
        check("wild numbers are cut", server(p -> make(make, 0xABCDEF, 0xFFFFFF, 0).equals(p.getItemBySlot(EquipmentSlot.LEGS).get(colors()))));
        srv(p -> p.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS)));
        run(() -> { try { send.invoke(null, EquipmentSlot.FEET, red); send.invoke(null, EquipmentSlot.MAINHAND, red); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
        settle();
        check("only this armor takes colors", server(p -> !p.getItemBySlot(EquipmentSlot.FEET).has(colors()) && !p.getMainHandItem().has(colors())));
        check("colors are kept by saving and loading", server(p -> {
            var s = p.getItemBySlot(EquipmentSlot.CHEST);
            return ItemStack.matches(s, ItemStack.parseOptional(p.registryAccess(), (net.minecraft.nbt.CompoundTag) s.save(p.registryAccess())));
        }));
        ItemStack chest = server(p -> p.getItemBySlot(EquipmentSlot.CHEST).copy());
        var grid = CraftingInput.of(2, 1, List.of(chest, new ItemStack(Items.BLUE_DYE)));
        ItemStack dyed = server(p -> p.level().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, p.level()).map(r -> r.value().assemble(grid, p.registryAccess())).orElse(ItemStack.EMPTY));
        String was = shown(chest), is = shown(dyed);
        check("a dye mixes into the plates only: " + is, dyed.is(chest.getItem()) && !is.equals(was) && is.toLowerCase(Locale.ROOT).endsWith(was.substring(was.indexOf("trim")).toLowerCase(Locale.ROOT)));
        shot("super_colors");

        keys();
        paints();
        looks();

        // ---- a relog: the player is written to disk and read again
        wear(15);
        srv(p -> { p.setHealth(p.getMaxHealth()); p.setItemSlot(EquipmentSlot.CHEST, chest.copy()); });
        srv(p -> { p.teleportTo(p.getX(), p.getY() + 20, p.getZ()); p.getAbilities().flying = true; p.onUpdateAbilities(); });
        sleep(500);
        double high = server(p -> p.getY());
        Lan.disconnect();
        settle();
        run(() -> mc.createWorldOpenFlows().openWorld(WORLD, () -> {}));
        inWorld("the world opens again");
        check("colors after a relog", server(p -> red.equals(p.getItemBySlot(EquipmentSlot.CHEST).get(colors()))));
        check("health after a relog " + server(p -> p.getHealth()), server(p -> p.getHealth() == p.getMaxHealth() && p.getMaxHealth() == max));
        check("flight after a relog", server(p -> p.mayFly()) && client(() -> mc.player.mayFly()));
        check("still in the air after a relog: " + high + " " + server(p -> p.getY()), server(p -> p.getAbilities().flying && Math.abs(p.getY() - high) < 1) && client(() -> mc.player.getAbilities().flying));
        Script.tips("tips super_tips supergear:convergence_helmet supergear:convergence_chestplate supergear:convergence_leggings supergear:convergence_boots supergear:convergent_alloy supergear:convergence_core".split(" "));
    }

    @SuppressWarnings("unchecked")
    static <T> net.neoforged.neoforge.common.ModConfigSpec.ConfigValue<T> config(String name) {
        try {
            var f = Class.forName("dev.convergence.supergear.Config").getDeclaredField(name);
            f.setAccessible(true);
            return (net.neoforged.neoforge.common.ModConfigSpec.ConfigValue<T>) f.get(null);
        } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
    }
    /** As a click in the list does it. */
    static void flip(String id) { run(() -> dev.convergence.supergear.Buffs.toggle(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(id)).orElseThrow())); settle(); }
    static void buffs(boolean on) { srv(p -> { var c = SuperArmor.<Boolean>config("BUFFS"); c.set(on); c.save(); }); }

    static final String BIG = "supergear:convergence";
    static boolean part(MobEffectInstance e) { return e.isInfiniteDuration() && e.isAmbient() && !e.isVisible() && !e.showIcon(); }
    static java.util.TreeSet<String> parts(net.minecraft.world.entity.player.Player p) {
        var l = new java.util.TreeSet<String>();
        for (var e : p.getActiveEffects()) if (part(e)) l.add(e.getEffect().getRegisteredName());
        return l;
    }
    static String shownEffects() { return client(() -> dev.convergence.nexus.compat.SupergearCompat.shown(mc.player).stream().map(e -> e.getEffect().getRegisteredName()).toList().toString()); }

    /** The full set's one big effect: what is in it, that nothing of it stays behind, and how it is shown. */
    static void allBuffs() throws Exception {
        buffs(true);
        wear(15);
        List<String> leftOut = server(p -> { var l = new java.util.ArrayList<String>(SuperArmor.<List<? extends String>>config("OFF_AT_FIRST").get()); l.addAll(SuperArmor.<List<? extends String>>config("NEVER").get()); return l; });
        var want = new java.util.TreeSet<String>();
        BuiltInRegistries.MOB_EFFECT.holders().filter(h -> h.value().getCategory() == net.minecraft.world.effect.MobEffectCategory.BENEFICIAL && !h.value().isInstantenous()
                && !leftOut.contains(h.getRegisteredName()) && !h.getRegisteredName().equals(BIG)).forEach(h -> want.add(h.getRegisteredName()));
        want.remove("minecraft:night_vision"); // comes from the helmet
        sleep(1500);
        var have = server(SuperArmor::parts);
        var missing = new java.util.TreeSet<>(want); missing.removeAll(have);
        var extra = new java.util.TreeSet<>(have); extra.removeAll(want);
        log("parts " + have.size() + ": " + have);
        check(have.size() + " of " + want.size() + " good effects, missing " + missing + ", too many " + extra, extra.isEmpty() && missing.isEmpty());
        check("the strongest are in it", have.containsAll(List.of("minecraft:strength", "minecraft:regeneration", "minecraft:resistance")));
        for (String id : leftOut) if (!BuiltInRegistries.MOB_EFFECT.containsKey(ResourceLocation.parse(id))) log("left out, but not in the game: " + id);
        check("one effect is shown: " + shownEffects(), shownEffects().equals("[" + BIG + "]"));
        log("speed " + attr(Attributes.MOVEMENT_SPEED) + ", step " + attr(Attributes.STEP_HEIGHT) + ", jump " + attr(Attributes.JUMP_STRENGTH) + ", health " + attr(Attributes.MAX_HEALTH)
                + ", damage " + attr(Attributes.ATTACK_DAMAGE) + ", attack speed " + attr(Attributes.ATTACK_SPEED) + ", gravity " + attr(Attributes.GRAVITY) + ", scale " + attr(Attributes.SCALE));
        check("gravity and size stay normal", Math.abs(attr(Attributes.GRAVITY) - 0.08) < 1e-6 && attr(Attributes.SCALE) == 1);
        log("a hit of 1000 takes " + hit("minecraft:generic", 1000));
        float dealt = server(p -> {
            var z = EntityType.IRON_GOLEM.create(p.level());
            z.moveTo(p.getX() + 1, p.getY(), p.getZ());
            p.level().addFreshEntity(z);
            float before = z.getHealth();
            p.attack(z);
            float d = before - z.getHealth();
            z.discard();
            return d;
        });
        check("a bare hand deals " + dealt, dealt > 1);
        srv(p -> { p.getFoodData().setFoodLevel(5); });
        sleep(6000);
        check("hunger fills up", server(p -> p.getFoodData().getFoodLevel()) >= 7);

        // ---- how it looks
        shot("buffs_hud");
        open();
        settle();
        shot("buffs_closed");
        double[] at = client(() -> { try { var f = dev.convergence.nexus.client.NexusScreen.class.getDeclaredField("buffsAt"); f.setAccessible(true); int[] b = (int[]) f.get(nexus()); return b == null ? null : new double[]{b[0] + 9, b[1] + 9}; } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
        check("the big effect can be clicked", at != null);
        if (at != null) {
            hover(at[0], at[1]);
            settle();
            shot("buffs_tip");
            click(at[0], at[1], 0);
            settle();
            double[] o = client(() -> new double[]{nexus().getGuiLeft(), nexus().getGuiTop() + 23});
            hover(o[0] + 14, o[1] + 40);
            settle();
            shot("buffs_open");
            // ---- the switches: Absorption is first, and goes and comes with a click
            check("Absorption is on", server(p -> parts(p).contains("minecraft:absorption")));
            click(o[0] + 14, o[1] + 40, 0);
            settle();
            check("a click switches it off", server(p -> !p.hasEffect(MobEffects.ABSORPTION)) && client(() -> !mc.player.hasEffect(MobEffects.ABSORPTION)));
            sleep(5500);
            check("and it stays off", server(p -> !p.hasEffect(MobEffects.ABSORPTION)));
            shot("buffs_one_off");
            click(o[0] + 14, o[1] + 40, 0);
            settle();
            check("another click brings it back", server(p -> parts(p).contains("minecraft:absorption")));
            flip("minecraft:night_vision");
            check("night vision goes too", server(p -> !p.hasEffect(MobEffects.NIGHT_VISION)));
            flip("minecraft:night_vision");
            check("and comes back", server(p -> p.hasEffect(MobEffects.NIGHT_VISION)));
            flip("minecraft:slow_falling");
            check("one that starts off can be switched on", server(p -> parts(p).contains("minecraft:slow_falling")));
            flip("minecraft:slow_falling");
            flip("minecraft:poison");
            check("a harmful one cannot", server(p -> !p.hasEffect(MobEffects.POISON)));
            run(() -> { for (int i = 0; i < 40; i++) mc.screen.mouseScrolled(o[0] + 14, o[1] + 40, 0, -1); });
            settle();
            shot("buffs_end");
            click(o[0] + 14, o[1] + 14, 0);
            settle();
            shot("buffs_closed_again");
        }
        close();
        srv(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE));
        sleep(500);
        run(() -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player, mc.player.connection.enabledFeatures(), false)));
        settle();
        shot("buffs_creative");
        run(() -> mc.setScreen(null));
        srv(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL));
        run(() -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
        sleep(800);
        shot("buffs_front");
        run(() -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
        sleep(500);
        shot("buffs_back");
        run(() -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));

    }

    /** It comes back when it is taken, goes with the armor, and gives way to a death that has to work. */
    static void buffsGone(double bareHealth, double bareStep, double bareJump) throws Exception {
        buffs(true);
        wear(15);
        int all = server(p -> parts(p).size());
        srv(p -> p.removeAllEffects());
        sleep(500);
        check("milk does not take it for long: " + server(p -> parts(p).size()), server(p -> parts(p).size()) >= all - 1 && all > 90);
        wear(7);
        check("three pieces give nothing: " + effects(), server(p -> parts(p).isEmpty()) && !effects().contains(BIG));
        wear(15);
        srv(p -> p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 4)));
        wear(0);
        sleep(5000);
        check("nothing comes out from under a stronger potion: " + effects(), effects().equals("[]"));
        check("no attributes left", attr(Attributes.MAX_HEALTH) == bareHealth && server(p -> p.getAttribute(Attributes.MOVEMENT_SPEED).getModifiers().isEmpty()) && attr(Attributes.STEP_HEIGHT) == bareStep && attr(Attributes.JUMP_STRENGTH) == bareJump);
        check("no flight and no extra hearts left", !server(p -> p.mayFly()) && server(p -> p.getAbsorptionAmount()) == 0 && server(p -> p.getHealth() <= p.getMaxHealth()));

        // ---- death that has to work
        for (String how : List.of("kill", "void", "creative")) {
            wear(15);
            forget();
            sleep(3000);
            srv(p -> {
                switch (how) {
                    case "kill" -> p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack(), "kill " + p.getScoreboardName());
                    case "void" -> p.teleportTo(p.getX(), p.level().getMinBuildHeight() - 5000, p.getZ());
                    default -> {
                        var other = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(p.serverLevel());
                        other.getAbilities().instabuild = true;
                        p.hurt(p.damageSources().playerAttack(other), 1e9F);
                    }
                }
            });
            sleep(100);
            boolean died = until(() -> server(p -> p.isDeadOrDying()), 15000);
            check(how + " still works with every effect", died);
            if (died) respawn();
            else srv(p -> { var to = p.serverLevel().getSharedSpawnPos(); p.teleportTo(to.getX(), to.getY(), to.getZ()); });
        }

    }

    /** Without BCLib in the list of mods: opening a world a second time stops in its world check here. */
    static void buffsRelog() throws Exception {
        buffs(true);
        wear(15);
        sleep(1500);
        flip("minecraft:strength");
        int before = server(p -> parts(p).size());
        float health = server(p -> { p.setHealth(p.getMaxHealth()); return p.getMaxHealth(); });
        Lan.disconnect();
        settle();
        run(() -> mc.createWorldOpenFlows().openWorld(WORLD, () -> {}));
        inWorld("the world opens again");
        sleep(1500);
        int after = server(p -> parts(p).size());
        check("the same after a relog: " + before + " " + after + ", health " + health + " " + server(p -> p.getHealth()), Math.abs(after - before) <= 1 && server(p -> p.getHealth()) == health);
        check("what was switched off stays off", server(p -> !p.hasEffect(MobEffects.DAMAGE_BOOST)) && client(() -> dev.convergence.supergear.Buffs.here().stream().anyMatch(b -> b.effect().is(MobEffects.DAMAGE_BOOST) && !b.on())));
        wear(0);
        sleep(1500);
        check("and gone when it is taken off: " + effects(), server(p -> parts(p).isEmpty()) && !effects().contains(BIG));
    }

    /** Presses the color key, bound to J, over the first slot that holds a piece. Says which screen is open afterwards. */
    static String press() {
        return client(() -> {
            try {
                var f = Class.forName("dev.convergence.supergear.client.SuperGearClient").getDeclaredField("KEY");
                f.setAccessible(true);
                var key = (net.minecraft.client.KeyMapping) f.get(null);
                var hovered = net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.class.getDeclaredField("hoveredSlot");
                hovered.setAccessible(true);
                var screen = (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) mc.screen;
                hovered.set(screen, screen.getMenu().slots.stream().filter(x -> x.getItem().is(item("supergear:convergence_helmet", 1).getItem())).findFirst().orElseThrow());
                key.setKey(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(74));
                mc.keyboardHandler.keyPress(mc.getWindow().getWindow(), 74, 0, 1, 0);
                key.setKey(com.mojang.blaze3d.platform.InputConstants.UNKNOWN);
                return mc.screen == null ? "none" : mc.screen.getClass().getSimpleName();
            } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
        });
    }

    static void keys() {
        srv(p -> {
            p.getInventory().setItem(9, item("supergear:convergence_helmet", 1));
            p.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, who) -> net.minecraft.world.inventory.ChestMenu.threeRows(id, inv), net.minecraft.network.chat.Component.literal("Chest")));
        });
        until(() -> mc.screen instanceof net.minecraft.client.gui.screens.inventory.ContainerScreen, 5000);
        String got = press();
        settle();
        check("the color key works in a chest: " + got, got.equals("ColorScreen"));
        check("and the chest is closed on the server", server(p -> p.containerMenu == p.inventoryMenu));
        run(() -> mc.setScreen(null));
        srv(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE));
        sleep(500);
        run(() -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player, mc.player.connection.enabledFeatures(), false)));
        settle();
        boolean typed = client(() -> {
            try {
                var tab = net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.class.getDeclaredMethod("selectTab", net.minecraft.world.item.CreativeModeTab.class);
                tab.setAccessible(true);
                tab.invoke(mc.screen, net.minecraft.world.item.CreativeModeTabs.searchTab());
                var slots = ((net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) mc.screen).getMenu().slots;
                slots.get(0).set(item("supergear:convergence_helmet", 1));
                return true;
            } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
        });
        got = press();
        check("no color screen while typing in the creative search: " + got, typed && got.equals("CreativeModeInventoryScreen"));
        run(() -> mc.setScreen(null));
        srv(p -> { p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.getInventory().setItem(9, ItemStack.EMPTY); });
        sleep(500);
    }

    /** A color bar being dragged asks for a new color every frame. */
    static void paints() {
        try {
            var c = Class.forName("dev.convergence.supergear.client.Paint");
            var colors = Class.forName("dev.convergence.supergear.GearColors");
            var make = colors.getConstructor(int.class, int.class, int.class);
            var solid = c.getDeclaredMethod("solid", colors);
            var list = c.getDeclaredField("SOLID");
            solid.setAccessible(true);
            list.setAccessible(true);
            for (int i = 0; i < 180; i++) {
                int n = i;
                run(() -> { try { solid.invoke(null, make.newInstance(n * 971, 5, 5)); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
                sleep(16);
            }
            int size = client(() -> { try { return ((List<?>) list.get(null)).size(); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
            check("180 colors in a row leave few textures: " + size, size < 60);
        } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
    }

    /** Pictures only: around the wearer, crouching, single pieces, a stand, and the color screen. */
    static void looks() {
        wear(15);
        srv(p -> { p.getAbilities().flying = false; p.onUpdateAbilities(); p.serverLevel().setDayTime(6000); });
        boolean gui = mc.options.hideGui;
        run(() -> { mc.setScreen(null); mc.options.hideGui = true; mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT); mc.player.setXRot(8); });
        for (int turn = 0; turn < 3; turn++) {
            int t = turn;
            run(() -> { mc.player.yBodyRot = mc.player.yBodyRotO = mc.player.getYRot() + (t - 1) * 40; });
            sleep(150);
            shot("super_front_" + turn);
        }
        run(() -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
        sleep(400);
        shot("super_back");
        run(() -> { mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT); mc.options.keyShift.setDown(true); });
        sleep(600);
        shot("super_crouch");
        run(() -> { mc.options.keyShift.setDown(false); mc.options.keyUp.setDown(true); });
        sleep(700);
        shot("super_walk");
        run(() -> mc.options.keyUp.setDown(false));
        srv(p -> {
            for (int i = 0; i < 5; i++) {
                var stand = EntityType.ARMOR_STAND.create(p.level());
                var look = p.getLookAngle();
                stand.moveTo(p.getX() + look.x * 3.5 + look.z * (i - 2) * 1.6, p.getY(), p.getZ() + look.z * 3.5 - look.x * (i - 2) * 1.6, p.getYRot() + 180, 0);
                for (int k = 0; k < 4; k++) if (i == 4 || i == k) {
                    var s = item("supergear:convergence_" + PIECES[k], 1);
                    if (i == 4) s.enchant(p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING), 3);
                    stand.setItemSlot(SLOTS[k], s);
                }
                p.level().addFreshEntity(stand);
            }
        });
        run(() -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
        sleep(900);
        shot("super_stands");
        run(() -> { mc.options.hideGui = gui; try { Class.forName("dev.convergence.supergear.client.ColorScreen").getMethod("open").invoke(null); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
        sleep(500);
        check("the color screen opens", client(() -> mc.screen != null && mc.screen.getClass().getSimpleName().equals("ColorScreen")));
        shot("super_color_screen");
        run(() -> mc.setScreen(null));
        settle();
    }

    static Object make(java.lang.reflect.Constructor<?> c, int a, int b, int d) { try { return c.newInstance(a, b, d); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } }

    /** Makes the second life ready again, as if its time had passed. */
    static void forget() {
        srv(p -> {
            var type = net.neoforged.neoforge.registries.NeoForgeRegistries.ATTACHMENT_TYPES.get(ResourceLocation.parse("supergear:state"));
            p.removeData(type);
            p.getCooldowns().removeCooldown(item("supergear:convergence_chestplate", 1).getItem());
        });
        sleep(200);
    }
}
