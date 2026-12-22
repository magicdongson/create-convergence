package dev.convergence.alloygear;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Molten metals and cast tool heads for Create Weaponry casting, from alloygear_casting.json. Recipes are in the Convergence data mod. */
final class Casting {
    static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, AlloyGear.MODID);
    static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, AlloyGear.MODID);
    /** metal id -> fluid type, with the tint the client uses */
    static final Map<String, DeferredHolder<FluidType, FluidType>> FLUID_TYPES = new LinkedHashMap<>();
    static final Map<String, Integer> TINT = new LinkedHashMap<>();
    static final List<DeferredHolder<Item, Item>> HEADS = new ArrayList<>();
    private static final String[] TOOLS = {"sword", "pickaxe", "axe", "shovel", "hoe"};

    static void register(IEventBus bus, JsonObject spec, JsonObject colours) {
        for (JsonElement el : spec.getAsJsonArray("metals")) {
            JsonObject m = el.getAsJsonObject();
            String id = m.get("id").getAsString();
            if (m.has("melt") && !m.has("wt_fluid")) fluid(id, colours.has(id) ? colours.getAsJsonArray(id) : null);
            if (m.get("heads").isJsonPrimitive() && m.get("heads").getAsString().equals("own")) {
                List<String> tools = new ArrayList<>();
                if (m.has("only")) m.getAsJsonArray("only").forEach(t -> tools.add(t.getAsString()));
                else tools.addAll(List.of(TOOLS));
                for (String t : tools) HEADS.add(AlloyGear.ITEMS.register(id + "_" + t + "_head", () -> new Item(new Item.Properties())));
            }
        }
        TYPES.register(bus);
        FLUIDS.register(bus);
    }

    private static void fluid(String id, com.google.gson.JsonArray rgb) {
        String name = "molten_" + id;
        int tint = rgb == null ? 0xFFB0B0B0 : 0xFF000000 | rgb.get(0).getAsInt() << 16 | rgb.get(1).getAsInt() << 8 | rgb.get(2).getAsInt();
        TINT.put(id, tint);
        DeferredHolder<FluidType, FluidType> type = TYPES.register(name, () -> new FluidType(FluidType.Properties.create()
                .descriptionId("fluid_type." + AlloyGear.MODID + "." + name).temperature(1300).lightLevel(12).density(3000).viscosity(6000)
                .canSwim(false).canDrown(false).canExtinguish(false).canConvertToSource(false).supportsBoating(false)));
        FLUID_TYPES.put(id, type);
        @SuppressWarnings("unchecked")
        DeferredHolder<Fluid, BaseFlowingFluid>[] src = new DeferredHolder[2];
        BaseFlowingFluid.Properties props = new BaseFlowingFluid.Properties(type, () -> src[0].get(), () -> src[1].get());
        src[0] = FLUIDS.register(name, () -> new BaseFlowingFluid.Source(props));
        src[1] = FLUIDS.register("flowing_" + name, () -> new BaseFlowingFluid.Flowing(props));
    }

    static ResourceLocation still() { return ResourceLocation.fromNamespaceAndPath(AlloyGear.MODID, "block/molten_metal_still"); }
    static ResourceLocation flow() { return ResourceLocation.fromNamespaceAndPath(AlloyGear.MODID, "block/molten_metal_flow"); }

    private Casting() {}
}
