package dev.convergence.nexustest;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.level.storage.ServerLevelData;

/** Puts every armor piece, every set and every trim on a player and takes it off again: all attributes, effects and abilities have to be as
 *  before. Has no client class, so a dedicated server can run it too. The caller's thread is the server's; the player is ticked here. */
final class ArmorAudit {
    static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    static final ResourceLocation MANA = ResourceLocation.parse("irons_spellbooks:max_mana");
    private static final String[] WARMTH = {"legendarysurvivaloverhaul:heat_resistance", "legendarysurvivaloverhaul:cold_resistance", "legendarysurvivaloverhaul:thermal_resistance"};

    final ServerPlayer p;
    final Consumer<String> out;
    final List<String> stuck = new ArrayList<>();

    ArmorAudit(ServerPlayer p, Consumer<String> out) { this.p = p; this.out = out; }

    static Map<EquipmentSlot, List<Item>> armor() {
        Map<EquipmentSlot, List<Item>> all = new LinkedHashMap<>();
        for (EquipmentSlot s : SLOTS) all.put(s, new ArrayList<>());
        for (Item i : BuiltInRegistries.ITEM) {
            Equipable e = Equipable.get(new ItemStack(i));
            if (e != null && all.containsKey(e.getEquipmentSlot())) all.get(e.getEquipmentSlot()).add(i);
        }
        return all;
    }

    static ResourceLocation id(Item i) { return BuiltInRegistries.ITEM.getKey(i); }

    void ticks(int n) {
        ServerLevelData time = (ServerLevelData) p.serverLevel().getLevelData();
        for (int i = 0; i < n; i++) {
            time.setGameTime(time.getGameTime() + 1); // bonuses that are only looked at every few ticks go by this clock
            p.setHealth(p.getMaxHealth());
            p.tickCount++;
            p.tick();
            p.doTick();
        }
    }

    Map<String, String> state() {
        Map<String, String> m = new TreeMap<>();
        BuiltInRegistries.ATTRIBUTE.holders().forEach(h -> {
            var a = p.getAttribute(h);
            if (a == null) return;
            List<String> mods = a.getModifiers().stream().map(x -> x.id() + "=" + Math.round(x.amount() * 1e4) / 1e4).sorted().toList();
            m.put(h.getRegisteredName(), Math.round(a.getValue() * 1e4) / 1e4 + " " + mods);
        });
        p.getActiveEffects().forEach(e -> m.put("effect " + e.getEffect().getRegisteredName(), "level " + e.getAmplifier()));
        m.put("may fly", "" + p.mayFly());
        m.put("mana above the maximum", "" + (MagicData.getPlayerMagicData(p).getMana() > p.getAttributeValue(BuiltInRegistries.ATTRIBUTE.getHolder(MANA).orElseThrow()) + 0.01));
        return m;
    }

    static List<String> diff(Map<String, String> a, Map<String, String> b) {
        List<String> l = new ArrayList<>();
        var keys = new java.util.TreeSet<>(a.keySet());
        keys.addAll(b.keySet());
        for (String k : keys) if (!java.util.Objects.equals(a.get(k), b.get(k))) l.add(k + ": " + a.get(k) + " -> " + b.get(k));
        return l;
    }

    void clean() {
        for (EquipmentSlot s : SLOTS) p.setItemSlot(s, ItemStack.EMPTY);
        ticks(12);
        p.removeAllEffects();
        ticks(1);
    }

    /** @return what stayed behind */
    List<String> wear(String name, ItemStack... four) {
        Map<String, String> before = state();
        for (int i = 0; i < 4; i++) p.setItemSlot(SLOTS[i], four[i]);
        ticks(12);
        MagicData.getPlayerMagicData(p).setMana(1e6F); // full pool, as after standing around
        ticks(1);
        double mana = p.getAttributeValue(BuiltInRegistries.ATTRIBUTE.getHolder(MANA).orElseThrow());
        for (int i = 0; i < 4; i++) p.setItemSlot(SLOTS[i], ItemStack.EMPTY);
        ticks(12);
        List<String> left = diff(before, state());
        if (!left.isEmpty()) {
            // an effect that runs out by itself is no bonus that stayed
            ticks(420);
            left = diff(before, state());
        }
        if (!left.isEmpty()) {
            stuck.add(name);
            out.accept("STUCK " + name + " (mana " + mana + ") " + left);
            p.removeAllEffects();
        }
        return left;
    }

    /** Heat, cold and thermal resistance that the item itself brings. */
    static double[] warmth(ItemStack s) {
        double[] n = new double[3];
        s.forEachModifier(Equipable.get(s).getEquipmentSlot(), (a, m) -> { for (int i = 0; i < 3; i++) if (a.getRegisteredName().equals(WARMTH[i])) n[i] += m.amount(); });
        return n;
    }

    void run() {
        clean();
        var all = armor();
        int pieces = 0, sets = 0, trims = 0;
        Map<Object, ItemStack[]> bySet = new LinkedHashMap<>();
        for (int i = 0; i < 4; i++)
            for (Item item : all.get(SLOTS[i])) {
                ItemStack[] four = {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
                four[i] = new ItemStack(item);
                pieces++;
                wear(id(item).toString(), four);
                out.accept("PIECE " + id(item) + " " + SLOTS[i].getName() + " " + (item instanceof ArmorItem a ? a.getDefense() + "/" + a.getToughness() : "-") + " " + Arrays.toString(warmth(new ItemStack(item))));
                if (item instanceof ArmorItem a) bySet.computeIfAbsent(a.getMaterial(), k -> new ItemStack[4])[i] = new ItemStack(item);
            }
        for (ItemStack[] four : bySet.values()) {
            String name = "";
            for (int i = 0; i < 4; i++) if (four[i] == null) four[i] = ItemStack.EMPTY; else name += id(four[i].getItem()) + " ";
            wear("set " + name, four);
            sets++;
        }
        var pattern = p.registryAccess().registryOrThrow(Registries.TRIM_PATTERN).holders().findFirst().orElseThrow();
        for (var material : p.registryAccess().registryOrThrow(Registries.TRIM_MATERIAL).holders().toList()) {
            ItemStack[] four = new ItemStack[4];
            for (int i = 0; i < 4; i++) {
                four[i] = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("minecraft:iron_" + new String[] {"helmet", "chestplate", "leggings", "boots"}[i])));
                four[i].set(net.minecraft.core.component.DataComponents.TRIM, new ArmorTrim(material, pattern));
            }
            wear("trim " + material.key().location(), four);
            trims++;
        }
        out.accept("DONE " + pieces + " pieces, " + sets + " sets, " + trims + " trims, stuck " + stuck.size());
    }
}
