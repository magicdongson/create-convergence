package dev.convergence.combine;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.convergence.combine.Fusions.Move;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Modifiers in the combined guns: those of Iron's Artifice and attachments of Create: Gunsmithing, kept where Iron's Artifice keeps its own.
 *  What each does in our guns is in gun_modifiers.json. One of each group works in a gun, and the sum is capped, so that no gun reaches the next one. */
public final class Mods {
    /** What a gun is like, whatever is fitted. */
    public record Gun(int slots, Move kick) {}
    public record Fit(ResourceLocation id, String group, Set<String> guns, Move data) {}

    public static final Map<String, Gun> GUNS = new LinkedHashMap<>();
    public static final Map<ResourceLocation, Fit> ALL = new LinkedHashMap<>();
    /** The menu and most modifiers are Iron's Artifice's. */
    public static final boolean MENU = ModList.get().isLoaded("irons_artifice");
    private static final double RATE, POWER, HEAT, COOL;
    /** So long the accelerator takes to reach its full speed. */
    private static final int SPIN = 100;

    static {
        try (var in = new InputStreamReader(Objects.requireNonNull(Mods.class.getResourceAsStream("/gun_modifiers.json")), StandardCharsets.UTF_8)) {
            JsonObject all = JsonParser.parseReader(in).getAsJsonObject(), caps = all.getAsJsonObject("caps");
            RATE = caps.get("rate").getAsDouble(); POWER = caps.get("power").getAsDouble(); HEAT = caps.get("heat").getAsDouble(); COOL = caps.get("cool").getAsDouble();
            for (var e : all.getAsJsonObject("guns").entrySet()) {
                JsonObject o = e.getValue().getAsJsonObject();
                GUNS.put(e.getKey(), new Gun(o.get("slots").getAsInt(), new Move("kick", o.getAsJsonObject("kick"))));
            }
            for (JsonElement e : all.getAsJsonArray("modifiers")) {
                JsonObject o = e.getAsJsonObject();
                Set<String> guns = new HashSet<>();
                o.getAsJsonArray("guns").forEach(g -> guns.add(g.getAsString()));
                ResourceLocation id = ResourceLocation.parse(o.get("id").getAsString());
                ALL.put(id, new Fit(id, o.get("group").getAsString(), Set.copyOf(guns), new Move("modifier", o)));
            }
        } catch (IOException x) { throw new UncheckedIOException(x); }
    }

    public static int slots(ItemStack gun) { return gun.getItem() instanceof FusedGun g ? GUNS.get(g.spec().id()).slots() : 0; }

    /** What this item does in this gun, or null when it does not fit. */
    public static Fit fit(FusedGun gun, ItemStack modifier) {
        Fit f = modifier.isEmpty() ? null : ALL.get(BuiltInRegistries.ITEM.getKey(modifier.getItem()));
        return f != null && f.guns().contains(gun.spec().id()) ? f : null;
    }
    /** Whether this may go into that slot: it fits the gun, and no other slot holds one of the same group. */
    public static boolean mayPlace(ItemStack gun, Container in, int slot, ItemStack modifier) {
        if (!(gun.getItem() instanceof FusedGun g) || slot < 0 || slot >= slots(gun)) return false;
        Fit f = fit(g, modifier);
        if (f == null) return false;
        for (int i = 0; i < in.getContainerSize(); i++) {
            Fit o = i == slot ? null : fit(g, in.getItem(i));
            if (o != null && o.group().equals(f.group())) return false;
        }
        return true;
    }
    private static boolean holds(ItemStack s) { return s.getItem() instanceof FusedGun && s.has(DataComponents.CONTAINER) && s.get(DataComponents.CONTAINER).nonEmptyStream().findAny().isPresent(); }
    /** Repairing one gun with another uses the second one up, and what is fitted in it would be gone. Take it out first. */
    static void anvil(net.neoforged.neoforge.event.AnvilUpdateEvent e) { if (holds(e.getRight())) e.setCanceled(true); }
    static void grindstone(net.neoforged.neoforge.event.GrindstoneEvent.OnPlaceItem e) { if (!e.getTopItem().isEmpty() && !e.getBottomItem().isEmpty() && (holds(e.getTopItem()) || holds(e.getBottomItem()))) e.setCanceled(true); }
    static boolean mayMelt(ItemStack s) { return !holds(s); }
    /** What works in this gun, in the order of its slots. Whatever a command put in beyond the rules does nothing. */
    public static List<Fit> fitted(ItemStack gun) {
        ItemContainerContents in = gun.get(DataComponents.CONTAINER);
        if (in == null || !(gun.getItem() instanceof FusedGun g)) return List.of();
        List<Fit> out = new ArrayList<>();
        Set<String> groups = new HashSet<>();
        for (int i = 0; i < Math.min(in.getSlots(), slots(gun)); i++) {
            Fit f = fit(g, in.getStackInSlot(i));
            if (f != null && groups.add(f.group())) out.add(f);
        }
        return out;
    }

