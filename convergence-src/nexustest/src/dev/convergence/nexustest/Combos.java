package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.simibubi.create.content.kinetics.crafter.MechanicalCraftingRecipe;
import com.simibubi.create.content.kinetics.crafter.RecipeGridHandler;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import top.theillusivec4.curios.api.CuriosApi;

/** The combined weapons and accessories (mod "combine"): each is there, comes out of the crafters with what its parts carried, hits, uses its ability
 *  and leaves friends alone; each accessory does what its parts did and never stacks with them. Parts: craft, weapons, curios, looks. */
final class Combos {
    private static final Map<Integer, Double> SWING = new ConcurrentHashMap<>(), EFFECT = new ConcurrentHashMap<>();
    private static final double Y = -60;
    private static JsonObject data;

    static void main() throws Exception {
        try (var in = new InputStreamReader(net.neoforged.fml.ModList.get().getModFileById("combine").getFile().findResource("combine_fusions.json").toUri().toURL().openStream(), StandardCharsets.UTF_8)) {
            data = JsonParser.parseReader(in).getAsJsonObject();
        }
        if (System.getProperty("nexustest.part", "").equals("dedicated")) { dedicated(); return; }
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> {
            if (e.getSource().getEntity() instanceof ServerPlayer && !(e.getEntity() instanceof ServerPlayer))
                (e.getSource().typeHolder().is(ResourceLocation.parse("combine:strike")) ? EFFECT : SWING).merge(e.getEntity().getId(), (double) e.getNewDamage(), Double::sum);
        });
        create();
        close();
        srv(p -> {
            p.server.setDifficulty(Difficulty.NORMAL, true);
            p.serverLevel().setDayTime(1000);
            p.getAbilities().invulnerable = true; p.onUpdateAbilities();
        });
        String part = System.getProperty("nexustest.part", "");
        if (part.isEmpty() || part.contains("craft")) craft();
        if (part.isEmpty() || part.contains("weapons")) for (var w : data.getAsJsonArray("weapons")) try { weapon(w.getAsJsonObject()); } catch (RuntimeException x) { log("trouble " + x); x.printStackTrace(); check(w.getAsJsonObject().get("id") + " runs without an error: " + x, false); }
        if (part.isEmpty() || part.contains("curios")) curios();
        if (part.contains("looks")) looks();
    }

    // ------------------------------------------------------------ crafting
    private static RecipeGridHandler.GroupedItems crafters(int w, int t, List<ItemStack> grid) {
        RecipeGridHandler.GroupedItems all = null;
        for (int y = 0; y < t; y++) {
            RecipeGridHandler.GroupedItems row = null;
            for (int x = w - 1; x >= 0; x--) {
                var one = new RecipeGridHandler.GroupedItems(grid.get(y * w + x));
                if (row != null) row.mergeOnto(one, net.createmod.catnip.math.Pointing.LEFT);
                row = one;
            }
            if (all != null) all.mergeOnto(row, net.createmod.catnip.math.Pointing.DOWN);
            all = row;
        }
        return all;
    }
    private static List<JsonObject> all() {
        List<JsonObject> l = new ArrayList<>();
        data.getAsJsonArray("weapons").forEach(e -> l.add(e.getAsJsonObject()));
        data.getAsJsonArray("curios").forEach(e -> l.add(e.getAsJsonObject()));
        return l;
    }
    private static int level(ServerPlayer p, net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> k, ItemStack s) {
        return EnchantmentHelper.getTagEnchantmentLevel(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(k), s);
    }

    private static void craft() {
        for (JsonObject o : all()) {
            String id = "combine:" + o.get("id").getAsString();
            check(id + " has a model", client(() -> mc.getItemRenderer().getModel(item(id, 1), null, null, 0) != mc.getModelManager().getMissingModel()));
            String bad = server(p -> {
                var h = p.server.getRecipeManager().byKey(ResourceLocation.parse("convergence:combine/" + o.get("id").getAsString())).orElse(null);
                if (h == null) return "no recipe";
                if (!(h.value() instanceof MechanicalCraftingRecipe r)) return "not a crafter recipe";
                List<ItemStack> grid = new ArrayList<>();
                int n = 0;
                var parents = o.getAsJsonArray("slots");
                java.util.Set<String> parentIds = new java.util.HashSet<>();
                parents.forEach(s -> s.getAsJsonArray().forEach(i -> parentIds.add(i.getAsString())));
                boolean weapon = o.has("kind"), bow = weapon && o.get("kind").getAsString().equals("bow");
                var ench = p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                for (Ingredient i : r.getIngredients()) {
                    ItemStack s = i.isEmpty() ? ItemStack.EMPTY : i.getItems()[0].copyWithCount(1);
                    if (!s.isEmpty() && parentIds.contains(BuiltInRegistries.ITEM.getKey(s.getItem()).toString()) && weapon) {
                        if (n == 0) s.enchant(ench.getOrThrow(bow ? Enchantments.POWER : Enchantments.SHARPNESS), 3);
                        if (n == 1) { s.enchant(ench.getOrThrow(bow ? Enchantments.POWER : Enchantments.SHARPNESS), 5); s.enchant(ench.getOrThrow(Enchantments.LOOTING), 2); }
                        n++;
                    }
                    grid.add(s);
                }
                ItemStack out = RecipeGridHandler.tryToApplyRecipe(p.level(), crafters(r.getWidth(), r.getHeight(), grid));
                if (out == null || out.isEmpty() || !BuiltInRegistries.ITEM.getKey(out.getItem()).toString().equals(id)) return "the crafters give " + out;
                if (weapon && level(p, bow ? Enchantments.POWER : Enchantments.SHARPNESS, out) != 5) return "enchantments are lost: " + out.getTagEnchantments();
                if (weapon && !bow && !o.get("kind").getAsString().equals("gun") && level(p, Enchantments.LOOTING, out) != 2) return "Looting is lost";
                if (!weapon) {
                    var c = out.getComponents().stream().filter(x -> String.valueOf(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(x.type())).equals("combine:parts")).findFirst().orElse(null);
                    if (c == null) return "it does not know its parts";
                }
                return "";
            });
            check(id + " comes out of the crafters with what its parts carried " + bad, bad.isEmpty());
        }
        for (JsonObject o : all()) for (var l : tooltip("combine:" + o.get("id").getAsString())) if (l.contains("item.combine") || l.contains("combine.")) check(o.get("id") + " has all its texts: " + l, false);
        log("tooltip " + tooltip("combine:cinderjaw") + tooltip("combine:signet_of_accord"));
    }
    private static List<String> tooltip(String id) {
        return client(() -> item(id, 1).getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player, net.minecraft.world.item.TooltipFlag.NORMAL).stream().map(net.minecraft.network.chat.Component::getString).toList());
    }

    // ------------------------------------------------------------ weapons
    private static int foe, near, villager, wolf;

    private static Mob spawn(ServerPlayer p, EntityType<? extends Mob> t, double x, double z, double health) {
        Mob m = t.create(p.serverLevel());
        m.moveTo(x, Y, z, 180, 0);
        m.setNoAi(true); m.setPersistenceRequired(); m.setSilent(true);
        var a = m.getAttribute(Attributes.MAX_HEALTH); a.setBaseValue(health); m.setHealth((float) health);
        m.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        p.serverLevel().addFreshEntity(m);
        return m;
    }
    private static void clear() { srv(p -> { List<net.minecraft.world.entity.Entity> l = new ArrayList<>(); p.serverLevel().getAllEntities().forEach(e -> { if (e != null && e != p) l.add(e); }); l.forEach(net.minecraft.world.entity.Entity::discard); }); }
    private static void stage(boolean friends) {
        clear();
        srv(p -> {
            p.teleportTo(p.serverLevel(), .5, Y, .5, 0, 8);
            foe = spawn(p, EntityType.HUSK, .5, 3.2, 100000).getId();
            near = spawn(p, EntityType.HUSK, 2.4, 4.6, 100000).getId();
            spawn(p, EntityType.HUSK, -1.8, 5.4, 100000);
            if (friends) {
                villager = spawn(p, EntityType.VILLAGER, -1.6, 2.6, 1000).getId();
                var w = (net.minecraft.world.entity.animal.Wolf) spawn(p, EntityType.WOLF, 1.9, 2.2, 1000);
                w.tame(p); wolf = w.getId();
            }
            p.setHealth(p.getMaxHealth()); p.getFoodData().setFoodLevel(20);
            p.getCooldowns().tick();
        });
        sleep(400);
        SWING.clear(); EFFECT.clear();
    }
    private static double sum(Map<Integer, Double> m, int id) { return m.getOrDefault(id, 0.0); }

    private static void weapon(JsonObject o) {
        String id = "combine:" + o.get("id").getAsString(), kind = o.get("kind").getAsString();
        srv(p -> { p.getInventory().clearContent(); p.getInventory().selected = 0; p.setItemInHand(InteractionHand.MAIN_HAND, item(id, 1)); p.getInventory().add(new ItemStack(Items.ARROW, 64)); });
        run(() -> { mc.player.getInventory().selected = 0; mc.options.setCameraType(CameraType.FIRST_PERSON); });
        stage(true);
        sleep(900);
        if (o.get("durability").getAsInt() == 0) check(id + " never wears out, and two of them do not become one", server(p -> {
            ItemStack a = item(id, 1);
            return !a.isDamageableItem() && a.isEnchantable() && a.getMaxStackSize() == 1 && p.server.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, net.minecraft.world.item.crafting.CraftingInput.of(2, 1, List.of(a, a.copy())), p.level()).isEmpty();
        }));
        check(id + " is in the hand", client(() -> mc.player.getMainHandItem().is(item(id, 1).getItem())));
        long start = System.currentTimeMillis();
        if (kind.equals("bow")) {
            for (int i = 0; i < 4; i++) {
                run(() -> { mc.options.keyUse.setDown(true); mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); });
                sleep(1150);
                if (i == 0) shot("w_" + o.get("id").getAsString() + "_1");
                run(() -> { mc.options.keyUse.setDown(false); mc.gameMode.releaseUsingItem(mc.player); });
                sleep(i == 3 ? 60 : 250);
                if (i > 1) shot("w_" + o.get("id").getAsString() + "_" + i);
            }
        } else if (kind.equals("gun")) {
            run(() -> { mc.options.keyUse.setDown(true); mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); });
            sleep(1500);
            shot("w_" + o.get("id").getAsString() + "_1");
            boolean hot = until(() -> mc.player.getCooldowns().isOnCooldown(mc.player.getMainHandItem().getItem()), 16000);
            run(() -> mc.options.keyUse.setDown(false));
            check(id + " gets too hot and must cool", hot);
            shot("w_" + o.get("id").getAsString() + "_2");
        } else {
            for (int i = 0; System.currentTimeMillis() - start < 7000; i++) {
                until(() -> mc.player.getAttackStrengthScale(0) >= 1, 3000);
                run(() -> { var t = mc.level.getEntity(foe); if (t != null) mc.gameMode.attack(mc.player, t); mc.player.swing(InteractionHand.MAIN_HAND); });
                if (i == 2 || i == 3) { sleep(90); run(() -> net.minecraft.client.Screenshot.grab(mc.gameDirectory, "w_" + o.get("id").getAsString() + "_" + (i(o, 0)) + ".png", mc.getMainRenderTarget(), c -> {})); }
                sleep(60);
            }
        }
        double s = (System.currentTimeMillis() - start) / 1000.0;
        sleep(700);
        log(String.format("NUMBERS %s: %.1f a second on one foe (%.1f swings, %.1f effects), %.1f on the one beside", id, (sum(SWING, foe) + sum(EFFECT, foe)) / s, sum(SWING, foe) / s, sum(EFFECT, foe) / s, (sum(SWING, near) + sum(EFFECT, near)) / s));
        check(id + " hits", sum(SWING, foe) + sum(EFFECT, foe) > 0);
        if (!id.endsWith("bloodrite")) check(id + " does more than hit: " + sum(EFFECT, foe) + " and " + sum(EFFECT, near), sum(EFFECT, foe) + sum(EFFECT, near) > 0);
        friends(id);

        if (o.has("ability")) {
            String what = o.getAsJsonObject("ability").get("do").getAsString();
            if (what.equals("rite")) check(id + " has collected blood", client(() -> mc.player.getMainHandItem().getComponents().stream().anyMatch(c -> c.toString().contains("combine:charge") && !c.value().equals(0))));
            stage(true);
            run(() -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            sleep(300);
            run(() -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND));
            boolean cools = until(() -> mc.player.getCooldowns().isOnCooldown(mc.player.getMainHandItem().getItem()), 1500);
            check(id + " " + what + " starts and must wait afterwards", cools);
            sleep(what.equals("nova") || what.equals("dash") || what.equals("riftstep") ? 40 : what.equals("slam") ? 1250 : what.equals("converge") ? 900 : what.equals("meteors") ? 950 : 380);
            run(() -> net.minecraft.client.Screenshot.grab(mc.gameDirectory, "a_" + o.get("id").getAsString() + "_1.png", mc.getMainRenderTarget(), c -> {}));
            sleep(what.equals("converge") ? 1000 : 350);
            run(() -> net.minecraft.client.Screenshot.grab(mc.gameDirectory, "a_" + o.get("id").getAsString() + "_2.png", mc.getMainRenderTarget(), c -> {}));
            sleep(what.equals("storm") || what.equals("orbit") || what.equals("vortex") ? 4000 : 1800);
            double all = EFFECT.values().stream().mapToDouble(x -> x).sum();
            log(String.format("NUMBERS %s ability %s: %.0f on one foe, %.0f on all", id, what, sum(EFFECT, foe), all));
            check(id + " " + what + " hurts: " + all, all > 0);
            friends(id + " " + what);
            check(id + " leaves the player where it can stand", server(p -> p.isAlive() && p.serverLevel().noCollision(p)));
        }
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
    }
    private static int shots;
    private static int i(JsonObject o, int n) { return 1 + (shots++ & 1); }
    private static void friends(String id) {
        double v = sum(EFFECT, villager) + sum(SWING, villager), w = sum(EFFECT, wolf) + sum(SWING, wolf);
        check(id + " leaves a villager and the own wolf alone: " + v + ", " + w, v + w == 0);
    }

    // ------------------------------------------------------------ accessories
    private static void wear(ServerPlayer p, String slot, int i, ItemStack s) { CuriosApi.getCuriosInventory(p).orElseThrow().setEquippedCurio(slot, i, s); }
    /** Asks the slot itself, as every screen does. */
    private static boolean fits(ServerPlayer p, String slot, int i, String id) { return CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler(slot).orElseThrow().getStacks().isItemValid(i, item(id, 1)); }
    private static double attr(ServerPlayer p, String id) { var a = BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(id)).map(p::getAttribute).orElse(null); return a == null ? Double.NaN : a.getValue(); }
    /** Attributes by their value, as a map, to compare a combined accessory with its parts worn one by one. */
    private static Map<String, Double> attrs(ServerPlayer p) {
        Map<String, Double> m = new java.util.TreeMap<>();
        BuiltInRegistries.ATTRIBUTE.holders().forEach(h -> { var a = p.getAttribute(h); if (a != null) m.put(h.key().location().toString(), a.getValue()); });
        return m;
    }
    private static void bare() { srv(p -> CuriosApi.getCuriosInventory(p).orElseThrow().getCurios().values().forEach(h -> { for (int i = 0; i < h.getSlots(); i++) h.getStacks().setStackInSlot(i, ItemStack.EMPTY); })); sleep(700); }

    private static void curios() {
        clear();
        srv(p -> { p.getInventory().clearContent(); p.teleportTo(p.serverLevel(), .5, Y, .5, 0, 8); });
        for (var e : data.getAsJsonArray("curios")) {
            JsonObject o = e.getAsJsonObject();
            String id = "combine:" + o.get("id").getAsString(), slot = o.get("slot").getAsString();
            bare();
            var before = server(Combos::attrs);
            check(id + " fits its slot " + slot, server(p -> fits(p, slot, 0, id)));
            srv(p -> wear(p, slot, 0, item(id, 1)));
            sleep(900);
            var after = server(Combos::attrs);
            StringBuilder diff = new StringBuilder();
            after.forEach((k, v) -> { double d = v - before.getOrDefault(k, 0.0); if (Math.abs(d) > 1e-6) diff.append(k).append(' ').append(String.format("%+.3f", d)).append(", "); });
            log("NUMBERS " + id + " gives " + diff);
            List<String> twice = server(p -> {
                List<String> l = new ArrayList<>();
                int free = slot.equals("ring") ? 1 : 0;
                for (var s : o.getAsJsonArray("slots")) for (var i : s.getAsJsonArray()) {
                    var kinds = CuriosApi.getItemStackSlots(item(i.getAsString(), 1), p).keySet();
                    if (!s.getAsJsonArray().get(0).equals(i)) continue; // the made item takes the first of each choice
                    for (String k : kinds) if (k.equals("ring") && fits(p, k, 1, i.getAsString()) || !k.equals(slot) && fits(p, k, 0, i.getAsString())) l.add(i.getAsString() + " in " + k);
                }
                if (slot.equals("ring") && fits(p, slot, 1, id)) l.add(id);
                return l;
            });
            check(id + " cannot be worn with its own parts " + twice, twice.isEmpty());
        }
        // a part first, the combination second
        bare();
        srv(p -> wear(p, "ring", 1, item("irons_spellbooks:mana_ring", 1)));
        sleep(300);
        check("with a Mana Ring on, neither the seal nor the signet goes on", server(p -> !fits(p, "ring", 0, "combine:archmages_seal") && !fits(p, "ring", 0, "combine:signet_of_accord") && fits(p, "ring", 0, "combine:wardens_band")));

        // what the parts did still works
        bare();
        srv(p -> { p.getAbilities().invulnerable = false; p.onUpdateAbilities(); p.setHealth(p.getMaxHealth()); wear(p, "ring", 0, item("combine:signet_of_accord", 1)); wear(p, "charm", 0, item("combine:phoenix_heart", 1)); wear(p, "head", 0, item("combine:allseeing_visor", 1)); });
        sleep(4000);
        float h0 = server(p -> { p.setHealth(p.getMaxHealth()); boolean b = p.hurt(p.damageSources().inFire(), 4); return p.getMaxHealth() - p.getHealth(); });
        check("the Signet of Accord keeps fire off: " + h0, h0 == 0);
        check("the visor shows Create's goggles", client(() -> com.simibubi.create.content.equipment.goggles.GogglesItem.isWearingGoggles(mc.player)));
        check("the visor shows Occultism's other world", client(() -> { try { return (Boolean) Class.forName("com.klikli_dev.occultism.util.CuriosUtil").getMethod("hasGoggles", net.minecraft.world.entity.player.Player.class).invoke(null, mc.player); } catch (ReflectiveOperationException x) { log("" + x); return false; } }));
        check("the visor shows Thaumaturge's aura", client(() -> { try { return (Boolean) Class.forName("com.leclowndu93150.thaumaturge.compat.curio.ThaumaturgeCuriosCompat").getMethod("isCurioEquipped", LivingEntity.class, net.minecraft.world.item.Item.class).invoke(null, mc.player, item("thaumaturge:goggles_revealing", 1).getItem()); } catch (ReflectiveOperationException x) { log("" + x); return false; } }));
        srv(p -> { p.addEffect(new MobEffectInstance(MobEffects.WITHER, 400, 1)); p.addEffect(new MobEffectInstance(MobEffects.POISON, 400, 1)); });
        sleep(1300);
        check("the Phoenix Heart cures wither and poison", server(p -> !p.hasEffect(MobEffects.WITHER) && !p.hasEffect(MobEffects.POISON)));
        srv(p -> { p.invulnerableTime = 0; p.setHealth(4); p.hurt(p.damageSources().generic(), 500); });
        shot("c_phoenix");
        sleep(400);
        check("the Phoenix Heart saves from death", server(p -> p.isAlive() && p.getHealth() > 4));
        double again = server(p -> { var t = p.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG); return (double) t.getLong("combine_phoenix_ready") - p.server.overworld().getGameTime(); });
        check("and then rests ten minutes: " + again / 20 + " s", again > 11000 && again <= 12000);
        srv(p -> { p.removeAllEffects(); p.setHealth(p.getMaxHealth()); });
        sleep(1500);
        srv(p -> { p.removeAllEffects(); p.invulnerableTime = 0; p.setHealth(p.getMaxHealth()); p.hurt(p.damageSources().generic(), p.getMaxHealth() * .8F); });
        sleep(200);
        check("the Signet of Accord hardens a badly hurt wearer", server(p -> p.hasEffect(MobEffects.DAMAGE_RESISTANCE)));

        // feet
        bare();
        srv(p -> {
            p.setHealth(p.getMaxHealth()); p.removeAllEffects();
            for (int x = 6; x < 14; x++) for (int z = 0; z < 8; z++) { p.serverLevel().setBlock(new BlockPos(x, -61, z), Blocks.LAVA.defaultBlockState(), 2); p.serverLevel().setBlock(new BlockPos(x, -61, z + 10), Blocks.WATER.defaultBlockState(), 2); }
            wear(p, "feet", 0, item("combine:worldwalkers", 1));
        });
        sleep(800);
        for (String fluid : List.of("lava", "water")) {
            double z = fluid.equals("lava") ? 4.5 : 14.5;
            srv(p -> { p.teleportTo(p.serverLevel(), 10.5, Y + 1.2, z, 90, 20); });
            sleep(1500);
            shot("c_walk_" + fluid);
            double y = server(p -> p.getY());
            check("Worldwalkers stand on " + fluid + " at " + y + ", health " + server(p -> p.getHealth()), y > -60.2 && y < -59.5 && server(p -> !p.isOnFire() && p.getHealth() == p.getMaxHealth()));
            run(() -> mc.options.keyUp.setDown(true));
            sleep(700);
            run(() -> mc.options.keyUp.setDown(false));
            double x = server(p -> p.getX());
            check("and walk on it to x " + x + " at " + server(p -> p.getY()), x < 9.6 && server(p -> p.getY()) > -60.2);
        }
        srv(p -> { p.teleportTo(p.serverLevel(), 10.5, Y + 1.2, 14.5, 90, 20); });
        sleep(800);
        run(() -> mc.options.keyShift.setDown(true));
        sleep(1200);
        double deep = server(p -> p.getY());
        run(() -> mc.options.keyShift.setDown(false));
        check("sneaking sinks: " + deep, deep < -60.3);
        srv(p -> { p.setHealth(p.getMaxHealth()); p.teleportTo(p.serverLevel(), .5, Y + 25, .5, 0, 0); });
        sleep(3500);
        check("no fall damage from 25 blocks: " + server(p -> p.getHealth()), server(p -> p.onGround() && p.getHealth() == p.getMaxHealth()));
        // the second jump
        run(() -> mc.options.keyJump.setDown(true)); sleep(120); run(() -> mc.options.keyJump.setDown(false)); sleep(200);
        double v = client(() -> mc.player.getDeltaMovement().y);
        run(() -> mc.options.keyJump.setDown(true)); sleep(120); run(() -> mc.options.keyJump.setDown(false));
        double w = client(() -> mc.player.getDeltaMovement().y), top = client(() -> mc.player.getY());
        check("a second jump in the air: " + v + " then " + w + " at " + top, w > v + .1);
        sleep(1500);

        // necklace and hands
        bare();
        srv(p -> { wear(p, "necklace", 0, item("combine:reliquary_of_echoes", 1)); wear(p, "hands", 0, item("combine:reavers_grips", 1)); p.setHealth(p.getMaxHealth()); p.removeAllEffects(); p.invulnerableTime = 0; });
        sleep(600);
        check("the Reliquary swallows a magic hit", server(p -> { p.invulnerableTime = 0; float h = p.getHealth(); p.hurt(p.damageSources().magic(), 6); return p.getHealth() == h; }));
        check("but not the next one", server(p -> { p.invulnerableTime = 0; float h = p.getHealth(); p.hurt(p.damageSources().magic(), 6); return p.getHealth() < h; }));
        srv(p -> { p.getAbilities().invulnerable = true; p.onUpdateAbilities(); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WOODEN_SWORD)); });
        stage(false);
        double base = server(p -> p.getAttributeValue(Attributes.ATTACK_SPEED));
        for (int i = 0; i < 6; i++) { until(() -> mc.player.getAttackStrengthScale(0) >= 1, 3000); run(() -> { mc.gameMode.attack(mc.player, mc.level.getEntity(foe)); mc.player.swing(InteractionHand.MAIN_HAND); }); sleep(80); }
        double fast = server(p -> p.getAttributeValue(Attributes.ATTACK_SPEED));
        check("six hits make the Reaver's Grips 20% faster: " + base + " to " + fast, Math.abs(fast / base - 1.2) < .02);
        sleep(4000);
        check("and it wears off", Math.abs(server(p -> p.getAttributeValue(Attributes.ATTACK_SPEED)) - base) < .001);
        SWING.clear(); EFFECT.clear();
        srv(p -> net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderEntity(p, 5, Y, 5)));
        sleep(1300);
        check("a teleport leaves an echo that hurts: " + sum(EFFECT, foe), sum(EFFECT, foe) > 0);
        bare();
        srv(p -> wear(p, "head", 0, item("combine:allseeing_visor", 1)));
        sleep(300);
        run(() -> mc.gameMode.attack(mc.player, mc.level.getEntity(foe)));
        sleep(300);
        check("what the visor's wearer wounds glows", server(p -> ((LivingEntity) p.level().getEntity(foe)).hasEffect(MobEffects.GLOWING)));
        bare();
        check("without anything on, nothing is left behind", server(p -> p.getAttribute(Attributes.STEP_HEIGHT).getModifiers().isEmpty() && p.getAttribute(Attributes.MOVEMENT_SPEED).getModifiers().stream().noneMatch(m -> m.id().getNamespace().equals("combine"))));
    }

    // ------------------------------------------------------------ pictures: in the hand and in a grid
    private static void looks() {
        clear();
        srv(p -> { p.getInventory().clearContent(); p.teleportTo(p.serverLevel(), .5, Y, .5, 0, 0); });
        for (var e : data.getAsJsonArray("weapons")) {
            String n = e.getAsJsonObject().get("id").getAsString();
            srv(p -> { p.removeAllEffects(); p.setItemInHand(InteractionHand.MAIN_HAND, item("combine:" + n, 1)); });
            run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
            sleep(900);
            shot("h_" + n + "_1");
        }
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        srv(p -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            int i = 0;
            for (var e : data.getAsJsonArray("weapons")) {
                var a = new net.minecraft.world.entity.decoration.ArmorStand(p.serverLevel(), (i % 11 - 5) * 1.5 + .5, Y + (i / 11) * 2.6, 9);
                a.setShowArms(true); a.setNoGravity(true); a.setYRot(90); a.setItemInHand(InteractionHand.MAIN_HAND, item("combine:" + e.getAsJsonObject().get("id").getAsString(), 1));
                p.serverLevel().addFreshEntity(a);
                i++;
            }
            p.teleportTo(p.serverLevel(), .5, Y, .5, 0, -8);
        });
        sleep(900);
        shot("h_stands");
        clear();
        srv(p -> { int i = 0; for (JsonObject o : all()) if (i < 36) p.getInventory().setItem(i++, item("combine:" + o.get("id").getAsString(), 1)); });
        sleep(300);
        open();
        shot("h_all");
        List<String> none = client(() -> all().stream().map(o -> o.get("id").getAsString()).filter(n -> dev.emi.emi.api.EmiApi.getRecipeManager().getRecipesByOutput(dev.emi.emi.api.stack.EmiStack.of(item("combine:" + n, 1))).stream().noneMatch(r -> r.getCategory().getId().toString().equals("create:mechanical_crafting"))).toList());
        check("EMI knows how to make each of them " + none, none.isEmpty());
        run(() -> { dev.emi.emi.api.EmiApi.displayRecipes(dev.emi.emi.api.stack.EmiStack.of(item("combine:confluence", 1))); });
        sleep(1200);
        shot("h_emi");
        check("EMI shows how to make it", client(() -> mc.screen != null && mc.screen.getClass().getName().contains("emi")));
        run(() -> mc.setScreen(null));
    }

    // ------------------------------------------------------------ on a server that is another program (server.py)
    private static double health() {
        var m = java.util.regex.Pattern.compile("data: ([0-9.]+)f").matcher(Lan.console("data get entity @e[type=husk,limit=1,tag=foe] Health"));
        return m.find() ? Double.parseDouble(m.group(1)) : -1;
    }
    private static void dedicated() {
        Lan.hear("hosting");
        Lan.connect("joined the dedicated server");
        Lan.console("gamerule doMobSpawning false", "difficulty peaceful", "effect give Guest minecraft:resistance infinite 4 true", "forceload add -16 -16 16 16", "tp Guest 0.5 100 0.5");
        sleep(4000);
        Lan.console("fill -16 -60 -16 16 -46 16 air", "fill -16 -61 -16 16 -61 16 grass_block", "tp Guest 0.5 -60 0.5 0 8");
        sleep(3000);
        Lan.console("gamerule doMobSpawning false", "gamerule keepInventory true", "difficulty normal", "time set day", "gamemode survival Guest", "clear Guest", "effect give Guest minecraft:resistance infinite 4 true");
        check("the server sent all recipes", client(() -> all().stream().allMatch(o -> mc.level.getRecipeManager().byKey(ResourceLocation.parse("convergence:combine/" + o.get("id").getAsString())).isPresent())));
        for (var e : data.getAsJsonArray("weapons")) {
            var o = e.getAsJsonObject();
            String n = o.get("id").getAsString();
            Lan.console("kill @e[type=!player]", "tp Guest 0.5 -60 0.5 0 8", "item replace entity Guest weapon.mainhand with combine:" + n, "item replace entity Guest inventory.0 with minecraft:arrow 64",
                    "summon husk 0.5 -60 3.2 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"foe\"],Health:1000f,attributes:[{id:\"minecraft:generic.max_health\",base:1000},{id:\"minecraft:generic.knockback_resistance\",base:1}]}");
            run(() -> mc.player.getInventory().selected = 0);
            sleep(1200);
            double h = health();
            boolean aims = !o.has("ability");
            if (aims) { run(() -> { mc.options.keyUse.setDown(true); mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); }); sleep(1600); run(() -> { mc.options.keyUse.setDown(false); mc.gameMode.releaseUsingItem(mc.player); }); sleep(700); }
            else run(() -> { mc.crosshairPickEntity = null; for (var x : mc.level.entitiesForRendering()) if (x.getType() == EntityType.HUSK) mc.gameMode.attack(mc.player, x); mc.player.swing(InteractionHand.MAIN_HAND); });
            sleep(400);
            double h1 = health();
            if (!aims) { run(() -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND)); sleep(3200); }
            double h2 = health();
            check("on a server " + n + " hits (" + (h - h1) + ")" + (aims ? "" : " and its ability hurts (" + (h1 - h2) + ")"), h1 < h && (aims || h2 < h1));
            if (client(() -> mc.level == null)) { check("still connected after " + n, false); return; }
        }
        Lan.console("kill @e[type=!player]", "clear Guest", "curios replace feet 0 Guest with combine:worldwalkers", "curios replace head 0 Guest with combine:allseeing_visor", "effect clear Guest", "effect give Guest minecraft:instant_health 1 5");
        sleep(1200);
        check("the visor works on a server", client(() -> com.simibubi.create.content.equipment.goggles.GogglesItem.isWearingGoggles(mc.player)));
        Lan.console("fill 6 -61 0 13 -61 7 lava", "tp Guest 10.5 -58.8 4.5 90 20");
        sleep(2000);
        check("walking on lava on a server at " + client(() -> mc.player.getY()), client(() -> mc.player.getY() > -60.2 && !mc.player.isOnFire()));
        shot("d_lava");
        Lan.console("tp Guest 0.5 -60 0.5", "fill 6 -61 0 13 -61 7 grass_block");
        try { java.nio.file.Files.writeString(Lan.SYNC.resolve("left"), ""); } catch (java.io.IOException x) { log("" + x); }
    }
}
