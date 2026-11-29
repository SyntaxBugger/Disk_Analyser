package com.rangan;

import java.io.File;
import java.util.Arrays;

public class Benchmark {
    public static void main(String[] args) {
        File root = new File(args.length > 0 ? args[0] : ".");
        run("Folder size scan", () -> DiskUsage.sizeOf(root));
        run("Top-10 files (heap)", () -> DiskUsage.collectFiles(root, new TopKHeap(10)));
        run("Duplicate finder", () -> DuplicateFinder.find(root));
        run("File type breakdown", () -> FileTypeBreakdown.compute(root));
    }

    static void run(String name, Runnable task) {
        task.run(); // warm-up: fills the OS file cache and lets the JIT settle
        long[] ms = new long[5];
        for (int i = 0; i < ms.length; i++) {
            long start = System.nanoTime();
            task.run();
            ms[i] = (System.nanoTime() - start) / 1_000_000;
        }
        Arrays.sort(ms);
        System.out.printf("%-22s median %d ms (best %d, worst %d)%n", name, ms[2], ms[0], ms[4]);
    }
}