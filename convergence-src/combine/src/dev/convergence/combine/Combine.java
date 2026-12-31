package dev.convergence.combine;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

@Mod(Combine.ID)
public final class Combine {
    public static final String ID = "combine";
    static final Logger LOG = LoggerFactory.getLogger(ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    /** What an accessory was made of. It goes on doing what these did. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> PARTS = COMPONENTS.register("parts",
            () -> DataComponentType.<ItemContainerContents>builder().persistent(ItemContainerContents.CODEC).networkSynchronized(ItemContainerContents.STREAM_CODEC).cacheEncoding().build());
    /** Drops of blood in a Bloodrite, or the heat of a gun. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CHARGE = COMPONENTS.register("charge",
            () -> DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static final DeferredHolder<EntityType<?>, EntityType<Strike>> STRIKE = ENTITIES.register("strike", () -> EntityType.Builder.<Strike>of(Strike::new, MobCategory.MISC)
            .sized(0.5F, 0.5F).noSave().noSummon().fireImmune().clientTrackingRange(8).updateInterval(1).build("combine:strike"));
    public static final DeferredHolder<EntityType<?>, EntityType<Field>> FIELD = ENTITIES.register("field", () -> EntityType.Builder.<Field>of(Field::new, MobCategory.MISC)
            .sized(0.5F, 0.5F).noSave().noSummon().fireImmune().clientTrackingRange(8).updateInterval(1).build("combine:field"));

    public static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, id("strike"));

    public static final Map<String, DeferredItem<? extends Item>> WEAPONS = new LinkedHashMap<>(), CURIOS = new LinkedHashMap<>();

    static {
        for (var w : Fusions.WEAPONS.values()) WEAPONS.put(w.id(), ITEMS.register(w.id(), () -> switch (w.kind()) {
            case "bow" -> new FusedBow(w);
            case "gun" -> new FusedGun(w);
            default -> new FusedWeapon(w);
        }));
        for (var c : Fusions.CURIOS.values()) CURIOS.put(c.id(), ITEMS.register(c.id(), () -> new FusedCurio(c)));
        TABS.register("combine", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.combine")).icon(() -> WEAPONS.get("confluence").get().getDefaultInstance())
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build());
    }

    public Combine(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        COMPONENTS.register(bus);
        TABS.register(bus);
        Sounds.register(bus);
        bus.addListener(Net::register);
        // vanilla gives every sword wear, and would then "repair" two of them into one
        bus.addListener((net.neoforged.neoforge.event.ModifyDefaultComponentsEvent e) -> {
            for (var w : Fusions.WEAPONS.values()) if (w.durability() == 0) e.modify(WEAPONS.get(w.id()).get(), b -> b.remove(net.minecraft.core.component.DataComponents.MAX_DAMAGE).remove(net.minecraft.core.component.DataComponents.DAMAGE));
        });
        bus.addListener(CurioPowers::setup);
        var game = NeoForge.EVENT_BUS;
        game.addListener(Later::tick);
        game.addListener(Mods::anvil);
        game.addListener(Mods::grindstone);
        game.addListener(Later::stopped);
        game.addListener(EventPriority.LOWEST, Hits::attack);
        game.addListener(EventPriority.LOWEST, Hits::dealt);
        game.addListener(EventPriority.LOWEST, Hits::killed);
        game.addListener(Hits::guard);
        game.addListener(Hits::fall);
        game.addListener(Hits::attributes);
        game.addListener(Hits::left);
        CurioPowers.register(game);
    }

    static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ID, path); }
}
