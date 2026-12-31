package dev.convergence.heralds;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/** How much a creature matters. The tags heralds:bosses and heralds:minibosses say it, the server's settings add and remove, and the elites of World Tiers are minibosses by a word in their own data. */
public enum Rank {
    NONE, MINIBOSS, BOSS;

    public static final TagKey<EntityType<?>> BOSSES = tag("bosses"), MINIBOSSES = tag("minibosses"), HIDDEN = tag("off_the_map");
    static final Rank[] ALL = values();

    private static TagKey<EntityType<?>> tag(String s) { return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Heralds.ID, s)); }

    /** What both sides know by themselves. */
    public static Rank byTag(Entity e) {
        if (!(e instanceof LivingEntity)) return NONE;
        return e.getType().is(BOSSES) ? BOSS : e.getType().is(MINIBOSSES) ? MINIBOSS : NONE;
    }

    /** On the server. */
    public static Rank of(Entity e) {
        if (!(e instanceof LivingEntity)) return NONE;
        for (String key : Config.MARKS.get()) if (!e.getPersistentData().getString(key).isEmpty()) return MINIBOSS;
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
        if (has(Config.NEVER.get(), id)) return NONE;
        if (has(Config.MORE_BOSSES.get(), id)) return BOSS;
        if (has(Config.MORE_MINIBOSSES.get(), id)) return MINIBOSS;
        return byTag(e);
    }

    private static boolean has(List<? extends String> list, String id) { return !list.isEmpty() && list.contains(id); }
}
