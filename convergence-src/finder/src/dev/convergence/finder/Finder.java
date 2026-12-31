package dev.convergence.finder;

import com.mojang.logging.LogUtils;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.search.EmiSearch;
import dev.emi.emi.search.LogicalAndQuery;
import dev.emi.emi.search.Query;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/** The item search of EMI understands meanings: "sword", "meat", "armor ingredients", "The Leviathan", "bleeding". */
@Mod(value = "finder", dist = Dist.CLIENT)
public final class Finder {
    static final Logger LOG = LogUtils.getLogger();
    public static volatile Index index = new Index();
    private static final ThreadLocal<Boolean> PLAIN = ThreadLocal.withInitial(() -> false);

    public static void bake() {
        long start = System.nanoTime();
        try {
            Index made = new Index();
            made.fill();
            index = made;
            LOG.info("Finder: {} items, {} search terms, {} ms", made.items.size(), made.terms.size(), (System.nanoTime() - start) / 1_000_000);
        } catch (Throwable t) {  // never EMI's search because of ours
            LOG.error("Finder could not make its index; the search works as EMI made it", t);
            index = new Index();
        }
    }

    /** Lower case, words with single spaces. "Farmer's Delight" and "farmers delight" are the same. */
    static String plain(String s) { return s.toLowerCase(java.util.Locale.ROOT).replaceAll("['’`]", "").replaceAll("[^\\p{L}\\p{N}]+", " ").strip(); }

    public static Query extend(String text, Query emi) {
        if (PLAIN.get() || emi == null || !text.matches("[\\p{L}\\p{N} '’-]+") || text.startsWith("-") || text.contains(" -")) return emi;  // signs belong to EMI's own language
        String all = plain(text);
        if (all.length() < 3) return emi;
        List<String> words = Arrays.asList(all.split(" "));
        List<Query> parts = new ArrayList<>();
        boolean found = false;
        for (int at = 0; at < words.size(); ) {
            Predicate<EmiStack> hit = null;
            int end = words.size();
            for (; end > at; end--) if ((hit = index.find(String.join(" ", words.subList(at, end)), end == words.size())) != null) break;
            if (hit == null) end = at + 1; else found = true;
            String said = String.join(" ", words.subList(at, end));
            // a word with a meaning finds what it means and names with a word that begins so: "ore" is no "core", "spellbook" not all of a mod with spellbooks in its name
            Index now = index;
            Predicate<EmiStack> means = hit;
            parts.add(hit == null ? byEmi(said) : new Meaning(s -> means.test(s) || now.name(s).contains(" " + said)));
            at = end;
        }
        return found ? new LogicalAndQuery(parts) : emi;
    }

    private static Query byEmi(String text) {
        PLAIN.set(true);
        try { return new EmiSearch.CompiledQuery(text).fullQuery; } finally { PLAIN.set(false); }
    }

    static final class Meaning extends Query {
        private final Predicate<EmiStack> is;
        Meaning(Predicate<EmiStack> is) { this.is = is; }
        @Override public boolean matches(EmiStack s) { return is.test(s); }
    }

    public Finder() {}
}
