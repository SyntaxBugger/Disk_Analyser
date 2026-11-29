package com.rangan;
// DiskUsage.java
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class DiskUsage {

    static void collectFiles(File f, TopKHeap heap) {
    if (Files.isSymbolicLink(f.toPath())) return;
    if (f.isFile()) {
        heap.offer(new TopKHeap.FileEntry(f.getPath(), f.length()));
        return;
    }
    File[] children = f.listFiles();
    if (children == null) return;
    for (File c : children) collectFiles(c, heap);
}

    // Size of a file = its length. Size of a folder = sum of everything inside it.
    static long sizeOf(File f) {
        if (Files.isSymbolicLink(f.toPath())) return 0; // skip shortcuts, or we could loop forever
        if (f.isFile()) return f.length();

        File[] children = f.listFiles();
        if (children == null) return 0; // no permission to open it, skip

        long total = 0;
        for (File child : children) {
            total += sizeOf(child); // recursion: weigh every box inside this box
        }
        return total;
    }

    // 1536 -> "1.5 KB"
    static String pretty(long bytes) {
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        double size = bytes;
        int i = 0;
        while (size >= 1024 && i < units.length - 1) {
            size /= 1024;
            i++;
        }
        return String.format("%.1f %s", size, units[i]);
    }

    public static void main(String[] args) {
        File root = new File(args.length > 0 ? args[0] : ".");
        File[] children = root.listFiles();
        if (children == null) {
            System.out.println("Can't read " + root);
            return;
        }

        // Pair each child with its size
        List<Object[]> rows = new ArrayList<>();
        for (File child : children) {
            rows.add(new Object[]{child.getName(), sizeOf(child)});
        }

        // Biggest first
        rows.sort((a, b) -> Long.compare((Long) b[1], (Long) a[1]));

        for (Object[] row : rows) {
            System.out.printf("%10s  %s%n", pretty((Long) row[1]), row[0]);
        }
        TopKHeap top = new TopKHeap(10);
        collectFiles(root, top);
        System.out.println("\nTop 10 biggest files:");
        for (TopKHeap.FileEntry e : top.toSortedList()) {
            System.out.printf("%10s  %s%n", pretty(e.size()), e.path());
        }

        DuplicateFinder.Result dup = DuplicateFinder.find(root);
        dup.groups.sort((a, b) -> Long.compare(
                b.get(0).length() * (b.size() - 1),
                a.get(0).length() * (a.size() - 1)));

        System.out.println("\nDuplicates:");
        System.out.printf("Hashed %d of %d files (%.1f%%)%n",
                dup.filesHashed, dup.totalFiles,
                dup.totalFiles == 0 ? 0.0 : 100.0 * dup.filesHashed / dup.totalFiles);
        System.out.println("Wasted space: " + pretty(dup.wastedBytes));

        int shown = 0;
        for (List<File> group : dup.groups) {
            if (shown++ == 5) break; // top 5 groups only
            System.out.println("\n" + pretty(group.get(0).length()) + " x " + group.size() + " copies:");
            for (File f : group) System.out.println("   " + f.getPath());
        }
        System.out.println("\nBy file type:");
        int typeRows = 0;
        for (FileTypeBreakdown.Stat s : FileTypeBreakdown.compute(root)) {
            if (typeRows++ == 8) break;
            System.out.printf("%10s  %6d files  .%s%n", pretty(s.bytes), s.count, s.ext);
        }
    }
}