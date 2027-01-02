package dev.convergence.nexus.client.adapter;

import com.mrcrayfish.backpacked.Config;
import com.mrcrayfish.backpacked.BackpackHelper;
import com.mrcrayfish.backpacked.client.ClientRegistry;
import com.mrcrayfish.backpacked.client.augment.AugmentHolder;
import com.mrcrayfish.backpacked.client.backpack.ClientBackpack;
import com.mrcrayfish.backpacked.client.gui.screen.CustomiseBackpackScreen;
import com.mrcrayfish.backpacked.client.augment.AugmentSettingsFactories;
import com.mrcrayfish.backpacked.client.gui.screen.widget.popup.PopupMenuController;
import com.mrcrayfish.backpacked.client.gui.screen.widget.popup.PopupMenuHandler;
import com.mrcrayfish.backpacked.common.PaymentType;
import com.mrcrayfish.backpacked.common.augment.Augment;
import com.mrcrayfish.backpacked.common.augment.AugmentType;
import com.mrcrayfish.backpacked.common.augment.Augments;
import com.mrcrayfish.backpacked.common.augment.impl.RecallAugment;
import com.mrcrayfish.backpacked.common.backpack.BackpackManager;
import com.mrcrayfish.backpacked.common.backpack.CosmeticProperties;
import com.mrcrayfish.backpacked.core.ModDataComponents;
import com.mrcrayfish.backpacked.network.Network;
import com.mrcrayfish.backpacked.network.message.MessageBackpackCosmetics;
import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.client.Ui;
import dev.convergence.nexus.client.page.PageBuilder;
import dev.convergence.nexus.module.BackpackedModule;
import dev.convergence.nexus.net.Net;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Left pane for the open backpack: name, augment bays, augment options and customization. The state is read from the backpack in
 * its equip slot, which the menu keeps in sync. The option popups are Backpacked's own, so every augment keeps its settings.
 */
final class PackPane implements PackUi.Pane, PopupMenuHandler {
    private static final int COLS = 4, CELL = 21;

    private final Minecraft mc = Minecraft.getInstance();
    private final PopupMenuController popups = new PopupMenuController();
    private final NexusMenu menu;
    private EditBox name;
    private int index = -1, x, y, w, h, picking = -1, scroll;
    private String shown = "";
    private boolean looks;
    private List<ClientBackpack> lookList = List.of();

    PackPane(NexusMenu menu) { this.menu = menu; }

    @Override public PopupMenuController getPopupMenuController() { return popups; }
    @Override public ContainerEventHandler popup() { return popups.isOpened() ? popups : null; }
    @Override public void drawPopup(GuiGraphics g, int mx, int my, float partial) { popups.render(g, mx, my, partial); }

    private static Component t(String k, Object... a) { return Component.translatable(k, a); }

    private String group() { return NexusMenu.G_PACK + index; }

    private ItemStack stack() {
        List<Slot> l = menu.slotsOf(NexusMenu.G_PACK_EQUIP);
        return index >= 0 && index < l.size() ? l.get(index).getItem() : ItemStack.EMPTY;
    }

    private void send(String kind, CompoundTag d) { PacketDistributor.sendToServer(new Net.Data(menu.containerId, kind, group(), d)); }

    private CompoundTag at(int pos) { CompoundTag d = new CompoundTag(); d.putInt("pos", pos); return d; }

    private BackpackedModule.BayController bays(ItemStack s) {
        List<Slot> pack = menu.slotsOf(group());
        List<Container> pay = pack.isEmpty() ? List.of(menu.player.getInventory()) : List.of(menu.player.getInventory(), pack.get(0).container);
        return new BackpackedModule.BayController(s, pay);
    }

