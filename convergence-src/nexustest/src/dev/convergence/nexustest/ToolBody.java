package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.minecraftserverzone.weaponmaster.setup.playerdata.IPlayerData;
import dev.convergence.nexus.Belt;
import dev.convergence.nexus.BodyTools;
import dev.convergence.nexus.client.BeltClient;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import top.theillusivec4.curios.api.CuriosApi;

/** The tool slot key in front of a mob, and the tools of the tool slots on the body (Weapon Master). */
final class ToolBody {
    private static final String[] IDS = Belts.IDS;
    private static final int[] ON = {1, 1, 1, 1, 1, 1, 1, 1, 1};

    static void slot(int k, String id) { srv(p -> CuriosApi.getCuriosInventory(p).get().getStacksHandler(Belt.Kind.values()[k].slot).get().getStacks().setStackInSlot(0, id.isEmpty() ? ItemStack.EMPTY : item(id, 1))); sleep(250); }
    static void bar(String... ids) { srv(p -> { for (int i = 0; i < 9; i++) p.getInventory().setItem(i, i < ids.length && !ids[i].isEmpty() ? item(ids[i], 1) : ItemStack.EMPTY); }); sleep(400); }
    static void hotbar() { if (client(() -> Belt.active(mc.player))) run(() -> Belt.select(mc.player, -1)); sleep(250); }

    static BlockPos at;
    static Entity put(EntityType<?> type, double far) {
        return server(p -> {
            p.serverLevel().getEntitiesOfClass(Entity.class, p.getBoundingBox().inflate(40), e -> e != p).forEach(Entity::discard);
            Entity e = type.create(p.serverLevel());
            e.moveTo(p.getX(), p.getY(), p.getZ() + far, 0, 0);
            e.setNoGravity(true);
            if (e instanceof Mob m) m.setNoAi(true);
            if (e instanceof TamableAnimal t && far < 5) t.tame(p);
            p.serverLevel().addFreshEntity(e);
            return e;
        });
    }
    /** Looks at the middle of the mob, taps the key. @return what is in the hand on both sides */
    static String tapAt(EntityType<?> type, double far) {
        if (client(() -> !Belt.get(mc.player, 0).isEmpty())) { run(() -> Belt.select(mc.player, 0)); sleep(250); } // so that the last tool chosen is never the right answer
        hotbar();
        put(type, far); sleep(500);
        run(() -> { double h = type.getHeight() / 2 - mc.player.getEyeHeight(); mc.player.setYRot(0); mc.player.setXRot((float) -Math.toDegrees(Math.atan2(h, far))); }); sleep(300);
        if (client(() -> mc.level.getEntitiesOfClass(Entity.class, mc.player.getBoundingBox().inflate(30), e -> e.getType() == type).size()) != 1) return "the mob is gone";
        Belts.tap(BeltClient.KEY); sleep(250);
        String c = Belts.hand(), s = Belts.serverHand();
        return c.equals(s) ? c : c + " but on the server " + s;
    }
    static void is(String what, String got, String want) { check(what + ": " + got, got.equals(want)); }

