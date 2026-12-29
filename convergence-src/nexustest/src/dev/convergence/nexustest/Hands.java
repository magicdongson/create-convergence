package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Punchy with the rest of the pack: who draws the hand for every kind of item, at rest, in a blow, in use, in a spell. Pictures hands_* are for the eye: "p" with Punchy, "v" with it switched off. */
final class Hands {
    /** Another mod draws these or moves them, so Punchy has to leave them alone. */
    static final List<String> OTHERS = List.of("irons_artifice:musket", "irons_artifice:blackpowder_revolver", "irons_artifice:clockwork_rifle", "ntgl:powdergun", "thaumaturge:thaumometer", "thaumaturge:wand",
        "create:potato_cannon", "create:handheld_worldshaper", "subterrous:bulwark", "livingwind:balloon", "create:extendo_grip", "combine:horizon", "combine:fusillade", "combine:doomspeaker",
        "ars_nouveau:enchanters_sword", "cataclysm:the_incinerator", "cataclysm:gauntlet_of_guard", "legendary_monsters:chorus_blade", "immersiveengineering:revolver", "cataclysm:wrath_of_the_desert", "legendary_monsters:the_great_frost", "immersiveengineering:railgun", "ars_nouveau:spell_bow");
    static final List<String> OURS = List.of("minecraft:diamond_sword", "minecraft:iron_pickaxe", "minecraft:stone", "minecraft:bread", "minecraft:bow", "minecraft:torch", "minecraft:filled_map", "create:wrench", "ec_ad:mossy_claw", "alloyed:steel_spear",
        "combine:gravewarden", "combine:nightfall", "combine:last_light", "create_wt:iron_katana", "irons_spellbooks:claymore", "irons_spellbooks:graybeard_staff", "irons_spellbooks:iron_spell_book", "farmersdelight:skillet",
        "farmersdelight:iron_knife", "ars_nouveau:novice_spell_book", "thaumaturge:thaumium_sword", "bioscanner:scanner",
        "occultism:butcher_knife", "backpacked:backpack", "minecraft:spyglass", "minecraft:crossbow", "cataclysm:khopesh", "cataclysm:black_steel_sword", "legendary_monsters:enderitium_sword");