    /** A gun with everything fitted. */
    public static final class Stats {
        public final Move base, kick;
        public double damage = 1, rate, spin, heat = 1, cool = 1, recoil = 1, speed = 1, spread = 1, homing, burst, push, well, chainPower, zoom;
        public int pierce, bounce, chain, pellets, burstEvery, pushEvery, wellEvery, chainEvery, tipEvery, freeEvery, special;
        public String tip = "";
        public boolean quiet;
        private Stats(FusedGun g, List<Fit> fitted) {
            base = g.spec().shooting(); kick = GUNS.get(g.spec().id()).kick();
            special = base.count("scatter_every", base.count("rocket_every", base.count("beam_every", 0)));
            double cooler = 0;
            for (Fit f : fitted) {
                Move m = f.data();
                damage += m.num("damage", 0); rate += m.num("rate", 0); spin += m.num("spin", 0); heat += m.num("heat", 0); cooler += m.num("cool", 0);
                recoil += m.num("recoil", 0); speed += m.num("speed", 0); spread += m.num("spread", 0); homing += m.num("homing", 0);
                pierce += m.count("pierce", 0); bounce += m.count("bounce", 0); pellets += m.count("pellets", 0); special = m.count("special", special);
                if (m.data().has("burst")) { burst = m.num("burst", 0); burstEvery = m.count("burst_every", 5); }
                if (m.data().has("push")) { push = m.num("push", 0); pushEvery = m.count("push_every", 4); }
                if (m.data().has("well")) { well = m.num("well", 0); wellEvery = m.count("well_every", 8); }
                if (m.data().has("chain")) { chain = m.count("chain", 0); chainEvery = m.count("chain_every", 5); chainPower = m.num("chain_power", 0.5); }
                if (m.data().has("tip")) { tip = m.text("tip", ""); tipEvery = m.count("tip_every", 5); }
                if (m.data().has("zoom")) zoom = m.num("zoom", 0.4);
                freeEvery = Math.max(freeEvery, m.count("free_every", 0));
                quiet |= m.data().has("quiet");
            }
            rate = Math.min(rate, RATE); spin = Math.min(spin, RATE - rate);
            heat = Math.min(heat, 1 + HEAT); cool = 1 - Math.min(cooler, COOL);
            damage = Math.min(damage, (1 + POWER) / (1 + rate + spin));
            recoil = Math.max(0.2, recoil); spread = Math.max(0.2, spread);
        }
        /** Shots that are over after so many ticks, as a broken number. */
        public double shots(double ticks) {
            if (ticks < 0) return -1;
            double more = spin <= 0 ? 0 : spin * (ticks < SPIN ? ticks * ticks / (2.0 * SPIN) : ticks - SPIN / 2.0);
            return (ticks * (1 + rate) + more) / base.count("every", 5) + 1e-6;
        }
        /** Whether a shot goes off in this tick of holding the trigger. The server and every client get the same answer. */
        public boolean fires(int tick) { return Math.floor(shots(tick)) > Math.floor(shots(tick - 1)); }
        public int most() { return (int) Math.round(base.count("heat", 20) * heat); }
    }
    public static Stats of(ItemStack gun) { return new Stats((FusedGun) gun.getItem(), fitted(gun)); }

    // ------------------------------------------------------------ joining guns
    /** The modifiers of the guns that went in stay: as many as fit are in the new gun, and the rest comes out of it as soon as somebody holds it. */
    static void carry(ItemStack result, List<ItemStack> parents) {
        if (!(result.getItem() instanceof FusedGun g)) return;
        List<ItemStack> loose = new ArrayList<>(), in = new ArrayList<>(), rest = new ArrayList<>();
        for (ItemStack p : parents) {
            loose.addAll(inside(p));
            ItemContainerContents left = p.getItem() instanceof FusedGun ? p.get(Combine.PARTS.get()) : null;
            if (left != null) left.nonEmptyItemsCopy().forEach(loose::add);
        }
        Set<String> groups = new HashSet<>();
        for (ItemStack s : loose) for (int n = s.getCount(); n > 0; n--) {
            Fit f = in.size() < slots(result) ? fit(g, s) : null;
            (f != null && groups.add(f.group()) ? in : rest).add(s.copyWithCount(1));
        }
        if (!in.isEmpty()) result.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(in));
        if (!rest.isEmpty()) result.set(Combine.PARTS.get(), ItemContainerContents.fromItems(rest));
    }
    /** The modifiers in a gun of ours or of Iron's Artifice, or the attachments in one of Create: Gunsmithing. */
    private static List<ItemStack> inside(ItemStack gun) {
        List<ItemStack> out = new ArrayList<>();
        String from = BuiltInRegistries.ITEM.getKey(gun.getItem()).getNamespace();
        if (gun.getItem() instanceof FusedGun || from.equals("irons_artifice")) {
            ItemContainerContents c = gun.get(DataComponents.CONTAINER);
            if (c != null) c.nonEmptyItemsCopy().forEach(out::add);
        } else if (from.equals("cgs")) {
            var type = BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("ntgl", "attachments"));
            var server = ServerLifecycleHooks.getCurrentServer();
            if (type != null && server != null && gun.get(type) instanceof CompoundTag tag)
                for (String k : tag.getAllKeys()) if (tag.contains(k, CompoundTag.TAG_COMPOUND)) {
                    ItemStack s = ItemStack.parseOptional(server.registryAccess(), tag.getCompound(k));
                    if (!s.isEmpty()) out.add(s);
                }
        }
        return out;
    }
    private Mods() {}
}
