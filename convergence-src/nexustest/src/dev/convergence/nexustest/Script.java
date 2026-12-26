package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Plays the lines of a text file in a new flat world, for looking at things without a test of their own (run.py NAME script --script file).
 *  /command     as an operator            wait ms            shot name
 *  hold item[components]                  tips name id id    a picture of the tooltips of these items, side by side
 *  open (Nexus)   tab id   close          click x y [button] hover x y      in gui pixels
 *  key name       presses a key mapping   scale n            gui scale
 *  text words     types into the screen   look yaw pitch
 *  infuse recipe  EMI's fill button for this recipe, with a crafting table open
 *  potions       writes potions.tsv: every potion with its effects
 *  recipes item   uses item   category id   EMI's pages, items may have [components] */
final class Script {
    static void main() throws Exception {
        create();
        close();
        srv(p -> p.setInvulnerable(true));
        run(() -> { mc.options.hideGui = false; mc.getToasts().clear(); });
        for (String raw : Files.readAllLines(Path.of(System.getProperty("nexustest.script")))) {
            String l = raw.strip();
            if (l.isEmpty() || l.startsWith("#")) continue;
            log("> " + l);
            try { line(l); } catch (Exception x) { check(l + ": " + x, false); }
        }
    }

    /** Every potion with its effects, for tools/infusions.py: potions.tsv in the game folder. */
    private static void potions() {
        srv(p -> {
            var brewing = p.server.potionBrewing();
            List<String> out = new java.util.ArrayList<>(List.of("potion\tbrewable\teffects id:ticks:level\tcategory\tinstant\tcolour\tname"));
            var effects = net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT;
            net.minecraft.core.registries.BuiltInRegistries.POTION.holders().forEach(h -> {
                var l = h.value().getEffects();
                if (l.isEmpty()) return;
                var first = l.get(0).getEffect().value();
                out.add(String.join("\t", h.key().location().toString(), "" + brewing.isBrewablePotion(h),
                        l.stream().map(e -> effects.getKey(e.getEffect().value()) + ":" + e.getDuration() + ":" + e.getAmplifier()).collect(java.util.stream.Collectors.joining(",")),
                        first.getCategory().name(), "" + first.isInstantenous(), String.format("%06x", first.getColor() & 0xFFFFFF), first.getDisplayName().getString()));
            });
            try { Files.write(Path.of("potions.tsv"), out); } catch (java.io.IOException x) { check("potions: " + x, false); }
            log("potions: " + (out.size() - 1));
        });
    }

    static void line(String l) {
        if (l.startsWith("/")) { srv(p -> p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), l.substring(1))); sleep(150); return; }
        String[] w = l.split("\\s+");
        switch (w[0]) {
            case "wait" -> sleep(Long.parseLong(w[1]));
            case "potions" -> potions();
            case "shot" -> shot(w[1]);
            case "open" -> open();
            case "close" -> close();
            case "tab" -> check("tab " + w[1], tab(w[1]));
            case "click" -> click(Double.parseDouble(w[1]), Double.parseDouble(w[2]), w.length > 3 ? Integer.parseInt(w[3]) : 0);
            case "hover" -> hover(Double.parseDouble(w[1]), Double.parseDouble(w[2]));
            case "hidehud" -> run(() -> mc.options.hideGui = !mc.options.hideGui);
            case "scale" -> { run(() -> { mc.options.guiScale().set(Integer.parseInt(w[1])); mc.resizeDisplay(); }); settle(); }
            case "look" -> run(() -> { mc.player.setYRot(Float.parseFloat(w[1])); mc.player.setXRot(Float.parseFloat(w[2])); });
            case "key" -> { run(() -> KeyMapping.click(java.util.Arrays.stream(mc.options.keyMappings).filter(k -> k.getName().equals(w[1])).findFirst().orElseThrow().getKey())); settle(); }
            case "keybinds" -> { run(() -> mc.setScreen(new net.minecraft.client.gui.screens.options.controls.KeyBindsScreen(null, mc.options))); settle(); }
            case "press" -> { run(() -> mc.screen.keyPressed(Integer.parseInt(w[1]), 0, 0)); settle(); }
            case "text" -> { String t = l.substring(5); run(() -> { for (char c : t.toCharArray()) mc.screen.charTyped(c, 0); }); settle(); }
            case "tips" -> tips(w);
            case "recipes" -> { var i = parse(l.substring(8)); run(() -> dev.emi.emi.api.EmiApi.displayRecipes(dev.emi.emi.api.stack.EmiStack.of(i))); settle(); }
            case "uses" -> { var i = parse(l.substring(5)); run(() -> dev.emi.emi.api.EmiApi.displayUses(dev.emi.emi.api.stack.EmiStack.of(i))); settle(); }
            case "category" -> { run(() -> dev.emi.emi.api.EmiApi.displayRecipeCategory(dev.emi.emi.api.EmiApi.getRecipeManager().getCategories().stream().filter(c -> c.getId().toString().equals(w[1])).findFirst().orElseThrow())); settle(); }
            case "infuse" -> {
                run(() -> {
                    var r = dev.emi.emi.api.EmiApi.getRecipeManager().getRecipes().stream().filter(x -> x.getId() != null && x.getId().toString().equals(w[1])).findFirst().orElseThrow();
                    dev.emi.emi.registry.EmiRecipeFiller.performFill(r, dev.emi.emi.api.EmiApi.getHandledScreen(), dev.emi.emi.api.recipe.handler.EmiCraftContext.Type.FILL_BUTTON, dev.emi.emi.api.recipe.handler.EmiCraftContext.Destination.NONE, 1);
                });
                sleep(500);
                String made = server(p -> p.containerMenu.getSlot(0).getItem().getHoverName().getString());
                check("the recipe fills the table and makes " + made, !server(p -> p.containerMenu.getSlot(0).getItem().isEmpty()));
            }
            default -> check("known line: " + l, false);
        }
    }

    static ItemStack parse(String s) {
        try {
            var r = new net.minecraft.commands.arguments.item.ItemParser(mc.level.registryAccess()).parse(new com.mojang.brigadier.StringReader(s.strip()));
            return new ItemStack(r.item(), 1, r.components());
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) { throw new IllegalArgumentException(e.getMessage()); }
    }

    static void tips(String[] w) {
        List<ItemStack> all = java.util.Arrays.stream(w).skip(2).map(Script::parse).toList();
        run(() -> mc.setScreen(new net.minecraft.client.gui.screens.Screen(net.minecraft.network.chat.Component.empty()) {
            @Override public void render(net.minecraft.client.gui.GuiGraphics g, int mx, int my, float t) {
                g.fill(0, 0, width, height, 0xFF3A3D46);
                int x = 4, y = 20;
                for (ItemStack s : all) {
                    var lines = s.getTooltipLines(Item.TooltipContext.of(mc.level), mc.player, TooltipFlag.NORMAL);
                    int wide = lines.stream().mapToInt(font::width).max().orElse(0) + 14;
                    int high = 40 + lines.size() * 10;
                    if (y + high > height && y > 20) { y = 20; x += 150; }
                    g.renderItem(s, x, y);
                    g.renderTooltip(font, s, x + 8, y + 14);
                    y += high;
                }
            }
        }));
        sleep(400);
        shot(w[1]);
        run(() -> mc.setScreen(null));
    }
}
