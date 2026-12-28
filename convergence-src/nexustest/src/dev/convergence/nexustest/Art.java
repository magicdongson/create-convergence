package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IChoppingBoard;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;

/** The pack's own pictures: no item, block or chopping board stage of these mods shows the missing texture; walls of slices, knives, tools, armor and machines to look at. Run with --all --packs. */
final class Art {
    private static final List<String> MODS = List.of("alloygear", "wildorchard", "flavorbuffs", "immersiveengineering", "betterend", "betternether", "farmersdelight", "mynethersdelight", "arsdelight", "ends_delight",
        "oceansdelight", "lendersdelight", "farmers_spell", "kaleidoscope_cookery", "kaleidoscope_nether");
    private static final List<String> SETS = List.of("alloygear:bronze", "alloygear:brass", "alloygear:constantan", "betterend:thallasium", "betterend:terminite", "betterend:aeternium", "betterend:crystalite",
        "betternether:cincinnasite", "betternether:nether_ruby", "betternether:flaming_ruby");
    private static final List<String> FOOD = List.of("arsdelight:bastion_pie", "arsdelight:chimera_meat", "minecraft:cake", "minecraft:pumpkin_pie", "minecraft:pumpkin", "farmersdelight:apple_pie", "mynethersdelight:bread_loaf",
        "mynethersdelight:hoglin_hide", "farmers_spell:red_velvet_cake", "farmers_spell:eden_apple_tart", "ends_delight:shulker_meat", "minecraft:apple", "wildorchard:orange", "mynethersdelight:magma_cake_block");

    private static boolean missing(BakedModel m, RandomSource r) {
        if (m == null || m == mc.getModelManager().getMissingModel()) return true;
        var quads = new ArrayList<BakedQuad>(m.getQuads(null, null, r));
        for (Direction d : Direction.values()) quads.addAll(m.getQuads(null, d, r));
        return quads.stream().anyMatch(q -> q.getSprite().contents().name().getPath().equals("missingno"));
    }

    private static void screen(String name, List<String> ids) {
        srv(p -> {
            var c = new SimpleContainer(54);
            for (int i = 0; i < Math.min(54, ids.size()); i++) c.setItem(i, item(ids.get(i), 1));
            p.openMenu(new SimpleMenuProvider((id, inv, pl) -> ChestMenu.sixRows(id, inv, c), Component.literal(name)));
        });
        sleep(900); hover(2, 2); shot("art_" + name); close();
    }

    private static List<String> find(String regex) {
        return BuiltInRegistries.ITEM.keySet().stream().map(ResourceLocation::toString).filter(s -> s.matches(regex)).sorted().toList();
    }

    static void main() {
        create();
        close();
        srv(p -> { p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); p.getInventory().clearContent(); });
        var r = RandomSource.create(1);
        var bad = client(() -> {
            var out = new TreeSet<String>();
            for (var id : BuiltInRegistries.ITEM.keySet()) if (MODS.contains(id.getNamespace())) try {
                if (missing(mc.getItemRenderer().getModel(new ItemStack(BuiltInRegistries.ITEM.get(id)), mc.level, null, 0), r)) out.add(id.toString());
            } catch (Exception e) { log("SKIP " + id + " " + e); }
            return out;
        });
        check("items without a picture: " + bad, bad.isEmpty());
        var badBlocks = client(() -> {
            var out = new TreeSet<String>();
            for (var id : BuiltInRegistries.BLOCK.keySet()) if (MODS.contains(id.getNamespace())) {
                var s = BuiltInRegistries.BLOCK.get(id).defaultBlockState();
                if (mc.getBlockRenderer().getBlockModel(s).getParticleIcon().contents().name().getPath().equals("missingno")) out.add(id.toString());
            }
            return out;
        });
        log("NOTE blocks whose particle is missing: " + badBlocks);
        int[] stages = {0};
        var badBoards = client(() -> {
            var out = new TreeSet<String>();
            var files = mc.getResourceManager().listResources("models/chopping_board", l -> l.getPath().endsWith(".json"));
            for (var l : files.keySet()) {
                var id = l.withPath(l.getPath().substring(7, l.getPath().length() - 5));
                if (!List.of("convergence", "wildorchard").contains(id.getNamespace())) continue;
                stages[0]++;
                if (missing(mc.getModelManager().getModel(ModelResourceLocation.standalone(id)), r)) out.add(id.toString());
            }
            return out;
        });
        check(stages[0] + " board stages, without a picture: " + badBoards, stages[0] > 300 && badBoards.isEmpty());