    @Override
    public void place(int index, int x, int y, int w, int h) {
        this.x = x; this.y = y; this.w = w; this.h = h;
        if (index != this.index) { commit(); picking = -1; looks = false; scroll = 0; name = null; }
        this.index = index;
        String old = name == null ? null : name.getValue();
        boolean focus = name != null && name.isFocused();
        shown = custom();
        name = new EditBox(mc.font, x + 8, y + 8, w - 16, 14, t("nexus.pack.name"));
        name.setMaxLength(50);
        name.setHint(t("nexus.pack.name").copy().withStyle(ChatFormatting.DARK_GRAY));
        name.setValue(old == null || !focus ? shown : old);
        name.moveCursorToStart(false);
        name.setFocused(focus);
    }

    private String custom() { Component c = stack().get(DataComponents.CUSTOM_NAME); return c == null ? "" : c.getString(); }

    /** Sends the typed name, if it changed. */
    @Override
    public void commit() {
        if (name == null || index < 0) return;
        name.setFocused(false);
        if (stack().isEmpty() || name.getValue().trim().equals(custom())) return;
        CompoundTag d = new CompoundTag();
        d.putString("name", shown = name.getValue().trim());
        send("pack_name", d);
    }

    // ---- drawing ----

    private int top() { return y + 38; }
    private int buttons() { return y + h - 40; }
    private int rowH(int n) { return Math.clamp((buttons() - top()) / Math.max(1, n), 19, 24); }
    private int gridRows() { return Math.max(1, (y + h - 8 - top()) / CELL); }

    private List<AugmentType<?>> choices() {
        List<AugmentType<?>> l = new ArrayList<>();
        AugmentType.stream().sorted().forEach(a -> {
            if (!Config.getDisabledAugments().contains(a.id())) l.add(a);
        });
        return l;
    }

    @Override
    public void draw(GuiGraphics g, int mx, int my, float partial, PageBuilder.Tip tip) {
        ItemStack s = stack();
        if (s.isEmpty()) return;
        if (!name.isFocused() && !custom().equals(shown)) { shown = custom(); name.setValue(shown); }
        name.render(g, mx, my, partial);
        Augments all = Augments.get(s);
        if (picking >= 0) { drawPicker(g, mx, my, all, tip); return; }
        if (looks) { drawLooks(g, mx, my, partial, s, tip); return; }
        Ui.label(g, t("nexus.pack.augments"), x + 8, y + 27, w - 16, Ui.dim());
        var bays = bays(s);
        int n = BackpackedModule.bayCount(s), rh = rowH(n);
        for (int i = 0; i < n; i++) {
            int ry = top() + i * rh;
            boolean open = bays.isSlotUnlocked(i), hover = Ui.in(mx, my, x + 7, ry, 18, 18);
            Ui.sprite(g, open ? "slot" : "slot_closed", x + 7, ry, 18, 18);
            dev.convergence.nexus.client.Chains.track("bay" + index + "." + i, !open, x + 8, ry + 1);
            if (!open) {
                boolean can = bays.canAffordNextSlot(menu.player, 1);
                dev.convergence.nexus.client.Chains.draw(g, x + 8, ry + 1, 1f);
                if (hover) g.fill(x + 8, ry + 1, x + 24, ry + 17, can ? 0x30FFFFFF : 0x18FFFFFF);
                Ui.label(g, t("nexus.pack.bay_locked"), x + 28, ry + 5, w - 36, Ui.dim());
                if (hover) tip.lines = List.of(t("nexus.pack.bay"),
                        t(bays.getCostModel().getPaymentType() == PaymentType.EXPERIENCE ? "nexus.pack.cost.levels" : "nexus.pack.cost.items", bays.getNextUnlockCost(1))
                                .copy().withStyle(can ? ChatFormatting.GREEN : ChatFormatting.RED));
                continue;
            }
            Augments.Position pos = Augments.Position.values()[i];
            AugmentType<?> type = all.getAugment(pos).type();
            boolean on = all.getState(pos);
            if (hover) g.fill(x + 8, ry + 1, x + 24, ry + 17, 0x40FFFFFF);
            g.blitSprite(type.sprite(), x + 10, ry + 3, 12, 12);
            Ui.label(g, type.isEmpty() ? t("nexus.pack.bay_empty") : type.name(), x + 28, ry + 5, w - 28 - 21, on && !type.isEmpty() ? Ui.text() : Ui.dim());
            if (hover) {
                tip.lines = describe(type);
                tip.lines.add(t("nexus.pack.pick").copy().withStyle(ChatFormatting.DARK_GRAY));
            }
            if (type.isEmpty()) continue;
            int bx = x + w - 18;
            boolean ht = Ui.in(mx, my, bx, ry, 11, 9), hs = Ui.in(mx, my, bx, ry + 9, 11, 10);
            g.fill(bx + 2, ry + 1, bx + 9, ry + 8, 0xFF08080A);
            g.fill(bx + 3, ry + 2, bx + 8, ry + 7, ht ? 0xFFFFFFFF : on ? 0xFF7FC27A : 0xFF8A4A42);
            if (ht) tip.lines = List.of(t(on ? "nexus.pack.turn_off" : "nexus.pack.turn_on"));
            if (AugmentSettingsFactories.hasFactory(type)) {
                g.pose().pushPose();
                g.pose().translate(bx, ry + 8.5f, 0);
                g.pose().scale(0.7f, 0.7f, 1f);
                Ui.icon(g, "settings", 0, 0, hs ? Ui.accent() : Ui.icon());
                g.pose().popPose();
                if (hs) tip.lines = List.of(t("nexus.pack.options"));
            }
        }
        if (canCustomize()) button(g, mx, my, buttons() + 2, "nexus.pack.customize", tip, null);
        button(g, mx, my, buttons() + 18, "nexus.pack.original", tip, "nexus.pack.original.hint");
    }

