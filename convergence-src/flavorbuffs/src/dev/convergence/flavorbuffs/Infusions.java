package dev.convergence.flavorbuffs;

import net.minecraft.core.Holder;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.EffectCure;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** The infusion on an item, the effects behind it, what follows when they end, and the redstone it takes. */
final class Infusions {
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, FlavorBuffs.MODID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, FlavorBuffs.MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, FlavorBuffs.MODID);
    static final DeferredHolder<DataComponentType<?>, DataComponentType<Infusion>> INFUSION = COMPONENTS.register("infusion", () ->
            DataComponentType.<Infusion>builder().persistent(Infusion.CODEC).networkSynchronized(Infusion.STREAM).build());
    static final DeferredHolder<Item, Item> WASHED_REDSTONE = ITEMS.register("washed_redstone", () -> new Item(new Item.Properties()));
    /** Made of upgraded potions; as reagents they give the strongest infusions. The list, recipes, art and names: tools/essences.py and infusions.py. */
    private static final java.util.List<DeferredHolder<Item, Item>> ESSENCES = Infusion.ALL.values().stream().flatMap(i -> i.reagents().stream()).map(t -> t.location().getPath()).filter(n -> n.endsWith("_essence"))
            .<DeferredHolder<Item, Item>>map(n -> ITEMS.register(n.substring(n.indexOf('/') + 1), () -> new Item(new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE)))).toList();
    /** Its level also sets how fast blocks are placed, see FlavorBuffsClient. */
    static final DeferredHolder<MobEffect, MobEffect> QUICK_HANDS = EFFECTS.register("quick_hands", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xE8B070) {}
            .addAttributeModifier(Attributes.ATTACK_SPEED, id("quick_hands"), 0.10, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    static final DeferredHolder<MobEffect, MobEffect> CRASH = EFFECTS.register("energy_crash", () -> new Stubborn(MobEffectCategory.HARMFUL, 0x584048)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("energy_crash"), -0.20, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.ATTACK_SPEED, id("energy_crash"), -0.20, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.BLOCK_BREAK_SPEED, id("energy_crash"), -0.25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    /** One marker for every infusion with a price; its end is when the price is due. */
    private static final Map<Infusion, DeferredHolder<MobEffect, MobEffect>> MARKERS = new HashMap<>();
    private static final ResourceKey<DamageType> HEART = ResourceKey.create(Registries.DAMAGE_TYPE, id("overcharge"));
    private static final int WASHED_AT_ONCE = 4;

    static {
        for (Infusion i : Infusion.ALL.values()) if (i.hasPrice())
            MARKERS.put(i, EFFECTS.register(i.id(), () -> i.special().equals("heart") ? new Heart(i.colour()) : new Stubborn(MobEffectCategory.NEUTRAL, i.colour())));
    }

    static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(FlavorBuffs.MODID, path); }

    static void register(IEventBus bus) {
        COMPONENTS.register(bus);
        EFFECTS.register(bus);
        ITEMS.register(bus);
        InfusingRecipe.register(bus);
        bus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(() -> CauldronInteraction.WATER.map().put(Items.REDSTONE, Infusions::wash)));
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey().location().equals(ResourceLocation.withDefaultNamespace("ingredients"))) {
                e.accept(WASHED_REDSTONE.get());
                ESSENCES.forEach(i -> e.accept(i.get()));
            }
        });
        NeoForge.EVENT_BUS.addListener(Infusions::ended);
    }

    /** Four redstone for each level of water. */
    private static ItemInteractionResult wash(net.minecraft.world.level.block.state.BlockState state, Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player,
                                              net.minecraft.world.InteractionHand hand, ItemStack stack) {
        if (!level.isClientSide) {
            int n = Math.min(WASHED_AT_ONCE, stack.getCount());
            stack.consume(n, player);
            player.getInventory().placeItemBackInInventory(new ItemStack(WASHED_REDSTONE.get(), n));
            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.4F, 1.4F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    static Infusion on(ItemStack stack) { return stack.get(INFUSION.get()); }

    /** Everything an infusion does besides changing and adding effects; right after the food was eaten. */
    static void eaten(ServerPlayer p, Infusion by) {
        var done = p.server.getAdvancements().get(id("infused/" + by.id()));
        if (done != null) p.getAdvancements().award(done, "eaten");
        Infusion over = Infusion.of("overcharged"), energy = Infusion.of("energized");
        if ((by == over || by == energy) && p.hasEffect(MARKERS.get(over))) strain(p, 12);
        if (by == over) p.removeEffect(MARKERS.get(energy));
        // its time adds up like the buffs it stands for, so the price is due when they end
        if (by.hasPrice()) p.addEffect(new MobEffectInstance(MARKERS.get(by), by.lasts() * 20, 0, false, false, true));
    }

    private static void strain(LivingEntity e, float damage) {
        e.hurt(new DamageSource(e.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(HEART)), damage);
        e.level().playSound(null, e.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1, 1.6F);
    }

    private static void ended(MobEffectEvent.Expired e) {
        if (e.getEffectInstance() == null || !(e.getEntity().level() instanceof ServerLevel level)) return;
        for (var m : MARKERS.entrySet()) if (e.getEffectInstance().is(m.getValue())) {
            LivingEntity who = e.getEntity();
            // not now: the game is still walking through the list of effects
            level.getServer().tell(new TickTask(level.getServer().getTickCount(), () -> { if (who.isAlive()) price(who, m.getKey()); }));
        }
    }

    static void price(LivingEntity who, Infusion by) {
        if (!(who.level() instanceof ServerLevel level)) return;
        by.aftermath().forEach(who::addEffect);
        switch (by.special()) {
            case "teleport" -> {
                for (int i = 0; i < 16; i++) {
                    double x = who.getX() + (who.getRandom().nextDouble() - 0.5) * 24, z = who.getZ() + (who.getRandom().nextDouble() - 0.5) * 24;
                    double y = Math.clamp(who.getY() + who.getRandom().nextInt(16) - 8, level.getMinBuildHeight(), level.getMinBuildHeight() + level.getLogicalHeight() - 1);
                    if (who.isPassenger()) who.stopRiding();
                    if (!who.randomTeleport(x, y, z, true)) continue;
                    level.playSound(null, who.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS);
                    who.resetFallDistance();
                    break;
                }
            }
            case "burst" -> level.explode(null, who.getX(), who.getY() + 0.5, who.getZ(), 2, Level.ExplosionInteraction.NONE);
            default -> {}
        }
    }

    /** Milk and totems do not take it away, or the price would be easy to dodge. */
    private static class Stubborn extends MobEffect {
        Stubborn(MobEffectCategory category, int colour) { super(category, colour); }

        @Override public void fillEffectCures(Set<EffectCure> cures, MobEffectInstance effect) {}
    }

    /** One heart of damage every ten seconds. */
    private static final class Heart extends Stubborn {
        Heart(int colour) { super(MobEffectCategory.NEUTRAL, colour); }

        @Override public boolean shouldApplyEffectTickThisTick(int left, int amplifier) { return left % 200 == 0; }

        @Override public boolean applyEffectTick(LivingEntity who, int amplifier) {
            strain(who, 2);
            return true;
        }
    }

    private Infusions() {}
}
