package com.solongroot.app;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Set;

/** Looks for a lot of words at once, in one go through the file instead of one go for each (Aho-Corasick). Plain ASCII only. */
final class Words {
    // One row of 128 for each beginning of a word: where the next letter takes you. Row 0 is the start.
    private final int[] next, back;
    private final String[] word;
    private final boolean[] hit;

    Words(Collection<String> words) {
        int size = 1, rows = 1;
        for (String w : words) size += w.length();
        next = new int[size * 128];
        back = new int[size];
        word = new String[size];
        hit = new boolean[size];
        for (String w : words) {
            int at = 0;
            for (char c : w.toCharArray()) {
                if (next[at * 128 + c] == 0) next[at * 128 + c] = rows++;
                at = next[at * 128 + c];
            }
            word[at] = w;
            hit[at] = true;
        }
        // When the next letter doesn't fit, go on from the longest ending that's also the beginning of a word.
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int c = 0; c < 128; c++) if (next[c] != 0) queue.add(next[c]);
        while (!queue.isEmpty()) {
            int at = queue.remove();
            for (int c = 0; c < 128; c++) {
                int to = next[at * 128 + c], other = next[back[at] * 128 + c];
                if (to == 0) {
                    next[at * 128 + c] = other;
                } else {
                    back[to] = other;
                    hit[to] |= hit[other];
                    queue.add(to);
                }
            }
        }
    }

    void search(InputStream in, Set<String> found) throws IOException {
        byte[] buffer = new byte[1 << 16];
        int at = 0;
        for (int n; (n = in.read(buffer)) > 0; ) {
            for (int i = 0; i < n; i++) {
                int c = buffer[i];
                if (c == 0) continue; // Turns UTF-16 into plain text, so one search covers both.
                at = c < 0 ? 0 : next[at * 128 + c];
                if (hit[at]) for (int w = at; w != 0; w = back[w]) if (word[w] != null) found.add(word[w]);
            }
        }
    }
}
