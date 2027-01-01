package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.worldtiers.Mounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;

/** Brief 5: Cloggers dig themselves in on old land. */
final class B5Mounds {
    static boolean dig() { return server(p -> { for (int i = 0; i < 20; i++) { Mob m = Mounds.dig(p.serverLevel(), p); if (m != null) { log("dug in at " + m.blockPosition() + ", " + Math.sqrt(m.distanceToSqr(p)) + " away, " + BuiltInRegistries.ENTITY_TYPE.getKey(m.getType())); return true; } } return false; }); }
    static void clear() { srv(p -> { for (Entity e : p.serverLevel().getAllEntities()) if (e != p) e.discard(); }); sleep(300); }
    static void main() {
        create(); close();
        srv(p -> p.setInvulnerable(true)); sleep(5000);
        check("not in a peaceful world", !dig());
        srv(p -> p.server.setDifficulty(Difficulty.NORMAL, true)); check("not while mobs do not spawn", !dig());
        srv(p -> p.serverLevel().getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true, p.server)); sleep(500); clear();
        check("in old land one comes", dig());
        check("not a second one beside it", !dig());
        srv(p -> { var m = p.serverLevel().getEntities((Entity) null, p.getBoundingBox().inflate(140), e -> e instanceof Mob x && BuiltInRegistries.ENTITY_TYPE.getKey(x.getType()).getPath().contains("clogger")).get(0); BlockPos at = m.blockPosition(); m.discard();
            check("the place was good", Mounds.fits(p.serverLevel(), at));
            p.serverLevel().setBlock(at.offset(3, 0, 3), Blocks.CHEST.defaultBlockState(), 3); check("a chest near: no", !Mounds.fits(p.serverLevel(), at)); p.serverLevel().setBlock(at.offset(3, 0, 3), Blocks.TORCH.defaultBlockState(), 3); });
        sleep(800);
        // it wakes
        clear(); check("another one", dig());
        srv(p -> { var m = p.serverLevel().getEntities((Entity) null, p.getBoundingBox().inflate(140), e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals("invisiclogger")).get(0); p.setInvulnerable(false); p.setHealth(20); p.teleportTo(p.serverLevel(), m.getX() + 2, m.getY(), m.getZ(), 90, 20); });
        boolean woke = until(() -> server(p -> !p.serverLevel().getEntities((Entity) null, p.getBoundingBox().inflate(30), e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals("clogger")).isEmpty()), 30000);
        shot("b5_clogger"); check("it wakes into a Clogger", woke);
    }
}
