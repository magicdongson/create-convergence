package dev.convergence.classes;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Fighter, Mage and Ranger by what you wear and hold. Nothing is locked and nothing has to be chosen. */
@Mod(Classes.ID)
public final class Classes {
    public static final String ID = "classes";
    static final Logger LOG = LoggerFactory.getLogger(ID);

    /** Weapons that spend mana; Iron's bar shows while one is held. */
    public static final TagKey<Item> USES_MANA = TagKey.create(Registries.ITEM, id("uses_mana"));
    /** Weapons whose shots already carry the ranged number of who shot. */
    static final TagKey<Item> OWN_RANGED = TagKey.create(Registries.ITEM, id("own_ranged"));
    /** Shots of wands: they grow with spell power. */
    static final TagKey<EntityType<?>> WAND_SHOTS = TagKey.create(Registries.ENTITY_TYPE, id("wand_shots"));
    /** Spells that already read Iron's spell power. Their missiles are no weapons of a ranger. */
    static final TagKey<DamageType> SPELLS = TagKey.create(Registries.DAMAGE_TYPE, id("spells"));
    /** Swords of Throwback that send a beam with each swing. */
    static final TagKey<Item> SWING_BEAM = TagKey.create(Registries.ITEM, id("swing_beam"));
    /** Weapons that hit without a missile. */
    static final TagKey<Item> HITSCAN = TagKey.create(Registries.ITEM, id("hitscan"));
    static final TagKey<DamageType> RANGED = TagKey.create(Registries.DAMAGE_TYPE, id("ranged"));
    /** Magic that does not read Iron's spell power by itself. */
    static final TagKey<DamageType> MAGIC = TagKey.create(Registries.DAMAGE_TYPE, id("magic"));

    public Classes() {
        for (Class<?> c : new Class<?>[]{Combat.class, Mana.class, Bosses.class, Gear.class, Slots.class, Ammunition.class, Claws.class}) NeoForge.EVENT_BUS.register(c);
    }

    static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ID, path); }

    static JsonObject json(String file) {
        try (var in = new InputStreamReader(Classes.class.getResourceAsStream("/" + file), StandardCharsets.UTF_8)) { return JsonParser.parseReader(in).getAsJsonObject(); }
        catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }

    /** What the percent modifiers of an attribute make together, 1 if there are none. The plain numbers of a held weapon do not count.
     *  Throwback's class attributes start at 0, so their value alone does not tell. */
    static double factor(LivingEntity e, Holder<Attribute> attribute) {
        var a = e.getAttribute(attribute);
        if (a == null) return 1;
        double base = 1, total = 1;
        for (var m : a.getModifiers()) {
            if (m.operation() == Operation.ADD_MULTIPLIED_BASE) base += m.amount();
            else if (m.operation() == Operation.ADD_MULTIPLIED_TOTAL) total *= 1 + m.amount();
        }
        return base * total;
    }

    static double value(LivingEntity e, Holder<Attribute> attribute, double none) { var a = e.getAttribute(attribute); return a == null ? none : a.getValue(); }
}
