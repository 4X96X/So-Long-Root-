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
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.service.quicksettings.TileService;
import android.text.InputFilter;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class MainActivity extends Activity {
    private static final int RED = 0xFFA63A28, GREEN = 0xFF1E6847, GREY = 0xFF4A4744;

    // Fast at first, then settles.
    private static final Interpolator EASE = new PathInterpolator(0.16f, 1, 0.3f, 1);

    private static final String STARTED = "Starting";
    private static final String BESIDE = "Keep this next to Settings, so you can see both.";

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
        {"com.buffter.quest3sroot", "BUFFTER"},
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
        {"com.formyhm.hiderootPremium", "Hide Root Premium"},
        {"com.amphoras.hidemyroot", "Hide My Root"},
        {"com.amphoras.hidemyrootadfree", "Hide My Root"},
        {"org.frknkrc44.hma_oss", "Hide My Applist (HMA-OSS)"},
        {"com.fox2code.mmm", "Magisk module manager"},
        {"com.dergoogler.mmrl", "Module manager (MMRL)"},
        {"io.github.a13e300.ksuwebui", "KernelSU WebUI"},
        {"com.devadvance.rootcloak", "RootCloak"},
        {"com.devadvance.rootcloakplus", "RootCloak Plus"},
        {"com.saurik.substrate", "Cydia Substrate"},
        {"com.zachspong.temprootremovejb", "Temp Root Remover"},
    };
    // Not root, but the checks games use have these on the same list.
    private static final String COUNTED = "com\\.(chelpus\\.(lackypatch|luckypatcher)|dimonvideo\\.luckypatcher|forpda\\.lp|koushikdutta\\.rommanager.*|ramdroid\\.appquarantine.*|android\\.vending\\.billing\\.InAppBillingService\\..*)";
    // Root apps get renamed to hide, but they always ship one of these. The assets are for ones that carry a Magisk to install.
    static final String ROOT_FILES = "(?i)lib/[^/]+/lib(ksud|kernelsu|apd|adbroot|magiskboot|magiskinit)\\.so"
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
    // Only for Check. Games rarely look for these, so they're not worth searching every game for.
    private static final String[] MORE_SU_FILES = {
        "magisk32", "magisk64", "magiskpolicy", "magiskinit", "magiskboot", "magiskhide", "resetprop", "supolicy", "daemonsu", "su-backup", ".su", "ksud", "ksu", "ksu_susfs",
        "susfs", "zygiskd", "zygisk", "apd", "kpatch", "lspd", "riru", "tiramisu", "sukisu", "frida-server", "frida", "Superuser.apk", "SuperSU.apk", "Magisk.apk",
    };
    private static final String[] ROOT_PATHS = {
        "/system/app/Superuser.apk", "/system/app/Superuser", "/system/app/SuperSU", "/system/app/SuperSU.apk", "/system/priv-app/Superuser", "/system/priv-app/SuperSU",
        "/system/etc/init.d/99SuperSUDaemon", "/system/addon.d/99-magisk.sh", "/system/addon.d/99-SuperSU.sh", "/system/bin/.ext", "/system/xbin/ku.sud",
        "/system/usr/we-need-root", "/system/etc/.installed_su_daemon", "/system/framework/XposedBridge.jar", "/system/lib64/libriru.so", "/system/lib64/libriruloader.so",
        "/system/lib64/libzygisk.so", "/system/lib64/libxposed_art.so", "/init.magisk.rc", "/init.supersu.rc", "/su", "/magisk", "/.magisk", "/sbin/.magisk", "/dev/.magisk",
        "/dev/.magisk.unblock", "/dev/zygisk", "/dev/riru", "/debug_ramdisk/.magisk", "/debug_ramdisk/su", "/cache/.disable_magisk", "/cache/magisk.log", "/cache/.supersu",
        "/data/magisk.img", "/data/su.img", "/data/Magisk.apk", "/data/.supersu", "/data/.magisk", "/data/unencrypted/magisk", "/data/encore", "/data/DNA", "/data/local/stryker",
        "/data/local/luckys", "/data/local/MIO", "/data/local/frida-server", "/data/misc/riru", "/data/system/xlua", "/data/system/xedge", "/data/system/nyazygisk",
        "/data/system/junge", "/metadata/ksu", "/metadata/magisk", "/sys/module/kernelsu", "/sys/kernel/ksu", "/proc/ksu", "/proc/sukisu",
    };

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
    private int apps, files, settings;
    private boolean throughAdb;
    private View side, remove, check, games, options, discord;
    private Carrot icon;
    private int picture;
    private boolean restarting;
    private Runnable back;
    private Wireless wireless;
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
        remove.setOnClickListener(v -> warnFast(this::confirm));
        games.setOnClickListener(v -> checkGames());
        options.setOnClickListener(v -> showOptions());
        discord.setOnClickListener(v -> v.animate().scaleX(0.7f).scaleY(0.7f).rotation(-14).setDuration(110).setInterpolator(new DecelerateInterpolator()).withEndAction(() -> {
            v.animate().scaleX(1).scaleY(1).rotation(0).setDuration(650).setInterpolator(new OvershootInterpolator(4));
            openDiscord();
        }));
        check.setOnClickListener(v -> look());
        if (fastMode()) say(GREY, "Ready", "Press Check to scan your headset.");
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
        if (wireless != null) wireless.stopLooking();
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

    private void section(String name) {
        line(name, 26, 0xFFFFFFFF).setPadding(0, (int) (16 * getResources().getDisplayMetrics().density), 0, 0);
    }

    private void section(String name, List<String[]> found) {
        section(name + " (" + found.size() + ")");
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

    private boolean fastMode() {
        return prefs.getBoolean("fastMode", false);
    }

    private void showOptions() {
        clear();
        say(GREY, "Options", "Root always goes, no matter what you pick here.");
        toggle("Fast Mode", "Check and remove faster. Skips the extra file report and waits 2 seconds before restarting.",
            fastMode(), (v, yes) -> prefs.edit().putBoolean("fastMode", yes).apply());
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

    private void warnFast(Runnable action) {
        if (!fastMode()) {
            action.run();
            return;
        }
        new AlertDialog.Builder(this)
            .setTitle("warning!")
            .setMessage("Fast mode may be unstable and may not de-root your full headset.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Continue", (dialog, which) -> action.run())
            .show();
    }

    private void look() {
        if (fastMode() && back != null) {
            busy(false);
            clear();
            say(GREY, "Ready", "Press Check to scan your headset.");
        }
        warnFast(this::startCheck);
    }

    private void startCheck() {
        busy(true);
        clear();
        say(GREY, "Checking…", fastMode() ? "Fast Mode skips the extra file report." : "With root on, it goes through every folder. Can take a few minutes.", Carrot.LOOK);
        new Thread(() -> {
            List<String> unsure = new ArrayList<>();
            List<String[]> seen = find(unsure);
            List<String[]> hidden = findWithRoot(seen, unsure);
            runOnUiThread(() -> show(seen, hidden, unsure));
        }).start();
    }

    /** Everything Remove root would take that a normal app can't see. Null if there's no root or wireless debugging to look with. */
    private List<String[]> findWithRoot(List<String[]> seen, List<String> unsure) {
        String arguments = (fastMode() ? "check fast " : "check ") + arguments() + renamedApps();
        List<String[]> hidden = null;
        throughAdb = false;
        try {
            hidden = listed(script(arguments), seen, unsure);
        } catch (IOException | InterruptedException e) {
            // No su, or it refused us.
        }
        if (hidden == null && wireless != null && wireless.ready()) {
            try {
                hidden = listed(wireless.script(new String(scriptText()), arguments), seen, unsure);
                throughAdb = hidden != null;
            } catch (IOException | InterruptedException e) {
                // Someone switched wireless debugging off.
            }
        }
        if (hidden == null) return null;
        // The script knows more about these.
        for (String[] f : hidden) unsure.removeIf(l -> l.endsWith(": " + f[1]));
        // SukiSU only shows this one to apps you've given root, so games don't see it. Magisk shows it to everyone.
        String[] magisk = null;
        for (String[] f : hidden) if (f[0].equals("Root is on")) magisk = f;
        if (magisk != null) {
            hidden.remove(magisk);
            seen.add(0, magisk);
        } else if (seen.removeIf(f -> f[1].equals("/system/bin/su"))) hidden.add(0, new String[] {"Root is on", "Restart before you open a game"});
        return hidden;
    }

    /** Null if the script never started. */
    private List<String[]> listed(Process p, List<String[]> seen, List<String> unsure) throws IOException, InterruptedException {
        List<String[]> hidden = new ArrayList<>();
        boolean ran = false;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            for (String l; (l = r.readLine()) != null; ) {
                ran |= l.equals(STARTED);
                String[] f = l.split("\t", 2);
                if (l.startsWith("?")) {
                    if (!unsure.contains(l)) unsure.add(l);
                } else if (f.length == 2 && !has(seen, f[1])) {
                    hidden.add(f);
                }
            }
        }
        if (p.waitFor() != 0 && ran) unchecked.add("Couldn't finish checking");
        return ran ? hidden : null;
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
            say(GREEN, fastMode() ? "Nothing found" : "Clean", fastMode() ? "Fast check finished. Turn off Fast Mode for the full report." : hidden == null ? "Games can't see any root." : throughAdb ? "Checked everything it can without root." : "Checked every folder.");
            if (!restarting) icon.done(Carrot.CARROT);
        }
        if (total == 0 && unchecked.isEmpty()) {
            note("Game still says you're rooted?", "Some games ask Meta, and Meta's answer can be up to a day old. Don't root again, and try tomorrow.");
        }
        if (hidden == null && Build.VERSION.SDK_INT >= 31) {
            note(total > 0 ? "There's probably more" : "Want to be sure?", "Root's off, so this is only what games can see. Wireless pairing also gets it into the temp folder, Downloads, settings and everything that's running.");
            button("Check deeper", () -> pairing("Pair and check", this::look, this::look));
        } else if (hidden == null && total > 0) {
            note("There's probably more", "Root's off, so this is only what games can see. To see the rest: root again, turn on SoLongRoot in SukiSU > Superuser (Magisk asks by itself), press Check.");
        } else if (throughAdb) {
            note("Wireless debugging is still on", "So Remove root can use it. It goes off after that, or when you close SoLongRoot.");
        }
        if (!seen.isEmpty()) section("Games can see", seen);
        if (hidden != null && !hidden.isEmpty()) section("Hidden from games", hidden);
        if (!unsure.isEmpty()) title("Not sure about these");
        for (String l : unsure) log(l);
        for (String u : unchecked) note(u, "Press Check.");
        note("What it looked at", String.format(Locale.US, "%,d apps, %,d files and %,d settings", apps, files, settings)
            + (fastMode() ? ". Fast Mode skipped the extra file report." : hidden == null ? "." : throughAdb ? ", then every folder ADB can open." : ", then every folder on the headset."));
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
            if (isOff(new ComponentName("com.oculus.hlocompanion", "com.oculus.hlocompanion.deviceactions." + part))) return true;
        }
        return false;
    }

    private File lastLog() {
        return new File(getFilesDir(), "last.txt");
    }

    /** Looks around as a normal app, the way a game does. Unsure gets the things Remove root leaves alone. */
    private List<String[]> find(List<String> unsure) {
        List<String[]> found = new ArrayList<>();
        List<String> hidden = new ArrayList<>();
        unchecked.clear();
        apps = files = settings = 0;
        Set<String> metas = scriptList("NOMETA");
        // This also lists apps that are gone but still in Android's records.
        for (ApplicationInfo app : getPackageManager().getInstalledApplications(PackageManager.MATCH_UNINSTALLED_PACKAGES | PackageManager.GET_META_DATA)) {
            apps++;
            String name = null;
            for (String[] a : APPS) if (a[0].equals(app.packageName)) name = a[1];
            if (name != null) {
                found.add(new String[] {name, app.packageName});
            } else if ((app.flags & ApplicationInfo.FLAG_SYSTEM) != 0) {
                if (!app.enabled && metas.contains(app.packageName)) unsure.add("? A Meta app that's off. Root tools do that, but Meta or you could have too: " + app.packageName);
            } else if (app.packageName.toLowerCase(Locale.ROOT).matches(FORKS) || isManager(app)) {
                hidden.add(app.packageName);
                found.add(new String[] {"Looks like a root app", app.packageName});
            } else if (app.packageName.matches(COUNTED)) {
                unsure.add("? Not root, but some games count it as root: " + app.packageName);
            } else if (app.metaData != null && (app.metaData.containsKey("xposedmodule") || app.metaData.containsKey("xposedminversion"))) {
                unsure.add("? An add-on for LSPosed. Some games look for those: " + app.packageName);
            }
        }
        Set<String> parts = scriptList("UPDATES");
        parts.addAll(scriptList("HOME_PARTS"));
        for (String part : parts) {
            if (isOff(ComponentName.unflattenFromString(part))) unsure.add("? Part of a Meta app that's off. Root tools do that, but Meta could have too: " + part.substring(part.indexOf('/') + 1));
        }
        try {
            String version = getPackageManager().getPackageInfo("com.oculus.systemux", 0).versionName;
            if (version != null && version.contains("tiramisu")) found.add(new String[] {"Tiramisu's menu is still on", version});
        } catch (PackageManager.NameNotFoundException e) {
            // Not a Quest.
        }
        Set<String> dirs = new LinkedHashSet<>(Arrays.asList(SU_DIRS));
        // Where Android itself looks for commands.
        String path = System.getenv("PATH");
        if (path != null) for (String dir : path.split(":")) if (dir.startsWith("/")) dirs.add(dir.endsWith("/") ? dir : dir + "/");
        Set<String> paths = new LinkedHashSet<>();
        for (String dir : dirs) {
            for (String name : SU_FILES) paths.add(dir + name);
            for (String name : MORE_SU_FILES) paths.add(dir + name);
        }
        Set<String> temp = new LinkedHashSet<>();
        for (String name : TEMP_FILES) temp.add("/data/local/tmp/" + name);
        paths.addAll(Arrays.asList(ROOT_PATHS));
        // Apps can't list this folder, unless something opened it up.
        String[] all = new File("/data/local/tmp").list();
        if (all != null) for (String name : all) temp.add("/data/local/tmp/" + name);
        paths.removeAll(temp);
        for (String f : paths) if (there(f)) found.add(new String[] {f.substring(f.lastIndexOf('/') + 1) + " file", f});
        for (String f : temp) if (there(f)) found.add(new String[] {"Root leftover", f});
        for (String[] a : APPS) {
            for (String dir : new String[] {"data", "obb", "media"}) {
                String f = new File(Environment.getExternalStorageDirectory(), "Android/" + dir + "/" + a[0]).getPath();
                if (there(f)) found.add(new String[] {a[1] + " folder", f});
            }
        }
        if (!"user".equals(Build.TYPE)) found.add(new String[] {"Marked as a test build", "ro.build.type=" + Build.TYPE});
        if (Build.TAGS != null && Build.TAGS.contains("test-keys")) found.add(new String[] {"Signed with test keys", Build.TAGS});
        String kernel = System.getProperty("os.version", "");
        if (kernel.matches("(?i).*(kernelsu|sukisu|susfs|apatch|[-_.]ksu).*")) found.add(new String[] {"Changed kernel", kernel});
        try {
            // Apps aren't even allowed to read this while it's on.
            if (new String(Files.readAllBytes(Paths.get("/sys/fs/selinux/enforce"))).startsWith("0")) found.add(new String[] {"Android's protection is off", "SELinux is permissive"});
        } catch (IOException e) {
            // On, the way it should be.
        }
        if (listening(27042)) found.add(new String[] {"Frida is running", "port 27042"});
        if (listening(5555)) found.add(new String[] {"ADB is open to your Wi-Fi", "port 5555"});
        try {
            for (String l : Files.readAllLines(Paths.get("/proc/self/mountinfo"))) {
                if (l.matches(".* (/adb/|/local/tmp/|/data/adb/).*|.*(magisk|KSU|nometa|tiramisu|susfs|zygisk|lsposed).*|.* /(system/)?bin/true /.*")) {
                    found.add(new String[] {"Swapped system file", l});
                } else if (l.matches("\\S+ \\S+ \\S+ \\S+ /(system|vendor|product|system_ext|odm)(/\\S*)? .* - (tmpfs|overlay) .*")) {
                    unsure.add("? Something's mounted over part of the system. Root modules do that: " + l.split(" ")[4]);
                } else if (l.matches("\\S+ \\S+ \\S+ \\S+ /(system|vendor|product|system_ext|odm|sbin|etc)(/x?s?bin)? rw\\b.*")) {
                    found.add(new String[] {"System can be changed", l.split(" ")[4]});
                }
            }
        } catch (IOException e) {
            unchecked.add("Couldn't check system files");
        }
        try {
            // What's loaded into this app. Zygisk and LSPosed load themselves into games.
            Set<String> loaded = new TreeSet<>();
            for (String l : Files.readAllLines(Paths.get("/proc/self/maps"))) {
                if (l.matches("(?i).*(/data/adb/|/data/local/tmp/|magisk|zygisk|kernelsu|sukisu|lsposed|lsplant|libriru|(?<!e)xposed|substrate|frida).*")) loaded.add(l.substring(l.lastIndexOf(' ') + 1));
            }
            for (String l : loaded) found.add(new String[] {"Loaded into apps", l});
        } catch (IOException e) {
            unchecked.add("Couldn't check what's loaded into apps");
        }
        try {
            Process p = new ProcessBuilder("getprop").redirectErrorStream(true).start();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                for (String l; (l = r.readLine()) != null; ) {
                    settings++;
                    // Tiramisu is also what Google called Android 13, so every headset has it in this list.
                    if (l.startsWith("[ro.build.version.known_codenames]")) continue;
                    if (l.matches(UNLOCKED)) {
                        if (!unsure.contains(UNLOCKED_NOTE)) unsure.add(UNLOCKED_NOTE);
                    } else if (l.matches(ROOT_SETTINGS) && !l.endsWith(": []")) {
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

    private static final String ROOT_SETTINGS = "(?i).*(tiramisu|sukisu|kernelsu|magisk|zygisk|susfs|lsposed|libriru|supersu|frida).*|\\[ro\\.debuggable\\]: \\[1\\]|\\[ro\\.secure\\]: \\[0\\]"
        + "|\\[service\\.adb\\.root\\]: \\[1\\]|\\[persist\\.ovr\\.ota\\.enabled\\]: \\[false\\]|\\[ro\\.boot\\.veritymode\\]: \\[(disabled|logging)\\]";
    private static final String UNLOCKED = "\\[ro\\.boot\\.(verifiedbootstate\\]: \\[orange|flash\\.locked\\]: \\[0|vbmeta\\.device_state\\]: \\[unlocked)\\]";
    // Word for word what unroot.sh says, so it's not listed twice.
    private static final String UNLOCKED_NOTE = "? The bootloader is unlocked. Games can ask Meta about that, and nothing here can change it.";

    /** Whether something's there, even if we're not allowed to touch it or it's a link to nothing. */
    boolean there(String path) {
        files++;
        try {
            Files.readAttributes(Paths.get(path), BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            return true;
        } catch (AccessDeniedException e) {
            // It exists, unless a made-up name gets the same answer. Then the whole folder is closed and this says nothing.
            try {
                Files.readAttributes(Paths.get(path).resolveSibling("solongroot-made-this-up"), BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            } catch (NoSuchFileException none) {
                return true;
            } catch (IOException closed) {
                return false;
            }
            return false;
        } catch (IOException e) {
            return false;
        }
    }

    private static boolean listening(int port) {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("127.0.0.1", port), 300);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /** One of the lists at the top of unroot.sh. */
    private Set<String> scriptList(String name) {
        try {
            Matcher m = Pattern.compile("(?m)^" + name + "=\"([^\"]*)\"").matcher(new String(scriptText()));
            if (m.find()) return new LinkedHashSet<>(Arrays.asList(m.group(1).split("\\s+")));
        } catch (IOException e) {
            // It's in the app, so it can always be read.
        }
        return new LinkedHashSet<>();
    }

    private boolean isOff(ComponentName part) {
        try {
            int state = getPackageManager().getComponentEnabledSetting(part);
            return state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED || state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER;
        } catch (IllegalArgumentException e) {
            return false; // This headset doesn't have it.
        }
    }

    private static final Pattern MANAGER_ENTRY = Pattern.compile(ROOT_FILES);

    private static boolean isManager(ApplicationInfo app) {
        List<String> apks = new ArrayList<>();
        if (app.sourceDir != null) apks.add(app.sourceDir);
        // Some apps come in pieces, with the part we want in one of the others.
        if (app.splitSourceDirs != null) apks.addAll(Arrays.asList(app.splitSourceDirs));
        for (String file : apks) {
            try (ZipFile apk = new ZipFile(file)) {
                java.util.Enumeration<? extends ZipEntry> entries = apk.entries();
                Matcher matcher = MANAGER_ENTRY.matcher("");
                while (entries.hasMoreElements()) {
                    if (matcher.reset(entries.nextElement().getName()).matches()) return true;
                }
            } catch (IOException e) {
                // Uninstalled while we were looking.
            }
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
        boolean fast = fastMode();
        if (fast) text += "\n\nFast Mode skips the extra file report. Removal and verification stay the same.";
        text += on("restart") ? (fast ? "\n\nThe headset restarts 2 seconds after cleanup." : "\n\nThe headset restarts after.") : "\n\nRestart it yourself after. Root isn't fully off until then.";
        new AlertDialog.Builder(this)
            .setTitle("Say goodbye to root?")
            .setMessage(text)
            .setPositiveButton("Remove root", (d, w) -> run((fast ? "fast " : "") + arguments() + enable + fake, null))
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
        Files.write(script.toPath(), scriptText());
        Process p = new ProcessBuilder("su", "-c", "sh " + script + " " + arguments).redirectErrorStream(true).start();
        p.getOutputStream().close();
        return p;
    }

    private byte[] scriptText() throws IOException {
        ByteArrayOutputStream text = new ByteArrayOutputStream();
        try (InputStream in = getAssets().open("unroot.sh")) {
            byte[] part = new byte[8192];
            for (int n; (n = in.read(part)) > 0; ) text.write(part, 0, n);
        }
        return text.toByteArray();
    }

    /** With root if wireless is null, or else through the wireless debugging it's paired with. */
    private void run(String arguments, Wireless wireless) {
        busy(true);
        clear();
        restarting = false;
        say(GREY, "Removing…", arguments.startsWith("fast ") ? "Fast Mode is on. Checking, removing and verifying. Keep the headset on." : "It checks, removes, then checks again until nothing turns up. Can take 10 minutes, so keep the headset on.", Carrot.PULL);
        new Thread(() -> {
            int code = -1;
            boolean ran = false;
            try {
                Process p = wireless == null ? script(arguments) : wireless.script(new String(scriptText()), arguments);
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
            if (wireless != null) wireless.switchOff();
            int result = code;
            boolean started = ran;
            runOnUiThread(() -> finished(started, result, arguments, wireless));
        }).start();
    }

    private void finished(boolean started, int code, String arguments, Wireless wireless) {
        busy(false);
        if (restarting) {
            // It already says so.
        } else if (started && code == 0) {
            say(GREEN, "Done", "Restart to finish.");
            icon.done(Carrot.CARROT);
        } else if (started && code == 1) {
            say(RED, "Some of it's stuck", wireless == null ? "Check the red lines. You're still rooted, so run it again."
                : "Check the red lines. Those need root to come off.");
        } else if (started && code == 3) {
            say(GREEN, "Nothing here", "Nothing was changed.");
        } else if (started) {
            say(RED, "Stopped halfway", "Press Remove root again.");
        } else if (wireless != null) {
            say(RED, "Lost it", "Nothing's been removed yet. Is Wireless debugging still on?");
            button("Try again", () -> pairToRemove(arguments));
        } else if (this.wireless != null && this.wireless.ready()) {
            // Paired already, to check.
            run(arguments, this.wireless);
        } else {
            needsRoot(arguments);
        }
    }

    private void needsRoot(String arguments) {
        say(RED, "Needs root", "Nothing's been removed yet.");
        clear();
        if (Build.VERSION.SDK_INT >= 31) {
            note("Don't want to root again?", "Wireless pairing gets rid of everything it can without root: root apps, Downloads, most of the temp folder and settings. What's left is in folders that games can't see.");
            button("Use wireless pairing", () -> pairToRemove(arguments));
            section("Or root one last time. That gets all of it");
        }
        note("1. Root again", "With Tiramisu, or whatever you used. It goes off every time you restart.");
        note("2. Let SoLongRoot use it", "SukiSU > Superuser > SoLongRoot. If you have Magisk, press Grant when it asks.");
        note("3. Press Remove root", "");
        showList(0, 0);
    }

    private void pairToRemove(String arguments) {
        pairing("Pair and remove root", () -> run(arguments, wireless), () -> needsRoot(arguments));
    }

    /** Where you type the code from Settings. Then it goes straight on to what you came for. */
    private void pairing(String doIt, Runnable next, Runnable goBack) {
        clear();
        say(GREY, "Wireless pairing", BESIDE);
        note("1. Open developer settings", "Turn on Wireless debugging. If you get a long list, look for it there and press its name. You need to be on Wi-Fi.");
        button("Open developer settings", this::openDeveloperSettings);
        note("2. Press Pair device with pairing code", "A box with 6 digits comes up. Leave it open, or the code stops working.");
        title("3. Type the 6 digits here");
        EditText code = number("Code", 6), port = number("Port", 5);
        TextView status = line("", 16, 0xFFB5B0AA);
        port.setVisibility(View.GONE);
        if (wireless == null) wireless = new Wireless(this);
        Wireless w = wireless;
        w.look(() -> runOnUiThread(() -> status.setText(w.pairPort > 0 ? "Found the box. Type its code." : "Waiting for the box with the code…")));
        View go = button(doIt, () -> { });
        go.setOnClickListener(v -> {
            if (code.length() < 6 && !w.paired) {
                status.setText("The code has 6 digits.");
                return;
            }
            busy(true);
            go.setEnabled(false);
            status.setText("Pairing…");
            String digits = code.getText().toString();
            int typed = port.length() == 0 ? 0 : Integer.parseInt(port.getText().toString());
            new Thread(() -> {
                String problem = w.pair(digits, typed);
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    if (problem == null) {
                        next.run();
                        return;
                    }
                    busy(false);
                    go.setEnabled(true);
                    status.setText(problem);
                    port.setText("");
                    if (w.needsPort) port.setVisibility(View.VISIBLE);
                });
            }).start();
        });
        code.setOnEditorActionListener((v, action, key) -> go.performClick());
        back = goBack;
        showList(0, 0);
    }

    private void openDeveloperSettings() {
        // Android's own Settings, because Meta's doesn't have wireless debugging. This is what holding its quick settings tile does.
        Intent settings = new Intent(TileService.ACTION_QS_TILE_PREFERENCES).setPackage("com.android.settings")
            .putExtra(Intent.EXTRA_COMPONENT_NAME, new ComponentName("com.android.settings", "com.android.settings.development.qstile.DevelopmentTiles$WirelessDebugging"));
        if (settings.resolveActivity(getPackageManager()) == null) {
            settings = new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).setPackage("com.android.settings");
        }
        // With developer options off there's still a page for them, but all it does is close itself.
        ComponentName page = settings.resolveActivity(getPackageManager());
        if (page != null && page.getClassName().endsWith("DisabledActivity")) {
            settings = new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS).setPackage("com.android.settings");
            say(RED, "Developer options are off", "Press Build number 7 times, it's at the bottom of the page that just opened. Then press Open developer settings again.");
        } else {
            say(GREY, "Wireless pairing", BESIDE);
        }
        try {
            startActivity(settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT));
        } catch (ActivityNotFoundException e) {
            say(RED, "Can't open it", "Turn on developer mode in the Meta Horizon app on your phone, then try again.");
        }
    }

    private Button button(String text, Runnable pressed) {
        float dp = getResources().getDisplayMetrics().density;
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(18);
        b.setTextColor(0xFF1D1C1A);
        b.setBackgroundTintList(ColorStateList.valueOf(0xFFFFFFFF));
        b.setPadding((int) (24 * dp), 0, (int) (24 * dp), 0);
        b.setOnClickListener(v -> pressed.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, (int) (60 * dp));
        p.setMargins((int) (-4 * dp), (int) (12 * dp), 0, 0);
        list.addView(b, p);
        return b;
    }

    private EditText number(String hint, int digits) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(28);
        e.setTextColor(0xFFFFFFFF);
        e.setHintTextColor(0xFFB5B0AA);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setFilters(new InputFilter[] {new InputFilter.LengthFilter(digits)});
        list.addView(e, new LinearLayout.LayoutParams((int) (220 * getResources().getDisplayMetrics().density), LinearLayout.LayoutParams.WRAP_CONTENT));
        return e;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (wireless == null) return;
        wireless.stopLooking();
        if (wireless.ready()) new Thread(wireless::switchOff).start();
    }
}