    static void main() {
        if (NexusTest.mc.player == null) create();
        close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); p.serverLevel().setDayTime(6000); p.serverLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
            BlockPos b = p.blockPosition(); at = b;
            for (BlockPos q : BlockPos.betweenClosed(b.offset(-3, 0, -3), b.offset(3, 5, 30))) p.serverLevel().setBlockAndUpdate(q, Blocks.AIR.defaultBlockState());
            for (BlockPos q : BlockPos.betweenClosed(b.offset(-3, -1, -3), b.offset(3, -1, 30))) p.serverLevel().setBlockAndUpdate(q, Blocks.SMOOTH_STONE.defaultBlockState()); });
        sleep(800);
        run(() -> mc.player.getInventory().selected = 8);
        mobs();
        body();
        kinds();
    }

    static void mobs() {
        Belts.fill();
        is("a pig 2 blocks away: the sword", tapAt(EntityType.PIG, 2), IDS[2]);
        is("a cow 12 blocks away: the sword", tapAt(EntityType.COW, 12), IDS[2]);
        Belts.tap(BeltClient.KEY);
        check("a second tap goes back to the hotbar", client(() -> !Belt.active(mc.player)));
        run(() -> Belt.select(mc.player, 0)); sleep(250); Belts.tap(BeltClient.KEY);
        is("with the pickaxe in the hand too", Belts.hand(), IDS[2]);
        slot(2, "");
        is("no sword: the axe", tapAt(EntityType.COW, 6), IDS[3]);
        slot(3, "");
        is("no axe either: the knife", tapAt(EntityType.COW, 6), IDS[5]);
        slot(5, "");
        String none = tapAt(EntityType.COW, 6);
        check("no weapon at all: a tool as before: " + none, List.of(IDS).contains(none));
        Belts.fill();
        srv(p -> { for (int y = 0; y < 3; y++) for (int x = -2; x <= 2; x++) p.serverLevel().setBlockAndUpdate(at.offset(x, y, 3), Blocks.STONE.defaultBlockState()); });
        is("a wall before the cow: the tool for the wall", tapAt(EntityType.COW, 6), IDS[0]);
        srv(p -> { for (int y = 0; y < 3; y++) for (int x = -2; x <= 2; x++) p.serverLevel().setBlockAndUpdate(at.offset(x, y, 3), Blocks.AIR.defaultBlockState()); p.serverLevel().setBlockAndUpdate(at.offset(0, -1, 1), Blocks.GRASS_BLOCK.defaultBlockState()); p.serverLevel().setBlockAndUpdate(at.offset(0, 0, 1), Blocks.SHORT_GRASS.defaultBlockState()); });
        is("grass before the cow: still the sword", tapAt(EntityType.COW, 4), IDS[2]);
        srv(p -> { p.serverLevel().removeBlock(at.offset(0, 0, 1), false); p.serverLevel().setBlockAndUpdate(at.offset(0, -1, 1), Blocks.SMOOTH_STONE.defaultBlockState()); });
        put(EntityType.WOLF, 3); sleep(500);
        run(() -> { mc.player.setYRot(0); mc.player.setXRot(22); }); sleep(200);
        check("the player's own wolf is no target", client(() -> BeltClient.mobInView(mc.player) == null) && client(() -> mc.level.getEntitiesOfClass(net.minecraft.world.entity.animal.Wolf.class, mc.player.getBoundingBox().inflate(9)).size()) == 1);
        put(EntityType.ARMOR_STAND, 3); sleep(500);
        check("an armor stand is no target", client(() -> BeltClient.mobInView(mc.player) == null));
        srv(p -> p.serverLevel().getEntitiesOfClass(Entity.class, p.getBoundingBox().inflate(40), e -> e != p).forEach(Entity::discard));
        hotbar();
    }

    /** What the other players of a server are told, as it arrived at the client. */
    static List<String> told() { return client(() -> { var d = ((IPlayerData) mc.player).getPlayerData(); List<String> l = new ArrayList<>(); for (int i = 0; i < 9; i++) l.add(d.inventory[i].isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(d.inventory[i].getItem()).getPath()); l.add("" + d.selectedSlot); return l; }); }
    static List<String> seen() { return client(() -> { var v = BodyTools.view(mc.player, "empty,totem_of_undying", "empty", ON); List<String> l = new ArrayList<>(); for (ItemStack s : v.bar()) l.add(s.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(s.getItem()).getPath()); l.add("" + v.selected()); return l; }); }
    static long times(List<String> l, String id) { return l.stream().filter(id.substring(id.indexOf(':') + 1)::equals).count(); }
    static void both(String what) { sleep(400); List<String> a = seen(), b = told(); check(what + ": the others are told what the player sees: " + a + (a.equals(b) ? "" : " but told " + b), a.equals(b)); }
    static void picture(String name) { run(() -> mc.getToasts().clear()); Worn.shoot(name, "stand", "sneak"); }

    static void body() {
        bar(); for (int k = 0; k < 6; k++) slot(k, "");
        picture("body0_nothing");
        Belts.fill();
        List<String> l = seen();
        check("all six tools have a place: " + l, java.util.Arrays.stream(IDS).allMatch(i -> times(l, i) == 1));
        both("tool slots only");
        picture("body1_tools");
        run(() -> Belt.select(mc.player, 2)); sleep(400);
        List<String> h = seen();
        check("the sword in the hand is not on the back, the others stay where they were: " + h, h.get(9).equals("" + h.indexOf("diamond_sword")) && h.subList(0, 9).equals(l.subList(0, 9)));
        both("sword in the hand");
        picture("body2_sword_in_hand");
        hotbar();

        bar("minecraft:torch", "minecraft:iron_axe", "minecraft:netherite_sword", "", "minecraft:bow", "minecraft:cobblestone", "", "", "minecraft:shield");
        run(() -> mc.player.getInventory().selected = 0);
        List<String> m = seen();
        check("the same axe is there once: " + m, times(m, "iron_axe") == 1 && m.get(1).equals("iron_axe"));
        check("what the hotbar shows keeps its place", m.get(2).equals("netherite_sword") && m.get(4).equals("bow") && m.get(8).equals("shield"));
        check("the sword hangs in the place of the torch, though that is in the hand", m.get(0).equals("diamond_sword") && m.get(9).equals("-1"));
        both("hotbar and tool slots");
        picture("body3_with_hotbar");
        run(() -> mc.player.getInventory().selected = 2); sleep(300);
        check("a sword held from the hotbar is not on the body", seen().get(9).equals("2"));
        run(() -> Belt.select(mc.player, 0)); sleep(300);
        check("with a slot tool in the hand it hangs there again", !seen().get(9).equals("2"));
        both("pickaxe in the hand");
        hotbar();

        bar("minecraft:stone_sword", "minecraft:stone_axe", "minecraft:stone_pickaxe", "minecraft:stone_shovel", "minecraft:stone_hoe", "minecraft:golden_sword", "minecraft:golden_axe", "minecraft:trident", "minecraft:bow");
        check("a hotbar full of weapons leaves no place, and none is pushed out", client(() -> { var v = BodyTools.view(mc.player, "empty", "empty", ON); for (int i = 0; i < 9; i++) if (v.bar()[i] != mc.player.getInventory().getItem(i)) return false; return true; }));
        bar();
        // the eye on the slot
        open(); tab("equipment"); shot("eyes");
        var eyes = client(() -> dev.convergence.nexus.client.adapter.SlotToggles.of(menu()).stream().filter(t -> menu().group(dev.convergence.nexus.NexusMenu.G_BELT).has(t.slot().index)).toList());
        check("each filled tool slot has an eye: " + eyes.size(), eyes.size() == 6);
        if (eyes.size() == 6) { run(() -> eyes.get(2).click().run()); sleep(600); close(); check("the eye takes the sword off the body: " + seen(), times(seen(), "diamond_sword") == 0); both("eye closed");
            open(); tab("equipment"); run(() -> dev.convergence.nexus.client.adapter.SlotToggles.of(menu()).stream().filter(t -> t.slot().index == eyes.get(2).slot().index).findFirst().get().click().run()); sleep(600); }
        close();
        check("and puts it back", times(seen(), "diamond_sword") == 1);
        if (net.neoforged.fml.ModList.get().isLoaded("backpacked")) { srv(p -> com.mrcrayfish.backpacked.BackpackHelper.setBackpackStack(p, item("backpacked:backpack", 1), 0)); sleep(500); picture("body4_backpack"); }
    }

    /** Every item that goes into a tool slot is shown, also those that are no TieredItem. Pictures of those. */
    static void kinds() {
        List<String> no = new ArrayList<>(), odd = new ArrayList<>(); int n = 0;
        bar(); for (int k = 0; k < 6; k++) slot(k, "");
        for (Item i : BuiltInRegistries.ITEM) {
            ItemStack s = new ItemStack(i);
            int kind = -1;
            for (int k = 5; k >= 0; k--) if (Belt.Kind.values()[k].fits(s)) kind = k;
            if (kind < 0) continue;
            n++;
            String id = BuiltInRegistries.ITEM.getKey(i).toString();
            if (!BodyTools.drawn(s, "empty", "empty")) no.add(id);
            else if (!(i instanceof net.minecraft.world.item.TieredItem)) {
                odd.add(id);
                slot(kind, id); Worn.shoot("odd_" + i.toString().replace(':', '_'), "stand"); slot(kind, "");
            }
        }
        log("drawn though no TieredItem: " + odd);
        check(n + " items fit a tool slot, not drawn: " + no, no.isEmpty());
    }
}
