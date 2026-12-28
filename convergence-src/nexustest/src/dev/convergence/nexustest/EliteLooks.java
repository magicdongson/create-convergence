package dev.convergence.nexustest;

import static dev.convergence.nexustest.Elites.*;
import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Pictures of the nine elites, for a person to judge: without the HUD, from the front, the side and behind, with the sign whole and broken, and one at real night beside a torch.
 *  They stand still in a room of plain stone. --part takes one, for example --part slagback. Files: screenshots/look_NAME_STATE_SIDE.png */
final class EliteLooks {
    private static final int WIDE = 10, HIGH = 9;

    /** breaks: brings the sign into its other state, null if it has none. */
    private record Look(String id, Block wall, boolean water, Consumer<Mob> breaks) {}

    private static BlockPos room;

    static void main() {
        BlockPos home = arena();
        room = home.offset(0, 0, 40);
        String part = System.getProperty("nexustest.part", "");
        var all = List.of(
                new Look("slagback", Blocks.SMOOTH_STONE, false, EliteLooks::pour),
                new Look("hollow_marshal", Blocks.SMOOTH_STONE, false, null),
                new Look("hollow_marshal", Blocks.NETHER_BRICKS, false, null),
                new Look("packleader", Blocks.SMOOTH_STONE, false, null),
                new Look("cinder_herald", Blocks.SMOOTH_STONE, false, m -> srv(p -> hurt(p, m, p.damageSources().thrown(new Snowball(p.serverLevel(), p), p)))),
                new Look("cinder_herald", Blocks.NETHER_BRICKS, false, null),
                new Look("hexbound_cantor", Blocks.SMOOTH_STONE, false, m -> srv(p -> { for (int i = 0; i < 3; i++) hurt(p, m, p.damageSources().playerAttack(p)); })),
                new Look("unblinking_guardian", Blocks.SMOOTH_STONE, false, null),
                new Look("rift_stalker", Blocks.END_STONE_BRICKS, false, EliteLooks::anchors),
                new Look("gale_tyrant", Blocks.SMOOTH_STONE, false, null),
                new Look("tide_reaver", Blocks.SMOOTH_STONE, false, null),
                new Look("tide_reaver", Blocks.SMOOTH_STONE, true, null));
        var chosen = all.stream().filter(l -> part.isEmpty() || l.id.equals(part)).toList();
        check("an elite is called " + part, !chosen.isEmpty());
        int fov = client(() -> mc.options.fov().get());
        run(() -> { mc.options.hideGui = true; mc.options.fov().set(45); mc.getToasts().clear(); });
        for (Look l : chosen) try { look(l); } catch (RuntimeException x) { check(l.id + ": " + x, false); }
        run(() -> { mc.options.hideGui = false; mc.options.fov().set(fov); });
    }

