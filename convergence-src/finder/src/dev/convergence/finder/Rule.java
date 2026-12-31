package dev.convergence.finder;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.neoforged.fml.ModList;

/** One line of categories.json: conditions with " & " between them, each may start with "!". All must hold. */
final class Rule {
    /** What a condition may ask about one item. */
    record Thing(Item item, ItemStack stack, String id, List<String> tabs, Index index) {}
    private interface Test { boolean is(Thing t); }
    private final List<Test> tests = new ArrayList<>();
    final String text;

    Rule(String text) {
        this.text = text;
        for (String part : text.split(" & ")) {
            boolean not = part.startsWith("!");
            Test t = one(not ? part.substring(1) : part);
            tests.add(not ? x -> !t.is(x) : t);
        }
    }

    boolean is(Thing t) {
        for (Test x : tests) if (!x.is(t)) return false;
        return true;
    }

    private static Test one(String s) {
        if (s.startsWith("#")) {
            var tag = TagKey.create(Registries.ITEM, ResourceLocation.parse(s.substring(1)));
            return t -> t.stack.is(tag);
        }
        String kind = s.contains(" ") ? s.substring(0, s.indexOf(' ')) : s, what = s.contains(" ") ? s.substring(s.indexOf(' ') + 1) : "";
        switch (kind) {
            case "id": { Pattern p = Pattern.compile(what); return t -> p.matcher(t.id).matches(); }
            case "tab": { Pattern p = Pattern.compile(what); return t -> t.tabs.stream().anyMatch(x -> p.matcher(x).matches()); }
            case "class": { Class<?> c = type(what); return t -> c != null && c.isInstance(t.item); }
            case "block": { Class<?> c = type(what); return t -> t.item instanceof BlockItem b && c != null && c.isInstance(b.getBlock()); }
            case "anyblock": return t -> t.item instanceof BlockItem;
            case "machine": return t -> t.item instanceof BlockItem b && b.getBlock() instanceof EntityBlock;
            case "cube": return t -> t.item instanceof BlockItem b && whole(b.getBlock().defaultBlockState());
            case "glows": return t -> t.item instanceof BlockItem b && Block.byItem(b).defaultBlockState().getLightEmission() > 6;
            case "has": {
                DataComponentType<?> c = BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.parse(what));
                return t -> c != null && t.stack.has(c);
            }
            case "slot": { EquipmentSlot slot = EquipmentSlot.byName(what); return t -> t.stack.getEquipmentSlot() == slot || t.item instanceof net.minecraft.world.item.Equipable e && e.getEquipmentSlot() == slot; }
            case "combat": {  // the category and the pose Better Combat gives a weapon
                Pattern p = Pattern.compile(what);
                if (!ModList.get().isLoaded("bettercombat")) return t -> false;
                return t -> { var a = Combat.of(t.stack); return a != null && p.matcher(a).matches(); };
            }
            case "damage": { double least = Double.parseDouble(what); return t -> damage(t.stack) >= least; }
            case "in": return t -> t.index.in(what, t.item);
            case "drop": return t -> t.index.drops(what, t.item);
            case "made": { Pattern p = Pattern.compile(what); return t -> t.index.recipeKinds(t.index.madeBy, t.item).stream().anyMatch(x -> p.matcher(x).matches()); }
            case "used": { Pattern p = Pattern.compile(what); return t -> t.index.recipeKinds(t.index.usedBy, t.item).stream().anyMatch(x -> p.matcher(x).matches()); }
            default: throw new IllegalArgumentException("Finder does not know the condition: " + s);
        }
    }

    private static boolean whole(net.minecraft.world.level.block.state.BlockState s) {
        try { return s.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO); } catch (RuntimeException x) { return false; }  // a shape that asks the world
    }

    static final class Combat {
        static String of(ItemStack s) { var a = WeaponRegistry.getAttributes(s); return a == null ? null : a.category() + "/" + a.pose(); }
    }

    static double damage(ItemStack s) {
        double[] sum = {0};
        s.forEachModifier(EquipmentSlot.MAINHAND, (a, m) -> { if (a.is(Attributes.ATTACK_DAMAGE)) sum[0] += m.amount(); });
        return sum[0];
    }

    /** A class of a mod that may be missing. */
    private static Class<?> type(String name) {
        try { return Class.forName(name, false, Rule.class.getClassLoader()); } catch (Throwable t) { return null; }
    }
}