    static Class<?> api;
    static Object call(String m, Class<?>[] t, Object... a) { try { return api.getMethod(m, t).invoke(null, a); } catch (ReflectiveOperationException x) { return x.toString() + " " + x.getCause(); } }
    static String owner(boolean main) { return client(() -> String.valueOf(call("handOwner", new Class<?>[] {boolean.class}, main))); }
    static void on(boolean b) {
        run(() -> { try {
            var c = Class.forName("punchy.config.PunchyConfig");
            Object d = c.getMethod("snapshot").invoke(null); var f = d.getClass().getDeclaredField("enableMod"); f.setAccessible(true); f.set(d, b);
            c.getMethod("applyAndSave", d.getClass()).invoke(null, d);
        } catch (ReflectiveOperationException x) { log("switch: " + x); } });
    }
    static boolean has(String id) { return BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(id)); }
    static void hold(String main, String off) {
        srv(p -> { p.getInventory().selected = 0; p.setItemInHand(InteractionHand.MAIN_HAND, main.isEmpty() ? ItemStack.EMPTY : item(main, 1)); p.setItemInHand(InteractionHand.OFF_HAND, off.isEmpty() ? ItemStack.EMPTY : item(off, 1)); });
        sleep(1300);
    }
    static void pic(String n) { run(() -> { mc.getToasts().clear(); mc.gui.getChat().clearMessages(false); }); sleep(80); run(() -> net.minecraft.client.Screenshot.grab(mc.gameDirectory, "hands_" + n + ".png", mc.getMainRenderTarget(), c -> {})); }
    static String name(String id) { return id.substring(id.indexOf(':') + 1); }

    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        api = Class.forName("punchy.api.PunchyApi");
        srv(p -> {
            p.server.setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
            p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true); p.serverLevel().setDayTime(6000); p.getInventory().clearContent();
            BlockPos o = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, 0, 8), o.offset(9, 9, 8))) p.serverLevel().setBlock(b, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 2);
            p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 4);
        });
        run(() -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.player.getInventory().selected = 0; });
        sleep(2500);
        check("no window of Punchy opens by itself: " + client(() -> mc.screen == null ? "none" : mc.screen.getClass().getName()), client(() -> mc.screen == null));
        close();
        check("Punchy is on", Boolean.TRUE.equals(client(() -> call("isActive", new Class<?>[0]))));
        for (String s : List.of("handfit/drawn", "handfit/items", "handfit/both")) log("known to Punchy: " + s + " " + client(() -> call("registrations", new Class<?>[] {String.class}, s)));
        if (System.getProperty("nexustest.part", "").equals("looks")) { looks(); return; }
        if (System.getProperty("nexustest.part", "").equals("moves")) { belt(); roll(); grass(); return; }
        List<String> all = new ArrayList<>(OTHERS); all.addAll(OURS);
        for (String id : all) {
            if (!has(id)) { log("not here: " + id); continue; }
            hold(id, "");
            String who = owner(true); boolean others = OTHERS.contains(id);
            log("hand " + id + " " + who);
            check(id + " is drawn by " + who + (others ? ", not by Punchy" : ""), others != who.equals("punchy"));
            pic(name(id) + "_p");
        }
        on(false);
        for (String id : all) if (has(id)) { hold(id, ""); pic(name(id) + "_v"); }
        check("with the switch off Punchy draws nothing: " + owner(true), owner(true).equals("off"));
        on(true);
        blows(); belt(); roll(); grass(); map(); use(); armor(); cast("p"); on(false); sleep(500); map(); cast("v"); on(true);
        srv(p -> p.getInventory().clearContent());
    }

    /** Every weapon and everything that has a renderer of its own, for the eye: is it too big, too near, turned the wrong way? */
    static void looks() {
        List<String> ids = client(() -> BuiltInRegistries.ITEM.stream().filter(i -> { try {
            ItemStack s = new ItemStack(i); String space = BuiltInRegistries.ITEM.getKey(i).getNamespace();
            if (i instanceof net.minecraft.world.item.BlockItem || space.equals("minecraft") || space.equals("alloygear")) return false;
            return net.bettercombat.logic.WeaponRegistry.getAttributes(s) != null || mc.getItemRenderer().getModel(s, mc.level, mc.player, 0).isCustomRenderer();
        } catch (RuntimeException x) { return false; } }).map(i -> BuiltInRegistries.ITEM.getKey(i).toString()).sorted().toList());
        log("looks at " + ids.size());
        for (String id : ids) {
            srv(p -> p.setItemInHand(InteractionHand.MAIN_HAND, item(id, 1)));
            sleep(900); String who = owner(true); log("look " + id + " " + who);
            pic("look_" + id.replace(':', '.') + (who.equals("punchy") ? "_p" : "_m"));
        }
        check(ids.size() + " items were looked at", !ids.isEmpty());
        srv(p -> p.getInventory().clearContent());
    }

    /** A tool out of a slot of the Nexus: it is held without ever being in the hotbar. */
    static void belt() {
        hold("minecraft:stone", "");
        srv(p -> { var c = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).get(); int k = 0;
            for (String id : List.of("minecraft:iron_pickaxe", "minecraft:diamond_shovel", "minecraft:diamond_sword")) c.getStacksHandler(dev.convergence.nexus.Belt.Kind.values()[k++].slot).get().getStacks().setStackInSlot(0, item(id, 1)); });
        sleep(600); pic("belt_before");
        for (int k = 0; k < 3; k++) {
            int n = k; run(() -> dev.convergence.nexus.Belt.select(mc.player, n)); sleep(1300);
            check("tool slot " + n + " is in the hand, drawn by " + owner(true), client(() -> dev.convergence.nexus.Belt.active(mc.player) && mc.player.getMainHandItem() == dev.convergence.nexus.Belt.get(mc.player, n)) && owner(true).equals("punchy"));
            pic("belt_" + n);
        }
        String[] who = {""};
        run(() -> KeyMapping.click(mc.options.keyAttack.getKey())); sleep(150); who[0] = owner(true); pic("belt_blow"); sleep(2000);
        check("a sword out of its slot is swung by Better Combat: " + who[0] + ", then " + owner(true), who[0].equals("minecraft") && owner(true).equals("punchy"));
        run(() -> dev.convergence.nexus.Belt.select(mc.player, -1)); sleep(1300); pic("belt_after");
        check("back to the hotbar", client(() -> mc.player.getMainHandItem().is(net.minecraft.world.item.Items.STONE)));
    }

    static void roll() {
        hold("minecraft:diamond_sword", "minecraft:torch");
        double[] z = {client(() -> mc.player.getX() + mc.player.getZ())};
        java.util.function.Consumer<Boolean> key = d -> run(() -> { for (var k : mc.options.keyMappings) if (k.getName().contains("roll") && k.getCategory().toLowerCase().contains("roll")) { k.setDown(d); if (d) KeyMapping.click(k.getKey()); } });
        key.accept(true); for (int k = 0; k < 4; k++) { sleep(60); pic("roll_" + k); log("roll " + owner(true) + " " + owner(false)); } key.accept(false); sleep(1500);
        double way = Math.abs(client(() -> mc.player.getX() + mc.player.getZ()) - z[0]);
        check("the roll went " + way + " blocks, after it the hands are Punchy's: " + owner(true), way > 1 && owner(true).equals("punchy"));
    }

    /** Cut Through: a blow through tall grass still finds the mob behind it. */
    static void grass() {
        hold("minecraft:diamond_sword", "");
        int id = server(p -> { BlockPos o = p.blockPosition(); p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 20);
            p.serverLevel().setBlock(o.south(), Blocks.SHORT_GRASS.defaultBlockState(), 2);
            var z = net.minecraft.world.entity.EntityType.HUSK.create(p.serverLevel()); z.moveTo(o.getX() + .5, o.getY(), o.getZ() + 2.5, 180, 0); z.setNoAi(true); z.setPersistenceRequired(); p.serverLevel().addFreshEntity(z); return z.getId(); });
        sleep(1500); float before = server(p -> ((net.minecraft.world.entity.LivingEntity) p.serverLevel().getEntity(id)).getHealth());
        pic("grass_0"); run(() -> KeyMapping.click(mc.options.keyAttack.getKey())); sleep(150); pic("grass_1"); sleep(1500);
        float after = server(p -> p.serverLevel().getEntity(id) instanceof net.minecraft.world.entity.LivingEntity l ? l.getHealth() : 0f);
        check("a blow through grass hits the mob behind it: " + before + " to " + after, after < before);
        srv(p -> { var e = p.serverLevel().getEntity(id); if (e != null) e.discard(); });
    }

    /** A real map, not only its icon: with both hands, and next to a sword. */
    static void map() {
        String how = owner(true).equals("off") ? "v" : "p";
        for (boolean sword : new boolean[] {false, true}) {
            srv(p -> { var m = net.minecraft.world.item.MapItem.create(p.serverLevel(), p.getBlockX(), p.getBlockZ(), (byte) 0, true, false);
                p.setItemInHand(InteractionHand.MAIN_HAND, sword ? item("minecraft:diamond_sword", 1) : m); p.setItemInHand(InteractionHand.OFF_HAND, sword ? m : ItemStack.EMPTY); });
            sleep(2500); log("map " + owner(true) + " " + owner(false)); pic("map" + (sword ? "_sword_" : "_") + how);
        }
    }

    /** During a blow of Better Combat its own movement is seen, before and after it Punchy's hand. */
    static void blows() {
        for (String id : List.of("minecraft:diamond_sword", "combine:gravewarden", "create_wt:iron_katana", "irons_spellbooks:claymore")) {
            if (!has(id)) continue;
            hold(id, "");
            sleep(1500);
            int swung = 0, back = 0;
            for (int k = 0; k < 3; k++) {
                run(() -> KeyMapping.click(mc.options.keyAttack.getKey()));
                long beat = client(() -> (long) (mc.player.getCurrentItemAttackStrengthDelay() * 50));
                sleep(beat / 4); String a = owner(true); pic(name(id) + "_blow" + k + "a"); if (!a.equals("punchy")) swung++;
                sleep(beat / 4); pic(name(id) + "_blow" + k + "b");
                sleep(beat / 2 + 1400); if (owner(true).equals("punchy")) back++;
            }
            check(id + ": Better Combat moves the hand in " + swung + " of 3 blows, Punchy has it again after " + back, swung == 3 && back == 3);
        }
    }

    static void use() {
        for (String[] h : new String[][] {{"minecraft:diamond_sword", "minecraft:shield"}, {"minecraft:shield", ""}, {"minecraft:bow", ""}, {"minecraft:bread", ""}, {"minecraft:trident", ""}, {"minecraft:spyglass", ""}, {"thaumaturge:thaumometer", ""}, {"irons_artifice:musket", ""},
                {"ars_nouveau:novice_spell_book", ""}, {"create:potato_cannon", ""}, {"minecraft:diamond_sword", "thaumaturge:thaumometer"}, {"minecraft:diamond_sword", "minecraft:torch"}}) {
            if (!has(h[0]) || !h[1].isEmpty() && !has(h[1])) continue;
            srv(p -> { p.getFoodData().setFoodLevel(5); p.getInventory().setItem(10, item("minecraft:arrow", 64)); });
            hold(h[0], h[1]);
            String n = name(h[0]) + (h[1].isEmpty() ? "" : "+" + name(h[1]));
            pic("use_" + n + "_0");
            run(() -> { KeyMapping.set(mc.options.keyUse.getKey(), true); KeyMapping.click(mc.options.keyUse.getKey()); });
            sleep(600); pic("use_" + n + "_1"); log("use " + n + " main " + owner(true) + " off " + owner(false));
            run(() -> KeyMapping.set(mc.options.keyUse.getKey(), false)); sleep(300);
            if (client(() -> mc.screen != null)) close();
        }
        check("the game still runs after using all of them", client(() -> mc.player.isAlive()));
    }

    /** The chestplate on the arms is the one that others see. */
    static void armor() {
        srv(p -> { p.setItemSlot(EquipmentSlot.CHEST, item("minecraft:diamond_chestplate", 1)); });
        hold("", ""); pic("armor_real");
        if (net.neoforged.fml.ModList.get().isLoaded("cosmeticarmorreworked")) {
            run(() -> lain.mods.cos.api.CosArmorAPI.getCAStacksClient(mc.player.getUUID()).setStackInSlot(2, item("cataclysm:ignitium_chestplate", 1))); sleep(400); pic("armor_cosmetic");
            run(() -> { var c = lain.mods.cos.api.CosArmorAPI.getCAStacksClient(mc.player.getUUID()); c.setStackInSlot(2, ItemStack.EMPTY); c.setSkinArmor(2, true); }); sleep(400); pic("armor_hidden");
            run(() -> lain.mods.cos.api.CosArmorAPI.getCAStacksClient(mc.player.getUUID()).setSkinArmor(2, false));
            check("the real chestplate is still worn", client(() -> mc.player.getItemBySlot(EquipmentSlot.CHEST).is(net.minecraft.world.item.Items.DIAMOND_CHESTPLATE)));
        }
        for (String s : List.of("combine:none", "supergear:ascendant_chestplate", "cataclysm:ignitium_chestplate", "create:netherite_backtank", "irons_spellbooks:archevoker_chestplate")) if (has(s)) { srv(p -> p.setItemSlot(EquipmentSlot.CHEST, item(s, 1))); hold("", ""); pic("armor_" + name(s)); }
        srv(p -> p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY));
    }

    /** A spell of Iron's from a staff and from a bare hand. */
    static void cast(String how) {
        if (!net.neoforged.fml.ModList.get().isLoaded("irons_spellbooks")) return;
        for (String s : List.of("fireball", "cone_of_cold", "heal")) {
            hold("irons_spellbooks:graybeard_staff", "");
            srv(p -> p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "cast @s irons_spellbooks:" + s + " 3"));
            sleep(350); pic("cast_" + s + "_a" + how); log("cast " + s + " " + owner(true)); sleep(700); pic("cast_" + s + "_b" + how); sleep(3000);
        }
        if (how.equals("p")) check("after the spells Punchy has the hand again: " + owner(true), owner(true).equals("punchy"));
    }
}
