package dev.convergence.terminal;

/** Without a game, after tools/build.sh brassterminal, in convergence-src: javac -cp brassterminal/classes -d OUT brassterminal/test/PaceTest.java, then java -cp "brassterminal/classes;OUT" dev.convergence.terminal.PaceTest */
public class PaceTest {
    static int bad;
    static void is(String what, Object want, Object got) { boolean ok = want.equals(got); if (!ok) bad++; System.out.println((ok ? "ok   " : "BAD  ") + what + (ok ? "" : ": wanted " + want + ", got " + got)); }

    static int through(Pace p, Object who, long from, long to, int each) { int n = 0; for (long t = from; t < to; t++) for (int i = 0; i < each; i++) if (p.allows(who, t)) n++; return n; }

    public static void main(String[] a) {
        Object one = new Object(), two = new Object();
        Pace slow = new Pace(10, 20); int n = 0; for (long t = 0; t < 1200; t += 2) if (slow.allows(one, t)) n++;
        is("ten clicks a second all go through", 600, n);
        is("fifty a tick: ten a second are left", 100, through(new Pace(10, 20), one, 0, 200, 50));
        Pace p = new Pace(10, 20); through(p, one, 0, 1, 50);
        is("another player is not held back by it", true, p.allows(two, 0));
        is("still held back shortly before a second is over", false, p.allows(one, 19));
        is("free again after a second", true, p.allows(one, 20));
        Pace q = new Pace(10, 20); through(q, one, 5000, 5001, 50);
        is("a world with an earlier clock starts anew", true, q.allows(one, 3));
        if (bad > 0) System.exit(1);
    }
}