    private void button(GuiGraphics g, int mx, int my, int by, String key, PageBuilder.Tip tip, String hint) {
        boolean hover = Ui.in(mx, my, x + 7, by, w - 14, 15);
        Ui.button(g, x + 7, by, w - 14, 15, false, hover);
        Component c = t(key);
        int tw = Math.min(mc.font.width(c), w - 20);
        Ui.label(g, c, x + (w - tw) / 2, by + 4, w - 20, hover ? Ui.accent() : Ui.text());
        if (hover && hint != null) tip.lines = List.of(t(hint));
    }

    private void back(GuiGraphics g, int mx, int my, String key) {
        boolean back = Ui.in(mx, my, x + 6, y + 24, w - 12, 13);
        g.pose().pushPose();
        g.pose().translate(x + 7, y + 25, 0);
        g.pose().scale(0.7f, 0.7f, 1f);
        Ui.icon(g, "back", 0, 0, back ? Ui.accent() : Ui.icon());
        g.pose().popPose();
        Ui.label(g, t(key), x + 21, y + 27, w - 28, back ? Ui.accent() : Ui.dim());
    }

    // ---- looks ----

    private static boolean canCustomize() { return !Config.BACKPACK.cosmetics.disableCustomisation.get(); }

    private static CosmeticProperties properties(ItemStack s) {
        return s.getOrDefault(ModDataComponents.COSMETIC_PROPERTIES.get(), CosmeticProperties.DEFAULT);
    }

    private void openLooks() {
        looks = true;
        scroll = 0;
        lookList = new ArrayList<>(ClientRegistry.instance().getBackpacks());
        lookList.removeIf(b -> BackpackHelper.isCosmeticDisabled(b.getId()));
        lookList.sort(java.util.Comparator.comparing((ClientBackpack b) -> !b.isUnlocked(menu.player)).thenComparing(b -> t(b.getTranslationKey()).getString()));
        send("pack_looks", new CompoundTag());
    }

    private int lookRows() { return Math.max(1, (y + h - 34 - top()) / CELL); }