    private static void look(Look l) {
        String name = l.id + (l.water ? "_water" : l.wall == Blocks.NETHER_BRICKS ? "_nether" : "");
        srv(p -> {
            build(p, l.wall, l.water);
            p.setGameMode(GameType.SPECTATOR);  // no hand in the picture, and nobody attacks
            p.teleportTo(room.getX() + 0.5, room.getY() + 1, room.getZ() + 6.5);
        });
        sleep(1500);
        Mob m = call(l.id, room.above(l.id.equals("gale_tyrant") ? 2 : 0));
        still(m);
        sides(m, name + "_whole");
        if (!l.water && l.wall != Blocks.NETHER_BRICKS) night(m, name);
        if (l.breaks != null) {
            srv(p -> { m.setNoAi(false); p.setGameMode(GameType.SURVIVAL); p.setHealth(p.getMaxHealth()); });
            l.breaks.accept(m);
            srv(p -> p.setGameMode(GameType.SPECTATOR));
            still(m);
            sides(m, name + "_broken");
            log(name + " shows at the end: " + server(p -> p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Display.class, m.getBoundingBox().inflate(4), d -> d.getPersistentData().getBoolean("worldtiers:sign"))
                    .stream().map(d -> d.saveWithoutId(new net.minecraft.nbt.CompoundTag()).getCompound("block_state").getString("Name")).toList()));
        }
        srv(p -> {
            guards(p, m).forEach(Entity::discard);
            m.discard();
        });
        sleep(500);
        check(name + ": pictures taken, and what belongs to it is gone: " + server(p -> signs(p)), server(p -> signs(p)) == 0);
    }

    /** Its plates stay open for five seconds from the first tick of the pour, enough for three pictures. */
    private static void pour(Mob m) {
        check("the plates open", until(() -> server(p -> {
            p.setHealth(p.getMaxHealth());
            m.setTarget(p);
            boolean pours = m.getPersistentData().getString("worldtiers:phase").equals("pour:active");
            if (!pours && p.distanceTo(m) > 4) p.teleportTo(m.getX(), room.getY(), m.getZ() + 2.5);
            return pours;
        }), 40000));
    }

    /** Waits for the two anchors, then strikes both. */
    private static void anchors(Mob m) {
        check("two anchors stand", until(() -> server(p -> { p.setHealth(p.getMaxHealth()); m.setTarget(p); return TrialElites.anchors(p).size() == 2; }), 8000));
        srv(p -> { p.setGameMode(GameType.SPECTATOR); m.setNoAi(true); m.setTarget(null); });
        far(m, "rift_stalker_anchors", 9);
        srv(p -> { p.setGameMode(GameType.SURVIVAL); TrialElites.anchors(p).forEach(p::attack); });
        sleep(300);
    }

    private static void hurt(ServerPlayer p, Mob m, net.minecraft.world.damagesource.DamageSource by) { TrialElites.wound(p, m, by); }

    /** In the middle of the room, turned to positive z, its guards beside it. */
    private static void still(Mob m) {
        srv(p -> {
            m.setNoAi(true);
            m.setTarget(null);
            m.setDeltaMovement(0, 0, 0);
            place(m, 0, m.getY() > room.getY() + 1 ? 2 : 0, 0);
            var with = new ArrayList<>(guards(p, m));
            for (int i = 0; i < with.size(); i++) { with.get(i).setNoAi(true); with.get(i).setTarget(null); place(with.get(i), i == 0 ? -4 : i == 1 ? 4 : 6, 0, -4); }
        });
        sleep(1200);  // the body turns after the head
    }

    private static void place(LivingEntity m, double x, double up, double z) {
        m.moveTo(room.getX() + 0.5 + x, room.getY() + up, room.getZ() + 0.5 + z, 0, 0);
        m.setYHeadRot(0);
        m.setYBodyRot(0);
    }

    private static void sides(Mob m, String name) {
        double far = Math.max(3.4, 1.5 * (server(p -> m.getBbHeight()) + 0.8));
        from(m, name + "_behind", 180, far, true);  // first, for a broken sign mends itself
        from(m, name + "_side", 90, far, true);
        from(m, name + "_front", 0, far, true);
        drawn(m, name);
    }

    /** What the player's side of the game draws, against the place in the elite's file. A count on the server says nothing about that. */
    private static void drawn(Mob m, String name) {
        var file = server(p -> {
            try (var in = p.server.getResourceManager().getResourceOrThrow(net.minecraft.resources.ResourceLocation.parse("worldtiers:worldtiers/elites/" + m.getPersistentData().getString("worldtiers:elite") + ".json")).openAsReader()) {
                return com.google.gson.JsonParser.parseReader(in).getAsJsonObject();
            } catch (java.io.IOException x) { throw new java.io.UncheckedIOException(x); }
        });
        if (!file.has("sign")) return;
        var sign = file.getAsJsonObject("sign");
        double high = sign.get("height").getAsDouble(), out = sign.get("behind").getAsDouble();
        int wanted = sign.has("ring") ? Math.max(1, sign.get("ring").getAsInt()) : 1;
        var own = server(p -> Elites.signsOf(m).stream().map(Entity::getId).toList());  // not the other things it put down
        List<double[]> at = client(() -> {
            var list = new ArrayList<double[]>();
            Entity e = mc.level.getEntity(m.getId());
            if (e != null) for (int id : own) {
                if (!(mc.level.getEntity(id) instanceof net.minecraft.world.entity.Display d)) continue;
                boolean item = d instanceof net.minecraft.world.entity.Display.ItemDisplay;
                // a banner has no model of its own, so a block display of it is there and still nobody sees it
                if (item ? ((net.minecraft.world.entity.Display.ItemDisplay) d).itemRenderState() == null || ((net.minecraft.world.entity.Display.ItemDisplay) d).itemRenderState().itemStack().isEmpty()
                        : !(d instanceof net.minecraft.world.entity.Display.BlockDisplay b) || b.blockRenderState() == null || !b.blockRenderState().blockState().isAir() && b.blockRenderState().blockState().getRenderShape() == net.minecraft.world.level.block.RenderShape.INVISIBLE) continue;
                var state = d.renderState();
                if (state == null) continue;
                var shape = state.transformation().get(1);
                var middle = shape.getMatrix().transformPosition(item ? new org.joml.Vector3f() : new org.joml.Vector3f(0.5F, 0.5F, 0.5F));
                new org.joml.Quaternionf().rotationYXZ((float) Math.toRadians(-d.getYRot()), (float) Math.toRadians(d.getXRot()), 0).transform(middle);
                list.add(new double[]{d.getY() + middle.y - e.getY(), Math.hypot(d.getX() + middle.x - e.getX(), d.getZ() + middle.z - e.getZ()), d.getXRot()});
            }
            return list;
        });
        var said = at.stream().map(a -> String.format(java.util.Locale.ROOT, "%.2f high, %.2f out, tipped %.0f", a[0], a[1], a[2])).toList();
        check(name + ": the player's game has " + at.size() + " of " + wanted + " blocks, wanted " + high + " high and " + out + " out: " + said,
                at.size() == wanted && at.stream().allMatch(a -> Math.abs(a[0] - high) < 0.2 && Math.abs(a[1] - out) < 0.2));
    }

    private static void far(Mob m, String name, double far) { from(m, name, 0, far, true); }

    private static void night(Mob m, String name) {
        srv(p -> p.serverLevel().setBlockAndUpdate(room.offset(2, 0, 1), Blocks.TORCH.defaultBlockState()));
        from(m, name + "_night", 30, Math.max(3.4, 1.5 * (server(p -> m.getBbHeight()) + 0.8)), false);
        srv(p -> p.serverLevel().setBlockAndUpdate(room.offset(2, 0, 1), Blocks.AIR.defaultBlockState()));
    }

    /** angle: 0 before it, 90 beside it, 180 behind it. */
    private static void from(Mob m, String name, double angle, double far, boolean bright) {
        srv(p -> {
            if (bright) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 12000, 0, false, false)); else p.removeEffect(MobEffects.NIGHT_VISION);
            double r = Math.toRadians(angle), x = m.getX() + far * Math.sin(r), z = m.getZ() + far * Math.cos(r);
            p.teleportTo(p.serverLevel(), x, m.getY() + Math.max(0.3, m.getBbHeight() * 0.6 - p.getEyeHeight()), z, (float) (180 - angle), 0);
        });
        sleep(600);
        run(() -> mc.getToasts().clear());
        shot("look_" + name);
    }

    /** Open above, so the night sky gives no light of its own but the room does not hide anything. */
    private static void build(ServerPlayer p, Block wall, boolean water) {
        for (int x = -WIDE; x <= WIDE; x++) for (int z = -WIDE; z <= WIDE; z++) for (int y = -1; y < HIGH; y++) {
            boolean solid = y < 0 || Math.abs(x) == WIDE || Math.abs(z) == WIDE;
            p.serverLevel().setBlock(room.offset(x, y, z), (solid ? wall : water && y < 7 ? Blocks.WATER : Blocks.AIR).defaultBlockState(), 2);
        }
    }
}
