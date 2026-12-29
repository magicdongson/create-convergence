package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.ashrex.augmented.common.registry.ModAugments;
import com.google.gson.JsonParser;
import com.mrcrayfish.backpacked.BackpackHelper;
import com.mrcrayfish.backpacked.client.augment.AugmentSettingsFactories;
import com.mrcrayfish.backpacked.common.augment.AugmentType;
import com.mrcrayfish.backpacked.common.augment.Augments;
import com.mrcrayfish.backpacked.common.backpack.UnlockableSlots;
import com.mrcrayfish.backpacked.core.ModAugmentTypes;
import com.mrcrayfish.backpacked.core.ModDataComponents;
import com.mrcrayfish.backpacked.inventory.BackpackedInventoryAccess;
import com.simibubi.create.AllDataComponents;
import dev.convergence.packpolish.Tooltips;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.data.ModelData;
import sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil;

/** The mod packpolish: glowing ores, tooltips and backpack augments. -Dnexustest.part=ores|tips|packs runs one part. The pictures have to be looked at. */
final class Polished {
    static BlockPos o;

    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.SURVIVAL); p.serverLevel().setDayTime(18000); p.getInventory().clearContent();
            o = p.blockPosition().above(20);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, -2, -4), o.offset(9, 9, 9))) p.serverLevel().setBlock(b, Blocks.DEEPSLATE.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-7, 0, -2), o.offset(7, 7, 7))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            to(p, .5, .5, 0, -8);
        });
        sleep(1500);
        String only = System.getProperty("nexustest.part", "");
        if (only.isEmpty() || only.contains("ores")) ores();
        if (only.isEmpty() || only.contains("packs")) packs();
        if (only.isEmpty() || only.contains("tips")) tips();
    }

    static void to(net.minecraft.server.level.ServerPlayer p, double dx, double dz, float yaw, float pitch) { p.teleportTo(p.serverLevel(), o.getX() + dx, o.getY(), o.getZ() + dz, yaw, pitch); }

    // ---- ores

    static void ores() throws Exception {
        List<String> all = new ArrayList<>();
        try (var in = new InputStreamReader(dev.convergence.packpolish.PackPolish.class.getResourceAsStream("/assets/packpolish/ore_glow.json"))) {
            JsonParser.parseReader(in).getAsJsonObject().getAsJsonArray("blocks").forEach(e -> all.add(e.getAsString()));
        }
        all.removeIf(id -> !BuiltInRegistries.BLOCK.containsKey(ResourceLocation.parse(id)));
        srv(p -> { for (int i = 0; i < all.size(); i++) p.serverLevel().setBlock(o.offset(6 - i % 13, i / 13, 8), Hidden.block(all.get(i)).defaultBlockState(), 2); });
        sleep(3500);
        boolean shaders = client(() -> IrisApi.getInstance().isShaderPackInUse());
        log(all.size() + " ores, shaders " + shaders);
        List<String> dull = client(() -> {
            List<String> l = new ArrayList<>();
            for (String id : all) {
                BlockState s = Hidden.block(id).defaultBlockState();
                for (var q : s.getProperties()) if (q.getName().equals("uncovered")) s = s.setValue((net.minecraft.world.level.block.state.properties.BooleanProperty) q, true);   // covered it is meant to look like netherrack
                var model = mc.getBlockRenderer().getBlockModel(s);
                boolean lit = false;
                for (int side = 0; side < 7; side++) for (var q : model.getQuads(s, side == 6 ? null : Direction.from3DDataValue(side), RandomSource.create(42), ModelData.EMPTY, RenderType.cutoutMipped()))
                    lit |= q.getSprite().contents().name().getNamespace().equals("packpolish");
                if (lit == shaders) l.add(id);
            }
            return l;
        });
        check((shaders ? "with a shader pack no ore has our second layer: " : "every ore has its glow: ") + dull, dull.isEmpty());
        check("they light nothing: block light in the room is " + client(() -> mc.level.getBrightness(LightLayer.BLOCK, mc.player.blockPosition())), client(() -> mc.level.getBrightness(LightLayer.BLOCK, mc.player.blockPosition())) == 0);
        run(() -> mc.options.hideGui = true);
        if (shaders) sleep(4000);
        String how = shaders ? "_shaders" : "_plain";
        shot("ores_dark" + how);
        srv(p -> to(p, 4, 4.5, 0, -10)); sleep(1200); shot("ores_near_1" + how);
        srv(p -> to(p, -3, 4.5, 0, -10)); sleep(1200); shot("ores_near_2" + how);
        // with a torch beside them they look as ever
        srv(p -> { p.serverLevel().setBlock(o.offset(0, 0, 6), Blocks.TORCH.defaultBlockState(), 3); to(p, .5, .5, 0, -8); });
        sleep(1500);
        shot("ores_torch" + how);
        srv(p -> p.serverLevel().setBlock(o.offset(0, 0, 6), Blocks.AIR.defaultBlockState(), 3));
        run(() -> mc.options.hideGui = false);
    }

    // ---- augments

    /** Puts a backpack with these augments and things on the player. */
    static void wear(List<AugmentType<?>> types, ItemStack... things) {
        srv(p -> {
            p.getInventory().clearContent();
            ItemStack pack = item("backpacked:backpack", 1);
            pack.set(ModDataComponents.UNLOCKABLE_SLOTS.get(), UnlockableSlots.ALL);
            pack.set(ModDataComponents.UNLOCKABLE_AUGMENT_BAYS.get(), UnlockableSlots.ALL);
            Augments a = Augments.EMPTY;
            for (int i = 0; i < types.size(); i++) { var at = Augments.Position.values()[i]; a = a.setAugment(at, types.get(i).defaultSupplier().get()).setState(at, true); }
            Augments.set(pack, a);
            BackpackHelper.setBackpackStack(p, pack, 0);
            var inv = ((BackpackedInventoryAccess) p).backpacked$GetBackpackInventory(0);
            for (int i = 0; i < things.length; i++) inv.setItem(i, things[i]);
            inv.setChanged();
        });
        sleep(300);
    }
    static ItemStack in(int i) { return server(p -> ((BackpackedInventoryAccess) p).backpacked$GetBackpackInventory(0).getItem(i).copy()); }
    static int inPack(String id) { return server(p -> { int n = 0; var inv = ((BackpackedInventoryAccess) p).backpacked$GetBackpackInventory(0); for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(item(id, 1).getItem())) n += inv.getItem(i).getCount(); return n; }); }
    static ItemStack worn(String id, int damage) { return server(p -> { ItemStack s = item(id, 1); s.setDamageValue(damage); return s; }); }

    static void packs() {
        srv(p -> { to(p, .5, .5, 0, 40); p.server.setDifficulty(Difficulty.EASY, true); });
        sleep(400);

        // Restock (id crafting)
        wear(List.of(ModAugments.CRAFTING_AUGMENT.get()), item("minecraft:oak_planks", 5), item("minecraft:dirt", 12));
        Hidden.hold("minecraft:dirt", 2, null);
        Hidden.use(o.offset(1, -1, 3), Direction.UP, .5, 1, .5);
        check("one of two placed, nothing is refilled: " + Hidden.held(), Hidden.held() == 1 && in(1).getCount() == 12);
        Hidden.use(o.offset(2, -1, 3), Direction.UP, .5, 1, .5);
        check("Restock: the last one placed, the next stack is in the hand: " + Hidden.held(), Hidden.held() == 12 && in(1).isEmpty() && in(0).getCount() == 5);
        Hidden.hold("minecraft:dirt", 1, null);
        srv(p -> ((BackpackedInventoryAccess) p).backpacked$GetBackpackInventory(0).setItem(1, item("minecraft:dirt", 9)));
        // ItemPhysic takes the key over and throws when it is let go
        run(() -> { net.minecraft.client.KeyMapping.set(mc.options.keyDrop.getKey(), true); net.minecraft.client.KeyMapping.click(mc.options.keyDrop.getKey()); }); sleep(250);
        run(() -> net.minecraft.client.KeyMapping.set(mc.options.keyDrop.getKey(), false)); sleep(700);
        log("after the drop: held " + server(p -> p.getMainHandItem().toString()) + ", in the backpack " + in(0) + " / " + in(1));
        check("a dropped stack is not refilled", Hidden.held() == 0 && in(1).getCount() == 9);
        Hidden.gone();

        // Waterskin (id stealing)
        String clean = "legendarysurvivaloverhaul:purified_water_bottle";
        wear(List.of(ModAugments.STEAL_AUGMENT.get()), net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, net.minecraft.world.item.alchemy.Potions.HEALING), item(clean, 3));
        srv(p -> AttachmentUtil.getThirstAttachment(p).setHydrationLevel(19)); sleep(1500);
        check("Waterskin: not thirsty, nothing is drunk: " + inPack(clean), inPack(clean) == 3);
        srv(p -> AttachmentUtil.getThirstAttachment(p).setHydrationLevel(8)); sleep(1500);
        int water = server(p -> AttachmentUtil.getThirstAttachment(p).getHydrationLevel());
        check("Waterskin: thirsty, it drinks: " + water + ", bottles left " + inPack(clean), water > 8 && inPack(clean) < 3);
        check("and leaves the healing potion alone", inPack("minecraft:potion") == 1);

        // Reforge
        wear(List.of(ModAugmentTypes.REFORGE.get()), worn("minecraft:bow", 100), worn("minecraft:iron_pickaxe", 100));
        srv(p -> p.serverLevel().addFreshEntity(new ExperienceOrb(p.level(), p.getX(), p.getY(), p.getZ(), 20)));
        sleep(1200);
        check("Reforge: a bow without Mending is repaired: " + in(0).getDamageValue(), in(0).getDamageValue() == 80);
        check("a pickaxe that needs the press is not: " + in(1).getDamageValue(), in(1).getDamageValue() == 100);
        check("and the experience is still there: " + server(p -> p.totalExperience), server(p -> p.totalExperience) >= 20);

        // Lightweaver
        wear(List.of(ModAugmentTypes.LIGHTWEAVER.get()), item("minecraft:soul_torch", 4));
        srv(p -> to(p, -4.5, 3.5, 0, 40)); sleep(900);
        check("Lightweaver places a soul torch: " + inPack("minecraft:soul_torch"), inPack("minecraft:soul_torch") == 3);
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(o.offset(-7, 0, -2), o.offset(7, 6, 7))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2); });

        // Lootbound without Funnelling
        wear(List.of(ModAugmentTypes.LOOTBOUND.get()));
        BlockPos rock = o.offset(5, 0, 6);
        Hidden.put(rock, Blocks.STONE.defaultBlockState());
        Hidden.hold("minecraft:diamond_pickaxe", 1, null);
        srv(p -> p.gameMode.destroyBlock(rock)); sleep(500);
        check("Lootbound alone brings the drop: " + inPack("minecraft:cobblestone"), inPack("minecraft:cobblestone") == 1);
        check("no menu says it needs another augment", client(() -> ModAugmentTypes.LOOTBOUND.get().requires().get() == null));

        // Imbued Hide
        var warmth = BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("legendarysurvivaloverhaul:thermal_resistance")).orElseThrow();
        double bare = server(p -> p.getAttributeValue(warmth));
        wear(List.of(ModAugmentTypes.IMBUED_HIDE.get())); sleep(1200);
        double lined = server(p -> p.getAttributeValue(warmth));
        srv(p -> BackpackHelper.setBackpackStack(p, ItemStack.EMPTY, 0)); sleep(1200);
        check("Imbued Hide: thermal resistance " + bare + " -> " + lined + ", and gone with the backpack", lined == bare + 2 && server(p -> p.getAttributeValue(warmth)) == bare);

        // Walkthrough
        wear(List.of(ModAugments.RECOVERY_AUGMENT.get()));
        srv(p -> BackpackHelper.setBackpackStack(p, ItemStack.EMPTY, 0));   // after a death it lies in the grave; who wears it has arrived
        sleep(300);
        srv(p -> { p.setLastDeathLocation(Optional.of(GlobalPos.of(p.level().dimension(), p.blockPosition().offset(60, 0, 0)))); p.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH)); p.removeTag("recover"); p.addTag("died"); });
        sleep(1300);
        check("Walkthrough: faster on the way back", server(p -> p.hasEffect(MobEffects.MOVEMENT_SPEED)));
        srv(p -> { p.removeTag("died"); p.removeAllEffects(); });

        check("the two new augments have no settings, the others keep theirs", client(() -> !AugmentSettingsFactories.hasFactory(ModAugments.CRAFTING_AUGMENT.get()) && !AugmentSettingsFactories.hasFactory(ModAugments.STEAL_AUGMENT.get())
            && AugmentSettingsFactories.hasFactory(ModAugments.FEEDING_AUGMENT.get()) && AugmentSettingsFactories.hasFactory(ModAugmentTypes.LOOTBOUND.get())));
        for (String id : new String[] {"augmented.crafting", "augmented.stealing", "backpacked.lootbound", "backpacked.reforge"}) log(client(() -> net.minecraft.client.resources.language.I18n.get("augment." + id) + ": " + net.minecraft.client.resources.language.I18n.get("augment." + id + ".desc")));
        check("their new names are shown", client(() -> net.minecraft.client.resources.language.I18n.get("augment.augmented.crafting").equals("Restock") && net.minecraft.client.resources.language.I18n.get("augment.augmented.stealing").equals("Waterskin")));
        wear(List.of(ModAugments.CRAFTING_AUGMENT.get(), ModAugments.STEAL_AUGMENT.get(), ModAugmentTypes.REFORGE.get(), ModAugmentTypes.LOOTBOUND.get()));
        open(); shot("packs_nexus"); close();
        srv(p -> { BackpackHelper.setBackpackStack(p, ItemStack.EMPTY, 0); p.server.setDifficulty(Difficulty.PEACEFUL, true); });
        Hidden.gone();
    }

    // ---- tooltips

    static void tips() throws Exception {
        srv(p -> to(p, .5, .5, 0, 0));
        String[][] show = {{"minecraft:diamond_pickaxe", "1100"}, {"supergear:convergence_chestplate", "200"}, {"irons_spellbooks:netherite_spell_book", "0"}, {"minecraft:bow", "0"}, {"create:copper_backtank", "0"}, {"minecraft:iron_ingot", "0"}};
        srv(p -> {
            p.getInventory().clearContent();
            for (int i = 0; i < show.length; i++) {
                ItemStack s = item(show[i][0], 1);
                if (s.isDamageableItem()) s.setDamageValue(Math.min(Integer.parseInt(show[i][1]), s.getMaxDamage() - 1));
                if (show[i][0].endsWith("backtank")) s.set(AllDataComponents.BACKTANK_AIR, 400);
                p.getInventory().setItem(9 + i, s);
            }
        });
        run(() -> mc.options.advancedItemTooltips = true);
        sleep(500);
        for (int i = 0; i < show.length; i++) {
            ItemStack s = client(slot(i));
            boolean wears = s.isDamageableItem() || show[i][0].endsWith("backtank");
            check(show[i][0] + (wears ? " has" : " has no") + " bar", client(() -> Tooltips.bar(s, List.of(), mc.font) != null) == wears);
            List<Component> lines = client(() -> net.minecraft.client.gui.screens.Screen.getTooltipFromItem(mc, s));
            check("  and no line with the same number", !s.isDamageableItem() || lines.stream().noneMatch(l -> l.getString().startsWith("Durability:")));
        }
        open();
        for (int i = 0; i < show.length; i++) {
            ItemStack want = client(slot(i));
            double[] at = client(() -> { for (Slot s : menu().slots) if (s.x > -1000 && ItemStack.isSameItemSameComponents(s.getItem(), want)) return new double[] {nexus().getGuiLeft() + s.x + 8, nexus().getGuiTop() + s.y + 8}; return null; });
            if (at == null) { check("found in Nexus: " + show[i][0], false); continue; }
            hover(at[0], at[1]); sleep(700);
            shot("tip_" + show[i][0].replaceAll(".*:", ""));
        }
        // a hover text without an item: the page buttons of Nexus
        double[] tab = client(() -> new double[] {nexus().getGuiLeft() + 288 + 11, nexus().getGuiTop() + 23 + 11});
        hover(tab[0], tab[1]); sleep(700); shot("tip_text_only");
        close();
        run(() -> mc.options.advancedItemTooltips = false);

        // the goggles' box
        srv(p -> { p.setItemSlot(EquipmentSlot.HEAD, item("create:goggles", 1)); p.serverLevel().setBlock(o.offset(0, 1, 3), Hidden.block("create:creative_motor").defaultBlockState().setValue(BlockStateProperties.FACING, Direction.EAST), 3); });
        sleep(2500); shot("tip_goggles");
        srv(p -> { p.serverLevel().setBlock(o.offset(0, 1, 3), Blocks.AIR.defaultBlockState(), 3); p.getInventory().clearContent(); });

        // quests: a text and an item
        run(ClientQuestFile::openGui); sleep(1200);
        quest(false); shot("tip_quest");
        var q = client(() -> { for (var c : ClientQuestFile.getInstance().getAllChapters()) for (var x : c.getQuests()) if (x.getTasks().stream().anyMatch(t -> t instanceof dev.ftb.mods.ftbquests.quest.task.ItemTask)) return x; return null; });
        run(() -> Quests.book().open(q, true)); sleep(1200);
        check("an item in a quest is under the mouse", quest(true)); shot("tip_quest_item");
        close(); close();
    }

    static java.util.function.Supplier<ItemStack> slot(int i) { return () -> mc.player.getInventory().getItem(9 + i); }

    /** Moves the mouse over the quest screen until something has a tooltip: an item, or for the map the first quest. */
    static final java.util.Set<String> seen = new java.util.HashSet<>();
    static boolean quest(boolean item) {
        int w = client(() -> mc.getWindow().getGuiScaledWidth()), h = client(() -> mc.getWindow().getGuiScaledHeight());
        for (int y = h / 4; y < h * 3 / 4; y += 14) for (int x = w / 4; x < w * 3 / 4; x += 14) {
            hover(x, y);
            if (client(() -> Quests.book() != null && (item ? Quests.open().getIngredientUnderMouse().map(i -> { if (seen.add(i.ingredient().getClass().getName())) log("under the mouse: " + i.ingredient().getClass().getName()); return i.ingredient() instanceof ItemStack s && !s.isEmpty(); }).orElse(false)
                : tooltip()))) { sleep(500); return true; }
        }
        log("nothing found; book " + client(() -> String.valueOf(Quests.book())) + ", screen " + client(() -> String.valueOf(mc.screen)));
        return false;
    }
    static boolean tooltip() {
        var l = new dev.ftb.mods.ftblibrary.util.TooltipList();
        Quests.book().addMouseOverText(l);
        return l.shouldRender();
    }
}
