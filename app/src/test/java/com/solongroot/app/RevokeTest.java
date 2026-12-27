package com.solongroot.app;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class RevokeTest {
    private static final List<String> ASKED = Arrays.asList("P.READ", "P.WRITE", "op:MANAGE");

    /** What really gets called, going through a shell. The headset's pm fails on -permission-flags if it's an old one. */
    private static String calls(Set<String> before, boolean yes, String pm) throws Exception {
        String command = MainActivity.revokeCommand(" --user 0 com.a.game ", ASKED, before, yes);
        Process p = new ProcessBuilder("sh", "-c", "pm() { echo \"pm $*\"; " + pm + "; }; appops() { echo \"appops $*\"; }; " + command).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes());
        return out + p.waitFor();
    }

    @Test
    public void takesAwayEverythingAsked() throws Exception {
        String all = "pm revoke --user 0 com.a.game P.READ\npm set-permission-flags --user 0 com.a.game P.READ user-fixed\n"
            + "pm revoke --user 0 com.a.game P.WRITE\npm set-permission-flags --user 0 com.a.game P.WRITE user-fixed\n"
            + "appops set --user 0 --uid com.a.game MANAGE ignore\nappops set --user 0 com.a.game MANAGE ignore\n0";
        assertEquals(all, calls(Collections.emptySet(), true, "true"));
        assertEquals("Android 12", all, calls(Collections.emptySet(), true, "[ $1 = revoke ]"));
    }

    @Test
    public void givesBackOnlyWhatItHad() throws Exception {
        assertEquals("pm grant --user 0 com.a.game P.READ\npm clear-permission-flags --user 0 com.a.game P.READ user-fixed\n"
            + "pm clear-permission-flags --user 0 com.a.game P.WRITE user-fixed\n"
            + "appops set --user 0 --uid com.a.game MANAGE default\nappops set --user 0 com.a.game MANAGE default\n0", calls(Collections.singleton("P.READ"), false, "true"));
    }

    @Test
    public void saysSoWhenItFails() throws Exception {
        assertEquals("pm revoke --user 0 com.a.game P.READ\n1", calls(Collections.emptySet(), true, "false"));
    }
}
