package com.rangan;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

public class DuplicateFinder {

    public static class Result {
        public final List<List<File>> groups = new ArrayList<>(); // each inner list = identical files
        public long totalFiles = 0;   // non-empty files scanned
        public long filesHashed = 0;  // how many we actually had to hash
        public long wastedBytes = 0;  // space you'd get back by deleting the extra copies
    }

    public static Result find(File root) {
        Result result = new Result();

        // Pass 1: group files by size (cheap, no file reading)
        Map<Long, List<File>> bySize = new HashMap<>();
        collect(root, bySize, result);

        // Pass 2: only sizes shared by 2+ files can contain duplicates
        for (Map.Entry<Long, List<File>> entry : bySize.entrySet()) {
            List<File> sameSize = entry.getValue();
            if (sameSize.size() < 2) continue; // unique size = can't be a duplicate, skip hashing

            Map<String, List<File>> byHash = new HashMap<>();
            for (File f : sameSize) {
                String hash = sha256(f);
                if (hash == null) continue; // unreadable file, skip
                result.filesHashed++;
                byHash.computeIfAbsent(hash, h -> new ArrayList<>()).add(f);
            }
            for (List<File> dupes : byHash.values()) {
                if (dupes.size() > 1) {
                    result.groups.add(dupes);
                    result.wastedBytes += entry.getKey() * (dupes.size() - 1);
                }
            }
        }
        return result;
    }

    private static void collect(File f, Map<Long, List<File>> bySize, Result result) {
        if (Files.isSymbolicLink(f.toPath())) return;
        if (f.isFile()) {
            long size = f.length();
            if (size == 0) return; // empty files are all "identical", not useful to report
            result.totalFiles++;
            bySize.computeIfAbsent(size, s -> new ArrayList<>()).add(f);
            return;
        }
        File[] children = f.listFiles();
        if (children == null) return;
        for (File c : children) collect(c, bySize, result);
    }

    private static String sha256(File f) {
        try (InputStream in = Files.newInputStream(f.toPath())) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) md.update(buf, 0, n);
            return HexFormat.of().formatHex(md.digest());
        } catch (IOException e) {
            return null; // locked or unreadable
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // SHA-256 always exists in Java
        }
    }
}