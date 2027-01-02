package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.client.Bar;
import dev.convergence.nexus.client.ClientConfig;
import dev.convergence.nexus.client.page.StationPage;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Brief 6: furnaces of every kind as a page of Nexus; the bars beside the lists. */
final class B6Stations {
    static BlockPos at;
    static final List<String> ALL = List.of("furnace", "blast_furnace", "smoker", "brewing_stand", "betterend:end_stone_smelter", "farmersdelight:cooking_pot", "alloyed:forge");

    static void main() {
        create(); close();
        srv(p -> { p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true); at = p.blockPosition().offset(2, 0, 0); });
        String part = System.getProperty("nexustest.part", "");
        if (part.isEmpty() || part.contains("all")) {
            for (String id : ALL) if (stand(id)) { shot("b6_" + ResourceLocation.parse(id).getPath()); close(); }
            smelts("furnace", "raw_iron", "iron_ingot", 11500); smelts("blast_furnace", "raw_iron", "iron_ingot", 7000); smelts("smoker", "beef", "cooked_beef", 7000); smelts("betterend:end_stone_smelter", "raw_iron", "iron_ingot", 9000);
            rest();
        }
        if (part.isEmpty() || part.contains("ie")) for (String m : List.of("COKE_OVEN", "ALLOY_SMELTER", "BLAST_FURNACE", "ADVANCED_BLAST_FURNACE")) ie(m);
        if (part.isEmpty() || part.contains("bars")) bars();
    }

    static void use() {
        srv(p -> p.gameMode.useItemOn(p, p.level(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
        until(() -> mc.screen instanceof AbstractContainerScreen<?>, 4000);
        sleep(500);
    }
    static boolean page() { return client(() -> nexus() != null && nexus().currentPage() instanceof StationPage); }
    static StationPage st() { return (StationPage) nexus().currentPage(); }

    static boolean stand(String id) {
        ResourceLocation key = ResourceLocation.parse(id);
        if (!BuiltInRegistries.BLOCK.containsKey(key)) { log("not here: " + id); return false; }
        srv(p -> { p.getInventory().clearContent(); p.level().setBlockAndUpdate(at, Blocks.AIR.defaultBlockState()); p.level().setBlockAndUpdate(at, BuiltInRegistries.BLOCK.get(key).defaultBlockState()); });
        sleep(250); use();
        check(id + " is a page of Nexus: " + client(() -> mc.screen == null ? "none" : mc.screen.getClass().getSimpleName()), page());
        return page();
    }
    static int first() { return start(NexusMenu.G_STATION); }
    static void give(Object... a) { srv(p -> { for (int i = 0; i < a.length; i += 2) p.getInventory().setItem(9 + i / 2, item((String) a[i], (Integer) a[i + 1])); }); sleep(400); }
    static String have(String id) { return server(p -> { int n = 0; for (ItemStack s : p.getInventory().items) if (s.is(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)))) n += s.getCount(); return n + ""; }); }

    static void smelts(String id, String raw, String made, int ms) {
        if (!stand(id)) return;
        int fuel = id.contains("smelter") ? 2 : 1, out = id.contains("smelter") ? 3 : 2;
        give(raw, 5, id.contains("smelter") ? "blaze_rod" : "coal", 3);
        check(id + ": it offers what can be made: " + client(() -> st().offers()), client(() -> st().offers()) > 0);
        quick(NexusMenu.MAIN); quick(NexusMenu.MAIN + 1); sleep(300);
        check(id + ": shift-clicks find ingredient and fuel: " + sat(first()) + ", " + sat(first() + fuel), sat(first()).getCount() == 5 && sat(first() + fuel).getCount() + 1 >= 3);
        sleep(2000); int[] now = client(() -> st().progress()); shot("b6_on_" + ResourceLocation.parse(id).getPath());
        check(id + ": progress and fire are shown: " + Arrays.toString(now), now[0] > 0 && now[1] > now[0] && now[2] > 0 && now[3] >= now[2]);
        sleep(ms - 2000);
        check(id + ": it made " + sat(first() + out), sat(first() + out).is(BuiltInRegistries.ITEM.get(ResourceLocation.parse(made))));
        int xp = server(p -> p.totalExperience); srv(p -> p.giveExperiencePoints(0));
        quick(first() + out); sleep(1500);
        int stat = server(p -> p.getStats().getValue(net.minecraft.stats.Stats.ITEM_CRAFTED.get(BuiltInRegistries.ITEM.get(ResourceLocation.parse(made)))));
        check(id + ": taken with a shift-click: " + have(made) + ", counted as made " + stat, Integer.parseInt(have(made)) >= 1 && stat >= 1);
        // the recipe strip: put back what is in, then one and all by click
        quick(first()); sleep(200); int n = Integer.parseInt(have(raw));
        int[] o = client(() -> st().offerAt(0)); click(o[0], o[1], 0); sleep(500);
        check(id + ": a click on a recipe puts one in: " + sat(first()), sat(first()).getCount() == 1);
        srv(p -> ((NexusMenu) p.containerMenu).fillStation(net.minecraft.world.item.crafting.Ingredient.of(item(raw, 1)), true)); sleep(400);
        check(id + ": and all of them: " + sat(first()) + " of " + n, sat(first()).getCount() == n);
        check(id + ": in sync: " + desync(), desync().isEmpty());
        close(); use(); check(id + ": everything stays in it: " + sat(first()), page() && sat(first()).getCount() >= n - 1);
        // its own screen and back
        double[] b = client(() -> new double[]{nexus().getGuiLeft() + 0.0, 0});
        run(() -> dev.convergence.nexus.client.NexusClient.openStorageScreen(menu().containerId)); sleep(900);
        String own = client(() -> mc.screen == null ? "none" : mc.screen.getClass().getSimpleName()); shot("b6_own_" + ResourceLocation.parse(id).getPath());
        check(id + ": its own screen opens with its contents: " + own, client(() -> !(mc.screen instanceof dev.convergence.nexus.client.NexusScreen) && mc.screen instanceof AbstractContainerScreen<?> a && a.getMenu().slots.get(0).hasItem()));
        close();
    }

    static void rest() {
        if (stand("furnace")) { // what is no fuel and no ingredient goes between inventory and hotbar; a locked slot stays; the block goes
            give("stick", 3, "dirt", 5); quick(NexusMenu.MAIN); quick(NexusMenu.MAIN + 1);
            check("sticks are fuel, dirt goes to the hotbar: " + sat(first() + 1) + ", " + sat(NexusMenu.HOTBAR), sat(first() + 1).getCount() == 3 && sat(NexusMenu.HOTBAR).getCount() == 5);
            clickSlot(NexusMenu.HOTBAR, 0); clickSlot(first() + 1, 0); clickSlot(first() + 2, 0);
            check("dirt fits neither fuel nor result: " + server(p -> p.containerMenu.getCarried().toString()), server(p -> p.containerMenu.getCarried().getCount()) == 5);
            clickSlot(NexusMenu.HOTBAR, 0);
            var tip = client(() -> mc.screen.getTitle().getString()); log("title " + tip + " / " + client(() -> st().title().getString()));
            for (int s : new int[]{1, 3, 4}) { run(() -> { mc.options.guiScale().set(s); mc.resizeDisplay(); }); sleep(700); shot("b6_furnace_gui" + s); }
            run(() -> { mc.options.guiScale().set(2); mc.resizeDisplay(); }); sleep(400);
            for (var t : ClientConfig.Theme.values()) { run(() -> { ClientConfig.set(ClientConfig.THEME, t); }); sleep(500); shot("b6_furnace_" + t.name().toLowerCase()); }
            run(() -> ClientConfig.set(ClientConfig.THEME, ClientConfig.Theme.DARK));
            srv(p -> p.level().setBlockAndUpdate(at, Blocks.AIR.defaultBlockState()));
            check("the furnace is gone, the page closes", until(() -> mc.screen == null, 4000));
        }
        if (stand("farmersdelight:cooking_pot")) {
            srv(p -> p.level().setBlockAndUpdate(at.below(), BuiltInRegistries.BLOCK.get(ResourceLocation.parse("minecraft:magma_block")).defaultBlockState()));
            give("carrot", 3, "potato", 3, "beef", 3, "brown_mushroom", 3, "bowl", 2);
            quick(NexusMenu.MAIN); quick(NexusMenu.MAIN + 1); quick(NexusMenu.MAIN + 2); quick(NexusMenu.MAIN + 4); sleep(600);
            check("the pot takes ingredients and bowls: " + sat(first()) + sat(first() + 7), sat(first()).getCount() == 3 && sat(first() + 7).getCount() == 2);
            // the pack cooks most meals in the stockpot, so any recipe the pot has left
            // the pack cooks every meal in the stockpot, so the pot gets a recipe of the test's own
            srv(p -> { try { var m = p.server.getRecipeManager(); var f = net.minecraft.world.item.crafting.RecipeManager.class.getDeclaredMethod("fromJson", ResourceLocation.class, com.google.gson.JsonObject.class, net.minecraft.core.HolderLookup.Provider.class); f.setAccessible(true);
                var l = new java.util.ArrayList<net.minecraft.world.item.crafting.RecipeHolder<?>>(m.getRecipes()); l.add((net.minecraft.world.item.crafting.RecipeHolder<?>) f.invoke(null, ResourceLocation.parse("nexustest:stew"), com.google.gson.JsonParser.parseString("{\"type\":\"farmersdelight:cooking\",\"ingredients\":[{\"item\":\"minecraft:carrot\"},{\"item\":\"minecraft:potato\"},{\"item\":\"minecraft:beef\"}],\"result\":{\"id\":\"minecraft:rabbit_stew\",\"count\":1},\"container\":{\"id\":\"minecraft:bowl\",\"count\":1},\"cookingtime\":100,\"experience\":1.0}").getAsJsonObject(), p.server.registryAccess())); m.replaceRecipes(l); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
            String meal = server(p -> { for (var r : p.server.getRecipeManager().getRecipes()) if ("farmersdelight:cooking".equals(String.valueOf(BuiltInRegistries.RECIPE_TYPE.getKey(r.value().getType()))) && r.value().getIngredients().stream().allMatch(i -> i.getItems().length > 0)) {
                int k = 0; for (int i = 0; i < 6; i++) p.containerMenu.slots.get(first() + i).set(ItemStack.EMPTY); for (var i : r.value().getIngredients()) p.containerMenu.slots.get(first() + k++).set(i.getItems()[0].copyWithCount(2)); return r.id().toString(); } return "none"; });
            log("the pot cooks " + meal);
            sleep(4000); shot("b6_pot"); int[] n = client(() -> st().progress()); log("pot " + Arrays.toString(n)); check("the pot is heated and cooks: " + Arrays.toString(n), n[2] == 1);
            sleep(8000); shot("b6_pot_done"); log("meal " + sat(first() + 6) + " served " + sat(first() + 8)); check("a meal: " + sat(first() + 8), sat(first() + 8).getCount() > 0);
            close();
        }
        if (stand("brewing_stand")) {
            give("blaze_powder", 2, "nether_wart", 1, "potion", 1); srv(p -> p.getInventory().setItem(11, net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, net.minecraft.world.item.alchemy.Potions.WATER))); sleep(300);
            for (int i = 0; i < 3; i++) quick(NexusMenu.MAIN + i);
            sleep(3000); int[] n = client(() -> st().progress()); shot("b6_brewing"); check("it brews: " + Arrays.toString(n), n[0] > 20 && n[2] > 0);
            close();
        }
        run(() -> ClientConfig.set(ClientConfig.STATIONS_HERE, false));
        srv(p -> { p.level().setBlockAndUpdate(at, Blocks.FURNACE.defaultBlockState()); }); use();
        check("switched off in the settings it is the furnace's own screen: " + client(() -> mc.screen.getClass().getSimpleName()), client(() -> mc.screen.getClass().getSimpleName().equals("FurnaceScreen"))); close();
        run(() -> ClientConfig.set(ClientConfig.STATIONS_HERE, true));
    }

    /** Immersive Engineering builds its own from its structure file. */
    static void ie(String name) {
        try {
            Object mb = Class.forName("blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks").getField(name).get(null);
            BlockPos o = server(p -> p.blockPosition().offset(4, 0, 2));
            Boolean ok = server(p -> {
                try {
                    var l = p.serverLevel(); Class<?> api = Class.forName("blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler$IMultiblock");
                    for (BlockPos b : BlockPos.betweenClosed(o.offset(-1, 0, -1), o.offset(5, 5, 5))) l.setBlock(b, Blocks.AIR.defaultBlockState(), 2);
                    var parts = (List<?>) api.getMethod("getStructure", net.minecraft.world.level.Level.class).invoke(mb, l);
                    for (Object x : parts) { var i = (net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo) x; l.setBlock(o.offset(i.pos()), i.state(), 2); }
                    var make = api.getMethod("createStructure", net.minecraft.world.level.Level.class, BlockPos.class, Direction.class, net.minecraft.world.entity.player.Player.class);
                    for (Object x : parts) for (Direction d : Direction.Plane.HORIZONTAL) { var i = (net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo) x; if ((Boolean) make.invoke(mb, l, o.offset(i.pos()), d, p)) { at = o.offset(i.pos()); return true; } }
                } catch (ReflectiveOperationException e) { log(name + ": " + e + " " + e.getCause()); }
                return false;
            });
            check(name + " is built", ok); if (!ok) return;
            BlockPos was = at; use(); check(name + " is a page of Nexus: " + client(() -> mc.screen == null ? "none" : mc.screen.getClass().getSimpleName()), page());
            if (!page()) { close(); return; }
            srv(p -> p.getInventory().clearContent());
            switch (name) {
                case "COKE_OVEN" -> give("coal", 9);
                case "ALLOY_SMELTER" -> give("copper_ingot", 6, "immersiveengineering:ingot_nickel", 6, "coal", 9);
                default -> give("iron_ingot", 6, "immersiveengineering:coal_coke", 9);
            }
            for (int i = 0; i < 3; i++) if (!sat(NexusMenu.MAIN + i).isEmpty()) quick(NexusMenu.MAIN + i);
            sleep(4000); int[] n = client(() -> st().progress()); int[] raw = client(() -> menu().stationData.clone()); shot("b6_" + name.toLowerCase());
            check(name + " works: " + Arrays.toString(n) + " " + Arrays.toString(raw), n[0] > 0 && n[1] > n[0]);
            run(() -> dev.convergence.nexus.client.NexusClient.openStorageScreen(menu().containerId)); sleep(900); shot("b6_own_" + name.toLowerCase()); close();
        } catch (ReflectiveOperationException e) { check(name + ": " + e, false); }
    }

    static void bars() {
        srv(p -> p.getInventory().clearContent());
        srv(p -> { for (String s : List.of("oak_log", "iron_ingot", "stick", "redstone", "gold_ingot", "diamond", "cobblestone", "string")) p.getInventory().add(item(s, 32)); });
        open(); pane(2); sleep(1500);
        int bars = 0;
        for (int gs : new int[]{1, 2, 3, 4}) {
            run(() -> { mc.options.guiScale().set(gs); mc.resizeDisplay(); }); sleep(900);
            Bar b = client(() -> nexus().bars().isEmpty() ? null : nexus().bars().get(0));
            if (b == null) { log("gui " + gs + ": everything fits, no bar"); check("gui " + gs + ": without a bar there is nothing below", client(() -> nexus().recipesAt()) == 0); continue; } bars++;
            run(() -> nexus().bars().get(0).to().accept(0)); sleep(200);
            double x = b.x() + 1.5, y = client(() -> nexus().bars().get(0).handle()) + 2;
            run(() -> mc.screen.mouseClicked(x, y, 0)); int a = client(() -> nexus().recipesAt());
            run(() -> mc.screen.mouseDragged(x + 30, y + b.height() / 2.0, 0, 30, b.height() / 2.0)); int m = client(() -> nexus().recipesAt()); shot("b6_bar" + gs);
            run(() -> mc.screen.mouseDragged(x, y + 5000, 0, 0, 5000)); int e = client(() -> nexus().recipesAt()); double f = client(() -> nexus().bars().get(0).at());
            run(() -> mc.screen.mouseDragged(x, y - 5000, 0, 0, -5000)); int z = client(() -> nexus().recipesAt());
            run(() -> mc.screen.mouseReleased(x, y, 0)); run(() -> mc.screen.mouseDragged(x, y + 60, 0, 0, 60)); int after = client(() -> nexus().recipesAt());
            check("gui " + gs + ": dragged: " + a + " -> " + m + " -> " + e + " (" + f + ") -> " + z + ", let go " + after, a == 0 && m > 0 && e >= m && f > 0.999 && z == 0 && after == 0);
            run(() -> { mc.screen.mouseScrolled(b.x() - 30, b.y() + 20, 0, -1); }); sleep(500); check("gui " + gs + ": the wheel still works: " + client(() -> nexus().recipesAt()), client(() -> nexus().recipesAt()) == 18);
        }
        check("there was a bar at two sizes", bars >= 2);
        run(() -> { mc.options.guiScale().set(3); mc.resizeDisplay(); }); sleep(600);
        int[] r = client(() -> nexus().recipesPlace()); run(() -> nexus().bars().get(0).to().accept(0)); sleep(200); click(r[0] + 9, r[1] + 9, 0); sleep(500);
        check("a click on a recipe beside the bar still fills the grid", server(p -> { for (int i = NexusMenu.CRAFT; i < NexusMenu.CRAFT + 9; i++) if (smenu(p).slots.get(i).hasItem()) return true; return false; }));
        close();
    }
}
