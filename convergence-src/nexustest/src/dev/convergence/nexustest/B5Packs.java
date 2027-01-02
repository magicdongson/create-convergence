package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.ashrex.augmented.common.augment.impl.ExperienceAugment;
import com.ashrex.augmented.common.augment.impl.TrashAugment;
import com.ashrex.augmented.common.registry.ModAugments;
import com.mrcrayfish.backpacked.BackpackHelper;
import com.mrcrayfish.backpacked.common.augment.Augment;
import com.mrcrayfish.backpacked.common.augment.Augments;
import com.mrcrayfish.backpacked.core.ModAugmentTypes;
import com.mrcrayfish.backpacked.inventory.BackpackedInventoryAccess;
import com.mrcrayfish.backpacked.inventory.container.slot.UnlockableSlot;
import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.client.Chains;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;

/** Brief 5: the changed backpack augments, their pictures, and the chains over locked slots. */
final class B5Packs {
    static void set(Augment<?> a) { srv(p -> { ItemStack s = BackpackHelper.getBackpackStack(p, 0); Augments.set(s, Augments.get(s).setAugment(Augments.Position.FIRST, a)); }); }
    static ExperienceAugment well() { return server(p -> (ExperienceAugment) Augments.get(BackpackHelper.getBackpackStack(p, 0)).getAugment(Augments.Position.FIRST)); }
    static String held() { return server(p -> p.getMainHandItem().toString()); }
    static void strike(BlockPos at) { srv(p -> { p.gameMode.handleBlockBreakAction(at, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, Direction.UP, 400, 0); p.gameMode.handleBlockBreakAction(at, ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, Direction.UP, 400, 0); }); }

    static void main() {
        create(); close();
        srv(p -> { p.setInvulnerable(true); p.setGameMode(GameType.SURVIVAL); p.server.setDifficulty(Difficulty.EASY, true); });
        ballast(); wellspring(); cinderbin(); gutquench(); switchup(); farmhand(); locks();
    }

