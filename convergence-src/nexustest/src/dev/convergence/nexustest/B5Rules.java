package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.worldrules.MiningPower;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import sfiomn.legendarysurvivaloverhaul.api.thirst.HydrationEnum;
import sfiomn.legendarysurvivaloverhaul.api.thirst.ThirstUtil;
import sfiomn.legendarysurvivaloverhaul.common.items.drink.CanteenItem;

/** Brief 5: the urn and the canteens, own animals and spells, mining power and wolfram. */
final class B5Rules {
    static BlockPos urn;

    static net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> ench(ServerPlayer p, String id) { return p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(ResourceLocation.parse(id)).orElse(null); }
    static ItemStack click(ServerPlayer p, ItemStack s, BlockPos at) {
        p.setItemInHand(InteractionHand.MAIN_HAND, s);
        p.gameMode.useItemOn(p, p.serverLevel(), s, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.NORTH, at, false));
        return p.getMainHandItem();
    }
    static String state(ServerPlayer p, ItemStack s) { return ThirstUtil.getCapacityTag(s) + "/" + ((CanteenItem) s.getItem()).getMaxCapacity(s, p.level()) + " " + ThirstUtil.getHydrationEnumTag(s); }
    static boolean full(ServerPlayer p, ItemStack s) { return ThirstUtil.getCapacityTag(s) == ((CanteenItem) s.getItem()).getMaxCapacity(s, p.level()) && ThirstUtil.getHydrationEnumTag(s) == HydrationEnum.PURIFIED; }

    static void main() {
        create(); close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); urn = p.blockPosition().offset(0, 0, 3); p.serverLevel().setBlock(urn, B5.b("thaumaturge:everfull_urn").defaultBlockState(), 3); });
        sleep(4000);
        srv(p -> check("there is an urn", BuiltInRegistries.BLOCK.getKey(p.serverLevel().getBlockState(urn).getBlock()).getPath().contains("urn")));
        for (String id : List.of("canteen", "large_canteen")) srv(p -> {
            String full = "legendarysurvivaloverhaul:" + id;
            ItemStack s = click(p, item(full, 1), urn);
            check(id + " empty: " + state(p, s), full(p, s));
            s = item(full, 1); ThirstUtil.setCapacityTag(s, 2); ThirstUtil.setHydrationEnumTag(s, HydrationEnum.PURIFIED); s = click(p, s, urn);
            check(id + " partly full: " + state(p, s), full(p, s));
            s = item(full, 1); ThirstUtil.setCapacityTag(s, 3); ThirstUtil.setHydrationEnumTag(s, HydrationEnum.NORMAL); s = click(p, s, urn);
            check(id + " with dirty water: " + state(p, s), full(p, s));
            s = item(full, 1); int most = ((CanteenItem) s.getItem()).getMaxCapacity(s, p.level()); ThirstUtil.setCapacityTag(s, most); ThirstUtil.setHydrationEnumTag(s, HydrationEnum.PURIFIED);
            ItemStack before = s.copy(); s = click(p, s, urn);
            check(id + " full and pure is left alone", ItemStack.matches(before, s));
            // everything on it stays
            s = item(full, 1); s.set(DataComponents.CUSTOM_NAME, Component.literal("Old Friend"));
            var res = p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().filter(h -> h.key().location().getPath().contains("reservoir")).findFirst().orElse(null);
            check("the Reservoir enchantment is there", res != null);
            if (res != null) s.enchant(res, 2);
            s.enchant(ench(p, "minecraft:unbreaking"), 1);
            var e0 = s.get(DataComponents.ENCHANTMENTS); s = click(p, s, urn);
            check(id + " with Reservoir holds more: " + state(p, s) + " against " + most, full(p, s) && ThirstUtil.getCapacityTag(s) > most);
            check(id + " keeps name and enchantments", s.getHoverName().getString().equals("Old Friend") && e0.equals(s.get(DataComponents.ENCHANTMENTS)) && s.getCount() == 1);
        });
        // the canteens have emptied it, and this land has no aura to fill it again
        srv(p -> { var l = p.serverLevel(); var u = l.getBlockState(urn); l.removeBlock(urn, false); l.setBlock(urn, u, 3); var be = (com.leclowndu93150.thaumaturge.content.device.BlockEntityEverfullUrn) l.getBlockEntity(urn); be.getTank().setFluid(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1000)); });
        srv(p -> { p.getInventory().clearContent(); ItemStack s = click(p, item("minecraft:glass_bottle", 1), urn); check("a glass bottle as before: " + s, s.is(net.minecraft.world.item.Items.POTION)); p.getInventory().clearContent(); });
        sleep(3000);
        srv(p -> { ItemStack s = click(p, item("minecraft:bucket", 1), urn); check("a bucket as before: " + s, s.is(net.minecraft.world.item.Items.WATER_BUCKET)); p.getInventory().clearContent(); });
        srv(p -> { var h = p.serverLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK, urn, Direction.UP); log("the urn for pipes: " + (h == null ? "none" : h.getFluidInTank(0))); });
        pets();
        mining();
    }

    static net.minecraft.world.damagesource.DamageSource by(ServerPlayer p, String type, net.minecraft.world.entity.Entity direct, net.minecraft.world.entity.Entity cause) {
        return new net.minecraft.world.damagesource.DamageSource(p.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse(type))), direct, cause);
    }

    static float hurt(LivingEntity e, net.minecraft.world.damagesource.DamageSource s) { e.invulnerableTime = 0; e.setHealth(e.getMaxHealth()); e.hurt(s, 3); return e.getMaxHealth() - e.getHealth(); }

    static void pets() {
        srv(p -> {
            var l = p.serverLevel();
            var mine = (TamableAnimal) EntityType.WOLF.spawn(l, p.blockPosition().offset(2, 0, 0), MobSpawnType.COMMAND); mine.tame(p); mine.setNoAi(true);
            var other = (TamableAnimal) EntityType.WOLF.spawn(l, p.blockPosition().offset(-2, 0, 0), MobSpawnType.COMMAND); other.setOwnerUUID(java.util.UUID.randomUUID()); other.setTame(true, false); other.setNoAi(true);
            var wild = EntityType.PIG.spawn(l, p.blockPosition().offset(0, 0, -3), MobSpawnType.COMMAND); wild.setNoAi(true);
            var arrow = new net.minecraft.world.entity.projectile.Snowball(l, p);
            for (String t : List.of("irons_spellbooks:fire_magic", "irons_spellbooks:ice_magic", "irons_spellbooks:lightning_magic", "irons_spellbooks:fire_field", "ars_nouveau:spell", "thaumaturge:focus_fire", "minecraft:indirect_magic")) {
                check(t + " spares my wolf", hurt(mine, by(p, t, p, p)) == 0 && hurt(mine, by(p, t, arrow, p)) == 0);
                check(t + " hurts another's wolf and a pig", hurt(other, by(p, t, p, p)) > 0 && hurt(wild, by(p, t, p, p)) > 0);
            }
            check("a sword still hurts my wolf", hurt(mine, p.damageSources().playerAttack(p)) > 0);
            check("the spell of a pig hurts my wolf", hurt(mine, by(p, "irons_spellbooks:fire_magic", wild, wild)) > 0);
            // what a spell leaves behind
            hurt(mine, by(p, "irons_spellbooks:fire_magic", p, p)); mine.igniteForSeconds(8); mine.setTicksFrozen(200); mine.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200), p);
            hurt(wild, by(p, "irons_spellbooks:fire_magic", p, p)); wild.igniteForSeconds(8);
            p.getPersistentData().putUUID("b5mine", mine.getUUID()); p.getPersistentData().putUUID("b5wild", wild.getUUID());
        });
        sleep(400);
        srv(p -> {
            var mine = (LivingEntity) p.serverLevel().getEntity(p.getPersistentData().getUUID("b5mine")); var wild = (LivingEntity) p.serverLevel().getEntity(p.getPersistentData().getUUID("b5wild"));
            check("no fire, frost or slowness on my wolf: " + mine.getRemainingFireTicks() + " " + mine.getTicksFrozen() + " " + mine.getActiveEffects(), mine.getRemainingFireTicks() <= 0 && mine.getTicksFrozen() < 20 && !mine.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));
            check("the pig burns", wild.getRemainingFireTicks() > 0);
            p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(20), x -> x != p).forEach(net.minecraft.world.entity.Entity::discard);
        });
        // the spells themselves, cast by the player at the wolf in front of them
        for (String s : List.of("fireball", "magic_missile", "icicle", "lightning_bolt", "fire_breath", "shockwave", "firebolt", "blood_needles")) cast(s);
    }

    static void cast(String spell) {
        srv(p -> {
            p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Entity.class, p.getBoundingBox().inflate(30), x -> x != p).forEach(net.minecraft.world.entity.Entity::discard);
            p.teleportTo(p.serverLevel(), p.getX(), p.getY(), p.getZ(), 90, 8);
            var mine = (TamableAnimal) EntityType.WOLF.spawn(p.serverLevel(), p.blockPosition().offset(-4, 0, 0), MobSpawnType.COMMAND); mine.tame(p); mine.setNoAi(true); mine.setHealth(mine.getMaxHealth());
            var pig = EntityType.COW.spawn(p.serverLevel(), p.blockPosition().offset(-4, 0, 1), MobSpawnType.COMMAND); pig.setNoAi(true);
            p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "cast @s irons_spellbooks:" + spell + " 3");
        });
        sleep(4000);
        srv(p -> {
            var w = p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.animal.Wolf.class, p.getBoundingBox().inflate(40)); var c = p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.animal.Cow.class, p.getBoundingBox().inflate(40));
            String cow = c.isEmpty() ? "dead" : c.get(0).getHealth() + "/" + c.get(0).getMaxHealth();
            check(spell + " cast at my wolf: " + (w.isEmpty() ? "dead" : w.get(0).getHealth() + "/" + w.get(0).getMaxHealth()) + ", the cow beside it " + cow, !w.isEmpty() && w.get(0).getHealth() >= w.get(0).getMaxHealth() && w.get(0).getRemainingFireTicks() <= 0);
        });
    }

    static void mining() {
        ItemStack wolfram = item("subterrous:wolfram_pickaxe", 1);
        Block ore = B5.b("irons_spellbooks:mithril_ore"), deep = B5.b("irons_spellbooks:deepslate_mithril_ore");
        srv(p -> {
            for (Block b : List.of(ore, deep)) {
                check("wolfram gets " + b, wolfram.isCorrectToolForDrops(b.defaultBlockState()) && !item("minecraft:diamond_pickaxe", 1).isCorrectToolForDrops(b.defaultBlockState()));
                var d = Block.getDrops(b.defaultBlockState(), p.serverLevel(), p.blockPosition(), null, p, wolfram); check("and it drops " + d, !d.isEmpty());
                // by hand, in survival
                BlockPos at = p.blockPosition().offset(0, 1, 2); p.serverLevel().setBlock(at, b.defaultBlockState(), 3); p.setItemInHand(InteractionHand.MAIN_HAND, wolfram.copy());
                p.gameMode.destroyBlock(at); var got = p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(at).inflate(3)); check("mined it lies there: " + got.stream().map(x -> x.getItem().toString()).toList(), !got.isEmpty()); got.forEach(net.minecraft.world.entity.Entity::discard);
            }
            StringBuilder more = new StringBuilder(); int n = 0;
            for (Block b : BuiltInRegistries.BLOCK) if (MiningPower.of(b.defaultBlockState()) >= 5 && wolfram.isCorrectToolForDrops(b.defaultBlockState())) { n++; more.append(BuiltInRegistries.BLOCK.getKey(b)).append(' '); }
            check("of what netherite is asked for, wolfram gets only: " + more, n == 2);
            check("speed on the ore is that of the pickaxe: " + wolfram.getDestroySpeed(ore.defaultBlockState()) + " " + wolfram.getDestroySpeed(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()), wolfram.getDestroySpeed(ore.defaultBlockState()) == wolfram.getDestroySpeed(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()));
        });
        run(() -> {
            int n = 0, bad = 0;
            for (Item i : BuiltInRegistries.ITEM) {
                ItemStack s = new ItemStack(i);
                if (!MiningPower.pickaxe(s)) continue;
                n++; var tip = s.getTooltipLines(Item.TooltipContext.of(mc.level), mc.player, TooltipFlag.NORMAL).stream().map(Component::getString).filter(x -> x.startsWith("Mining Power") || x.startsWith("Also mines")).toList();
                log("pickaxe " + BuiltInRegistries.ITEM.getKey(i) + " " + tip); if (tip.isEmpty() || tip.stream().filter(x -> x.startsWith("Mining Power")).count() != 1) bad++;
            }
            check(n + " pickaxes, " + bad + " without exactly one line", n > 5 && bad == 0);
            for (String[] w : new String[][]{{"minecraft:wooden_pickaxe", "1"}, {"minecraft:stone_pickaxe", "2"}, {"minecraft:iron_pickaxe", "3"}, {"minecraft:diamond_pickaxe", "4"}, {"minecraft:netherite_pickaxe", "5"}, {"subterrous:wolfram_pickaxe", "4"}})
                check(w[0] + " has " + w[1], MiningPower.of(item(w[0], 1)).level() == Integer.parseInt(w[1]));
            for (String[] w : new String[][]{{"minecraft:stone", "1"}, {"minecraft:iron_ore", "2"}, {"minecraft:diamond_ore", "3"}, {"minecraft:obsidian", "4"}, {"minecraft:dirt", "0"}, {"irons_spellbooks:mithril_ore", "5"}})
                check(w[0] + " needs " + w[1] + ": " + MiningPower.of(B5.b(w[0]).defaultBlockState()), MiningPower.of(B5.b(w[0]).defaultBlockState()) == Integer.parseInt(w[1]));
        });
        srv(p -> { BlockPos at = p.blockPosition().offset(0, 1, 3); p.serverLevel().setBlock(at, ore.defaultBlockState(), 3); p.getInventory().clearContent(); p.setItemInHand(InteractionHand.MAIN_HAND, wolfram.copy()); });
        BlockPos at = server(p -> p.blockPosition().offset(0, 1, 3)); B5.look(server(p -> p.position()), at); shot("b5_jade_wolfram");
        srv(p -> p.setItemInHand(InteractionHand.MAIN_HAND, item("minecraft:iron_pickaxe", 1))); sleep(1200); shot("b5_jade_iron");
    }
}
