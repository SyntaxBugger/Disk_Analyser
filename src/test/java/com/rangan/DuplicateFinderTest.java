package com.rangan;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DuplicateFinderTest {

    @Test
    void findsDuplicatesAndSkipsUniqueSizes(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("a.txt"), "hello");
        Files.createDirectory(dir.resolve("sub"));
        Files.writeString(dir.resolve("sub").resolve("b.txt"), "hello");   // true duplicate
        Files.writeString(dir.resolve("c.txt"), "world");                  // same size, different content
        Files.writeString(dir.resolve("unique.txt"), "i have a unique length");

        DuplicateFinder.Result r = DuplicateFinder.find(dir.toFile());

        assertEquals(4L, r.totalFiles);
        assertEquals(3L, r.filesHashed);   // the unique-size file was never hashed
        assertEquals(1, r.groups.size());
        assertEquals(2, r.groups.get(0).size());
        assertEquals(5L, r.wastedBytes);
    }

    @Test
    void emptyFilesAreIgnored(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("e1.txt"), "");
        Files.writeString(dir.resolve("e2.txt"), "");

        DuplicateFinder.Result r = DuplicateFinder.find(dir.toFile());

        assertEquals(0L, r.totalFiles);
        assertEquals(0, r.groups.size());
    }
}