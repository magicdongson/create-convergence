package dev.convergence.worldrules;

import icy.betterhorses.net.entity.AndalusianHorse;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registers {@link SummonedSteed}. Loaded only with both Iron's Spells and Better Horses there. */
public final class Steeds {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, "worldrules");
    /** The size of Better Horses' middle breeds. The tag icys-better-horses:horses gives it their gaits and controls. */
    public static final DeferredHolder<EntityType<?>, EntityType<SummonedSteed>> STEED = TYPES.register("summoned_steed", () ->
            EntityType.Builder.<SummonedSteed>of(SummonedSteed::new, MobCategory.MISC).sized(1.3964844f, 1.6f).eyeHeight(1.52f).passengerAttachments(1.44f)
                    .clientTrackingRange(10).build("worldrules:summoned_steed"));

    private Steeds() {}

    static void register(IEventBus bus) {
        TYPES.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(STEED.get(), AndalusianHorse.createAttributes().add(Attributes.FOLLOW_RANGE, 32).build()));
        if (FMLEnvironment.dist.isClient()) dev.convergence.worldrules.client.SteedLook.register(bus);
    }

    public static SummonedSteed create(Level level, LivingEntity caster) {
        SummonedSteed s = STEED.get().create(level);
        if (s != null) s.bind(caster);
        return s;
    }
}
