package com.solongroot.app;

import android.animation.AnimatorInflater;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.AppOpsManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class MainActivity extends Activity {
    private static final int RED = 0xFFA63A28, GREEN = 0xFF1E6847, GREY = 0xFF4A4744;

    // Fast at first, then settles.
    private static final Interpolator EASE = new PathInterpolator(0.16f, 1, 0.3f, 1);

    private static final String STARTED = "Starting";

    // Keep in step with TIRAMISU, SU_APPS and ROOTERS in unroot.sh.
    private static final String[][] APPS = {
        {"tir.am.isu", "Tiramisu"},
        {"t1ramisu.app", "Tiramisu (newer one)"},
        {"com.justbytee.tiramisu", "Tiramisu (older one)"},
        {"tir.am.soundoverlay", "Tiramisu startup sound"},
        {"com.singularity.controlleroverlay", "Tiramisu startup sound (older one)"},
        {"com.sukisu.nova", "SukiSU"},
        {"t1ramisu.sukisu", "SukiSU (Tiramisu's copy)"},
        {"com.sukisu.ultra", "SukiSU Ultra"},
        {"com.resukisu.resukisu", "ReSukiSU"},
        {"me.weishu.kernelsu", "KernelSU"},
        {"com.rifsxd.ksunext", "KernelSU Next"},
        {"com.topjohnwu.magisk", "Magisk"},
        {"io.github.vvb2060.magisk", "Magisk Alpha"},
        {"io.github.huskydg.magisk", "Magisk (Kitsune)"},
        {"me.bmax.apatch", "APatch"},
        {"org.lsposed.manager", "LSPosed"},
        {"org.matrix.vector.manager", "LSPosed (Vector)"},
        {"de.robv.android.xposed.installer", "Xposed"},
        {"org.meowcat.edxposed.manager", "EdXposed"},
        {"com.solohsu.android.edxp.manager", "EdXposed (older one)"},
        {"eu.chainfire.supersu", "SuperSU"},
        {"com.noshufou.android.su", "Superuser"},
        {"com.noshufou.android.su.elite", "Superuser Elite"},
        {"com.koushikdutta.superuser", "Superuser"},
        {"com.thirdparty.superuser", "Superuser"},
        {"com.yellowes.su", "Superuser"},
        {"com.kingroot.kinguser", "KingRoot"},
        {"com.kingo.root", "KingoRoot"},
        {"com.smedialink.oneclickroot", "One Click Root"},
        {"com.zhiqupk.root.global", "iRoot"},
        {"com.alephzain.framaroot", "Framaroot"},
        {"com.lumi.singularity", "Singularity"},
        {"com.lumince.singularity", "Singularity"},
        {"com.singularity.magisk", "Magisk (Singularity's copy)"},
        {"com.veygax.eventhorizon", "EventHorizon"},
        {"com.veygax.eventhorizon.magisk", "Magisk (EventHorizon's copy)"},
        {"com.rootbeergroup.rootbeer", "Rootbeer (Lantern)"},
        {"com.jamman.horizonx", "HorizonX"},
        {"com.raspsu.app", "RaspSU"},
        {"com.blobraccoon.universallib.launcher", "Universal LIB"},
        {"app.metasu.demo", "MetaSU"},
        {"com.pxas.menu", "pxas mod menu for Gilla"},
        {"dev.vrfrida", "vrfrida"},
        {"eu.chainfire.supersu.pro", "SuperSU Pro"},
        {"me.phh.superuser", "Superuser"},
        {"com.kingouser.com", "KingoRoot"},
        {"io.github.vvb2060.magisk.lite", "Magisk Lite"},
        {"com.tsng.hidemyapplist", "Hide My Applist"},
        {"com.formyhm.hideroot", "Hide Root"},
        {"com.devadvance.rootcloak", "RootCloak"},
        {"com.devadvance.rootcloakplus", "RootCloak Plus"},
        {"com.saurik.substrate", "Cydia Substrate"},
        {"com.zachspong.temprootremovejb", "Temp Root Remover"},
    };
    // Root apps get renamed to hide, but they always ship one of these. The assets are for ones that carry a Magisk to install.
    static final String ROOT_FILES = "(?i)lib/arm64-v8a/lib(ksud|kernelsu|apd|adbroot|magiskboot|magiskinit)\\.so"
        + "|assets/(.*/)?([^/]*magisk[^/]*\\.(apk|sh|zip)|ksud[^/]*|kernelsu[^/]*\\.ko|librootbeer_su\\.so)";
    // Copies and forks of the above, going by package name. Not plain "tiramisu", that could be a cooking game.
    private static final String FORKS = ".*(t1rami|tir\\.am\\.|sukisu|kernelsu|ksunext|magisk|supersu\\b|\\.veygax\\.|rootbeergroup).*";
    private static final String[] TEMP_FILES = {
        ".tiramisu", ".tiramisu-ux", ".tiramisu_rooted", ".tms", ".tcmd", ".q2x", ".t1rami_progress.log", ".t1rami_q2stage.bin",
        ".susfs_probe_dir", ".susfs_probe_mnt", "tiramisu-disable", "tiramisu-hit", "tiramisu-log", "tiramisu-out", "tiramisu-rooted",
        "ba_mnt_err", "ba_sound_mnt_err", "q2root-bringup.log", "q2root-exploit.log", "exploit", "smoke-log", "tiramisu", "tiramisu-q2", "tiramisu-fb", "fugu", "dfpoison", "e2e.dex",
        "uv.ko", "run-out.txt", "meta-horizonos.glb", "bootanimation.sh", "StartupSoundOverlay.apk", "q2.log",
        "tir-q2.log", "tir-q2.out", "re.frida.server", ".rainbow_pid", "sukisu.apk", "magisk.apk", "seed_adbkey.b64", "seed_adbkey.pub", "seed_settings.xml",
        "singularity-Magisk.apk", "singularity_magisk.sh", ".sl_magisk_extract", "sl_pm_out", "sl_mnt_err", "eventhorizon", "exploit_magisk_start.txt",
        "frida-server", "rb", "rb_su", "asuid", "submount", "guard.sh", "session.sh", "session.log", "suclone", "fixdir", "timer", "librootbeer_su.so",
        "vrfrida_libs", "vrfrida_sysmic.fifo", "vrfrida-update.log", "vrfrida-update.apk", "rootbeer_result", "rootbeer_exploit.log", "rootbeer_payload_result", "cheese", "live_setup.sh", "kugel.log",
    };
    private static final String[] SU_DIRS = {
        "/data/local/tmp/", "/data/local/", "/data/local/bin/", "/data/local/xbin/", "/system/bin/", "/system/xbin/",
        "/system/sbin/", "/system_ext/bin/", "/product/bin/", "/vendor/bin/", "/odm/bin/", "/sbin/", "/su/bin/",
        "/cache/", "/data/", "/dev/", "/debug_ramdisk/",
    };

    private static final String[] SU_FILES = {"su", "magisk", "busybox"};

    // Turning one off passes skip-<first word> to unroot.sh.
    private static final String[][] OPTIONS = {
        {"updates", "Meta updates back on", "Turn this off if you want to root again later. Updates can patch it."},
        {"tweaks", "Undo tweaks", "Tiramisu's: controllers, hands, proximity sensor, USB, Wi-Fi sign-in, remote lock and wipe. Also the home screen ones from Quest Tweaks and EventHorizon."},
        {"installers", "Delete root downloads", "Root apps, modules, logs and backups of who had root. It looks inside, so renamed ones go too. A copy of your original startup files stays."},
        {"temp", "Empty the temp folder", "All of /data/local/tmp, even files that aren't from root."},
        {"profiles", "Delete spoofer profiles", "Only old Tiramisu versions made these. If you're playing on one, it's gone and your original save comes back."},
        {"pairings", "Forget paired PCs", "The wireless debugging ones. Tiramisu is on that list too."},
        {"restart", "Restart after", "You're still rooted until you do."},
    };

    // What you can take away from one game: what it's called, what that means for you, then the permissions behind it.
    // Only shown for games that ask for at least one. The ones with "op:" aren't normal permissions, Android has a separate list for those.
    static final String[][] REVOKE = {
        {"file reading outside the game's files", "Downloads, photos and videos. Its own saves still work. A few older games won't load without it.",
            "android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE", "op:MANAGE_EXTERNAL_STORAGE", "android.permission.READ_MEDIA_IMAGES",
            "android.permission.READ_MEDIA_VIDEO", "android.permission.READ_MEDIA_AUDIO", "android.permission.READ_MEDIA_VISUAL_USER_SELECTED", "android.permission.ACCESS_MEDIA_LOCATION"},
        {"the microphone", "Nobody in the game can hear you.", "android.permission.RECORD_AUDIO"},
        {"the cameras", "The ones on the headset that film your room.", "android.permission.CAMERA", "horizonos.permission.HEADSET_CAMERA"},
        {"your room scan", "Where your walls and furniture are. Mixed reality games need it.", "com.oculus.permission.USE_SCENE", "horizonos.permission.USE_SCENE"},
        {"face, eye and body tracking", "Your avatar stops copying you.",
            "com.oculus.permission.FACE_TRACKING", "com.oculus.permission.EYE_TRACKING", "com.oculus.permission.BODY_TRACKING"},
        {"your location", "Where you are in the real world.",
            "android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION", "android.permission.ACCESS_BACKGROUND_LOCATION"},
        {"Bluetooth and nearby devices", "Haptic vests and heart rate straps need it.", "android.permission.BLUETOOTH_CONNECT",
            "android.permission.BLUETOOTH_SCAN", "android.permission.BLUETOOTH_ADVERTISE", "android.permission.NEARBY_WIFI_DEVICES"},
        {"notifications", "No more popups from it.", "android.permission.POST_NOTIFICATIONS"},
        {"running in the background", "It can't do things while you're not playing.", "op:RUN_ANY_IN_BACKGROUND"},
    };

    // What a game has to have in its files to look for root: a name to show, then the text to search for.
    static final String[][] ROOT_CHECKS = {
        {"Magisk", "magisk", "Magisk", "zygisk"},
        {"KernelSU", "kernelsu", "KernelSU"},
        {"SukiSU", "sukisu"},
        {"Tiramisu", "tir.am.isu", "t1ramisu"},
        {"SuperSU", "eu.chainfire.supersu", "com.noshufou.android.su", "com.koushikdutta.superuser"},
        {"RootBeer", "RootBeer", "rootbeer"},
        {"su", "/xbin/su", "/sbin/su"},
    };

    // How a game asks Meta's safety app about the headset. Meta's kit puts it in most games, so having it doesn't mean the game uses it.
    static final String ASKS_META = "DeviceApplicationIntegrity";
    // Code, plus where Unity keeps a game's text. Not Meta's own library, that names everything in the kit.
    static final Pattern CODE = Pattern.compile("AndroidManifest\\.xml|(?!.*/libovrplatformloader\\.so).*\\.(dex|so|dll)|.*/global-metadata\\.dat");
    // Everything to look for in a game's files: the checks above, and all the root apps and files it could name.
    static final List<String> WORDS = new ArrayList<>();
    static {
        for (String[] c : ROOT_CHECKS) WORDS.addAll(Arrays.asList(c).subList(1, c.length));
        WORDS.add(ASKS_META);
        for (String[] a : APPS) WORDS.add(a[0]);
        for (String dir : SU_DIRS) for (String name : SU_FILES) WORDS.add(dir + name);
        for (String name : TEMP_FILES) WORDS.add("/data/local/tmp/" + name);
    }

    private final List<String> renamed = new ArrayList<>();
    private final List<String> unchecked = new ArrayList<>();
    private View side, remove, check, games, options, discord;
    private Carrot icon;
    private int picture;
    private boolean restarting;
    private Runnable back;
    private SharedPreferences prefs;
    private TextView headline, sub;
    private LinearLayout list;
    private ScrollView scroll;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.main);
        side = findViewById(R.id.side);
        icon = findViewById(R.id.icon);
        headline = findViewById(R.id.headline);
        sub = findViewById(R.id.sub);
        list = findViewById(R.id.list);
        scroll = findViewById(R.id.scroll);
        remove = findViewById(R.id.remove);
        check = findViewById(R.id.check);
        games = findViewById(R.id.games);
        options = findViewById(R.id.options);
        discord = findViewById(R.id.discord);
        prefs = getPreferences(MODE_PRIVATE);
        remove.setOnClickListener(v -> confirm());
        games.setOnClickListener(v -> checkGames());
        options.setOnClickListener(v -> showOptions());
        discord.setOnClickListener(v -> v.animate().scaleX(0.7f).scaleY(0.7f).rotation(-14).setDuration(110).setInterpolator(new DecelerateInterpolator()).withEndAction(() -> {
            v.animate().scaleX(1).scaleY(1).rotation(0).setDuration(650).setInterpolator(new OvershootInterpolator(4));
            openDiscord();
        }));
        check.setOnClickListener(v -> look());
        look();
        if (prefs.getBoolean("restarted", false)) {
            // Pick up where the restart left off.
            prefs.edit().remove("restarted").apply();
            restarting = true;
            icon.start(Carrot.RESTART);
            icon.postDelayed(() -> {
                if (!restarting) return;
                restarting = false;
                icon.show(picture);
            }, 1500);
        }
    }

    private void say(int colour, String big, String small) {
        say(colour, big, small, Carrot.CARROT);
    }

    private void say(int colour, String big, String small, int picture) {
        this.picture = picture;
        if (!restarting) icon.show(picture);
        ObjectAnimator fade = ObjectAnimator.ofArgb(side, "backgroundColor", ((ColorDrawable) side.getBackground()).getColor(), colour);
        fade.setAutoCancel(true); // Or the last one could finish after this one.
        fade.setDuration(400).start();
        sub.setText(small);
        if (big.contentEquals(headline.getText())) return;
        headline.setText(big);
        arrive(headline, 0, 0);
        arrive(sub, 0, 60);
    }

    /** Fades in while it slides into place: from below, or from the side if you say how far. */
    private void arrive(View v, float side, int delay) {
        float dp = getResources().getDisplayMetrics().density;
        v.setAlpha(0);
        v.setTranslationX(side * dp);
        v.setTranslationY(side == 0 ? 20 * dp : 0);
        v.animate().alpha(1).translationX(0).translationY(0).setStartDelay(delay).setDuration(400).setInterpolator(EASE);
    }

    /** Brings in what's on screen one by one, after the list has been filled. Further down it's all there already. */
    private void showList(int scrolled, float side) {
        list.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                list.getViewTreeObserver().removeOnPreDrawListener(this);
                scroll.scrollTo(0, scrolled);
                int top = scroll.getScrollY(), delay = 0;
                for (int i = 0; i < list.getChildCount(); i++) {
                    View row = list.getChildAt(i);
                    if (row.getBottom() < top || row.getTop() > top + scroll.getHeight()) continue;
                    arrive(row, side, delay);
                    delay = Math.min(delay + 35, 500);
                }
                return true;
            }
        });
    }

    private void busy(boolean on) {
        for (View b : new View[] {remove, check, games, options, discord}) {
            b.setEnabled(!on);
            b.animate().alpha(on ? 0.4f : 1).setDuration(200).setInterpolator(EASE);
        }
    }

    private void openDiscord() {
        Intent link = new Intent(Intent.ACTION_VIEW, Uri.parse("https://discord.gg/uwTDR8HmV3"));
        // Goes to whatever opens any website, so it's always the browser, even with Discord's own app installed.
        link.setSelector(new Intent(Intent.ACTION_VIEW, Uri.fromParts("http", "", null)).addCategory(Intent.CATEGORY_BROWSABLE));
        try {
            startActivity(link);
        } catch (ActivityNotFoundException e) {
            say(GREY, "No browser", "Our Discord is discord.gg/uwTDR8HmV3");
        }
    }

    @Override
    public void onBackPressed() {
        if (back != null) back.run();
        else super.onBackPressed();
    }

    private void clear() {
        list.removeAllViews();
        back = null;
    }

    private TextView text(String text, int size, int colour) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(colour);
        return t;
    }

    private TextView line(String text, int size, int colour) {
        TextView t = text(text, size, colour);
        t.setTextIsSelectable(true);
        list.addView(t);
        return t;
    }

    private void title(String text) {
        int gap = (int) (16 * getResources().getDisplayMetrics().density);
        line(text, 20, 0xFFFFFFFF).setPadding(0, gap, 0, gap / 8);
    }

    private void note(String name, String detail) {
        title(name);
        line(detail, 16, 0xFFB5B0AA);
    }

    private void section(String name, List<String[]> found) {
        int gap = (int) (16 * getResources().getDisplayMetrics().density);
        line(name + " (" + found.size() + ")", 26, 0xFFFFFFFF).setPadding(0, gap, 0, 0);
        String last = "";
        for (String[] f : found) {
            if (!f[0].equals(last)) title(f[0]);
            last = f[0];
            line(f[1], 15, 0xFFB5B0AA).setTypeface(Typeface.MONOSPACE);
        }
    }

    private TextView log(String text) {
        return line(text, 15, text.startsWith("!") ? 0xFFFF9A86 : text.startsWith("?") ? 0xFFF0C674 : 0xFFDAD6D0);
    }

    private boolean on(String option) {
        return prefs.getBoolean(option, true);
    }

    private void showOptions() {
        clear();
        say(GREY, "Options", "Root always goes, no matter what you pick here.");
        for (String[] o : OPTIONS) {
            toggle(o[1], o[2], on(o[0]), (v, yes) -> prefs.edit().putBoolean(o[0], yes).apply());
        }
        showList(0, 0);
    }

    private void toggle(String name, String detail, boolean on, CompoundButton.OnCheckedChangeListener changed) {
        int gap = (int) (16 * getResources().getDisplayMetrics().density);
        Switch s = new Switch(this);
        s.setText(name);
        s.setTextSize(20);
        s.setTextColor(0xFFFFFFFF);
        s.setPadding(0, gap, 0, gap / 4);
        s.setChecked(on);
        s.setOnCheckedChangeListener(changed);
        list.addView(s);
        line(detail, 16, 0xFFB5B0AA).setPadding(0, 0, gap * 5, 0);
    }

    /** Everything you installed yourself, minus the root apps. Meta's own are left out because the headset needs some of them. */
    private List<ApplicationInfo> games() {
        List<ApplicationInfo> games = new ArrayList<>();
        for (ApplicationInfo app : getPackageManager().getInstalledApplications(0)) {
            boolean skip = (app.flags & ApplicationInfo.FLAG_SYSTEM) != 0 || app.packageName.equals(getPackageName())
                || app.packageName.matches("com\\.(oculus|meta|facebook)\\..*");
            for (String[] a : APPS) skip |= a[0].equals(app.packageName);
            synchronized (renamed) {
                skip |= renamed.contains(app.packageName);
            }
            if (!skip) games.add(app);
        }
        return games;
    }

    private void checkGames() {
        busy(true);
        clear();
        say(GREY, "Games", "Checking…", Carrot.LOOK);
        new Thread(() -> {
            List<ApplicationInfo> games = games();
            Set<String> installed = new TreeSet<>();
            for (ApplicationInfo app : getPackageManager().getInstalledApplications(PackageManager.MATCH_UNINSTALLED_PACKAGES)) {
                if ((app.flags & ApplicationInfo.FLAG_SYSTEM) == 0) installed.add(app.packageName);
            }
            Set<String> all = new TreeSet<>(WORDS);
            all.addAll(installed);
            Words words = new Words(all);
            AtomicInteger done = new AtomicInteger();
            List<Game> rows = games.parallelStream().map(app -> {
                Game row = check(app, words, installed);
                runOnUiThread(() -> sub.setText("Checked " + done.incrementAndGet() + " of " + games.size()));
                return row;
            }).sorted(Comparator.comparing((Game g) -> !g.looks).thenComparing(g -> g.name.toLowerCase())).collect(Collectors.toList());
            runOnUiThread(() -> {
                busy(false);
                showGames(rows, 0, 0);
            });
        }).start();
    }

    private static final class Game {
        String name, id, detail;
        boolean looks;
        Drawable icon;
    }

    private Game check(ApplicationInfo app, Words words, Set<String> installed) {
        SharedPreferences read = getSharedPreferences("games", MODE_PRIVATE);
        Game game = new Game();
        game.name = app.loadLabel(getPackageManager()).toString();
        game.id = app.packageName;
        game.icon = app.loadIcon(getPackageManager());
        String saved = read.getString(app.packageName, "");
        // The folder name changes with every update, and the number with every change to what we look for.
        // shortcut: an app that isn't in APPS and got installed after a game was read isn't noticed until that game updates.
        String version = WORDS.hashCode() + app.sourceDir + "\n";
        if (!saved.startsWith(version)) {
            try {
                saved = version + String.join("\n", read(app, words));
            } catch (IOException | UncheckedIOException e) {
                game.detail = "Couldn't check this one.";
                return game;
            }
            read.edit().putString(app.packageName, saved).apply();
        }
        List<String> named = Arrays.asList(saved.substring(version.length()).split("\n"));
        Set<String> checks = new TreeSet<>(), here = new TreeSet<>();
        for (String[] c : ROOT_CHECKS) if (!Collections.disjoint(named, Arrays.asList(c).subList(1, c.length))) checks.add(c[0]);
        for (String n : named) {
            // We may only see /system/bin/su because you gave us root, so it says nothing about what the game sees.
            if (installed.contains(n) || n.startsWith("/") && !n.equals("/system/bin/su") && new File(n).exists()) here.add(n);
        }
        here.remove(app.packageName);
        game.looks = !checks.isEmpty();
        game.detail = !game.looks ? game.id
            : (checks.equals(Collections.singleton("su")) ? "Looks for su. Might only be for crash reports." : "Looks for " + String.join(", ", checks) + ".")
                + (here.isEmpty() ? "\nNothing named in its files is on this headset." : "\nNamed in its files and on this headset: " + String.join(", ", here));
        if (named.contains(ASKS_META)) game.detail += "\nCan ask Meta if the headset's rooted.";
        return game;
    }

    private void showGames(List<Game> rows, int scrolled, float from) {
        clear();
        int looking = 0;
        boolean rest = false;
        for (Game g : rows) {
            if (g.looks) {
                looking++;
            } else if (!rest) {
                rest = true;
                note("Nothing found in these", "They could still be hiding it, or checking online.");
            }
            View row = card(g, isOn(g.id) ? g.detail : "Switched off.\n" + g.detail);
            row.setOnClickListener(v -> {
                int here = scroll.getScrollY();
                showGame(g, () -> showGames(rows, here, -60));
            });
        }
        say(GREY, "Games", rows.isEmpty() ? "No games installed."
            : looking + " of " + rows.size() + " look for root." + (new File("/system/bin/su").exists() ? "\n\nRoot is on. Restart before you play." : "") + "\n\nPick one to change what it's allowed to do.");
        showList(scrolled, from);
    }

    /** A game's picture, name and a bit of text. */
    private View card(Game g, String detail) {
        float dp = getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(this), words = new LinearLayout(this);
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(g.icon);
        row.addView(icon, (int) (56 * dp), (int) (56 * dp));
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPadding((int) (16 * dp), 0, 0, 0);
        words.addView(text(g.name, 20, 0xFFFFFFFF));
        words.addView(text(detail, 16, 0xFFB5B0AA));
        row.addView(words, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int) (12 * dp), (int) (10 * dp), (int) (12 * dp), (int) (10 * dp));
        TypedValue ripple = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true);
        row.setBackgroundResource(ripple.resourceId);
        row.setStateListAnimator(AnimatorInflater.loadStateListAnimator(this, R.animator.press));
        // Moved out a bit, so the picture lines up with the rest and the highlight doesn't stick to it.
        LinearLayout.LayoutParams all = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        all.setMargins((int) (-12 * dp), 0, (int) (-12 * dp), 0);
        list.addView(row, all);
        return row;
    }

    private void sayGame() {
        say(GREY, "Games", "You need root to change these. They stay how you leave them, even without root.\n\nIf the game's open, it closes.");
    }

    private void showGame(Game g, Runnable goBack) {
        clear();
        back = goBack;
        sayGame();
        int gap = (int) (16 * getResources().getDisplayMetrics().density);
        TextView all = text("‹  All games", 18, 0xFFFFFFFF);
        all.setPadding(0, gap / 2, gap, gap);
        all.setOnClickListener(v -> goBack.run());
        list.addView(all, LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        card(g, g.detail);
        setting("Stop it from opening", "Your saves stay. Remove root undoes this one for you.", () -> !isOn(g.id),
            stop -> su("pm " + (stop ? "disable-user" : "enable") + user() + g.id));
        List<String> never = new ArrayList<>();
        for (String[] r : REVOKE) {
            List<String> asked = asked(g.id, r);
            if (asked.isEmpty()) never.add(r[0]);
            else setting("Revoke " + r[0], r[1], () -> isRevoked(g.id, r[0], asked), yes -> revoke(g.id, r[0], asked, yes));
        }
        if (!never.isEmpty()) note("It never asks for these, so it doesn't have them", String.join("\n", never));
        showList(0, 60);
    }

    /** A switch that only stays switched if it really worked. */
    private void setting(String name, String detail, BooleanSupplier now, Predicate<Boolean> change) {
        toggle(name, detail, now.getAsBoolean(), (button, on) -> {
            if (on == now.getAsBoolean()) return; // Us putting the switch back, below.
            button.setEnabled(false);
            new Thread(() -> {
                boolean worked = change.test(on) && on == now.getAsBoolean();
                runOnUiThread(() -> {
                    button.setEnabled(true);
                    if (worked) {
                        sayGame();
                    } else {
                        button.setChecked(!on);
                        say(RED, "Didn't work", "That needs root. Root again, turn on SoLongRoot in SukiSU, then try again.");
                    }
                });
            }).start();
        });
    }

    private static String user() {
        return " --user " + android.os.Process.myUid() / 100000 + " ";
    }

    private static boolean su(String command) {
        try {
            Process p = new ProcessBuilder("su", "-c", command).redirectErrorStream(true).redirectOutput(new File("/dev/null")).start();
            p.getOutputStream().close();
            return p.waitFor() == 0;
        } catch (IOException | InterruptedException e) {
            return false; // No su, or it refused us.
        }
    }

    /** The ones from this row that the game asks for and that can be taken away. */
    private List<String> asked(String game, String[] row) {
        List<String> asked = new ArrayList<>(Arrays.asList(row).subList(2, row.length));
        PackageManager pm = getPackageManager();
        try {
            String[] all = pm.getPackageInfo(game, PackageManager.GET_PERMISSIONS).requestedPermissions;
            List<String> wants = all == null ? Collections.emptyList() : Arrays.asList(all);
            asked.removeIf(p -> {
                if (p.startsWith("op:")) return !p.equals("op:RUN_ANY_IN_BACKGROUND") && !wants.contains(p.replace("op:", "android.permission."));
                try {
                    return !wants.contains(p) || pm.getPermissionInfo(p, 0).getProtection() != PermissionInfo.PROTECTION_DANGEROUS;
                } catch (PackageManager.NameNotFoundException e) {
                    return true; // This headset doesn't have that one.
                }
            });
            return asked;
        } catch (PackageManager.NameNotFoundException e) {
            return Collections.emptyList();
        }
    }

    private List<String> allowed(String game, List<String> asked) {
        List<String> allowed = new ArrayList<>();
        for (String p : asked) {
            try {
                if (p.startsWith("op:") ? getSystemService(AppOpsManager.class).unsafeCheckOpNoThrow("android:" + p.substring(3).toLowerCase(Locale.ROOT),
                        getPackageManager().getApplicationInfo(game, 0).uid, game) == AppOpsManager.MODE_ALLOWED
                    : getPackageManager().checkPermission(p, game) == PackageManager.PERMISSION_GRANTED) allowed.add(p);
            } catch (PackageManager.NameNotFoundException e) {
                // Uninstalled while we were looking.
            }
        }
        return allowed;
    }

    /** Remembers what the game was allowed before, so switching it back doesn't hand out more than that. */
    private SharedPreferences revoked() {
        return getSharedPreferences("revoked", MODE_PRIVATE);
    }

    private boolean isRevoked(String game, String name, List<String> asked) {
        return revoked().contains(game + " " + name) && allowed(game, asked).isEmpty();
    }

    private boolean revoke(String game, String name, List<String> asked, boolean yes) {
        String key = game + " " + name;
        Set<String> before = new TreeSet<>(revoked().getStringSet(key, Collections.emptySet()));
        if (yes) before.addAll(allowed(game, asked));
        if (!su(revokeCommand(user() + game + " ", asked, before, yes))) return false;
        if (yes) revoked().edit().putStringSet(key, before).apply();
        else revoked().edit().remove(key).apply();
        return true;
    }

    static String revokeCommand(String game, List<String> asked, Set<String> before, boolean yes) {
        List<String> commands = new ArrayList<>();
        for (String p : asked) {
            boolean had = before.contains(p);
            if (p.startsWith("op:")) {
                String mode = p.substring(3) + (yes ? " ignore" : had ? " allow" : " default");
                // Settings uses one or the other, depending on which it is.
                commands.add("appops set" + game.replaceFirst("(\\S+ )$", "--uid $1") + mode);
                commands.add("appops set" + game + mode);
            } else {
                if (yes || had) commands.add("pm " + (yes ? "revoke" : "grant") + game + p);
                // So it can't just ask again. Android 12 can't do this part.
                commands.add("{ pm " + (yes ? "set" : "clear") + "-permission-flags" + game + p + " user-fixed || true; }");
            }
        }
        return String.join(" && ", commands);
    }

    private boolean isOn(String game) {
        try {
            return getPackageManager().getApplicationInfo(game, 0).enabled;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    static Set<String> read(ApplicationInfo app, Words words) throws IOException {
        Set<String> found = new ConcurrentSkipListSet<>();
        List<String> apks = new ArrayList<>(Collections.singletonList(app.sourceDir));
        if (app.splitSourceDirs != null) Collections.addAll(apks, app.splitSourceDirs);
        for (String apk : apks) {
            try (ZipFile zip = new ZipFile(apk)) {
                zip.stream().filter(e -> CODE.matcher(e.getName()).matches()).collect(Collectors.toList()).parallelStream().forEach(e -> {
                    try (InputStream in = zip.getInputStream(e)) {
                        words.search(in, found);
                    } catch (IOException x) {
                        throw new UncheckedIOException(x);
                    }
                });
            }
        }
        return found;
    }

    private void look() {
        busy(true);
        clear();
        say(GREY, "Checking…", "With root on, it goes through every folder. Can take a few minutes.", Carrot.LOOK);
        new Thread(() -> {
            List<String[]> seen = find();
            List<String> unsure = new ArrayList<>();
            List<String[]> hidden = findWithRoot(seen, unsure);
            runOnUiThread(() -> show(seen, hidden, unsure));
        }).start();
    }

    /** Everything Remove root would take that a normal app can't see. Null if there's no root to look with. */
    private List<String[]> findWithRoot(List<String[]> seen, List<String> unsure) {
        List<String[]> hidden = new ArrayList<>();
        boolean ran = false;
        try {
            Process p = script("check " + arguments() + renamedApps());
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                for (String l; (l = r.readLine()) != null; ) {
                    ran |= l.equals(STARTED);
                    String[] f = l.split("\t", 2);
                    if (l.startsWith("?")) unsure.add(l);
                    else if (f.length == 2 && !has(seen, f[1])) hidden.add(f);
                }
            }
            if (p.waitFor() != 0 && ran) unchecked.add("Couldn't finish checking");
        } catch (IOException | InterruptedException e) {
            // No su, or it refused us.
        }
        if (!ran) return null;
        // SukiSU only shows this one to apps you've given root, so games don't see it. Magisk shows it to everyone.
        String[] magisk = null;
        for (String[] f : hidden) if (f[0].equals("Root is on")) magisk = f;
        if (magisk != null) {
            hidden.remove(magisk);
            seen.add(0, magisk);
        } else if (seen.removeIf(f -> f[1].equals("/system/bin/su"))) hidden.add(0, new String[] {"Root is on", "Restart before you open a game"});
        return hidden;
    }

    private static boolean has(List<String[]> found, String detail) {
        for (String[] f : found) if (f[1].equals(detail) || f[1].contains("[" + detail + "]") || f[1].contains(" " + detail + " ")) return true;
        return false;
    }

    private void show(List<String[]> seen, List<String[]> hidden, List<String> unsure) {
        busy(false);
        clear();
        int total = seen.size() + (hidden == null ? 0 : hidden.size());
        if (total > 0) {
            say(RED, "Found " + total + (total == 1 ? " thing" : " things"),
                hidden == null ? "Games can see this stuff." : "Games can see " + seen.size() + " of them.");
        } else if (!unchecked.isEmpty()) {
            say(GREY, "Not sure", "Couldn't check everything.");
        } else {
            say(GREEN, "Clean", hidden == null ? "Games can't see any root." : "Checked every folder.");
            if (!restarting) icon.done(Carrot.CARROT);
        }
        if (total == 0 && unchecked.isEmpty()) {
            note("Game still says you're rooted?", "Some games ask Meta, and Meta's answer can be up to a day old. Don't root again, and try tomorrow.");
        }
        if (hidden == null && total > 0) {
            note("There's probably more", "Root's off, so this is only what games can see. To see the rest: root again, turn on SoLongRoot in SukiSU > Superuser (Magisk asks by itself), press Check.");
        }
        if (!seen.isEmpty()) section("Games can see", seen);
        if (hidden != null && !hidden.isEmpty()) section("Hidden from games", hidden);
        if (!unsure.isEmpty()) title("Not sure about these");
        for (String l : unsure) log(l);
        for (String u : unchecked) note(u, "Press Check.");
        if (Settings.Global.getInt(getContentResolver(), Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1
            || Settings.Global.getInt(getContentResolver(), Settings.Global.ADB_ENABLED, 0) == 1) {
            note("Developer mode is on", "Not root, but some games don't like it.");
        }
        if (remoteWipeOff()) {
            note("Remote lock or wipe is off", "An old Tiramisu version could do that. Meta can't lock or wipe the headset if you lose it. Remove root switches it back on.");
        }
        showList(0, 0);
        try {
            List<String> last = Files.readAllLines(lastLog().toPath());
            title("Last run");
            for (String l : last) log(l);
        } catch (IOException e) {
            // Nothing removed yet.
        }
    }

    private boolean remoteWipeOff() {
        for (String part : new String[] {"RemoteWipeReceiver", "DeviceLockReceiver", "DisableDeviceJobService"}) {
            ComponentName c = new ComponentName("com.oculus.hlocompanion", "com.oculus.hlocompanion.deviceactions." + part);
            try {
                int state = getPackageManager().getComponentEnabledSetting(c);
                if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED || state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER) return true;
            } catch (IllegalArgumentException e) {
                // This headset doesn't have it.
            }
        }
        return false;
    }

    private File lastLog() {
        return new File(getFilesDir(), "last.txt");
    }

    /** Looks around as a normal app, the way a game does. */
    private List<String[]> find() {
        List<String[]> found = new ArrayList<>();
        List<String> hidden = new ArrayList<>();
        unchecked.clear();
        // This also lists apps that are gone but still in Android's records.
        for (ApplicationInfo app : getPackageManager().getInstalledApplications(PackageManager.MATCH_UNINSTALLED_PACKAGES)) {
            String name = null;
            for (String[] a : APPS) if (a[0].equals(app.packageName)) name = a[1];
            if (name != null) {
                found.add(new String[] {name, app.packageName});
            } else if ((app.flags & ApplicationInfo.FLAG_SYSTEM) == 0 && (app.packageName.toLowerCase(Locale.ROOT).matches(FORKS) || isManager(app))) {
                hidden.add(app.packageName);
                found.add(new String[] {"Looks like a root app", app.packageName});
            }
        }
        try {
            String version = getPackageManager().getPackageInfo("com.oculus.systemux", 0).versionName;
            if (version != null && version.contains("tiramisu")) found.add(new String[] {"Tiramisu's menu is still on", version});
        } catch (PackageManager.NameNotFoundException e) {
            // Not a Quest.
        }
        for (String dir : SU_DIRS) {
            for (String name : SU_FILES) {
                if (new File(dir + name).exists()) found.add(new String[] {name + " file", dir + name});
            }
        }
        for (String[] a : APPS) {
            for (String dir : new String[] {"data", "obb", "media"}) {
                File f = new File(Environment.getExternalStorageDirectory(), "Android/" + dir + "/" + a[0]);
                if (f.exists()) found.add(new String[] {a[1] + " folder", f.getPath()});
            }
        }
        for (String name : TEMP_FILES) {
            if (new File("/data/local/tmp/" + name).exists()) {
                found.add(new String[] {"Root leftover", "/data/local/tmp/" + name});
            }
        }
        if (!"user".equals(Build.TYPE)) found.add(new String[] {"Marked as a test build", "ro.build.type=" + Build.TYPE});
        if (Build.TAGS != null && Build.TAGS.contains("test-keys")) found.add(new String[] {"Signed with test keys", Build.TAGS});
        try {
            for (String l : Files.readAllLines(Paths.get("/proc/self/mountinfo"))) {
                if (l.matches(".* (/adb/|/local/tmp/|/data/adb/).*|.*(magisk|KSU|nometa|tiramisu).*|.* /(system/)?bin/true /.*")) found.add(new String[] {"Swapped system file", l});
            }
        } catch (IOException e) {
            unchecked.add("Couldn't check system files");
        }
        try {
            // What's loaded into this app. Zygisk and LSPosed load themselves into games.
            Set<String> loaded = new TreeSet<>();
            for (String l : Files.readAllLines(Paths.get("/proc/self/maps"))) {
                if (l.matches("(?i).*(/data/adb/|magisk|zygisk|kernelsu|sukisu|lsposed|libriru).*")) loaded.add(l.substring(l.lastIndexOf(' ') + 1));
            }
            for (String l : loaded) found.add(new String[] {"Loaded into apps", l});
        } catch (IOException e) {
            unchecked.add("Couldn't check what's loaded into apps");
        }
        try {
            Process p = new ProcessBuilder("getprop").redirectErrorStream(true).start();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                for (String l; (l = r.readLine()) != null; ) {
                    // Tiramisu is also what Google called Android 13, so every headset has it in this list.
                    if (l.startsWith("[ro.build.version.known_codenames]")) continue;
                    if (l.matches("(?i).*(tiramisu|sukisu|kernelsu|magisk|zygisk|susfs|lsposed|libriru).*|\\[ro\\.debuggable\\]: \\[1\\]|\\[ro\\.secure\\]: \\[0\\]")
                        && !l.endsWith(": []")) {
                        found.add(new String[] {"System setting", l});
                    }
                }
            }
        } catch (IOException e) {
            unchecked.add("Couldn't check system settings");
        }
        synchronized (renamed) {
            renamed.clear();
            renamed.addAll(hidden);
        }
        return found;
    }

    private static boolean isManager(ApplicationInfo app) {
        if (app.sourceDir == null) return false;
        try (ZipFile apk = new ZipFile(app.sourceDir)) {
            for (ZipEntry e : Collections.list(apk.entries())) if (e.getName().matches(ROOT_FILES)) return true;
        } catch (IOException e) {
            // Uninstalled while we were looking.
        }
        return false;
    }

    private void confirm() {
        String fake = renamedApps();
        String text = "Uninstalls Tiramisu, SukiSU, Magisk and any other root apps, and deletes all your modules. Your games stay.";
        if (!fake.isEmpty()) text += "\n\nThis looks like a root app too, so it's going: " + fake;
        if (on("profiles")) text += "\n\nSpoofer profiles get deleted. If you're playing on one, you're back on your original save.";
        if (on("installers")) text += "\n\nRoot apps and modules in Downloads get deleted, even renamed ones.";
        if (on("temp")) text += "\n\nThe temp folder gets emptied, whatever's in it.";
        if (on("updates")) text += "\n\nMeta updates come back on. One of them could patch root for good.";
        if (on("pairings")) text += "\n\nWireless debugging PCs need pairing again.";
        StringBuilder enable = new StringBuilder();
        List<String> off = new ArrayList<>();
        for (ApplicationInfo game : games()) {
            if (game.enabled) continue;
            off.add(game.loadLabel(getPackageManager()).toString());
            enable.append("enable-").append(game.packageName).append(' ');
        }
        if (!off.isEmpty()) text += "\n\nGames that are off get switched back on: " + String.join(", ", off) + ".";
        text += on("restart") ? "\n\nThe headset restarts after." : "\n\nRestart it yourself after. Root isn't fully off until then.";
        new AlertDialog.Builder(this)
            .setTitle("Say goodbye to root?")
            .setMessage(text)
            .setPositiveButton("Remove root", (d, w) -> run(arguments() + enable + fake))
            .setNegativeButton("Cancel", null)
            .show();
    }

    private String renamedApps() {
        synchronized (renamed) {
            return String.join(" ", renamed);
        }
    }

    private String arguments() {
        StringBuilder skipped = new StringBuilder();
        for (String[] o : OPTIONS) if (!on(o[0])) skipped.append("skip-").append(o[0]).append(' ');
        return skipped.toString();
    }

    private Process script(String arguments) throws IOException {
        File script = new File(getFilesDir(), "unroot.sh");
        try (InputStream in = getAssets().open("unroot.sh")) {
            Files.copy(in, script.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        Process p = new ProcessBuilder("su", "-c", "sh " + script + " " + arguments).redirectErrorStream(true).start();
        p.getOutputStream().close();
        return p;
    }

    private void run(String arguments) {
        busy(true);
        clear();
        restarting = false;
        say(GREY, "Removing…", "Takes a few minutes. Keep the headset on.", Carrot.PULL);
        new Thread(() -> {
            int code = -1;
            boolean ran = false;
            try {
                Process p = script(arguments);
                try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                     FileWriter saved = new FileWriter(lastLog())) {
                    for (String l; (l = r.readLine()) != null; ) {
                        ran |= l.equals(STARTED);
                        saved.write(l + "\n");
                        saved.flush();
                        String text = l;
                        runOnUiThread(() -> {
                            arrive(log(text), 24, 0);
                            icon.pull();
                            if (text.startsWith("Done. Restarting")) {
                                say(GREEN, "Done", "Restarting.");
                                icon.done(Carrot.RESTART);
                                restarting = true;
                                prefs.edit().putBoolean("restarted", true).apply();
                            }
                            scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
                        });
                    }
                }
                code = p.waitFor();
            } catch (IOException | InterruptedException e) {
                // No su, or it refused us. Handled below.
            }
            int result = code;
            boolean started = ran;
            runOnUiThread(() -> finished(started, result));
        }).start();
    }

    private void finished(boolean started, int code) {
        busy(false);
        if (started && code == 0) {
            if (restarting) return; // It already says so.
            say(GREEN, "Done", "Restart to finish.");
            icon.done(Carrot.CARROT);
        } else if (started && code == 1) {
            say(RED, "Some of it's stuck", "Check the red lines. You're still rooted, so run it again.");
        } else if (started && code == 3) {
            say(GREEN, "Nothing here", "Nothing was changed.");
        } else if (started) {
            say(RED, "Stopped halfway", "Press Remove root again.");
        } else {
            say(RED, "Needs root", "Nothing's been removed yet.");
            list.removeAllViews();
            note("1. Root again", "With Tiramisu, or whatever you used. It goes off every time you restart.");
            note("2. Let SoLongRoot use it", "SukiSU > Superuser > SoLongRoot. If you have Magisk, press Grant when it asks.");
            note("3. Press Remove root", "");
            showList(0, 0);
        }
    }
}
