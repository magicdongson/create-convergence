import dev.convergence.worldtiers.MoveClock;
import dev.convergence.worldtiers.MoveClock.Phase;
import dev.convergence.worldtiers.TierRules;
import dev.convergence.worldtiers.TierRules.Gate;
import dev.convergence.worldtiers.TierRules.Verdict;
import java.util.List;
import java.util.Set;

/** Test 1 of worldtiers, without a game: java -cp ../classes TierRulesTest.java (see run.sh). */
public class TierRulesTest {
    static int run, bad;

    static void is(String what, Object want, Object got) {
        run++;
        if (!want.equals(got)) { bad++; System.out.println("BAD " + what + ": wanted " + want + ", got " + got); }
    }

    public static void main(String[] a) {
        List<Set<String>> deeds = List.of(Set.of(), Set.of("dungeon", "clogger"), Set.of("paladin", "golem"), Set.of("abomination"));
        is("a new world", 0, TierRules.climb(deeds, 0, Set.of()));
        is("either deed of a tier", 1, TierRules.climb(deeds, 0, Set.of("clogger")));
        is("both deeds are one tier", 1, TierRules.climb(deeds, 0, Set.of("clogger", "dungeon")));
        is("an early deed waits", 0, TierRules.climb(deeds, 0, Set.of("abomination")));
        is("a gap stops the climb", 1, TierRules.climb(deeds, 0, Set.of("dungeon", "abomination")));
        is("early deeds count once the gap closes", 3, TierRules.climb(deeds, 1, Set.of("dungeon", "golem", "abomination")));
        is("unknown deeds do nothing", 0, TierRules.climb(deeds, 0, Set.of("cow")));
        is("never falls, even when an operator set the tier without deeds", 2, TierRules.climb(deeds, 2, Set.of()));
        is("the top is the top", 3, TierRules.climb(deeds, 3, Set.of("dungeon", "golem", "abomination")));
        is("no data at all", 0, TierRules.climb(List.of(Set.of()), 0, Set.of("dungeon")));
        is("a tier above the data does not crash", 5, TierRules.climb(deeds, 5, Set.of("dungeon")));

        var all = Set.of("dungeon", "golem", "abomination");
        is("lowering forgets later deeds", Set.of("dungeon"), TierRules.keep(deeds, 1, all));
        is("so the next deed raises by one only", 1, TierRules.climb(deeds, 1, TierRules.keep(deeds, 1, all)));
        is("lowering to 0 forgets all", Set.of(), TierRules.keep(deeds, 0, all));
        is("clamp above", 3, TierRules.clamp(deeds, 9));
        is("clamp below", 0, TierRules.clamp(deeds, -1));

        var heavy = new Gate(1, 0, false);
        is("held back", Verdict.TIER_TOO_LOW, TierRules.judge(heavy, 0, 0, true, true, true));
        is("free at its tier", Verdict.ALLOWED, TierRules.judge(heavy, 1, 0, true, true, true));
        is("a torch far away keeps it out", Verdict.TOO_BRIGHT, TierRules.judge(heavy, 6, 1, true, true, true));
        is("light rule off", Verdict.ALLOWED, TierRules.judge(heavy, 1, 15, true, true, false));
        is("the tier counts with the light rule off", Verdict.TIER_TOO_LOW, TierRules.judge(heavy, 0, 15, true, true, false));
        is("ground is its own mod's matter", Verdict.ALLOWED, TierRules.judge(heavy, 1, 0, false, false, true));
        var draugr = new Gate(5, 0, true);
        is("not in the air", Verdict.NO_GROUND, TierRules.judge(draugr, 5, 0, false, true, true));
        is("not by day", Verdict.TOO_BRIGHT, TierRules.judge(draugr, 5, 0, true, false, true));
        is("on the ground at night", Verdict.ALLOWED, TierRules.judge(draugr, 5, 0, true, true, true));
        is("any light", Verdict.ALLOWED, TierRules.judge(new Gate(0, 15, false), 0, 15, true, true, true));

        var patrol = new TierRules.Patrol(20, List.of(0.0, 0.0, 0.25, 0.5, 1.0));
        is("no patrol at tier 0, however late", 0.0, patrol.share(0, 900));
        is("no patrol at tier 1", 0.0, patrol.share(1, 20));
        is("no patrol before its day, however high the tier", 0.0, patrol.share(6, 19));
        is("the first patrols", 0.25, patrol.share(2, 20));
        is("more at tier 3", 0.5, patrol.share(3, 20));
        is("above the list the last share counts", 1.0, patrol.share(6, 20));

        for (int asked : new int[]{0, 5, 20, 30}) {
            var c = new MoveClock(asked, 8, 100);
            int windup = 0, active = 0, t = 0;
            while (c.step(true) != Phase.ACTIVE && t++ < 500) if (c.phase() == Phase.WINDUP) windup++;
            is("a wind-up of " + asked + " lasts at least a second", Math.max(20, asked), windup);
            do active++; while (c.step(true) == Phase.ACTIVE);
            is("the move ends", 8, active);
            int rest = 1;
            while (c.step(true) == Phase.REST) rest++;
            is("then it rests", 100, rest);
        }
        var idle = new MoveClock(20, 1, 0);
        for (int i = 0; i < 300; i++) idle.step(false);
        is("no move without a target", Phase.REST, idle.phase());
        is("and it comes at once when there is one", Phase.WINDUP, idle.step(true));
        is("a wind-up goes on when the target hides", Phase.WINDUP, idle.step(false));
        idle.stop();
        is("a hit can break off a wind-up", Phase.REST, idle.phase());
        is("south is before yaw 0", true, MoveClock.front(0, 0, 3));
        is("north is behind yaw 0", false, MoveClock.front(0, 0, -3));
        is("west is before yaw 90", true, MoveClock.front(90, -3, 0));
        is("east is behind yaw 90", false, MoveClock.front(90, 3, 0));
        is("yaw -270 is yaw 90", true, MoveClock.front(-270, -3, 0));

        System.out.println(run + " checks, " + bad + " bad");
        System.exit(bad == 0 ? 0 : 1);
    }
}
