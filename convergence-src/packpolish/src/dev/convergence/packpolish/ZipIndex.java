package dev.convergence.packpolish;

import java.util.Arrays;
import java.util.Comparator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** The files of one opened zip, sorted by name, so that everything below a folder lies side by side. */
public final class ZipIndex {
    public final ZipFile zip;
    private final ZipEntry[] files;

    public ZipIndex(ZipFile zip) {
        this.zip = zip;
        // equal names keep their order, as the last one counts
        files = zip.stream().filter(e -> !e.isDirectory()).sorted(Comparator.comparing(ZipEntry::getName)).toArray(ZipEntry[]::new);
    }

    /** All files whose name begins like this. */
    public ZipEntry[] below(String start) {
        int from = first(start), to = from;
        while (to < files.length && files[to].getName().startsWith(start)) to++;
        return Arrays.copyOfRange(files, from, to);
    }

    private int first(String start) {
        int low = 0, high = files.length;
        while (low < high) { int m = (low + high) >>> 1; if (files[m].getName().compareTo(start) < 0) low = m + 1; else high = m; }
        return low;
    }
}
