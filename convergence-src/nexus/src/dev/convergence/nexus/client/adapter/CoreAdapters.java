package dev.convergence.nexus.client.adapter;

import dev.convergence.nexus.client.NexusClient;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.Ui;
import dev.convergence.nexus.client.page.PageBuilder;
import dev.convergence.nexus.client.page.PageBuilder.Button;
import dev.convergence.nexus.client.page.PageBuilder.Cell;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.fml.ModList;

/** Panels that need no other mod. */
public final class CoreAdapters {
    private CoreAdapters() {}

    /** Health, hunger, level, effects, and every attribute that differs from its default (mods add theirs by themselves). */

    public static final class Attributes implements Adapter {
        @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
            b.header(new ItemStack(Items.PLAYER_HEAD), p.getDisplayName());
            float abs = p.getAbsorptionAmount();
            b.bar(Kit.t("health"), Kit.n(num(p.getHealth()) + " / " + num(p.getMaxHealth()) + (abs > 0 ? " +" + num(abs) : "")), p.getHealth() / p.getMaxHealth(), 0xFFB23A34);
            b.bar(Kit.t("hunger"), Kit.n(p.getFoodData().getFoodLevel() + " / 20"), p.getFoodData().getFoodLevel() / 20f, 0xFFB07A3A,
                    Kit.t("saturation", num(p.getFoodData().getSaturationLevel())));
            b.bar(Kit.t("level", p.experienceLevel), Kit.n(Math.round(p.experienceProgress * p.getXpNeededForNextLevel()) + " / " + p.getXpNeededForNextLevel()),
                    p.experienceProgress, 0xFF6FA83C);
            var active = dev.convergence.nexus.compat.SupergearCompat.shown(p);
            if (!active.isEmpty()) {
                b.header(ItemStack.EMPTY, Kit.t("effects"));
                for (var e : active) b.pair(NexusScreen.effectName(e), net.minecraft.world.effect.MobEffectUtil.formatDuration(e, 1f, p.level().tickRateManager().tickrate()));
            }
            b.header(ItemStack.EMPTY, Kit.t("attributes"));
            for (Holder<Attribute> h : net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE.holders().toList()) {
                AttributeInstance a = p.getAttribute(h);
                if (a == null || !h.value().isClientSyncable()) continue;
                boolean basic = h.is(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR) || h.is(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)
                        || h.is(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
                if (!basic && a.getModifiers().isEmpty()) continue;
                b.pair(Component.translatable(h.value().getDescriptionId()), Kit.n(num(a.getValue())));
            }
        }
        static String num(double v) {
            String s = String.format(java.util.Locale.ROOT, Math.abs(v) < 1 ? "%.3f" : "%.1f", v);
            return s.contains(".") ? s.replaceAll("0+$", "").replaceAll("\\.$", "") : s;
        }
    }

    /** Everything carried, in the inventory, worn and in the backpacks, added up. */
    public static final class Carried implements Adapter {
        @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
            List<ItemStack> all = s.allItems(true);
            b.header(new ItemStack(Items.CHEST), Kit.t("carried", all.size()));
            List<Cell> cells = new ArrayList<>();
            for (ItemStack i : all)
                cells.add(Cell.item(i, i.getCount() > 1 ? Ui.shortCount(i.getCount()) : "", List.of(
                        Kit.t("carried.count", i.getCount()).withStyle(ChatFormatting.GRAY), Kit.t("search.show").withStyle(ChatFormatting.GOLD)), () -> s.revealItem(i)));
            if (cells.isEmpty()) b.text(Kit.t("search.none"));
            b.cells(cells);
        }
    }

    /** Recipe viewers and the content mods that have no player data of their own. */
    public static final class Recipes implements Adapter {
        private static final String[] CONTENT = {"ars_creo", "createarscompat", "create_wizardry", "farmers_spell", "leans_extra_backpacks", "augmented",
                "ars_nouveau", "irons_spellbooks", "thaumaturge", "create_thaumaturgy", "occultism", "create"};
        @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
            boolean emi = ModList.get().isLoaded("emi");
            b.header(new ItemStack(Items.KNOWLEDGE_BOOK), Kit.t("panel.recipes"));
            if (!emi) { b.text(Kit.t(ModList.get().isLoaded("jei") ? "recipes.jei" : "recipes.none")); return; }
            b.buttons(Button.of("nexus.recipes.all", EmiCalls::all), Button.of("nexus.recipes.tree", EmiCalls::tree));
            b.text(Kit.t("recipes.browse"));
            List<Button> l = new ArrayList<>();
            for (String id : CONTENT) ModList.get().getModContainerById(id).ifPresent(c ->
                    l.add(new Button(Component.literal(c.getModInfo().getDisplayName()), true, null, () -> EmiCalls.search("@" + id))));
            b.buttons(l.toArray(Button[]::new));
        }
    }

    private static final class EmiCalls {
        static void all() { dev.emi.emi.api.EmiApi.displayAllRecipes(); }
        /** Our own tree if that mod is there, else EMI's. */
        static void tree() {
            if (ModList.get().isLoaded("craftingtree")) try {
                Class.forName("dev.convergence.craftingtree.CraftingTree").getMethod("open", ItemStack.class).invoke(null, ItemStack.EMPTY);
                return;
            } catch (ReflectiveOperationException e) { dev.convergence.nexus.Nexus.LOG.warn("Nexus: the crafting tree did not open: {}", e.toString()); }
            dev.emi.emi.api.EmiApi.viewRecipeTree();
        }
        static void search(String q) { dev.emi.emi.api.EmiApi.setSearchText(q); }
    }

    public static final class PackViewSettings implements Adapter {
        @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
            b.header(ItemStack.EMPTY, Component.literal("Pack View"));
            b.text(Kit.t("packview.hint"));
            var c = ModList.get().getModContainerById("packview").orElseThrow();
            var f = net.neoforged.neoforge.client.gui.IConfigScreenFactory.getForMod(c.getModInfo());
            if (f.isPresent()) b.buttons(Button.of("nexus.packview.settings", () -> NexusClient.launch(() ->
                    Minecraft.getInstance().setScreen(f.get().createScreen(c, null)))));
        }
    }
}
