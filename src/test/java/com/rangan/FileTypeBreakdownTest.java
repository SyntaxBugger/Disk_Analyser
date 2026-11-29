package com.rangan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class FileTypeBreakdownTest {
    @Test
    void extensionEdgeCases() {
        assertEquals("txt", FileTypeBreakdown.extensionOf("a.TXT"));
        assertEquals("gz", FileTypeBreakdown.extensionOf("archive.tar.gz"));
        assertEquals("(none)", FileTypeBreakdown.extensionOf("Makefile"));
        assertEquals("(none)", FileTypeBreakdown.extensionOf(".gitignore"));
        assertEquals("(none)", FileTypeBreakdown.extensionOf("weird."));
    }
}