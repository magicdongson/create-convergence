package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IChoppingBoard;
import com.mojang.blaze3d.platform.InputConstants;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.capabilities.Capabilities;
import sfiomn.legendarysurvivaloverhaul.api.health.HealthUtil;
import sfiomn.legendarysurvivaloverhaul.api.temperature.TemperatureUtil;
import sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil;

/** Update 16 in the whole pack: keys, coats, hearts, boards, brushed gravel, the capacity of vaults, shade on a hot day. Run with --all --packs. */
final class Looks {
    static void cmd(String c) { srv(p -> p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), c)); sleep(150); }
    static void part(String name, Runnable r) { try { r.run(); } catch (Throwable t) { check(name + ": " + t, false); t.printStackTrace(); } }

    static void main() {
        create();
        close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); });
        cmd("gamerule doDaylightCycle false"); cmd("gamerule doWeatherCycle false"); cmd("time set 6000");
        String only = System.getProperty("nexustest.part", "");
        if (only.isEmpty() || only.contains("keys")) part("keys", Looks::keys);
        if (only.isEmpty() || only.contains("coat")) part("coats", Looks::coats);
        if (only.isEmpty() || only.contains("hearts")) part("hearts", Looks::hearts);
        if (only.isEmpty() || only.contains("boards")) part("boards", Looks::boards);
        cmd("tp @a 40.5 ~ 40.5");
        if (only.isEmpty() || only.contains("gravel")) part("gravel", Looks::gravel);
        if (only.isEmpty() || only.contains("vault")) part("vault", Looks::vault);
        if (only.isEmpty() || only.contains("shade")) part("shade", Looks::shade);
    }

    // ---- keys ----
    static KeyMapping key(String n) { return java.util.Arrays.stream(mc.options.keyMappings).filter(k -> k.getName().equals(n)).findFirst().orElseThrow(); }
    static String now(KeyMapping k) { return k.saveString() + (k.getKeyModifier() == net.neoforged.neoforge.client.settings.KeyModifier.NONE ? "" : ":" + k.getKeyModifier()); }
    static void again() { run(() -> { try { mc.options.getClass().getMethod("load", boolean.class).invoke(mc.options, false); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }

    static void keys() {
        try {
            Path config = mc.gameDirectory.toPath().resolve("config"), options = mc.gameDirectory.toPath().resolve("options.txt"), pack = config.resolve("nexus-default-keys.txt"), own = config.resolve("nexus-keys.txt");
            List<String> bad = new ArrayList<>();
            int known = 0;
            for (String l : Files.readAllLines(pack)) {
                if (l.startsWith("#") || l.isBlank() || l.contains(" > ")) continue;
                int i = l.indexOf(':');
                var k = java.util.Arrays.stream(mc.options.keyMappings).filter(x -> x.getName().equals(l.substring(0, i))).findFirst();
                if (k.isEmpty()) { bad.add("no such key " + l); continue; }
                known++;
                if (!now(k.get()).equals(l.substring(i + 1).strip())) bad.add(l + " is " + now(k.get()));
                if (!k.get().isDefault()) bad.add(l + " is not what Reset goes to");
            }
            check("a new player gets the pack's " + known + " keys: " + bad.size() + " differ " + bad.stream().limit(12).toList(), known > 250 && bad.stream().allMatch(b -> b.startsWith("no such key")));
            List<String> table = new ArrayList<>();
            for (KeyMapping k : mc.options.keyMappings) table.add(String.join("\t", k.getName(), net.minecraft.client.resources.language.I18n.get(k.getCategory()), net.minecraft.client.resources.language.I18n.get(k.getName()), k.getTranslatedKeyMessage().getString(), now(k), k.getKeyConflictContext().toString()));
            Files.write(mc.gameDirectory.toPath().resolve("keys.tsv"), table);
            KeyMapping jump = key("key.jump"), nexus = java.util.Arrays.stream(mc.options.keyMappings).filter(k -> k.getName().contains("nexus")).findFirst().orElseThrow();
            String def = now(nexus);
            run(() -> { jump.setKey(InputConstants.getKey("key.keyboard.p")); nexus.setKeyModifierAndCode(net.neoforged.neoforge.client.settings.KeyModifier.CONTROL, InputConstants.getKey("key.keyboard.o")); KeyMapping.resetMapping(); mc.options.save(); });
            check("the player's own list has it", Files.readString(own).contains("key.jump:key.keyboard.p") && Files.readString(own).contains(nexus.getName() + ":key.keyboard.o:CONTROL"));
            again();
            check("changed keys stay after reading the options again", now(jump).equals("key.keyboard.p") && now(nexus).equals("key.keyboard.o:CONTROL"));
            Files.delete(options);
            again();
            check("they also stay when options.txt is lost: " + now(jump) + ", " + now(nexus), now(jump).equals("key.keyboard.p") && now(nexus).equals("key.keyboard.o:CONTROL"));
            Files.writeString(options, "version:3955\nkey_key.jump:key.keyboard.k\n");
            again();
            check("options.txt wins over the remembered list", now(jump).equals("key.keyboard.k") && now(nexus).equals("key.keyboard.o:CONTROL"));
            // a mod renames a key: its new name takes over what the old one had
            String mine = Files.readString(own);
            Files.writeString(own, mine.replace(nexus.getName() + ":", "key.old.name:"));
            Files.writeString(options, "version:3955\n");
            String shipped = Files.readString(pack);
            Files.writeString(pack, shipped + "\nkey.old.name > " + nexus.getName() + "\n");
            again();
            check("a renamed key keeps what the player chose: " + now(nexus), now(nexus).equals("key.keyboard.o:CONTROL"));
            Files.writeString(pack, shipped);
            run(() -> { mc.options.save(); });
            check("keys of missing mods are kept", Files.readString(own).contains("key.old.name:key.keyboard.o:CONTROL"));
            run(() -> { nexus.setToDefault(); jump.setToDefault(); KeyMapping.resetMapping(); mc.options.save(); });
            check("Reset goes to the pack's key " + def, now(nexus).equals(def) && now(jump).equals("key.keyboard.space"));
        } catch (java.io.IOException e) { throw new RuntimeException(e); }
    }

    // ---- coats ----
    static void coats() {
        srv(p -> { int i = 0; for (String s : List.of("cooling_coat_1", "heating_coat_2", "thermal_coat_3", "cooling_coat_3")) {
            var it = item("legendarysurvivaloverhaul:" + s, 1);
            p.getInventory().setItem(i++, it);
        } });
        sleep(500);
        log("coat components: " + server(p -> p.getInventory().getItem(2).getComponents().toString()));
        open(); shot("16_coats_full");
        close();
        var recipe = server(p -> p.server.getRecipeManager().getRecipes().stream().map(r -> r.value().getResultItem(p.registryAccess())).filter(s -> s.getItem().toString().matches("legendarysurvivaloverhaul:(cooling|heating|thermal)_coat_\\d")).map(s -> s.getCount() + " " + s.getItem()).sorted().toList());
        check("every coat recipe makes one: " + recipe, !recipe.isEmpty() && recipe.stream().allMatch(s -> s.startsWith("1 ")));
        srv(p -> { for (int n = 1; n <= 4; n++) p.getInventory().setItem(n - 1, used(item("legendarysurvivaloverhaul:thermal_coat_3", 1), 4 - n)); });
        sleep(400);
        open(); shot("16_coats_used"); hover(client(() -> nexus().getGuiLeft() + menu().slots.get(dev.convergence.nexus.NexusMenu.HOTBAR + 1).x + 8), client(() -> nexus().getGuiTop() + menu().slots.get(dev.convergence.nexus.NexusMenu.HOTBAR + 1).y + 8)); settle(); shot("16_coats_tip");
        close();
        srv(p -> p.getInventory().clearContent());
    }
    /** Sews with it, as the sewing table does. */
    static net.minecraft.world.item.ItemStack used(net.minecraft.world.item.ItemStack s, int times) {
        try {
            for (int i = 0; i < times; i++) {
                net.minecraft.world.item.ItemStack t = s;
                var m = java.util.Arrays.stream(Class.forName("dev.convergence.worldrules.Coats").getDeclaredMethods()).filter(x -> x.getReturnType() == net.minecraft.world.item.ItemStack.class && x.getParameterCount() == 1).findFirst().orElseThrow();
                m.setAccessible(true);
                s = (net.minecraft.world.item.ItemStack) m.invoke(null, t);
            }
            return s;
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }

    // ---- hearts ----
    static void hearts() {
        srv(p -> { p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true); });
        run(() -> { mc.options.hideGui = false; mc.getToasts().clear(); });
        var id = java.util.UUID.fromString("00000000-0000-0000-0000-00000000abcd");
        double base = server(p -> p.getAttributeBaseValue(Attributes.MAX_HEALTH));
        record Case(String name, int broken, int absorption, float shield, double max, float health) {}
        for (Case c : List.of(new Case("plain", 0, 0, 0, base, 99), new Case("broken", 3, 0, 0, base, 99), new Case("broken_gold", 3, 1, 0, base, 99), new Case("all", 3, 1, 5, base, 99), new Case("gold_shield", 0, 1, 4, base, 99),
                new Case("two_rows", 4, 1, 3, 34, 99), new Case("low", 2, 1, 0, base, 3), new Case("odd", 1, 0, 1, base, 7))) {
            srv(p -> {
                p.removeAllEffects();
                p.setAbsorptionAmount(0);
                p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(c.max);
                HealthUtil.updateBrokenHearts(p, id, c.broken);
                HealthUtil.updatePlayerMaxHealthAttribute(p);
                AttachmentUtil.getHealthAttachment(p).setShieldHealth(c.shield);
                p.setHealth(Math.min(c.health, p.getMaxHealth()));
                if (c.absorption > 0) p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2000, c.absorption - 1));
            });
            sleep(2500);
            log(c + " -> broken " + client(() -> HealthUtil.getEffectiveBrokenHearts(mc.player)) + ", health " + client(() -> mc.player.getHealth() + "/" + mc.player.getMaxHealth() + " +" + mc.player.getAbsorptionAmount()));
            shot("16_hearts_" + c.name);
        }
        srv(p -> { p.removeAllEffects(); p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(base); HealthUtil.updateBrokenHearts(p, id, 0); HealthUtil.updatePlayerMaxHealthAttribute(p); AttachmentUtil.getHealthAttachment(p).setShieldHealth(0); p.setGameMode(GameType.CREATIVE); });
    }

    // ---- chopping boards ----
    static void boards() {
        List<String> what = List.of("minecraft:melon", "minecraft:pumpkin", "minecraft:white_wool", "minecraft:red_carpet", "minecraft:nether_wart_block", "minecraft:honeycomb_block");
        BlockPos[] at = {null};
        srv(p -> { at[0] = p.blockPosition().offset(-2, 0, 3);
            for (int row = 0; row < 3; row++) for (int i = 0; i < what.size(); i++) { Terminals.block(p, at[0].offset(i, row, row), "minecraft:smooth_stone"); Terminals.block(p, at[0].offset(i, row + 1, row), "kaleidoscope_cookery:chopping_board"); }
            p.teleportTo(p.serverLevel(), at[0].getX() + 3, at[0].getY() + 2, at[0].getZ() - 2.2, 0, 35); p.getAbilities().flying = true; p.onUpdateAbilities(); });
        sleep(800);
        srv(p -> { for (int row = 0; row < 3; row++) for (int i = 0; i < what.size(); i++) {
            var b = (IChoppingBoard) p.level().getBlockEntity(at[0].offset(i, row + 1, row));
            boolean on = b.onPutItem(p.level(), p, item(what.get(i), 1));
            if (!on) check(what.get(i) + " goes on the board", false);
            for (int n = 0; n < row * 2; n++) b.onCutItem(p.level(), p, item("farmersdelight:iron_knife", 1));
        } });
        sleep(1200);
        run(() -> mc.options.hideGui = true);
        sleep(300); shot("16_boards");
        run(() -> mc.options.hideGui = false);
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(at[0], at[0].offset(6, 4, 3))) p.level().removeBlock(b, false); });
    }

    // ---- gravel ----
    static void gravel() {
        BlockPos[] at = {null};
        srv(p -> { at[0] = p.blockPosition().offset(-1, -2, 4); int i = 0;
            for (String s : List.of("minecraft:gravel", "lootr:suspicious_gravel", "lootr:suspicious_gravel", "minecraft:gravel", "minecraft:sand", "lootr:suspicious_sand", "lootr:suspicious_sand", "minecraft:sand"))
                { Terminals.block(p, at[0].offset(i % 4, 0, i / 4).below(), "minecraft:stone"); Terminals.block(p, at[0].offset(i % 4, 0, i / 4), s); i++; } });
        sleep(1200);
        run(() -> { for (int z = 0; z < 2; z++) { var be = (noobanidus.mods.lootr.common.block.entity.LootrBrushableBlockEntity) mc.level.getBlockEntity(at[0].offset(2, 0, z)); be.setClientOpened(true); be.requestModelDataUpdate(); mc.levelRenderer.setBlocksDirty(at[0].getX() - 2, at[0].getY() - 1, at[0].getZ() - 1, at[0].getX() + 5, at[0].getY() + 1, at[0].getZ() + 3); } mc.options.hideGui = true; });
        srv(p -> p.teleportTo(p.serverLevel(), at[0].getX() + 2, at[0].getY() + 1.6, at[0].getZ() - 1.2, 0, 50));
        sleep(1500); shot("16_gravel");
        run(() -> mc.options.hideGui = false);
    }

    // ---- capacity: Jade, Stock Keeper ----
    static void vault() {
        BlockPos[] at = {null};
        run(() -> mc.options.hideGui = false);
        srv(p -> { at[0] = p.blockPosition().offset(0, 2, 6); for (int i = 0; i < 4; i++) Terminals.block(p, at[0].offset(i, 0, 0), "create:item_vault"); });
        sleep(1500);
        srv(p -> {
            var h = p.level().getCapability(Capabilities.ItemHandler.BLOCK, at[0], null);
            for (int i = 0; i < h.getSlots() / 2; i++) h.insertItem(i, item("minecraft:cobblestone", 64), false);
            var l = p.serverLevel();
            var packager = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create:packager")).defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, Direction.WEST);
            l.setBlockAndUpdate(at[0].west(), packager);
            Terminals.block(p, at[0].west().above(), "create:stock_link");
            Terminals.block(p, at[0].offset(-3, 0, 0), "create:stock_ticker");
            var b = at[0].offset(-4, 0, 0);
            p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "setblock " + b.getX() + " " + b.getY() + " " + b.getZ() + " create:blaze_burner[blaze=kindled]");
            var silo = at[0].offset(8, 0, 0);
            Terminals.block(p, silo, "create_connected:item_silo"); Terminals.block(p, silo.above(), "create_connected:item_silo");
        });
        sleep(1000);
        srv(p -> {
            var t = (StockTickerBlockEntity) p.level().getBlockEntity(at[0].offset(-3, 0, 0));
            for (Direction d : Direction.values()) { var s = p.level().getBlockState(at[0].west()); if (s.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING)) break; }
            var link = (PackagerLinkBlockEntity) p.level().getBlockEntity(at[0].west().above());
            link.behaviour.freqId = t.behaviour.freqId;
            link.behaviour.initialize();
            log("packager of the link: " + link.getPackager() + ", inventory " + (link.getPackager() == null ? null : link.getPackager().targetInventory.getInventory()));
            p.teleportTo(p.serverLevel(), at[0].getX() + 0.5, at[0].getY() - 1, at[0].getZ() - 2.5, 0, -25);
        });
        run(() -> { mc.player.setYRot(0); mc.player.setXRot(-25); });
        sleep(3000); shot("16_jade");
        srv(p -> { p.level().getCapability(Capabilities.ItemHandler.BLOCK, at[0].offset(8, 0, 0), null).insertItem(0, item("minecraft:dirt", 64), false); p.teleportTo(p.serverLevel(), at[0].getX() + 8.5, at[0].getY() - 1, at[0].getZ() - 2.5, 0, -25); });
        sleep(2500); shot("16_jade_silo");
        srv(p -> p.teleportTo(p.serverLevel(), at[0].getX() - 1.5, at[0].getY() - 1, at[0].getZ() - 2.5, 0, -25));
        sleep(500);
        srv(p -> { var t = (StockTickerBlockEntity) p.level().getBlockEntity(at[0].offset(-3, 0, 0)); p.openMenu(t.new RequestMenuProvider(), b -> { b.writeBoolean(false); b.writeBoolean(false); b.writeBlockPos(t.getBlockPos()); }); });
        sleep(3500);
        log("asks: channel " + client(() -> mc.getConnection().hasChannel(dev.convergence.terminal.Payloads.StockAsk.TYPE)) + ", bar on " + client(dev.convergence.terminal.client.CapacityBar::on) + ", menu " + server(p -> {
            var m = p.containerMenu;
            try { var f = Class.forName("dev.convergence.terminal.Stock").getDeclaredMethod("of", ServerPlayer.class); f.setAccessible(true); return m.containerId + " " + m + " -> " + f.invoke(null, p) + ", client " + mc.player.containerMenu.containerId; } catch (ReflectiveOperationException e) { return m + " " + e + " " + e.getCause(); }
        }));
        log("screen: " + mc.screen + ", " + dev.convergence.terminal.Payloads.stock);
        check("the Stock Keeper knows how full the vault is: " + dev.convergence.terminal.Payloads.stock, dev.convergence.terminal.Payloads.stock != null && dev.convergence.terminal.Payloads.stock.stats().storages() == 1);
        shot("16_stock");
        double[] m = client(() -> new double[]{mc.screen.width / 2.0, 0});
        hover(m[0], Math.max(3, client(() -> ((net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) mc.screen).getGuiTop()) - 6)); settle(); shot("16_stock_tip");
        close();
    }

    // ---- heat ----
    static float temp() { sleep(3500); return server(p -> TemperatureUtil.getPlayerTargetTemperature(p)); }
    static void shade() {
        srv(p -> { p.getAbilities().flying = false; p.onUpdateAbilities(); p.getInventory().clearContent(); p.teleportTo(p.serverLevel(), 200.5, p.level().getMinBuildHeight() + 10, 200.5, 0, 0); Terminals.block(p, p.blockPosition().below(), "minecraft:stone"); });
        cmd("season set mid_summer");
        for (int day : new int[]{1, 0, 3}) {
            cmd("time set " + (day * 24000 + 6000));
            srv(p -> p.level().removeBlock(p.blockPosition().above(4), false));
            float sun = temp();
            srv(p -> { for (BlockPos b : BlockPos.betweenClosed(p.blockPosition().offset(-3, 4, -3), p.blockPosition().offset(3, 4, 3))) p.level().setBlockAndUpdate(b, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()); });
            float shade = temp();
            check("day " + day + ", summer noon: sun " + sun + ", shade " + shade, sun - shade > 4);
            srv(p -> { for (BlockPos b : BlockPos.betweenClosed(p.blockPosition().offset(-3, 4, -3), p.blockPosition().offset(3, 4, 3))) p.level().removeBlock(b, false); });
        }
        for (String season : List.of("mid_spring", "mid_summer", "mid_autumn", "mid_winter")) {
            cmd("season set " + season);
            StringBuilder s = new StringBuilder(season + ":");
            for (String b : List.of("minecraft:plains", "minecraft:desert", "minecraft:snowy_plains", "natures_spirit:tundra", "minecraft:jungle", "minecraft:crimson_forest", "betternether:nether_jungle", "betternether:magma_land", "betterend:sulphur_springs")) {
                cmd("execute at @a run fillbiome ~-12 ~-8 ~-12 ~12 ~8 ~12 " + b);
                String got = server(p -> p.level().getBiome(p.blockPosition()).getRegisteredName());
                s.append(' ').append(b.substring(b.indexOf(':') + 1)).append(got.equals(b) ? "" : "(is " + got + ")").append(' ').append(temp());
            }
            log(s.toString());
        }
        cmd("season set mid_summer");
        cmd("execute at @a run fillbiome ~-12 ~-8 ~-12 ~12 ~8 ~12 minecraft:plains");
        float dry = temp();
        cmd("atmospherics weather rain 600 world"); sleep(6000);
        log("summer plains: dry " + dry + ", in the rain " + temp() + ", raining here " + server(p -> p.level().isRainingAt(p.blockPosition().above(2))));
        cmd("atmospherics weather reset world");
    }
}
