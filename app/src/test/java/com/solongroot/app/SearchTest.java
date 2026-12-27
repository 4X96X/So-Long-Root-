package com.solongroot.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;

public class SearchTest {
    private static String search(int padding, String text, Charset charset) throws IOException {
        byte[] word = text.getBytes(charset);
        byte[] file = new byte[padding + word.length + 100];
        Arrays.fill(file, (byte) 'x');
        System.arraycopy(word, 0, file, padding, word.length);
        Set<String> found = new TreeSet<>();
        new Words(MainActivity.WORDS).search(new ByteArrayInputStream(file), found);
        return String.join(", ", found);
    }

    @Test
    public void findsRootChecks() throws IOException {
        assertEquals("com.topjohnwu.magisk, magisk", search(10, "com.topjohnwu.magisk", StandardCharsets.UTF_8));
        assertEquals("magisk", search(10, "com.topjohnwu.com.topjohn.magisk", StandardCharsets.UTF_8));
        assertEquals("/data/local/tmp/su, /data/local/tmp/suclone", search(10, "/data/local/tmp/suclone", StandardCharsets.UTF_16LE));
        assertEquals("/xbin/su", search(10, "/other/xbin/su", StandardCharsets.UTF_16LE));
        assertEquals(MainActivity.ASKS_META, search(10, "DeviceApplicationIntegrity_GetIntegrityToken", StandardCharsets.UTF_8));
        assertEquals("", search(10, "/system/xbin superb mag\u00e9isk", StandardCharsets.UTF_8));
    }

    @Test
    public void skipsMetasOwnLibrary() {
        // It's in every game made with Meta's kit and names all of it.
        assertFalse(MainActivity.CODE.matcher("lib/arm64-v8a/libovrplatformloader.so").matches());
        for (String f : new String[] {"lib/arm64-v8a/libil2cpp.so", "classes2.dex", "AndroidManifest.xml", "assets/bin/Data/Managed/Metadata/global-metadata.dat"}) {
            assertTrue(f, MainActivity.CODE.matcher(f).matches());
        }
    }

    @Test
    public void tellsRootAppsByTheirFiles() {
        // From Tiramisu, HorizonX and Rootbeer, EventHorizon, and a renamed Magisk.
        for (String f : new String[] {"lib/arm64-v8a/libksud.so", "assets/payload/singularity-Magisk.apk", "assets/exploit/magisk.apk", "assets/ksud", "lib/arm64-v8a/libmagiskinit.so"}) {
            assertTrue(f, f.matches(MainActivity.ROOT_FILES));
        }
        for (String f : new String[] {"lib/arm64-v8a/libunity.so", "assets/bin/Data/level0", "assets/magisk.png", "res/raw/ksud.txt", "classes.dex"}) {
            assertFalse(f, f.matches(MainActivity.ROOT_FILES));
        }
    }

    @Test
    public void findsWordsSplitBetweenReads() throws IOException {
        for (int i = 1; i < 25; i++) {
            assertEquals("com.topjohnwu.magisk, magisk", search((1 << 16) - i, "com.topjohnwu.magisk....", StandardCharsets.UTF_8));
            assertEquals("com.topjohnwu.magisk, magisk", search((1 << 16) - 2 * i, "com.topjohnwu.magisk....", StandardCharsets.UTF_16LE));
        }
    }

    @Test
    public void findsTheSameAsLookingOneByOne() throws IOException {
        java.util.Random random = new java.util.Random(1);
        for (int run = 0; run < 300; run++) {
            Set<String> words = new TreeSet<>();
            for (int i = 0; i < 12; i++) words.add(random.ints(1 + random.nextInt(5), 'a', 'd').mapToObj(c -> "" + (char) c).reduce("", String::concat));
            String text = random.ints(60, 'a', 'e').mapToObj(c -> "" + (char) c).reduce("", String::concat);
            Set<String> found = new TreeSet<>(), expected = new TreeSet<>(words);
            expected.removeIf(w -> !text.contains(w));
            new Words(words).search(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)), found);
            assertEquals(expected, found);
        }
    }
}