    private void drawLooks(GuiGraphics g, int mx, int my, float partial, ItemStack s, PageBuilder.Tip tip) {
        back(g, mx, my, "nexus.pack.looks");
        CosmeticProperties now = properties(s);
        var chosen = now.cosmetic().orElse(BackpackManager.getDefaultOrFallbackCosmetic());
        for (int i = scroll * COLS; i < Math.min(lookList.size(), (scroll + lookRows()) * COLS); i++) {
            int n = i - scroll * COLS, sx = x + 8 + n % COLS * CELL, sy = top() + n / COLS * CELL;
            ClientBackpack b = lookList.get(i);
            boolean open = b.isUnlocked(menu.player), on = b.getId().equals(chosen), hover = Ui.in(mx, my, sx, sy, 20, 20);
            Ui.button(g, sx, sy, 20, 20, on, hover && open);
            CustomiseBackpackScreen.drawBackpackInGui(mc, g, b, sx + 10, sy + 10, partial, menu.player.tickCount);
            g.pose().pushPose();
            g.pose().translate(0, 0, 350);
            CompoundTag p = menu.looks.getCompound(b.getId().toString());
            if (!open) {
                g.fill(sx + 2, sy + 2, sx + 18, sy + 18, 0x70101010);
                g.pose().pushPose();
                g.pose().translate(sx + 10, sy + 1, 0);
                g.pose().scale(0.5f, 0.5f, 1f);
                Ui.icon(g, "lock", 0, 0, Ui.icon());
                g.pose().popPose();
                if (p.getDouble("done") > 0) Ui.bar(g, sx + 2, sy + 15, 16, 3, (float) p.getDouble("done"), 0xFF7FC27A);
            }
            g.pose().popPose();
            if (!hover) continue;
            List<Component> l = new ArrayList<>();
            l.add(t(b.getTranslationKey()).copy().withStyle(ChatFormatting.GOLD));
            if (!open) {
                l.add(t(b.getTranslationKey() + ".unlock").copy().withStyle(ChatFormatting.GRAY));
                Component done = p.contains("text") ? Component.Serializer.fromJson(p.getString("text"), menu.player.registryAccess()) : null;
                if (done != null) l.add(done.copy().withStyle(ChatFormatting.DARK_GRAY));
            } else if (index > 0) l.add(t("backpacked.gui.cosmetic_warning").copy().withStyle(ChatFormatting.DARK_GRAY));
            tip.lines = l;
        }
        int over = lookOver();
        if (over > 0) {
            int hh = lookRows() * CELL, len = Math.max(10, hh * lookRows() / (lookRows() + over));
            Ui.sprite(g, "thumb", x + w - 9, top() + (hh - len) * scroll / over, 4, len);
        }
        lookSwitch(g, mx, my, y + h - 31, "backpacked.button.show_particles", now.showEffects());
        lookSwitch(g, mx, my, y + h - 19, "backpacked.button.hide_with_elytra", !now.showWithElytra());
    }

    private int lookOver() { return Math.max(0, (lookList.size() + COLS - 1) / COLS - lookRows()); }

    private void lookSwitch(GuiGraphics g, int mx, int my, int sy, String key, boolean on) {
        boolean hover = Ui.in(mx, my, x + 7, sy, w - 14, 11);
        g.fill(x + 8, sy + 1, x + 15, sy + 8, 0xFF08080A);
        g.fill(x + 9, sy + 2, x + 14, sy + 7, hover ? 0xFFFFFFFF : on ? 0xFF7FC27A : 0xFF8A4A42);
        Ui.label(g, t(key), x + 19, sy + 1, w - 27, hover ? Ui.accent() : Ui.text());
    }