        screen("slices", find("(wildorchard|farmersdelight|arsdelight|ends_delight|oceansdelight|lendersdelight|kaleidoscope_nether|mynethersdelight):.*(slice|cuts|pitted).*"));
        screen("knives", find(".*(_knife|cleaver)$"));
        screen("ie_metal", find("immersiveengineering:(ingot|plate|nugget|dust|raw|stick|wire|wirecoil|storage|sheetmetal|slab_sheet).*"));
        screen("ie_items", find("immersiveengineering:(?!ingot|plate|nugget|dust|raw|stick|wire|storage|sheetmetal|slab|stairs|blueprint|shader|cloth|minecart|concrete|post|fake).*"));
        for (int k = 0; k < SETS.size(); k += 5) {
            var ids = new ArrayList<String>();
            for (String s : SETS.subList(k, k + 5)) for (String t : List.of("sword", "pickaxe", "axe", "shovel", "hoe", "helmet", "chestplate", "leggings", "boots")) ids.add(s.contains("crystalite") && t.matches("sword|pickaxe|axe|shovel|hoe") ? "minecraft:air" : s + "_" + t);
            screen("gear" + k / 5, ids);
        }
        screen("heads", find("(alloygear|betterend):.*(_head|_blade|sword_handle)"));

        srv(p -> {   // armor worn
            var at = p.blockPosition();
            for (int i = 0; i < SETS.size(); i++) {
                var a = EntityType.ARMOR_STAND.create(p.serverLevel());
                a.moveTo(at.getX() + .5 + (i % 5 - 2) * 1.2, at.getY() + (i / 5) * 2.1, at.getZ() + 4, 180, 0);
                a.setNoGravity(true); a.setYBodyRot(180);
                String[] piece = {"helmet", "chestplate", "leggings", "boots"};
                EquipmentSlot[] slot = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                for (int k = 0; k < 4; k++) a.setItemSlot(slot[k], item(SETS.get(i) + "_" + piece[k], 1));
                p.serverLevel().addFreshEntity(a);
            }
            p.getAbilities().flying = true; p.onUpdateAbilities();
            p.teleportTo(p.serverLevel(), at.getX() + .5, at.getY() + .6, at.getZ() + .3, 0, 0);
        });
        run(() -> mc.options.hideGui = true);
        sleep(1500); shot("art_worn");
        Looks.cmd("kill @e[type=armor_stand]");

        BlockPos[] at = {null};                 // the boards, one more cut in every row
        srv(p -> {
            at[0] = p.blockPosition().offset(-3, 0, 3);
            for (int row = 0; row < 8; row++) for (int i = 0; i < 7; i++) { Terminals.block(p, at[0].offset(i, row / 2, row), "minecraft:smooth_stone"); Terminals.block(p, at[0].offset(i, row / 2 + 1, row), "kaleidoscope_cookery:chopping_board"); }
            p.teleportTo(p.serverLevel(), at[0].getX() + 3.5, at[0].getY() + 4.2, at[0].getZ() - 1.2, 0, 50);
        });
        sleep(800);
        srv(p -> { for (int row = 0; row < 8; row++) for (int i = 0; i < 7; i++) {
            String id = FOOD.get(row / 4 * 7 + i);
            var b = (IChoppingBoard) p.level().getBlockEntity(at[0].offset(i, row / 2 + 1, row));
            if (!b.onPutItem(p.level(), p, item(id, 1))) { if (row % 4 == 0) check(id + " goes on the board", false); continue; }
            for (int n = 0; n < row % 4; n++) b.onCutItem(p.level(), p, item("farmersdelight:iron_knife", 1));
        } });
        sleep(1200); shot("art_boards_near");
        srv(p -> p.teleportTo(p.serverLevel(), at[0].getX() + 3.5, at[0].getY() + 6.2, at[0].getZ() + 3, 0, 55));
        sleep(800); shot("art_boards_far");
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(at[0], at[0].offset(7, 6, 8))) p.level().removeBlock(b, false); });

        var blocks = find("immersiveengineering:(?!slab|stairs|fake|sheetmetal|storage|ore|deep|raw|wire|item|shader|ingot|plate|nugget|dust|stick).*").stream().filter(s -> BuiltInRegistries.BLOCK.containsKey(ResourceLocation.parse(s))).toList();
        srv(p -> {
            at[0] = p.blockPosition().offset(-8, -2, 6);
            for (int i = 0; i < Math.min(blocks.size(), 128); i++) try { p.serverLevel().setBlock(at[0].offset(i % 16, i / 16, i / 16), BuiltInRegistries.BLOCK.get(ResourceLocation.parse(blocks.get(i))).defaultBlockState(), 2); } catch (Exception e) { log("SKIP " + blocks.get(i)); }
            p.teleportTo(p.serverLevel(), at[0].getX() + 8, at[0].getY() + 6, at[0].getZ() - 5, 0, 22);
        });
        sleep(2500); shot("art_ie_blocks");
        srv(p -> p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, item("arsdelight:enchanters_knife", 1)));
        sleep(700); run(() -> mc.options.hideGui = false); shot("art_hand_enchanters_knife");
        for (String s : List.of("farmersdelight:iron_knife", "alloygear:brass_sword", "betternether:flaming_ruby_axe")) { srv(p -> p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, item(s, 1))); sleep(700); shot("art_hand_" + s.split(":")[1]); }
    }
}
