package dev.convergence.zebras;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.registry.BhContent;
import icy.betterhorses.net.registry.BhRegistries;
import icy.betterhorses.net.registry.BreedType;
import icy.betterhorses.net.registry.StabilizerBody;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The zebra of Naturalist as a breed of Icy's Better Horses. The breed and the animal carry Better Horses' own namespaces, because its breed files,
 * its names and the preview in its handbook only look there.
 */
@Mod(Zebras.ID)
public final class Zebras {
    public static final String ID = "zebras", BH = "icys-better-horses";
    /** Patterns of stripes drawn for each coat; art.py has the same number. */
    static final int VARIANTS = 24;
    static final Logger LOG = LoggerFactory.getLogger(ID);

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, BH);
    private static final DeferredRegister<BreedType> BREEDS = DeferredRegister.create(BhRegistries.BREED_TYPES, "icys_better_horses");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ID);

    // the size of the Przewalski's horse, whose shape it has
    public static final DeferredHolder<EntityType<?>, EntityType<ZebraHorse>> ZEBRA = TYPES.register("zebra_horse", () -> EntityType.Builder.<ZebraHorse>of(ZebraHorse::new, MobCategory.CREATURE)
            .sized(1.3964844f, 1.5f).eyeHeight(1.425f).passengerAttachments(1.35f).clientTrackingRange(10).build(BH + ":zebra_horse"));
    public static final DeferredHolder<BreedType, BreedType> BREED = BREEDS.register("zebra", () -> BreedType.builder(BhContent.WILD.getKey()).small()
            .coats(ID, "zebra", List.of("plains", "mountain", "grevy"), true)
            .entityType(ResourceKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(BH, "zebra_horse")))
            .chestRows(3).stabilizerBody(StabilizerBody.PRZEWALSKI).build());
    public static final DeferredHolder<Item, DeferredSpawnEggItem> EGG = ITEMS.register("zebra_horse_spawn_egg", () -> new DeferredSpawnEggItem(ZEBRA, 0xffffff, 0xffffff, new Item.Properties()));

    /** How often an attacker misses a zebra it knows as a friend's, from bond 40 on. */
    static final float MISS = 0.2f;

    public Zebras(IEventBus bus) {
        TYPES.register(bus); BREEDS.register(bus); ITEMS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(ZEBRA.get(), ZebraHorse.attributes().build()));
        bus.addListener(Zebras::tabs);
        NeoForge.EVENT_BUS.addListener(Zebras::stripes);
        Convert.register(NeoForge.EVENT_BUS);
    }

    /** Naturalist's egg still works, but two eggs for one animal would only confuse. */
    private static void tabs(BuildCreativeModeTabContentsEvent e) {
        var old = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("naturalist:zebra_spawn_egg"));
        old.ifPresent(i -> e.remove(new ItemStack(i), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS));
        if (e.getTabKey().location().getPath().equals("spawn_eggs")) e.accept(EGG.get());
    }

    static SoundEvent voice(String what, SoundEvent otherwise) {
        return BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse("naturalist:entity.zebra." + what)).orElse(otherwise);
    }

    /** The stripes swim before the eyes: a bite or a blow sometimes misses the zebra and its rider. */
    private static void stripes(LivingIncomingDamageEvent e) {
        LivingEntity hit = e.getEntity();
        if (hit.level().isClientSide) return;
        ZebraHorse z = hit instanceof ZebraHorse a ? a : hit.getVehicle() instanceof ZebraHorse b ? b : null;
        if (z == null || !(e.getSource().getDirectEntity() instanceof LivingEntity by) || by != e.getSource().getEntity() || by == z.getControllingPassenger()) return;
        if (((IHorseData) (Object) z).bh_getBond() >= 40 && z.getRandom().nextFloat() < MISS) e.setCanceled(true);
    }
}
