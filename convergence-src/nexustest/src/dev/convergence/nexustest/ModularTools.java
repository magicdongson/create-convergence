package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Alloy Gear's heads and handles, played through the real menus, blocks and machines. */
final class ModularTools {
    static final ResourceLocation WOOD = rl("create_wt:handle"), BRASS = rl("alloygear:brass_handle");
    static BlockPos at;

    static ResourceLocation rl(String s) { return ResourceLocation.parse(s); }
    static Item it(String id) { return BuiltInRegistries.ITEM.get(rl(id)); }
    static ItemStack st(String id) { return new ItemStack(it(id)); }
    static ResourceLocation id(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()); }
    @SuppressWarnings("unchecked") static DataComponentType<ResourceLocation> handleType() { return (DataComponentType<ResourceLocation>) BuiltInRegistries.DATA_COMPONENT_TYPE.get(rl("alloygear:handle")); }
    static ResourceLocation handle(ItemStack s) { return s.get(handleType()); }
    static boolean broken(ItemStack s) { return s.is(it("alloygear:broken_tool_head")); }
    static boolean repaired(ItemStack s) { return s.is(it("alloygear:repaired_tool_head")); }
    static String data(ServerPlayer p, ItemStack s) { return s.isEmpty() ? "" : s.save(p.registryAccess()).toString(); }
    static String laid(ServerPlayer p, ItemStack s) { var m = java.util.regex.Pattern.compile("laid_metal\":\\{count:(\\d+)").matcher(data(p, s)); return m.find() ? m.group(1) : "0"; }
    static void ench(ServerPlayer p, ItemStack s, ResourceKey<Enchantment> e, int lvl) { s.enchant(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(e), lvl); }
    static ItemEnchantments ench(ItemStack s) { return s.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY); }
    static void hand(ServerPlayer p, ItemStack s) { p.setItemInHand(InteractionHand.MAIN_HAND, s); }
    static void clear(ServerPlayer p) { p.getInventory().clearContent(); p.level().getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(24)).forEach(ItemEntity::discard); p.setExperienceLevels(100); p.setExperiencePoints(0); }
    static int count(ServerPlayer p, Predicate<ItemStack> w) { int n = 0; for (ItemStack s : p.getInventory().items) if (w.test(s)) n += s.getCount(); return n; }
    static ItemStack first(ServerPlayer p, Predicate<ItemStack> w) { for (ItemStack s : p.getInventory().items) if (!s.isEmpty() && w.test(s)) return s; return ItemStack.EMPTY; }
    static List<ItemEntity> drops(ServerPlayer p, Predicate<ItemStack> w) { return p.level().getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(24), e -> w.test(e.getItem())); }

    /** out: what the player took, empty when the menu offered nothing; left and right: what stayed in the slots. */
    record Joined(ItemStack out, ItemStack left, ItemStack right, int levels) {}

    static Joined menu(ServerPlayer p, AbstractContainerMenu m, ItemStack... in) {
        for (int i = 0; i < in.length; i++) m.getSlot(i).set(in[i]);
        int r = in.length, lvl = p.experienceLevel;
        ItemStack out = ItemStack.EMPTY;
        if (m.getSlot(r).hasItem()) { m.clicked(r, 0, ClickType.PICKUP, p); out = m.getCarried(); m.setCarried(ItemStack.EMPTY); }
        Joined j = new Joined(out, m.getSlot(0).getItem().copy(), m.getSlot(1).getItem().copy(), lvl - p.experienceLevel);
        for (int i = 0; i < r; i++) m.getSlot(i).set(ItemStack.EMPTY);
        return j;
    }

    static Joined anvil(ServerPlayer p, ItemStack left, ItemStack right, String name) {
        p.level().setBlockAndUpdate(at.above(8), Blocks.ANVIL.defaultBlockState().setValue(net.minecraft.world.level.block.AnvilBlock.FACING, Direction.NORTH));
        AnvilMenu m = new AnvilMenu(0, p.getInventory(), ContainerLevelAccess.create(p.level(), at.above(8)));
        if (name != null) { m.getSlot(0).set(left); m.setItemName(name); }
        return menu(p, m, left, right);
    }
    static Joined anvil(ServerPlayer p, ItemStack left, ItemStack right) { return anvil(p, left, right, null); }
    static Joined grind(ServerPlayer p, ItemStack a, ItemStack b) { return menu(p, new GrindstoneMenu(0, p.getInventory(), ContainerLevelAccess.create(p.level(), at.above(8))), a, b); }

    /** Wears the tool in the hand down to nothing the way the game does. */
    static ItemStack wearOut(ServerPlayer p, ItemStack tool) {
        tool.set(DataComponents.DAMAGE, tool.getMaxDamage() - 1);
        hand(p, tool);
        for (int i = 0; i < 2000 && !p.getMainHandItem().isEmpty(); i++) p.getMainHandItem().hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
        return first(p, ModularTools::broken);
    }

    static ItemStack press(ItemStack s) {
        List<ItemStack> out = new ArrayList<>();
        try { // what the press calls for an item under it
            Class.forName("dev.convergence.alloygear.DepotRepair").getMethod("press", TransportedItemStack.class, List.class, boolean.class).invoke(null, new TransportedItemStack(s), out, false);
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        return out.isEmpty() ? ItemStack.EMPTY : out.get(0);
    }

    static BlockPos depot() { return at; }
    static ItemStack onDepot(ServerPlayer p, BlockPos b) { return BlockEntityBehaviour.get(p.level(), b, DepotBehaviour.TYPE).getHeldItemStack(); }
    static void click(ServerPlayer p, BlockPos b) {
        p.gameMode.useItemOn(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(b).add(0, 0.4, 0), Direction.UP, b, false));
    }
    static void motor(ServerLevel l, BlockPos b, Direction to) {
        l.setBlockAndUpdate(b, AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(BlockStateProperties.FACING, to));
        ((CreativeMotorBlockEntity) l.getBlockEntity(b)).generatedSpeed.setValue(256);
    }

    static boolean waitFor(java.util.function.Predicate<ServerPlayer> c, int ms) { return until(() -> server(c::test), ms); }

    static Recipe<?> recipe(ServerPlayer p, String id) { return p.server.getRecipeManager().byKey(rl(id)).map(RecipeHolder::value).orElse(null); }
    static ItemStack craft(ServerPlayer p, ItemStack... in) {
        List<ItemStack> l = new ArrayList<>(List.of(in));
        while (l.size() < 9) l.add(ItemStack.EMPTY);
        var i = CraftingInput.of(3, 3, l);
        return p.server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, i, p.level()).map(r -> r.value().assemble(i, p.registryAccess())).orElse(ItemStack.EMPTY);
    }

    static void main() {
        create();
        close();
        srv(p -> {
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            p.setInvulnerable(true);
            at = p.blockPosition().above(3).north(2);
            for (BlockPos b : BlockPos.betweenClosed(at.offset(-9, 0, -4), at.offset(9, 12, 4))) p.level().setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
            for (BlockPos b : BlockPos.betweenClosed(at.offset(-9, -1, -4), at.offset(9, -1, 4))) p.level().setBlockAndUpdate(b, Blocks.STONE.defaultBlockState());
            p.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 3.5);
            clear(p);
        });
        sleep(1500);
        cast();
        handles();
        life();
        breaking();
        exploits();
        old();
        bonuses();
        every();
        recipes();
        looks();
    }

    // ---------------------------------------------------------------- casting, and heads that need more than metal
    static void cast() {
        BlockPos d = at.east(6), basin = at.east(3);
        srv(p -> {
            ServerLevel l = p.serverLevel();
            l.setBlockAndUpdate(d, AllBlocks.DEPOT.getDefaultState());
            l.setBlockAndUpdate(d.above(2), AllBlocks.SPOUT.getDefaultState());
            l.getCapability(Capabilities.FluidHandler.BLOCK, d.above(2), Direction.UP).fill(new FluidStack(BuiltInRegistries.FLUID.get(rl("alloygear:molten_bronze")), 1000), IFluidHandler.FluidAction.EXECUTE);
            hand(p, st("create_wt:pickaxe_head_pattern"));
            click(p, d);
        });
        check("a spout casts a bronze pickaxe head from the pattern", waitFor(p -> onDepot(p, d).is(it("alloygear:bronze_pickaxe_head")), 15000));
        srv(p -> { p.serverLevel().removeBlock(d.above(2), false); p.serverLevel().removeBlock(d, false); clear(p); });
        if (it("oreganized:electrum_pickaxe") == Items.AIR) return;
        srv(p -> {
            ServerLevel l = p.serverLevel();
            l.setBlockAndUpdate(basin, AllBlocks.BASIN.getDefaultState());
            l.setBlockAndUpdate(basin.above(2), AllBlocks.MECHANICAL_PRESS.getDefaultState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
            motor(l, basin.above(2).north(), Direction.SOUTH);
            var in = l.getCapability(Capabilities.ItemHandler.BLOCK, basin, Direction.UP);
            in.insertItem(0, st("create_wt:diamond_pickaxe_head"), false);
            in.insertItem(1, st("oreganized:electrum_upgrade_smithing_template"), false);
            l.getCapability(Capabilities.FluidHandler.BLOCK, basin, Direction.UP).fill(new FluidStack(BuiltInRegistries.FLUID.get(rl("alloygear:molten_electrum")), 100), IFluidHandler.FluidAction.EXECUTE);
        });
        boolean made = waitFor(p -> {
            var in = p.level().getCapability(Capabilities.ItemHandler.BLOCK, basin, Direction.UP);
            for (int i = 0; i < in.getSlots(); i++) if (in.getStackInSlot(i).is(it("alloygear:electrum_pickaxe_head"))) return true;
            return !drops(p, s -> s.is(it("alloygear:electrum_pickaxe_head"))).isEmpty();
        }, 20000);
        check("a press over a basin makes an electrum head from a diamond head, the template and molten electrum", made);
        srv(p -> { p.serverLevel().removeBlock(basin.above(2).north(), false); p.serverLevel().removeBlock(basin.above(2), false); p.serverLevel().removeBlock(basin, false); clear(p); });
    }

    static void handles() {
        srv(p -> {
            check("bamboo and string make a bamboo handle", craft(p, st("minecraft:bamboo"), st("minecraft:bamboo"), st("minecraft:string")).is(it("alloygear:bamboo_handle")));
            check("treated sticks and string make a treated handle", craft(p, st("immersiveengineering:stick_treated"), st("immersiveengineering:stick_treated"), st("minecraft:string")).is(it("alloygear:treated_handle")));
            ItemStack first = craft(p, st("create_wt:iron_pickaxe_head"), st("create_wt:handle"));
            check("the first iron pickaxe needs no anvil and has its handle: " + data(p, first), first.is(Items.IRON_PICKAXE) && WOOD.equals(handle(first)));
            check("no other tool is joined at a crafting table", craft(p, st("create_wt:iron_sword_head"), st("create_wt:handle")).isEmpty() && craft(p, st("alloygear:bronze_axe_head"), st("create_wt:handle")).isEmpty() && craft(p, st("create_wt:iron_glaive_head"), st("create_wt:handle")).isEmpty());
            ItemStack plate = first(p, s -> false);
            for (Item i : BuiltInRegistries.ITEM) if (new ItemStack(i).is(TagKey.create(Registries.ITEM, rl("c:plates/bronze")))) { plate = new ItemStack(i); break; }
            var in = CraftingInput.of(2, 2, List.of(plate, plate, plate, st("create_wt:axe_head_pattern")));
            check("bronze sheets around a pattern make a head", p.server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, in, p.level()).map(r -> r.value().assemble(in, p.registryAccess()).is(it("alloygear:bronze_axe_head"))).orElse(false));
        });
        BlockPos d = at.west(6);
        srv(p -> {
            ServerLevel l = p.serverLevel();
            l.setBlockAndUpdate(d, AllBlocks.DEPOT.getDefaultState());
            deployer(l, d.above(2), st("create:brass_sheet"));
            hand(p, st("create_wt:handle"));
            click(p, d);
        });
        check("a deployer puts brass on a handle", waitFor(p -> onDepot(p, d).is(it("alloygear:brass_handle")), 15000));
        // the same machine lays metal on a worn tool
        srv(p -> {
            ItemStack t = st("alloygear:bronze_pickaxe");
            ench(p, t, Enchantments.EFFICIENCY, 3);
            t.set(DataComponents.DAMAGE, t.getMaxDamage() - 5);
            hand(p, ItemStack.EMPTY); click(p, d);
            deployer(p.serverLevel(), d.above(2), new ItemStack(ingot("bronze"), 8));
            clear(p); hand(p, t); click(p, d);
        });
        boolean two = waitFor(p -> laid(p, onDepot(p, d)).equals("2"), 20000);
        sleep(1500);
        srv(p -> check("a deployer lays two bronze ingots on a bronze pickaxe, half of its three rounded up, and stops: " + data(p, onDepot(p, d)) + ", left " + ((DeployerBlockEntity) p.level().getBlockEntity(d.above(2))).getPlayer().getMainHandItem(),
                two && laid(p, onDepot(p, d)).equals("2") && ench(onDepot(p, d)).size() == 1 && ((DeployerBlockEntity) p.level().getBlockEntity(d.above(2))).getPlayer().getMainHandItem().getCount() == 6));
        srv(p -> { ServerLevel l = p.serverLevel(); l.removeBlock(d.above(2).north(), false); l.removeBlock(d.above(2), false); l.removeBlock(d, false); clear(p); });
    }

    static void deployer(ServerLevel l, BlockPos b, ItemStack held) {
        l.setBlockAndUpdate(b.north(), Blocks.AIR.defaultBlockState());
        l.setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
        BlockState s = AllBlocks.DEPLOYER.getDefaultState().setValue(BlockStateProperties.FACING, Direction.DOWN);
        for (boolean along : new boolean[]{true, false}) { // the shaft has to run north to south
            BlockState t = s.setValue(com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE, along);
            if (((com.simibubi.create.content.kinetics.base.IRotate) t.getBlock()).getRotationAxis(t) == Direction.Axis.Z) s = t;
        }
        l.setBlockAndUpdate(b, s);
        motor(l, b.north(), Direction.SOUTH);
        l.getCapability(Capabilities.ItemHandler.BLOCK, b, Direction.UP).insertItem(0, held, false);
    }

    static Item ingot(String metal) {
        for (Item i : BuiltInRegistries.ITEM) if (new ItemStack(i).is(TagKey.create(Registries.ITEM, rl("c:ingots/" + metal)))) return i;
        return Items.AIR;
    }

    // ---------------------------------------------------------------- one bronze pickaxe from its head to its second handle
    static void life() {
        BlockPos d = depot();
        ItemStack[] keep = new ItemStack[3];
        srv(p -> {
            clear(p);
            Joined j = anvil(p, new ItemStack(it("alloygear:bronze_pickaxe_head"), 3), new ItemStack(it("create_wt:handle"), 2), "Old Faithful");
            check("head and handle make a named bronze pickaxe for one level: " + j, j.out.is(it("alloygear:bronze_pickaxe")) && WOOD.equals(handle(j.out)) && j.out.getHoverName().getString().equals("Old Faithful") && j.levels == 1 && j.right.getCount() == 1);
            check("the other two heads come back", count(p, s -> s.is(it("alloygear:bronze_pickaxe_head"))) + j.left.getCount() == 2);
            ItemStack t = j.out;
            ench(p, t, Enchantments.EFFICIENCY, 4); ench(p, t, Enchantments.UNBREAKING, 3); ench(p, t, Enchantments.FORTUNE, 2);
            t.set(DataComponents.DAMAGE, t.getMaxDamage() / 2);
            int wear = t.getDamageValue();
            clear(p);
            Joined k = anvil(p, t, st("alloygear:brass_handle"));
            check("a new handle keeps name, enchantments and wear, and gives the old one back", BRASS.equals(handle(k.out)) && ench(k.out).equals(ench(t)) && k.out.getDamageValue() == wear && k.out.getHoverName().getString().equals("Old Faithful") && k.left.isEmpty() && count(p, s -> s.is(it("create_wt:handle"))) == 1 && count(p, s -> true) == 1);
            check("the handle it already has is refused", anvil(p, k.out.copy(), st("alloygear:brass_handle")).out.isEmpty());
            keep[0] = k.out;
            p.serverLevel().setBlockAndUpdate(d, AllBlocks.DEPOT.getDefaultState());
            clear(p);
            hand(p, keep[0].copy()); click(p, d);
            check("the tool lies on the depot", onDepot(p, d).is(it("alloygear:bronze_pickaxe")) && p.getMainHandItem().isEmpty());
            hand(p, new ItemStack(Items.IRON_INGOT, 5)); click(p, d);
            check("iron is not laid on bronze", laid(p, onDepot(p, d)).equals("0"));
            clear(p); if (!onDepot(p, d).is(it("alloygear:bronze_pickaxe"))) { click(p, d); clear(p); hand(p, keep[0].copy()); click(p, d); }
            hand(p, new ItemStack(ingot("bronze"), 5));
            for (int i = 0; i < 4; i++) click(p, d);
            check("half worn takes one ingot, and no more: " + laid(p, onDepot(p, d)), laid(p, onDepot(p, d)).equals("1") && p.getMainHandItem().getCount() == 4);
            p.serverLevel().setBlockAndUpdate(d.above(2), AllBlocks.MECHANICAL_PRESS.getDefaultState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
            motor(p.serverLevel(), d.above(2).north(), Direction.SOUTH);
        });
        boolean done = waitFor(p -> onDepot(p, d).getDamageValue() == 0, 15000);
        sleep(1500);
        srv(p -> {
            ItemStack t = onDepot(p, d);
            check("the press repairs it and changes nothing else: " + data(p, t), done && laid(p, t).equals("0") && BRASS.equals(handle(t)) && ench(t).equals(ench(keep[0])) && t.getHoverName().getString().equals("Old Faithful"));
            clear(p); hand(p, ItemStack.EMPTY); click(p, d);
            ItemStack back = first(p, s -> s.is(it("alloygear:bronze_pickaxe")));
            check("the repaired tool comes back into the hand", !back.isEmpty() && onDepot(p, d).isEmpty());
            clear(p);
            ItemStack b = wearOut(p, back.copy());
            check("worn out: the handle is gone and a broken head is in the inventory: " + data(p, b), broken(b) && count(p, s -> true) == 1 && p.getMainHandItem().isEmpty());
            keep[1] = b.copy();
            check("a broken head takes no handle", anvil(p, b.copy(), st("create_wt:handle")).out.isEmpty());
            clear(p); hand(p, b.copy()); click(p, d);
            hand(p, new ItemStack(ingot("bronze"), 9)); click(p, d);
        });
        boolean part = waitFor(p -> repaired(onDepot(p, d)), 15000);
        srv(p -> {
            ItemStack r = onDepot(p, d).copy();
            check("one ingot makes a broken head usable, two thirds repaired: " + data(p, r), part);
            Joined j = anvil(p, r, st("alloygear:steel_handle"));
            int max = new ItemStack(it("alloygear:bronze_pickaxe")).getMaxDamage();
            check("the head goes on a new handle with everything it had: " + data(p, j.out), j.out.is(it("alloygear:bronze_pickaxe")) && ench(j.out).equals(ench(keep[0])) && j.out.getHoverName().getString().equals("Old Faithful") && rl("alloygear:steel_handle").equals(handle(j.out)) && Math.abs(max - j.out.getDamageValue() - max * 2 / 3) <= 1);
            clear(p);
        });
        srv(p -> { hand(p, new ItemStack(ingot("bronze"), 9)); click(p, d); });
        check("one more ingot finishes the head", waitFor(p -> !data(p, onDepot(p, d)).contains("minecraft:damage\":"), 15000));
        srv(p -> { ServerLevel l = p.serverLevel(); l.removeBlock(d.above(2).north(), false); l.removeBlock(d.above(2), false); l.removeBlock(d, false); clear(p); });
    }

    // ---------------------------------------------------------------- how tools break
    static void breaking() {
        srv(p -> {
            ServerLevel l = p.serverLevel();
            BlockPos rock = at.south(1).east(1);
            clear(p); l.setBlockAndUpdate(rock, Blocks.STONE.defaultBlockState());
            ItemStack t = st("alloygear:bronze_pickaxe"); t.set(DataComponents.DAMAGE, t.getMaxDamage() - 1); hand(p, t);
            p.gameMode.destroyBlock(rock);
            check("mining the last block leaves the broken head", l.getBlockState(rock).isAir() && count(p, ModularTools::broken) == 1 && p.getMainHandItem().isEmpty());
            clear(p);
            var pig = EntityType.PIG.create(l); pig.setPos(p.position().add(1, 0, 0)); l.addFreshEntity(pig);
            t = st("alloygear:bronze_sword"); t.set(DataComponents.DAMAGE, t.getMaxDamage() - 1); hand(p, t);
            p.attack(pig);
            check("the last blow leaves the broken head", count(p, ModularTools::broken) == 1 && p.getMainHandItem().isEmpty());
            clear(p);
            p.getInventory().selected = 3;
            for (int i = 0; i < 36; i++) p.getInventory().items.set(i, new ItemStack(Items.DIRT, 64));
            t = st("alloygear:bronze_sword"); t.set(DataComponents.DAMAGE, t.getMaxDamage() - 1); hand(p, t);
            p.attack(pig);
            check("with a full inventory it drops", count(p, ModularTools::broken) == 0 && drops(p, ModularTools::broken).size() == 1);
            pig.discard(); clear(p); p.getInventory().selected = 0;
            var z = EntityType.ZOMBIE.create(l); z.setPos(p.position().add(1, 0, 0)); l.addFreshEntity(z);
            t = st("alloygear:bronze_sword"); t.set(DataComponents.DAMAGE, t.getMaxDamage() - 1); z.setItemSlot(EquipmentSlot.MAINHAND, t);
            t.hurtAndBreak(1, z, EquipmentSlot.MAINHAND);
            check("a mob drops it", drops(p, ModularTools::broken).size() == 1);
            z.discard(); clear(p);
            var fake = FakePlayerFactory.getMinecraft(l); fake.setPos(p.position()); fake.getInventory().clearContent();
            t = st("alloygear:bronze_pickaxe"); t.set(DataComponents.DAMAGE, t.getMaxDamage() - 1); fake.setItemInHand(InteractionHand.MAIN_HAND, t);
            t.hurtAndBreak(1, fake, EquipmentSlot.MAINHAND);
            check("a machine's player drops it", drops(p, ModularTools::broken).size() == 1 && fake.getInventory().isEmpty());
            clear(p);
            ItemStack plain = st("minecraft:wooden_pickaxe"); plain.set(DataComponents.DAMAGE, plain.getMaxDamage() - 1); hand(p, plain);
            p.getMainHandItem().hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
            check("a wooden pickaxe just breaks", count(p, s -> true) == 0);
        });
        BlockPos dep = at.west(6).above(3), rock = dep.south(2);
        srv(p -> {
            ServerLevel l = p.serverLevel();
            clear(p);
            l.setBlockAndUpdate(rock, Blocks.STONE.defaultBlockState());
            BlockState s = AllBlocks.DEPLOYER.getDefaultState().setValue(BlockStateProperties.FACING, Direction.SOUTH);
            for (boolean along : new boolean[]{true, false}) {
                BlockState t = s.setValue(com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE, along);
                if (((com.simibubi.create.content.kinetics.base.IRotate) t.getBlock()).getRotationAxis(t) == Direction.Axis.X) s = t;
            }
            l.setBlockAndUpdate(dep, s);
            ItemStack t = st("alloygear:bronze_pickaxe"); t.set(DataComponents.DAMAGE, t.getMaxDamage() - 1);
            l.getCapability(Capabilities.ItemHandler.BLOCK, dep, Direction.UP).insertItem(0, t, false);
            ((DeployerBlockEntity) l.getBlockEntity(dep)).changeMode();
            motor(l, dep.west(), Direction.EAST);
        });
        boolean mined = waitFor(p -> p.level().getBlockState(rock).isAir(), 20000);
        sleep(1000);
        srv(p -> {
            var h = p.level().getCapability(Capabilities.ItemHandler.BLOCK, dep, Direction.UP);
            int n = 0; StringBuilder b = new StringBuilder();
            for (int i = 0; i < h.getSlots(); i++) { b.append(h.getStackInSlot(i)).append(' '); if (broken(h.getStackInSlot(i))) n++; }
            n += drops(p, ModularTools::broken).size();
            check("a deployer that wears out its pickaxe keeps the one broken head: mined " + mined + ", holds " + b, mined && n == 1);
            p.serverLevel().removeBlock(dep.west(), false); p.serverLevel().removeBlock(dep, false); clear(p);
        });
    }

    // ---------------------------------------------------------------- ways around the press
    static ItemStack worn(String id, int left) { ItemStack s = st(id); s.set(DataComponents.DAMAGE, s.getMaxDamage() - left); return s; }

    static void exploits() {
        srv(p -> {
            clear(p);
            ItemStack a = worn("alloygear:bronze_pickaxe", 40), b = worn("alloygear:bronze_pickaxe", 60);
            check("crafting two worn tools together gives nothing", craft(p, a.copy(), b.copy()).isEmpty());
            check("crafting two worn wooden tools still works", !craft(p, worn("minecraft:wooden_pickaxe", 9), worn("minecraft:wooden_pickaxe", 9)).isEmpty());
            check("a grindstone does not join two", grind(p, a.copy(), b.copy()).out.isEmpty());
            ItemStack e = a.copy(); ench(p, e, Enchantments.EFFICIENCY, 2);
            Joined g = grind(p, e.copy(), ItemStack.EMPTY);
            check("a grindstone still takes enchantments off, not wear: " + g.out, !g.out.isEmpty() && g.out.getDamageValue() == a.getDamageValue() && ench(g.out).isEmpty());
            check("an anvil does not repair with ingots", anvil(p, a.copy(), new ItemStack(ingot("bronze"), 9)).out.isEmpty());
            check("an anvil does not repair with a second tool", anvil(p, a.copy(), b.copy()).out.isEmpty());
            Joined m = anvil(p, a.copy(), e.copy());
            check("an anvil merges enchantments of two tools and leaves the wear: " + m.out, ench(m.out).size() == 1 && m.out.getDamageValue() == a.getDamageValue());
            check("other gear is still repaired at an anvil", !anvil(p, worn("minecraft:iron_chestplate", 9), new ItemStack(Items.IRON_INGOT, 4)).out.isEmpty());
            ItemStack s = a.copy(); s.setDamageValue(0);
            check("another mod cannot take the wear off", s.getDamageValue() == a.getDamageValue());

            clear(p); p.setExperienceLevels(0);
            ItemStack mend = a.copy(); ench(p, mend, Enchantments.MENDING, 1); hand(p, mend);
            for (int i = 0; i < 5; i++) { p.takeXpDelay = 0; ExperienceOrb o = new ExperienceOrb(p.level(), p.getX(), p.getY(), p.getZ(), 5); o.playerTouch(p); }
            check("Mending takes no wear off a tool, and the player gets the experience: " + p.totalExperience, p.getMainHandItem().getDamageValue() == a.getDamageValue() && p.experienceLevel > 0);
            ItemStack helmet = worn("minecraft:iron_helmet", 100); ench(p, helmet, Enchantments.MENDING, 1); p.setItemSlot(EquipmentSlot.HEAD, helmet);
            for (int i = 0; i < 5; i++) { p.takeXpDelay = 0; ExperienceOrb o = new ExperienceOrb(p.level(), p.getX(), p.getY(), p.getZ(), 5); o.playerTouch(p); }
            check("Mending still mends armour worn beside it", helmet.getDamageValue() == 165 - 100 - 50);
            clear(p); p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);

            BlockPos d = depot();
            p.serverLevel().setBlockAndUpdate(d, AllBlocks.DEPOT.getDefaultState());
            ItemStack plain = worn("alloygear:bronze_pickaxe", 1); mend = plain.copy(); ench(p, mend, Enchantments.MENDING, 1);
            int[] n = new int[2]; int i = 0;
            for (ItemStack t : List.of(plain, mend)) {
                clear(p); hand(p, t.copy()); click(p, d);
                hand(p, new ItemStack(ingot("bronze"), 9)); for (int k = 0; k < 6; k++) click(p, d);
                n[i++] = 9 - p.getMainHandItem().getCount();
                clear(p); hand(p, ItemStack.EMPTY); click(p, d);
            }
            check("Mending saves an ingot in the press: " + n[0] + " and " + n[1], n[0] == 2 && n[1] == 1);

            // diamonds laid on, then the tool becomes netherite
            clear(p);
            hand(p, worn("minecraft:diamond_pickaxe", 100)); click(p, d);
            hand(p, new ItemStack(Items.DIAMOND, 9)); for (int k = 0; k < 3; k++) click(p, d);
            check("diamonds lie on the diamond pickaxe", laid(p, onDepot(p, d)).equals("2"));
            ItemStack dia = onDepot(p, d).copy(); dia.set(handleType(), BRASS); ench(p, dia, Enchantments.SILK_TOUCH, 1);
            SmithingMenu sm = new SmithingMenu(0, p.getInventory(), ContainerLevelAccess.create(p.level(), at.above(8)));
            sm.getSlot(0).set(st("minecraft:netherite_upgrade_smithing_template")); sm.getSlot(1).set(dia); sm.getSlot(2).set(st("minecraft:netherite_ingot"));
            ItemStack neth = sm.getSlot(3).getItem().copy();
            for (int k = 0; k < 3; k++) sm.getSlot(k).set(ItemStack.EMPTY);
            check("a smithing table keeps handle and enchantments: " + data(p, neth), neth.is(Items.NETHERITE_PICKAXE) && BRASS.equals(handle(neth)) && ench(neth).size() == 1);
            check("but the diamonds do not count as netherite", press(neth).isEmpty());
            p.serverLevel().removeBlock(d, false);

            // broken heads anywhere else
            clear(p);
            ItemStack rich = st("alloygear:bronze_pickaxe"); ench(p, rich, Enchantments.EFFICIENCY, 5);
            ItemStack br = wearOut(p, rich).copy();
            check("a broken head: no anvil, no grindstone, no second head, no crafting", anvil(p, br.copy(), new ItemStack(ingot("bronze"), 9)).out.isEmpty() && anvil(p, br.copy(), br.copy()).out.isEmpty() && anvil(p, st("alloygear:bronze_pickaxe"), br.copy()).out.isEmpty()
                    && grind(p, br.copy(), ItemStack.EMPTY).out.isEmpty() && grind(p, br.copy(), br.copy()).out.isEmpty() && craft(p, br.copy(), st("create_wt:handle")).isEmpty() && craft(p, br.copy(), br.copy()).isEmpty());
            check("a broken head breaks nothing and hurts nobody more than a fist", br.getDestroySpeed(Blocks.STONE.defaultBlockState()) == 1 && !br.isCorrectToolForDrops(Blocks.STONE.defaultBlockState()) && br.getAttributeModifiers().modifiers().isEmpty());
            check("a press without metal does nothing", press(br).isEmpty());
            check("no recipe takes a used head", p.server.getRecipeManager().getRecipes().stream().noneMatch(r -> r.value().getIngredients().stream().anyMatch(x -> !x.isEmpty() && x.getItems().length < 2000 && x.test(br))));
            ItemStack again = ItemStack.parse(p.registryAccess(), br.save(p.registryAccess())).orElse(ItemStack.EMPTY);
            check("saved and loaded it is the same", ItemStack.isSameItemSameComponents(again, br));
            clear(p);
        });
    }

    // ---------------------------------------------------------------- a tool from before
    static void old() {
        srv(p -> {
            clear(p);
            ItemStack t = ItemStack.parse(p.registryAccess(), parse("{id:\"alloygear:constantan_pickaxe\",count:1,components:{\"minecraft:damage\":77,\"minecraft:enchantments\":{levels:{\"minecraft:efficiency\":4,\"minecraft:mending\":1}},\"minecraft:custom_name\":'\"Veteran\"',\"minecraft:repair_cost\":3}}")).orElseThrow();
            hand(p, t);
            BlockPos rock = at.south(1).east(1); p.serverLevel().setBlockAndUpdate(rock, Blocks.STONE.defaultBlockState());
            p.gameMode.destroyBlock(rock);
            check("an old tool mines, wears and has no handle of its own", t.getDamageValue() >= 77 && t.getDamageValue() <= 78 && handle(t) == null && ench(t).size() == 2);
            Joined j = anvil(p, t.copy(), st("alloygear:brass_handle"));
            check("an old tool takes a handle, keeps all it had, and gives no handle back", BRASS.equals(handle(j.out)) && ench(j.out).equals(ench(t)) && j.out.getHoverName().getString().equals("Veteran") && j.out.getOrDefault(DataComponents.REPAIR_COST, 0) == 3 && count(p, s -> s.is(it("create_wt:handle"))) == 0);
            clear(p);
            ItemStack b = wearOut(p, t.copy());
            check("an old tool breaks into its head too: " + data(p, b), broken(b) && data(p, b).contains("minecraft:mending") && data(p, b).contains("Veteran"));
            clear(p);
            if (it("thaumaturge:void_pickaxe") != Items.AIR) {
                ItemStack v = worn("thaumaturge:void_pickaxe", 50); int was = v.getDamageValue(); hand(p, v);
                v.setDamageValue(was - 1);
                check("void metal still mends itself a point at a time", v.getDamageValue() == was - 1);
                v.setDamageValue(0);
                check("and no faster", v.getDamageValue() == was - 1);
            }
            clear(p);
        });
    }

    static net.minecraft.nbt.CompoundTag parse(String s) { try { return net.minecraft.nbt.TagParser.parseTag(s); } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) { throw new RuntimeException(e); } }

    // ---------------------------------------------------------------- what the handles do
    static void bonuses() {
        String[][] at = {{"create_wt:handle", "generic.attack_speed"}, {"alloygear:bamboo_handle", "generic.movement_speed"}, {"alloygear:copper_handle", "player.submerged_mining_speed"}, {"alloygear:brass_handle", "player.block_interaction_range"}, {"alloygear:steel_handle", "generic.attack_damage"}};
        for (String[] h : at) {
            java.util.function.Function<ServerPlayer, Double> value = p -> p.getAttributeValue(BuiltInRegistries.ATTRIBUTE.getHolder(rl("minecraft:" + h[1])).orElseThrow());
            srv(p -> { clear(p); hand(p, st("alloygear:bronze_pickaxe")); }); sleep(200);
            double without = server(value);
            srv(p -> { ItemStack t = st("alloygear:bronze_pickaxe"); t.set(handleType(), rl(h[0])); hand(p, t); }); sleep(200);
            double with = server(value);
            srv(p -> hand(p, ItemStack.EMPTY)); sleep(200);
            check(h[0] + " raises " + h[1] + " from " + without + " to " + with, with > without && with - without < 0.6);
        }
        srv(p -> {
            clear(p);
            int[] wear = new int[2];
            for (int k = 0; k < 2; k++) for (int i = 0; i < 40; i++) {
                ItemStack t = st("alloygear:bronze_pickaxe"); if (k == 1) t.set(handleType(), rl("alloygear:treated_handle"));
                for (int n = 0; n < 100; n++) t.hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
                wear[k] += t.getDamageValue();
            }
            check("a treated handle spares about a tenth of the wear: " + wear[0] + " and " + wear[1], wear[0] == 4000 && wear[1] > 3480 && wear[1] < 3720);
            int[] xp = new int[2];
            for (int k = 0; k < 2; k++) for (int i = 0; i < 60; i++) {
                ItemStack t = st("alloygear:bronze_pickaxe"); if (k == 1) t.set(handleType(), rl("alloygear:arcane_handle"));
                hand(p, t);
                BlockPos ore = ModularTools.at.above(4);
                p.level().getEntitiesOfClass(ExperienceOrb.class, new AABB(ModularTools.at).inflate(24)).forEach(ExperienceOrb::discard);
                p.serverLevel().setBlockAndUpdate(ore, Blocks.LAPIS_ORE.defaultBlockState());
                p.gameMode.destroyBlock(ore);
                xp[k] += p.level().getEntitiesOfClass(ExperienceOrb.class, new AABB(ModularTools.at).inflate(24)).stream().mapToInt(ExperienceOrb::getValue).sum();
            }
            check("an arcane handle brings more experience from ore: " + xp[0] + " and " + xp[1], xp[0] > 100 && xp[1] > xp[0]);
            clear(p);
        });
    }

    // ---------------------------------------------------------------- every tool there is
    static void every() {
        srv(p -> {
            var type = BuiltInRegistries.RECIPE_TYPE.get(rl("alloygear:tool_assembly"));
            List<Item> handles = List.of(Ingredient.of(TagKey.create(Registries.ITEM, rl("alloygear:handles"))).getItems()).stream().map(ItemStack::getItem).toList();
            check("seven handles: " + handles, handles.size() == 7);
            var done = new java.util.TreeSet<String>(); var bad = new java.util.TreeMap<String, String>(); int joins = 0;
            for (var r : p.server.getRecipeManager().getRecipes()) {
                if (r.value().getType() != type) continue;
                var in = r.value().getIngredients();
                Item tool = r.value().getResultItem(p.registryAccess()).getItem();
                ItemStack head = in.get(0).getItems()[0];
                String name = BuiltInRegistries.ITEM.getKey(tool).toString();
                try {
                    ItemStack made = ItemStack.EMPTY;
                    for (Item h : handles) {
                        if (!in.get(1).test(new ItemStack(h))) continue;
                        clear(p);
                        Joined j = anvil(p, head.copyWithCount(1), new ItemStack(h));
                        need(j.out.is(tool) && BuiltInRegistries.ITEM.getKey(h).equals(handle(j.out)), "anvil with " + h + " gave " + j.out);
                        need(j.left.isEmpty() && j.right.isEmpty() && count(p, s -> true) == 0, "leftovers");
                        ItemStack fresh = new ItemStack(tool);
                        need(j.out.getMaxDamage() == fresh.getMaxDamage() && fresh.getMaxDamage() > 0, "durability");
                        made = j.out; joins++;
                    }
                    need(made.is(TagKey.create(Registries.ITEM, rl("alloygear:modular_tools"))), "tag");
                    made.set(DataComponents.CUSTOM_NAME, Component.literal("X")); ench(p, made, Enchantments.UNBREAKING, 2); ench(p, made, Enchantments.VANISHING_CURSE, 1);
                    var enchants = ench(made); int max = made.getMaxDamage();
                    clear(p);
                    ItemStack b = wearOut(p, made).copy();
                    need(broken(b) && count(p, s -> true) == 1, "broke into " + b);
                    need(anvil(p, b.copy(), new ItemStack(handles.get(0))).out.isEmpty(), "a broken head took a handle");
                    // lay what it takes, one by one, on a real depot
                    BlockPos d = depot(); p.serverLevel().setBlockAndUpdate(d, AllBlocks.DEPOT.getDefaultState());
                    clear(p); hand(p, b); click(p, d);
                    ItemStack metal = metal(p, d);
                    need(!metal.isEmpty(), "no metal repairs it");
                    hand(p, metal.copyWithCount(64)); for (int i = 0; i < 9; i++) click(p, d);
                    int used = 64 - p.getMainHandItem().getCount() + 1;
                    int cast = name.endsWith("shovel") ? 1 : name.endsWith("sword") || name.endsWith("hoe") || name.contains("bostrox") ? 2 : 3;
                    need(used == (cast + 1) / 2, "took " + used + " of " + cast);
                    ItemStack fixed = press(onDepot(p, d));
                    p.serverLevel().removeBlock(d, false);
                    need(repaired(fixed), "press gave " + fixed);
                    clear(p);
                    Item other = in.get(1).test(new ItemStack(handles.get(1))) ? handles.get(1) : handles.get(2);
                    ItemStack back = anvil(p, fixed, new ItemStack(other)).out;
                    need(back.is(tool) && back.getDamageValue() == 0 && back.getMaxDamage() == max && ench(back).equals(enchants) && back.getHoverName().getString().equals("X"), "came back as " + data(p, back));
                    done.add(name);
                } catch (IllegalStateException e) { bad.put(name, e.getMessage()); }
            }
            clear(p);
            var tagged = List.of(Ingredient.of(TagKey.create(Registries.ITEM, rl("alloygear:modular_tools"))).getItems());
            var only = new java.util.TreeSet<String>(); // repaired but no longer made: the old steel tools of Immersive Engineering
            for (ItemStack t : tagged) if (!done.contains(BuiltInRegistries.ITEM.getKey(t.getItem()).toString())) only.add(BuiltInRegistries.ITEM.getKey(t.getItem()).toString());
            check(done.size() + " tools joined (" + joins + " head and handle pairs), broken, repaired and joined again; failed: " + bad + ", repaired only: " + only, bad.isEmpty() && only.stream().allMatch(s -> s.startsWith("immersiveengineering:")) && done.size() >= 60);
        });
    }

    static void need(boolean ok, String why) { if (!ok) throw new IllegalStateException(why); }

    /** Finds the metal by trying: the first item the head on the depot accepts (one is laid on). */
    static ItemStack metal(ServerPlayer p, BlockPos d) {
        for (Item i : METALS.isEmpty() ? METALS = BuiltInRegistries.ITEM.stream().filter(x -> { String s = BuiltInRegistries.ITEM.getKey(x).toString(); return s.contains("ingot") || s.endsWith(":diamond") || s.contains("bostrox") || new ItemStack(x).getTags().anyMatch(t -> t.location().getPath().startsWith("ingots/")); }).toList() : METALS) {
            ItemStack s = new ItemStack(i, 2); hand(p, s);
            ItemStack on = onDepot(p, d).copy();
            if (!laidOn(p, d, s)) { if (!ItemStack.isSameItemSameComponents(onDepot(p, d), on)) BlockEntityBehaviour.get(p.level(), d, DepotBehaviour.TYPE).setHeldItem(new TransportedItemStack(on)); continue; }
            return s;
        }
        return ItemStack.EMPTY;
    }
    static List<Item> METALS = List.of();
    static boolean laidOn(ServerPlayer p, BlockPos d, ItemStack s) { click(p, d); return !laid(p, onDepot(p, d)).equals("0"); }

    static void recipes() {
        srv(p -> {
            var all = p.server.getRecipeManager().getRecipes();
            long table = all.stream().filter(r -> r.id().getPath().startsWith("casting/assembly")).count();
            check("the old crafting-table recipes are gone: " + table, table == 0);
            if (it("ars_nouveau:source_gem") != Items.AIR) check("the arcane handle is imbued", recipe(p, "convergence:handles/arcane") != null);
            for (String m : new String[]{"copper", "brass", "steel"}) check("the " + m + " handle has a recipe", recipe(p, "convergence:handles/" + m) != null);
            if (it("occultism:ritual_dummy/repair_tools") != Items.AIR || recipe(p, "occultism:ritual/repair_tools") != null) {
                var r = (com.klikli_dev.occultism.crafting.recipe.RitualRecipe) recipe(p, "occultism:ritual/repair_tools");
                check("Occultism's repair ritual takes shears, not our tools", r.getActivationItem().test(new ItemStack(Items.WOODEN_PICKAXE)) && !r.getActivationItem().test(st("alloygear:bronze_pickaxe")));
            }
        });
    }

    // ---------------------------------------------------------------- looks
    static void looks() {
        srv(p -> {
            clear(p);
            String[] heads = {"alloygear:bronze_pickaxe", "alloygear:brass_sword", "minecraft:diamond_axe", "minecraft:iron_shovel", "minecraft:netherite_hoe", "create_wt:steel_glaive", "create_wt:brass_katana", "create_wt:iron_hammer", "create_wt:copper_mace"};
            int i = 0;
            for (String s : heads) {
                ItemStack b = wearOut(p, st(s)).copy();
                p.getInventory().clearContent();
                KEEP.add(b);
                i++;
            }
            i = 0;
            for (ItemStack b : KEEP) p.getInventory().items.set(9 + i++, b);
            i = 0;
            for (String s : new String[]{"create_wt:handle", "alloygear:bamboo_handle", "alloygear:treated_handle", "alloygear:copper_handle", "alloygear:brass_handle", "alloygear:steel_handle", "alloygear:arcane_handle"}) p.getInventory().items.set(18 + i++, st(s));
            ItemStack t = worn("alloygear:bronze_pickaxe", 100); t.set(handleType(), BRASS); ench(p, t, Enchantments.EFFICIENCY, 3);
            p.getInventory().items.set(1, t);
            ItemStack rich = t.copy(); hand(p, ItemStack.EMPTY); p.getInventory().selected = 8;
            p.getInventory().items.set(8, rich);
            for (int k = 0; k < 3000 && !p.getMainHandItem().isEmpty(); k++) p.getMainHandItem().hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
        });
        srv(p -> p.inventoryMenu.sendAllDataToRemote()); // the sweeps clear slots in the tick that Minecraft announced them
        check("the client has the same heads", until(() -> mc.player.getInventory().items.stream().filter(ModularTools::broken).count() == 10, 8000));
        run(() -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        sleep(2500);
        shot("modular_inventory");
        List<ItemStack> show = client(() -> mc.player.getInventory().items.stream().filter(s -> !s.isEmpty()).map(ItemStack::copy).toList());
        List<List<String>> tips = client(() -> show.stream().map(s -> s.getTooltipLines(Item.TooltipContext.of(mc.level), mc.player, net.minecraft.world.item.TooltipFlag.NORMAL).stream().map(Component::getString).toList()).toList());
        for (var l : tips) log("TIP " + String.join(" | ", l));
        check("no untranslated text in tooltips", tips.stream().flatMap(List::stream).noneMatch(s -> s.contains("alloygear.") || s.contains("%s")));
        run(() -> { if (mc.screen != null) mc.screen.onClose(); });
        try {
            for (String c : new String[]{"tool_assembly", "press_repair"}) {
                long n = client(() -> dev.emi.emi.api.EmiApi.getRecipeManager().getRecipes().stream().filter(r -> r.getCategory().getId().equals(rl("alloygear:" + c))).count());
                check("EMI has " + n + " pages of " + c, n >= 60);
            }
            var wrong = client(() -> dev.emi.emi.api.EmiApi.getRecipeManager().getRecipes().stream().filter(r -> r.getClass().getSimpleName().matches("EmiAnvilRecipe|EmiAnvilRepairItemRecipe|EmiRepairItemRecipe|EmiGrindstoneRecipe")
                    && r.getOutputs().stream().anyMatch(s -> s.getItemStack().is(TagKey.create(Registries.ITEM, rl("alloygear:modular_tools"))))).map(r -> r.getClass().getSimpleName() + " " + r.getId()).limit(5).toList());
            check("EMI promises no other repair: " + wrong, wrong.isEmpty());
            run(() -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
            sleep(1500);
            run(() -> { dev.emi.emi.api.EmiApi.displayRecipes(dev.emi.emi.api.stack.EmiStack.of(st("alloygear:bronze_pickaxe"))); });
            sleep(1500); shot("modular_emi_join");
            ItemStack b = show.stream().filter(ModularTools::broken).findFirst().orElse(ItemStack.EMPTY);
            run(() -> dev.emi.emi.api.EmiApi.displayUses(dev.emi.emi.api.stack.EmiStack.of(b)));
            sleep(1500); shot("modular_emi_repair");
        } catch (NoClassDefFoundError e) { log("no EMI"); }
    }
    static final List<ItemStack> KEEP = new ArrayList<>();
}
