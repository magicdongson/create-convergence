package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.simibubi.create.AllBlocks;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** The balance table: changed items show their number in the tooltip and deal or give it, two guns hit as hard as their file says,
 *  Protection counts half, and the Blaze Forger's super mode takes no second kind of it. */
final class Gear {
    private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] PIECES = {"helmet", "chestplate", "leggings", "boots"};
    private static final List<Float> HITS = new ArrayList<>(); // touched on the server's thread only
    private static IronGolem golem;
    private static float taken; // by the player, from the last hit

    static void main() throws Exception {
        create();
        close();
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Gear::hit);
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> { if (e.getEntity() instanceof ServerPlayer) taken = e.getNewDamage(); });
        sleep(4000); // a player who just joined takes no damage for three seconds
        Map<String, Map<String, Double>> want = table();
        want.forEach(Gear::tooltip);
        want.forEach((id, v) -> { if (v.containsKey("damage") || v.containsKey("speed")) melee(id, v.get("damage")); });
        robes();
        gun("cgs:nailgun", "cgs:nail", 3);
        gun("cgs:nailgun", "cgs:nail_steel", 5);
        gun("cgs:gatling", "cgs:round_gatling", 6);
        gun("cgs:gatling", "cgs:round_gatling_piercing", 8);
        srv(p -> { golem.discard(); p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); });
        forger();
        oldSteel();
        workHardened();
        protection(); // last: Legendary Survival Overhaul breaks limbs, and a broken arm mines slowly
    }

    // ---- bronze: each block mined within three seconds adds 8% speed, up to 40%, for client and server alike ----
    private static float digs(net.minecraft.world.entity.player.Player p) { return p.getDigSpeed(Blocks.STONE.defaultBlockState(), p.blockPosition().below()); }

    private static AttributeModifier hardened() {
        return server(p -> p.getAttribute(Attributes.BLOCK_BREAK_SPEED).getModifier(ResourceLocation.parse("alloygear:work_hardened")));
    }

    private static void mine(int blocks) {
        for (int i = 0; i < blocks; i++) {
            boolean gone = server(p -> {
                BlockPos b = p.blockPosition().offset(2, 1, 0);
                p.level().setBlockAndUpdate(b, Blocks.STONE.defaultBlockState());
                return p.gameMode.destroyBlock(b) && p.level().getBlockState(b).isAir();
            });
            if (!gone) check("a bronze pickaxe mines stone", false);
            sleep(200);
        }
    }

    /** Both speeds as a multiple of the ones before the first block. */
    private static void faster(String when, float client, float server, double want) {
        float c = client(() -> digs(mc.player)) / client, s = server(p -> digs(p)) / server;
        check(when + " mining is " + want + " times as fast: client " + c + ", server " + s, near(c, want) && near(s, want));
    }

    private static void workHardened() {
        srv(p -> { p.removeAllEffects(); ModularTools.hand(p, stack("alloygear:bronze_pickaxe")); });
        sleep(4000); // an earlier run is over
        float client = client(() -> digs(mc.player)), server = server(p -> digs(p));
        check("client and server mine stone equally fast: " + client + ", " + server, server > 1 && near(client, server));
        mine(1);
        faster("after one block", client, server, 1.08);
        mine(5);
        faster("after six blocks", client, server, 1.4);
        AttributeModifier full = hardened();
        mine(3);
        check("at the full bonus nothing new is sent for a block", full != null && hardened() == full);
        sleep(3600);
        faster("three seconds later", client, server, 1);
        mine(2);
        srv(p -> ModularTools.hand(p, stack("minecraft:iron_pickaxe")));
        sleep(300);
        check("another tool does not get the bonus", hardened() == null);
        srv(p -> ModularTools.clear(p));
    }

    // ---- Immersive Engineering's steel tools: no longer made, but those that exist keep their repair ----
    private static void oldSteel() {
        BlockPos d = server(p -> {
            BlockPos at = p.blockPosition().above(20);
            for (BlockPos b : BlockPos.betweenClosed(at.offset(-9, -1, -4), at.offset(9, 12, 4))) p.level().setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
            for (BlockPos b : BlockPos.betweenClosed(at.offset(-9, -1, -4), at.offset(9, -1, 4))) p.level().setBlockAndUpdate(b, Blocks.STONE.defaultBlockState());
            p.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 3.5);
            ModularTools.at = at;
            return at;
        });
        sleep(1000);
        srv(p -> {
            var l = p.serverLevel();
            l.setBlockAndUpdate(d, AllBlocks.DEPOT.getDefaultState());
            ModularTools.clear(p);
            ItemStack old = stack("immersiveengineering:pickaxe_steel");
            old.set(ModularTools.handleType(), ModularTools.BRASS);
            ModularTools.ench(p, old, Enchantments.EFFICIENCY, 3);
            old.set(DataComponents.DAMAGE, old.getMaxDamage() - 1);
            check("a brass handle still gives an old steel pickaxe reach", old.getAttributeModifiers().modifiers().stream().anyMatch(m -> m.attribute().is(Attributes.BLOCK_INTERACTION_RANGE) && near(m.modifier().amount(), 0.25)));
            ModularTools.hand(p, old);
            ModularTools.click(p, d);
            ModularTools.hand(p, new ItemStack(ModularTools.ingot("steel"), 5));
            for (int i = 0; i < 4; i++) ModularTools.click(p, d);
            String laid = ModularTools.laid(p, ModularTools.onDepot(p, d));
            check("an old steel pickaxe takes two steel ingots on a depot, half of its three rounded up: " + laid, laid.equals("2"));
            l.setBlockAndUpdate(d.above(2), AllBlocks.MECHANICAL_PRESS.getDefaultState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
            ModularTools.motor(l, d.above(2).north(), Direction.SOUTH);
        });
        boolean done = ModularTools.waitFor(p -> ModularTools.onDepot(p, d).is(ModularTools.it("immersiveengineering:pickaxe_steel")) && ModularTools.onDepot(p, d).getDamageValue() == 0, 15000);
        srv(p -> {
            ItemStack t = ModularTools.onDepot(p, d).copy();
            check("the press repairs it and it stays the old tool: " + ModularTools.data(p, t), done && ModularTools.BRASS.equals(ModularTools.handle(t)) && ModularTools.ench(t).size() == 1);
            var l = p.serverLevel();
            l.removeBlock(d.above(2).north(), false); l.removeBlock(d.above(2), false); l.removeBlock(d, false);
            for (String shape : new String[]{"sword", "pickaxe", "axe", "shovel", "hoe"}) {
                ModularTools.clear(p);
                ItemStack made = ModularTools.anvil(p, stack("create_wt:steel_" + shape + "_head"), stack("alloygear:brass_handle")).out();
                check("a new steel " + shape + " head on a handle gives Alloyed's tool: " + made, made.is(ModularTools.it("alloyed:steel_" + shape)) && ModularTools.BRASS.equals(ModularTools.handle(made)));
            }
            ModularTools.clear(p);
            ItemStack head = ModularTools.wearOut(p, stack("immersiveengineering:pickaxe_steel"));
            check("a worn out old steel pickaxe leaves its broken head: " + ModularTools.data(p, head), ModularTools.broken(head));
            ModularTools.clear(p);
        });
    }

    /** Our numbers: the list alloygear ships, and four weapons that Cataclysm's config changes. equipment_check.py compares both with changes.tsv. */
    private static Map<String, Map<String, Double>> table() throws Exception {
        Map<String, Map<String, Double>> want = new LinkedHashMap<>();
        try (var in = Class.forName("dev.convergence.alloygear.AlloyGear").getResourceAsStream("/alloygear_balance.json")) {
            JsonObject items = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("items");
            for (var e : items.entrySet()) {
                Map<String, Double> v = new LinkedHashMap<>();
                for (var n : e.getValue().getAsJsonObject().entrySet()) v.put(n.getKey(), n.getValue().getAsJsonArray().get(1).getAsDouble());
                want.put(e.getKey(), v);
            }
        }
        check("alloygear changes 51 items: " + want.size(), want.size() == 51);
        for (var id : List.of("the_immolator 12", "the_annihilator 11", "meat_shredder 12", "tidal_claws 11"))
            want.put("cataclysm:" + id.split(" ")[0], Map.of("damage", Double.valueOf(id.split(" ")[1])));
        return want;
    }

    private static ItemStack stack(String id) {
        var i = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElseThrow(() -> new IllegalStateException("no item " + id));
        return new ItemStack(i);
    }

    private static boolean near(double a, double b) { return Math.abs(a - b) < 0.02; }

    // ---- what the player reads ----
    private static void tooltip(String id, Map<String, Double> want) {
        List<String> tip = client(() -> Screen.getTooltipFromItem(mc, stack(id)).stream().map(Component::getString).toList());
        want.forEach((what, n) -> {
            String name = client(() -> I18n.get(switch (what) { case "damage" -> "attribute.name.generic.attack_damage"; case "speed" -> "attribute.name.generic.attack_speed"; case "toughness" -> "attribute.name.generic.armor_toughness"; default -> "attribute.name.generic.armor"; }));
            // another mod adds how the number comes about: "8 Attack Damage [1 + 7]"
            var line = Pattern.compile("^\\W*([\\d.]+)\\s+" + Pattern.quote(name) + "\\s*(\\[.*])?\\W*$");
            List<Double> shown = tip.stream().map(line::matcher).filter(java.util.regex.Matcher::matches).map(m -> Double.valueOf(m.group(1))).toList();
            boolean ok = shown.size() == 1 && near(shown.getFirst(), n);
            check(id + " shows " + what + " " + n + ": " + shown + (ok ? "" : " in " + tip), ok);
        });
    }

    // ---- what a hit does ----
    private static void hit(LivingIncomingDamageEvent e) {
        if (e.getEntity() == golem && e.getSource().getEntity() instanceof ServerPlayer) HITS.add(e.getAmount());
    }

    /** A new golem without armor or a will of its own, three blocks in front of the player, who holds this. */
    private static void face(ServerPlayer p, ItemStack held) {
        if (golem != null) golem.discard();
        p.removeAllEffects();
        p.setHealth(p.getMaxHealth());
        p.setItemInHand(InteractionHand.MAIN_HAND, held);
        golem = EntityType.IRON_GOLEM.create(p.serverLevel());
        golem.setNoAi(true);
        golem.moveTo(p.getX(), p.getY(), p.getZ() + 3, 180, 0);
        p.serverLevel().addFreshEntity(golem);
        HITS.clear();
    }

    private static void melee(String id, Double damage) {
        srv(p -> face(p, stack(id)));
        sleep(300); // the next tick gives the player what the weapon has
        boolean ready = false;
        for (int i = 0; i < 100 && !(ready = server(p -> p.getAttackStrengthScale(0) >= 1)); i++) sleep(50);
        double want = damage != null ? damage : 4; // the Bone Dagger only gets faster
        float[] got = server(p -> {
            float before = golem.getHealth();
            p.attack(golem);
            return new float[]{HITS.isEmpty() ? -1 : HITS.getFirst(), before - golem.getHealth()};
        });
        check("a full swing of " + id + " hits for " + want + ": " + got[0] + ", the golem lost " + got[1], ready && near(got[0], want) && near(got[1], want));
    }

    private static void robes() {
        for (String s : new String[]{"archevoker", "cryomancer", "cultist", "electromancer", "plagued", "priest", "pyromancer", "shadowwalker", "wizard"}) {
            srv(p -> { for (EquipmentSlot e : WORN) p.setItemSlot(e, ItemStack.EMPTY); });
            sleep(200);
            int bare = server(p -> p.getArmorValue());
            srv(p -> { for (int i = 0; i < 4; i++) p.setItemSlot(WORN[i], stack("irons_spellbooks:" + s + "_" + PIECES[i])); });
            sleep(200);
            int worn = server(p -> p.getArmorValue()) - bare;
            check("the " + s + " set gives 15 armor: " + worn, worn == 15);
        }
        srv(p -> { for (int i = 0; i < 4; i++) p.setItemSlot(WORN[i], stack("betterend:terminite_" + PIECES[i])); });
        sleep(200);
        srv(p -> {
            double armor = p.getAttributeValue(Attributes.ARMOR), tough = p.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
            check("the terminite set gives 20 armor and 12 toughness: " + armor + ", " + tough, near(armor, 20) && near(tough, 12));
        });
        srv(p -> { for (EquipmentSlot e : WORN) p.setItemSlot(e, ItemStack.EMPTY); });
    }

    // ---- guns: the shot is made as the mod makes it, only without ammunition, air and the trigger ----
    private static void gun(String id, String round, double want) {
        srv(p -> { p.setYRot(0); p.setYHeadRot(0); p.setXRot(5); face(p, stack(id)); });
        sleep(300);
        for (int i = 0; i < 8; i++) {
            srv(p -> { golem.setHealth(golem.getMaxHealth()); golem.invulnerableTime = 0; shoot(p, round); });
            sleep(150);
        }
        List<Float> got = server(p -> List.copyOf(HITS));
        double least = got.stream().mapToDouble(x -> x).min().orElse(-1); // a critical hit or one to the head is more
        check(round + " of " + id + " hits for " + want + ": " + got, got.size() >= 4 && near(least, want));
    }

    private static void shoot(ServerPlayer p, String round) {
        try {
            String ntgl = "com.nukateam.ntgl.common.";
            Class<?> type = Class.forName(ntgl + "data.WeaponData"), managers = Class.forName(ntgl + "util.managers.ProjectileManager");
            Object data = type.getConstructor(ItemStack.class, net.minecraft.world.entity.LivingEntity.class).newInstance(p.getMainHandItem(), p);
            Class.forName(ntgl + "util.util.WeaponStateHelper").getMethod("setCurrentAmmo", type, ResourceLocation.class).invoke(null, data, ResourceLocation.parse(round));
            Object factory = managers.getMethod("getFactory", type).invoke(managers.getMethod("getInstance").invoke(null), data);
            var shot = (net.minecraft.world.entity.Entity) Class.forName(ntgl + "util.interfaces.IProjectileFactory").getMethod("create", Level.class, type).invoke(factory, p.serverLevel(), data);
            shot.getClass().getMethod("setWeapon", ItemStack.class).invoke(shot, p.getMainHandItem());
            p.serverLevel().addFreshEntity(shot);
            shot.tick();
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }

    // ---- Protection ----
    private static ItemEnchantments enchantments(ServerPlayer p, Object... idAndLevel) {
        var all = p.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var m = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (int i = 0; i < idAndLevel.length; i += 2)
            m.set(all.getHolderOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse((String) idAndLevel[i]))), (int) idAndLevel[i + 1]);
        return m.toImmutable();
    }

    /** What is left of 10 points of plain damage, which armor points do not stop but Protection does. Not the health lost: a hit
     *  that breaks a limb also takes a heart off the most the player can have (Legendary Survival Overhaul). */
    private static float left(int level) {
        srv(p -> {
            for (int i = 0; i < 4; i++) {
                ItemStack s = stack("minecraft:iron_" + PIECES[i]);
                if (level > 0) EnchantmentHelper.setEnchantments(s, enchantments(p, "minecraft:protection", level));
                p.setItemSlot(WORN[i], s);
            }
        });
        sleep(300);
        return server(p -> {
            p.removeAllEffects();
            p.setAbsorptionAmount(0);
            p.setHealth(p.getMaxHealth());
            p.invulnerableTime = 0;
            taken = -1;
            p.hurt(p.damageSources().generic(), 10);
            p.setHealth(p.getMaxHealth());
            return taken;
        });
    }

    private static void protection() {
        float bare = left(0), one = left(1), four = left(4);
        check("without Protection 10 damage stays 10: " + bare, near(bare, 10));
        check("a full set of Protection IV takes 32%: " + bare + " becomes " + four, Math.abs(1 - four / bare - 0.32) < 0.01);
        check("a full set of Protection I takes 8%: " + bare + " becomes " + one, Math.abs(1 - one / bare - 0.08) < 0.01);
    }

    private static void forger() {
        String chest = "minecraft:diamond_chestplate";
        for (String second : new String[]{"fire_protection", "blast_protection", "projectile_protection"}) {
            ItemEnchantments got = forge(chest, "minecraft:protection", "minecraft:" + second);
            check("super forging refuses " + second + " beside Protection: " + got, got.size() == 1);
        }
        ItemEnchantments both = forge(chest, "minecraft:protection", "minecraft:unbreaking");
        check("it still adds Unbreaking: " + both, both.size() == 2);
    }

    /** What a real Blaze Forger in super mode makes of an item with the first enchantment and a book with the second. */
    private static ItemEnchantments forge(String item, String first, String second) {
        return server(p -> {
            BlockPos at = p.blockPosition().offset(0, 0, -4);
            BlockState state = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create_enchantment_industry:blaze_forger")).defaultBlockState();
            p.serverLevel().setBlock(at, state, Block.UPDATE_ALL);
            try {
                String pack = "plus.dragons.createenchantmentindustry.common.processing.forger.";
                Class<?> block = Class.forName(pack + "BlazeForgerBlockEntity"), inventory = Class.forName(pack + "BlazeForgerInventory");
                Object forger = p.serverLevel().getBlockEntity(at);
                var special = block.getDeclaredField("special");
                special.setAccessible(true);
                special.setBoolean(forger, true);
                var slots = block.getDeclaredField("inventory");
                slots.setAccessible(true);
                var apply = inventory.getDeclaredMethod("applyEnchantments", ItemStack.class, ItemEnchantments.class, ItemEnchantments.class);
                apply.setAccessible(true);
                ItemStack s = stack(item);
                ItemEnchantments has = enchantments(p, first, 4);
                EnchantmentHelper.setEnchantments(s, has);
                apply.invoke(slots.get(forger), s, has, enchantments(p, second, 3));
                return s.getEnchantments();
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
            finally { p.serverLevel().removeBlock(at, false); }
        });
    }
}
