package com.rangan;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileTypeBreakdown {

    public static class Stat {
        public final String ext;
        public long bytes = 0;
        public long count = 0;
        Stat(String ext) { this.ext = ext; }
    }

    public static List<Stat> compute(File root) {
        Map<String, Stat> map = new HashMap<>();
        walk(root, map);
        List<Stat> list = new ArrayList<>(map.values());
        list.sort((a, b) -> Long.compare(b.bytes, a.bytes)); // biggest total first
        return list;
    }

    // "Photo.JPG" -> "jpg", "Makefile" -> "(none)", ".gitignore" -> "(none)"
    static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        if (dot <= 0 || dot == name.length() - 1) return "(none)";
        return name.substring(dot + 1).toLowerCase();
    }

    private static void walk(File f, Map<String, Stat> map) {
        if (Files.isSymbolicLink(f.toPath())) return;
        if (f.isFile()) {
            Stat s = map.computeIfAbsent(extensionOf(f.getName()), Stat::new);
            s.bytes += f.length();
            s.count++;
            return;
        }
        File[] children = f.listFiles();
        if (children == null) return;
        for (File c : children) walk(c, map);
    }
}