    private boolean clickLooks(double mx, double my, ItemStack s) {
        if (Ui.in(mx, my, x + 6, y + 24, w - 12, 13)) { looks = false; scroll = 0; Ui.click(); return true; }
        CosmeticProperties now = properties(s), next = now;
        if (Ui.in(mx, my, x + 7, y + h - 31, w - 14, 11)) next = now.setShowEffects(!now.showEffects());
        else if (Ui.in(mx, my, x + 7, y + h - 19, w - 14, 11)) next = now.setShowWithElytra(!now.showWithElytra());
        else for (int i = scroll * COLS; i < Math.min(lookList.size(), (scroll + lookRows()) * COLS); i++) {
            int n = i - scroll * COLS;
            if (Ui.in(mx, my, x + 8 + n % COLS * CELL, top() + n / COLS * CELL, 20, 20) && lookList.get(i).isUnlocked(menu.player)) next = now.setCosmetic(lookList.get(i).getId());
        }
        if (next.equals(now)) return false;
        Ui.click();
        // Backpacked's own message: its handler checks the backpack and that the look is unlocked
        Network.getPlay().sendToServer(new MessageBackpackCosmetics(index, next));
        return true;
    }

    private void drawPicker(GuiGraphics g, int mx, int my, Augments all, PageBuilder.Tip tip) {
        back(g, mx, my, "nexus.pack.choose");
        List<AugmentType<?>> l = choices();
        for (int i = scroll * COLS; i < Math.min(l.size(), (scroll + gridRows()) * COLS); i++) {
            int n = i - scroll * COLS, sx = x + 10 + n % COLS * CELL, sy = top() + n / COLS * CELL;
            AugmentType<?> a = l.get(i);
            boolean used = !a.isEmpty() && BackpackedModule.uses(all, a);
            Ui.sprite(g, used ? "slot_closed" : "slot", sx, sy, 18, 18);
            g.blitSprite(a.sprite(), sx + 3, sy + 3, 12, 12);
            if (used) g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x90101010);
            if (!Ui.in(mx, my, sx, sy, 18, 18)) continue;
            if (!used) g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x40FFFFFF);
            tip.lines = describe(a);
        }
    }

    private static List<Component> describe(AugmentType<?> a) {
        List<Component> l = new ArrayList<>();
        l.add(a.name().copy().withStyle(ChatFormatting.GOLD));
        if (a.isEmpty()) return l;
        AugmentType<?> needs = a.requires().get();
        if (needs != null) l.add(t("backpacked.gui.requires_augment", needs.name()).copy().withStyle(ChatFormatting.LIGHT_PURPLE));
        for (String line : a.description().getString().split("\n")) l.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
        return l;
    }

    // ---- input ----

    @Override
    public boolean click(double mx, double my, int button) {
        ItemStack s = stack();
        if (s.isEmpty() || name == null) return false;
        if (name.isMouseOver(mx, my)) {
            name.setFocused(true);
            name.mouseClicked(mx, my, button);
            return true;
        }
        if (name.isFocused()) commit();
        if (button != 0) return false;
        if (picking >= 0) return clickPicker(mx, my, Augments.get(s));
        if (looks) return clickLooks(mx, my, s);
        var bays = bays(s);
        int n = BackpackedModule.bayCount(s), rh = rowH(n);
        for (int i = 0; i < n; i++) {
            int ry = top() + i * rh, bx = x + w - 18;
            boolean open = bays.isSlotUnlocked(i);
            if (Ui.in(mx, my, x + 7, ry, 18, 18)) {
                if (open) { picking = i; scroll = 0; }
                else if (bays.canAffordNextSlot(menu.player, 1)) send("pack_bay", at(i));
                else return true;
                Ui.click();
                return true;
            }
            if (!open) continue;
            Augments.Position pos = Augments.Position.values()[i];
            Augment<?> a = Augments.get(s).getAugment(pos);
            if (a.type().isEmpty()) continue;
            if (Ui.in(mx, my, bx, ry, 11, 9)) {
                CompoundTag d = at(i);
                d.putBoolean("on", !Augments.get(s).getState(pos));
                send("pack_state", d);
                Ui.click();
                return true;
            }
            if (Ui.in(mx, my, bx, ry + 9, 11, 10) && AugmentSettingsFactories.hasFactory(a.type())) {
                Ui.click();
                options(i, a, new ScreenRectangle(bx, ry + 9, 11, 10));
                return true;
            }
        }
        if (canCustomize() && Ui.in(mx, my, x + 7, buttons() + 2, w - 14, 15)) {
            Ui.click();
            openLooks();
            return true;
        }
        if (Ui.in(mx, my, x + 7, buttons() + 18, w - 14, 15)) { Ui.click(); PackUi.openOriginal(index); return true; }
        return false;
    }

    private void options(int i, Augment<?> first, ScreenRectangle at) {
        var factory = AugmentSettingsFactories.getFactory(first);
        if (factory == null) return;
        // the popup keeps its own copy: the server's answer may arrive after the next click
        Augment<?>[] now = {first};
        AugmentHolder<Augment<?>> holder = new AugmentHolder<>(() -> now[0], a -> {
            now[0] = a;
            Augment.CODEC.encodeStart(menu.player.registryAccess().createSerializationContext(NbtOps.INSTANCE), a).result().ifPresent(tag -> {
                CompoundTag d = at(i);
                d.put("augment", tag);
                send("pack_options", d);
                if (a instanceof RecallAugment) send("pack_shelf", at(i));
            });
        }, Augments.Position.values()[i], index);
        factory.apply(this, holder).show(at);
        if (first instanceof RecallAugment) send("pack_shelf", at(i));
    }

    private boolean clickPicker(double mx, double my, Augments all) {
        if (Ui.in(mx, my, x + 6, y + 24, w - 12, 13)) { picking = -1; Ui.click(); return true; }
        List<AugmentType<?>> l = choices();
        for (int i = scroll * COLS; i < Math.min(l.size(), (scroll + gridRows()) * COLS); i++) {
            int n = i - scroll * COLS;
            if (!Ui.in(mx, my, x + 10 + n % COLS * CELL, top() + n / COLS * CELL, 18, 18)) continue;
            AugmentType<?> a = l.get(i);
            if (!a.isEmpty() && BackpackedModule.uses(all, a)) return true;
            CompoundTag d = at(picking);
            d.putString("type", a.id().toString());
            send("pack_augment", d);
            picking = -1;
            Ui.click();
            return true;
        }
        return false;
    }

    @Override
    public boolean pullable(double mx, double my) {
        int over = looks ? lookOver() : picking >= 0 ? (choices().size() + COLS - 1) / COLS - gridRows() : 0;
        return over > 0 && Ui.in(mx, my, x + 6, top(), w - 12, (looks ? lookRows() : gridRows()) * CELL);
    }

    /** The bar beside the looks, or null. */
    @Override
    public dev.convergence.nexus.client.Bar bar() {
        int over = looks ? lookOver() : 0, hh = lookRows() * CELL;
        return over <= 0 ? null : new dev.convergence.nexus.client.Bar(x + w - 9, top(), hh, Math.max(10, hh * lookRows() / (lookRows() + over)), (double) scroll / over, f -> scroll = (int) Math.round(f * over));
    }

    @Override
    public void scroll(double dy) {
        if (looks) scroll = Math.clamp(scroll - (long) Math.signum(dy), 0, lookOver());
        else if (picking >= 0) scroll = Math.clamp(scroll - (long) Math.signum(dy), 0, Math.max(0, (choices().size() + COLS - 1) / COLS - gridRows()));
    }

    @Override
    public boolean key(int key, int scan, int mods) {
        if (name == null || !name.isFocused()) {
            if (key != 256 || picking < 0 && !looks) return false;
            picking = -1;
            looks = false;
            scroll = 0;
            return true;
        }
        if (key == 257 || key == 335 || key == 256) commit(); else name.keyPressed(key, scan, mods);
        return true;
    }

    @Override public boolean type(char c, int mods) { return name != null && name.isFocused() && name.charTyped(c, mods); }
}
