package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.lang.management.ManagementFactory;
import javax.management.ObjectName;

/** Memory in use after a full collection, at the title, in a flat world and in a normal one, with the shader: once with the published jars and once with the new ones. -part rules: afterwards TbRules in a world of its own. */
final class JoinMemory {
    private static void used(String where) throws Exception {
        for (int i = 0; i < 3; i++) { System.gc(); sleep(1500); }
        var m = ManagementFactory.getMemoryMXBean();
        log("MEMORY %-14s heap %5d MB, other %5d MB".formatted(where, m.getHeapMemoryUsage().getUsed() >> 20, m.getNonHeapMemoryUsage().getUsed() >> 20));
        String h = (String) ManagementFactory.getPlatformMBeanServer().invoke(new ObjectName("com.sun.management:type=DiagnosticCommand"), "gcClassHistogram", new Object[] {null}, new String[] {"[Ljava.lang.String;"});
        h.lines().skip(3).limit(22).forEach(l -> log("  " + where + " " + l.trim()));
    }
    static void main() throws Exception {
        String part = System.getProperty("nexustest.part", ""); System.setProperty("nexustest.part", "");
        sleep(5000); used("title");
        create(); close(); sleep(20000); used("flat");
        Lan.disconnect(); WORLD = "nexustest_normal"; Vista.world(); Vista.at(1208.5, 120, 1208.5, 0, 10); sleep(60000); used("normal");
        check("memory was read", true);
        if (!part.equals("rules")) return;
        Lan.disconnect(); WORLD = "nexustest_rules"; create(); close(); TbRules.main();
    }
    private JoinMemory() {}
}