    static void ballast() {
        double[] was = server(p -> new double[]{p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), p.getAttributeValue(Attributes.ARMOR_TOUGHNESS), p.getAttributeValue(Attributes.MOVEMENT_SPEED)});
        Polished.wear(List.of(ModAugmentTypes.GIANT.get())); sleep(1500);
        double[] now = server(p -> new double[]{p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), p.getAttributeValue(Attributes.ARMOR_TOUGHNESS), p.getAttributeValue(Attributes.MOVEMENT_SPEED)});
        check("Ballast: " + java.util.Arrays.toString(was) + " -> " + java.util.Arrays.toString(now), Math.abs(now[0] - was[0] - .4) < .01 && Math.abs(now[1] - was[1] - 2) < .01 && now[2] < was[2] * .95 && now[2] > was[2] * .85);
        Polished.wear(List.of()); sleep(1500);
        check("without it all is as before", server(p -> p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)) == was[0] && server(p -> p.getAttributeValue(Attributes.MOVEMENT_SPEED)) == was[2]);
    }

    static void wellspring() {
        Polished.wear(List.of(ModAugments.EXPERIENCE_AUGMENT.get()));
        srv(p -> { p.giveExperienceLevels(20); MagicData.getPlayerMagicData(p).setMana(9999); }); sleep(300);
        srv(p -> MagicData.getPlayerMagicData(p).setMana((float) p.getAttributeValue(io.redspace.ironsspellbooks.api.registry.AttributeRegistry.MAX_MANA)));
        sleep(11000);
        var a = well(); check("Wellspring: full of mana, it keeps some: " + a, a.experience() >= 5 && a.experience() <= 15 && a.max() == 200);
        check("it takes no experience any more: " + server(p -> p.experienceLevel), server(p -> p.experienceLevel) >= 20);
        set(new ExperienceAugment(200, 200));
        srv(p -> MagicData.getPlayerMagicData(p).setMana(5)); sleep(1600);
        float mana = server(p -> MagicData.getPlayerMagicData(p).getMana()); int left = well().experience();
        check("out of mana, it flows back: " + mana + ", left " + left, mana >= 60 && left < 200 && 200 - left <= mana);
        check("the client knows: " + client(() -> io.redspace.ironsspellbooks.player.ClientMagicData.getPlayerMana()), Math.abs(client(() -> io.redspace.ironsspellbooks.player.ClientMagicData.getPlayerMana()) - mana) < 15);
    }

    static void cinderbin() {
        ItemStack named = item("minecraft:cobblestone", 3); named.set(DataComponents.CUSTOM_NAME, Component.literal("First Stone"));
        Polished.wear(List.of(ModAugments.TRASH_AUGMENT.get()), item("minecraft:cobblestone", 64), item("minecraft:cobblestone", 64), item("minecraft:cobblestone", 7), named, item("minecraft:dirt", 5));
        sleep(1500); check("Cinderbin: an empty list burns nothing: " + Polished.inPack("minecraft:cobblestone"), Polished.inPack("minecraft:cobblestone") == 138);
        srv(p -> { p.getInventory().setItem(3, item("minecraft:cobblestone", 9)); p.getInventory().setItem(20, item("minecraft:cobblestone", 9)); });
        set(((TrashAugment) ModAugments.TRASH_AUGMENT.get().defaultSupplier().get()).addItemFilter(item("minecraft:cobblestone", 1).getItem())); sleep(1500);
        check("it burns what is listed, not what has a name: " + Polished.inPack("minecraft:cobblestone") + " left, charcoal " + Polished.inPack("minecraft:charcoal"), Polished.inPack("minecraft:cobblestone") == 3 && Polished.inPack("minecraft:charcoal") == 2 && Polished.inPack("minecraft:dirt") == 5);
        check("nothing lies on the ground", server(p -> p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(8)).isEmpty()));
        check("the player's own things are safe in this mode", server(p -> p.getInventory().getItem(3).getCount() == 9 && p.getInventory().getItem(20).getCount() == 9));
        set(((TrashAugment) ModAugments.TRASH_AUGMENT.get().defaultSupplier().get()).addItemFilter(item("minecraft:cobblestone", 1).getItem()).toggleMode(TrashAugment.InventoryMode.BOTH)); sleep(1500);
        check("in the other mode the inventory burns, the hotbar does not", server(p -> p.getInventory().getItem(3).getCount() == 9 && p.getInventory().getItem(20).isEmpty()));
    }

    static void gutquench() {
        Polished.wear(List.of(ModAugments.FEEDING_AUGMENT.get()), item("minecraft:rotten_flesh", 5), item("minecraft:golden_apple", 2), item("minecraft:mushroom_stew", 1), item("minecraft:poisonous_potato", 3));
        srv(p -> p.getFoodData().setFoodLevel(10)); sleep(2500);
        int food = server(p -> p.getFoodData().getFoodLevel());
        check("Gutquench eats the stew, and only that: food " + food + ", bowls " + Polished.inPack("minecraft:bowl"), food > 10 && Polished.inPack("minecraft:mushroom_stew") == 0 && Polished.inPack("minecraft:bowl") == 1);
        check("nothing bad, nothing dear", Polished.inPack("minecraft:rotten_flesh") == 5 && Polished.inPack("minecraft:golden_apple") == 2 && Polished.inPack("minecraft:poisonous_potato") == 3);
        srv(p -> { ((BackpackedInventoryAccess) p).backpacked$GetBackpackInventory(0).setItem(6, item("minecraft:cooked_beef", 4)); p.getFoodData().setFoodLevel(18); }); sleep(1600);
        check("a small hunger wastes no steak", Polished.inPack("minecraft:cooked_beef") == 4);
        srv(p -> p.getFoodData().setFoodLevel(20));
    }

    static void switchup() {
        BlockPos o = server(p -> p.blockPosition());
        BlockPos stone = o.offset(1, 0, 1), log = o.offset(-1, 0, 1), dirt = o.offset(0, 0, 2);
        srv(p -> { var l = p.serverLevel(); l.setBlock(stone, Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState(), 3); l.setBlock(log, Blocks.OAK_LOG.defaultBlockState(), 3); l.setBlock(dirt, Blocks.DIRT.defaultBlockState(), 3); });
        Polished.wear(List.of(ModAugments.SWAPPING_AUGMENT.get()), item("minecraft:stone_pickaxe", 1), item("minecraft:iron_axe", 1), item("minecraft:diamond_pickaxe", 1), item("minecraft:dirt", 9));
        srv(p -> p.setItemInHand(InteractionHand.MAIN_HAND, item("minecraft:iron_shovel", 1)));
        strike(stone); check("Switchup: the pickaxe that gets it, not the first one: " + held(), held().contains("diamond_pickaxe"));
        strike(log); check("then the axe: " + held(), held().contains("iron_axe"));
        check("nothing lost, nothing twice", server(p -> { var inv = ((BackpackedInventoryAccess) p).backpacked$GetBackpackInventory(0); int n = 0; for (int i = 0; i < inv.getContainerSize(); i++) if (!inv.getItem(i).isEmpty()) n++; return n; }) == 4 && Polished.inPack("minecraft:iron_shovel") == 1 && Polished.inPack("minecraft:diamond_pickaxe") == 1);
        sleep(4500); check("when the work is done the shovel is back: " + held(), held().contains("iron_shovel") && Polished.inPack("minecraft:iron_axe") == 1 && Polished.inPack("minecraft:diamond_pickaxe") == 1);
        strike(dirt); check("the right tool in the hand stays: " + held(), held().contains("iron_shovel"));
        srv(p -> p.setItemInHand(InteractionHand.MAIN_HAND, item("minecraft:iron_sword", 1))); strike(stone); check("a sword stays: " + held(), held().contains("iron_sword"));
        srv(p -> p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY)); strike(stone); check("an empty hand gets one too: " + held(), held().contains("diamond_pickaxe"));
        sleep(4500); check("and is empty again: " + held(), server(p -> p.getMainHandItem().isEmpty()) && Polished.inPack("minecraft:diamond_pickaxe") == 1);
        // Nexus' tool slots: chosen, not moved
        srv(p -> { for (var k : dev.convergence.nexus.Belt.Kind.values()) { String t = switch (k) { case PICKAXE -> "netherite_pickaxe"; case SHOVEL -> "iron_shovel"; case SWORD -> "iron_sword"; default -> ""; };
            dev.convergence.nexus.Belt.put(p, k.ordinal()); dev.convergence.nexus.Belt.setHeld(p, t.isEmpty() ? ItemStack.EMPTY : item("minecraft:" + t, 1)); } dev.convergence.nexus.Belt.put(p, -1); p.setItemInHand(InteractionHand.MAIN_HAND, item("minecraft:torch", 5)); });
        sleep(400);
        strike(stone); check("the better pickaxe in the tool slot is chosen: " + held() + " slot " + belt(), held().contains("netherite_pickaxe") && belt() == 0 && Polished.inPack("minecraft:diamond_pickaxe") == 1);
        check("the client knows: " + client(() -> dev.convergence.nexus.Belt.selected(mc.player)), until(() -> dev.convergence.nexus.Belt.selected(mc.player) == 0, 2000));
        strike(log); check("no axe there, so the one from the backpack, in the hotbar: " + held() + " slot " + belt(), held().contains("iron_axe") && belt() == -1 && inBelt(0).contains("netherite_pickaxe"));
        strike(dirt); check("then the shovel of the tool slot, and the torches are home: " + held() + " slot " + belt(), held().contains("iron_shovel") && belt() == 1 && Polished.inPack("minecraft:iron_axe") == 1 && Polished.inPack("minecraft:torch") == 0);
        sleep(4500); check("in the end the torches again: " + held() + " slot " + belt(), held().contains("torch") && belt() == -1 && inBelt(1).contains("iron_shovel") && inBelt(0).contains("netherite_pickaxe"));
        srv(p -> dev.convergence.nexus.Belt.select(p, 1)); strike(log); check("from a tool slot to the backpack: " + held() + " slot " + belt(), held().contains("iron_axe") && belt() == -1 && inBelt(1).contains("iron_shovel"));
        sleep(4500); check("and back to that tool slot: " + held() + " slot " + belt(), belt() == 1 && held().contains("iron_shovel") && Polished.inPack("minecraft:iron_axe") == 1 && Polished.inPack("minecraft:torch") == 0);
        strike(stone); srv(p -> dev.convergence.nexus.Belt.select(p, 2)); sleep(4500); check("what the player chose since stays: slot " + belt(), belt() == 2);
        strike(stone); check("the sword stays too: " + held(), held().contains("iron_sword"));
        check("nothing lost, nothing twice: " + server(p -> { int n = 0; for (ItemStack s : p.getInventory().items) n += s.getCount(); return n; }), server(p -> { int n = 0; for (ItemStack s : p.getInventory().items) n += s.getCount(); return n; }) == 5 && Polished.inPack("minecraft:diamond_pickaxe") == 1 && Polished.inPack("minecraft:stone_pickaxe") == 1);
        srv(p -> { for (int k = 0; k < 3; k++) { dev.convergence.nexus.Belt.put(p, k); dev.convergence.nexus.Belt.setHeld(p, ItemStack.EMPTY); } dev.convergence.nexus.Belt.select(p, -1); p.getInventory().clearContent(); });
        srv(p -> { for (BlockPos b : List.of(stone, log, dirt)) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 3); });
    }

    static int belt() { return server(p -> dev.convergence.nexus.Belt.selected(p)); }
    static String inBelt(int n) { return server(p -> dev.convergence.nexus.Belt.get(p, n).toString()); }

    static void farmhand() {
        BlockPos c = server(p -> p.blockPosition().offset(0, 0, 3));
        Polished.wear(List.of(ModAugmentTypes.FARMHAND.get()), item("minecraft:wheat_seeds", 64));
        srv(p -> { var l = p.serverLevel(); for (BlockPos b : BlockPos.betweenClosed(c.offset(-1, 0, -1), c.offset(1, 0, 1))) { l.setBlock(b.below(), Blocks.FARMLAND.defaultBlockState(), 2); l.setBlock(b, ((CropBlock) Blocks.WHEAT).getStateForAge(b.equals(c.offset(1, 0, 1)) ? 3 : 7), 2); }
            p.setItemInHand(InteractionHand.MAIN_HAND, item("minecraft:iron_hoe", 1)); }); strike(c);
        sleep(1500);
        String ages = server(p -> { var b = new StringBuilder(); for (BlockPos x : BlockPos.betweenClosed(c.offset(-1, 0, -1), c.offset(1, 0, 1))) { var s = p.serverLevel().getBlockState(x); b.append(s.getBlock() instanceof CropBlock k ? "" + k.getAge(s) : "-"); } return b.toString(); });
        int worn = server(p -> p.getMainHandItem().getDamageValue());
        check("Farmhand with a hoe: eight cut and planted, the young one stays: " + ages + ", hoe " + worn, ages.chars().filter(x -> x == '0').count() == 8 && ages.chars().filter(x -> x == '3').count() == 1 && worn >= 7 && worn <= 8);
        srv(p -> p.getInventory().clearContent());
    }

    static void locks() {
        srv(p -> { p.getInventory().clearContent(); BackpackHelper.setBackpackStack(p, ItemStack.EMPTY, 0); ItemStack s = item("backpacked:backpack", 1); BackpackHelper.setBackpackStack(p, s, 0); p.giveExperienceLevels(200); });
        sleep(500);
        check("Nexus opens", open()); check("the backpack's page", tab("backpack/0"));
        sleep(600); check("opening it breaks nothing: " + client(Chains::falling), client(Chains::falling) == 0);
        shot("b5_locks");
        for (var t : dev.convergence.nexus.client.ClientConfig.Theme.values()) { run(() -> dev.convergence.nexus.client.ClientConfig.set(dev.convergence.nexus.client.ClientConfig.THEME, t)); sleep(400); shot("b6_locks_" + t.name().toLowerCase()); }
        run(() -> dev.convergence.nexus.client.ClientConfig.set(dev.convergence.nexus.client.ClientConfig.THEME, dev.convergence.nexus.client.ClientConfig.Theme.DARK));
        int i = client(() -> { for (var s : menu().slotsOf(NexusMenu.G_PACK + 0)) if (s.x > -1000 && s instanceof UnlockableSlot u && !u.isUnlocked()) return s.index; for (var s : menu().slots) if (s.x > -1000 && s instanceof UnlockableSlot u && !u.isUnlocked()) return s.index; return -1; });
        check("there is a locked slot", i >= 0); if (i < 0) return;
        double[] at = client(() -> { var s = menu().slots.get(i); return new double[]{nexus().getGuiLeft() + s.x + 8, nexus().getGuiTop() + s.y + 8}; });
        click(at[0], at[1], 0);
        boolean falls = until(() -> Chains.falling() > 0, 3000); boolean free = client(() -> ((UnlockableSlot) menu().slots.get(i)).isUnlocked());
        check("the chain breaks once, and the slot is free while it does", falls && client(Chains::falling) == 1 && free);
        run(() -> net.minecraft.client.Screenshot.grab(mc.gameDirectory, "b5_locks_shake.png", mc.getMainRenderTarget(), c -> {}));
        sleep(380); run(() -> net.minecraft.client.Screenshot.grab(mc.gameDirectory, "b5_locks_break.png", mc.getMainRenderTarget(), c -> {}));
        sleep(300); run(() -> net.minecraft.client.Screenshot.grab(mc.gameDirectory, "b5_locks_fall.png", mc.getMainRenderTarget(), c -> {}));
        check("then nothing is left", until(() -> Chains.falling() == 0, 4000));
        srv(p -> p.containerMenu.slots.get(i).set(item("minecraft:apple", 3))); sleep(400);
        check("the slot works", client(() -> menu().slots.get(i).getItem().getCount()) == 3);
        close(); check("open again", open()); tab("backpack/0"); sleep(500); check("still nothing falls", client(Chains::falling) == 0);
        // the choice of augments, and one with a name of its own
        run(() -> { mc.options.guiScale().set(3); mc.resizeDisplay(); });
        sleep(500); shot("b5_locks_gui3");
        run(() -> { mc.options.guiScale().set(2); mc.resizeDisplay(); }); sleep(400);
        run(() -> dev.convergence.nexus.client.adapter.PackUi.openOriginal(0)); sleep(1500); shot("b5_locks_original"); close();
        Polished.wear(List.of(ModAugments.EXPERIENCE_AUGMENT.get(), ModAugmentTypes.GIANT.get(), ModAugments.TRASH_AUGMENT.get(), ModAugmentTypes.FARMHAND.get()));
        open(); run(() -> dev.convergence.nexus.client.adapter.PackUi.openOriginal(0)); sleep(1500); shot("b5_augments_original"); close();
        open(); tab("backpack/0"); pane(client(() -> menu().group(NexusMenu.G_CURIOS) != null) ? 4 : 3); shot("b5_augments_nexus"); inPane(16, 38 + 9); hover(5, 5); shot("b5_augments_choose"); close();
    }
}
