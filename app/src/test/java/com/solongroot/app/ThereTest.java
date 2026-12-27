package com.solongroot.app;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ThereTest {
    @Test
    public void seesLinksToNothingButNotMissingFiles() throws Exception {
        MainActivity a = new MainActivity();
        Path dir = Files.createTempDirectory("there");
        Files.createSymbolicLink(dir.resolve("su"), Paths.get("/nowhere"));
        Files.createFile(dir.resolve("file"));
        assertTrue(a.there(dir + "/su"));
        assertFalse(a.there(dir + "/magisk"));
        assertFalse(a.there(dir + "/file/su"));
    }
}
