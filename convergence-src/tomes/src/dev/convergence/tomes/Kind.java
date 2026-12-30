package dev.convergence.tomes;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import java.util.function.Supplier;
import net.mcreator.throwback.init.ThrowbackModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** The two tomes. Beside them, a shot, a second: Emerald Wand (Age II) 6 for 8 mana, 10 a second; Ruby Wand (III) 7.5 for 8, 12.5; Blood Gold Wand (IV) 8 for 9, 14.5. */
public enum Kind {
    /** Age III, from Nether fortresses: short, wide, burning. 15 a second to the first, half to two more. */
    SOUL("soul_fire", 3, 0.2, 3, 6.5, ThrowbackModItems.SOUL_TOME, AttributeRegistry.FIRE_SPELL_POWER, SchoolRegistry.FIRE),
    /** Age II, made by machine: far, exact, pushing. 10 a second to one. */
    TIDAL("tide", 4, 0.4, 5, 14, ThrowbackModItems.TIDAL_TOME, AttributeRegistry.ICE_SPELL_POWER, SchoolRegistry.ICE);

    public final double damage, seconds, mana, range;
    public final ResourceKey<DamageType> type;
    final Supplier<? extends Item> item;
    final Holder<Attribute> power;
    final Supplier<SchoolType> school;

    Kind(String type, double damage, double seconds, double mana, double range, Supplier<? extends Item> item, Holder<Attribute> power, Supplier<SchoolType> school) {
        this.type = ResourceKey.create(Registries.DAMAGE_TYPE, Tomes.id(type));
        this.damage = damage; this.seconds = seconds; this.mana = mana; this.range = range; this.item = item; this.power = power; this.school = school;
    }

    public boolean is(ItemStack s) { return s.is(item.get()); }
    public static Kind of(ItemStack s) { for (Kind k : values()) if (k.is(s)) return k; return null; }

    /** Where the open book floats, for the server, for every client and for the picture. */
    public static Vec3 mouth(Vec3 eye, Vec3 look) { return eye.add(look.scale(0.95)).add(0, -0.32, 0); }
}
