package com.solongroot.app;

import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.os.Handler;
import android.os.Looper;

import java.io.IOException;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.IntConsumer;

/** Finds the headset's own wireless debugging, pairs with it, and runs things through it. */
class Wireless {
    private final NsdManager nsd;
    private final List<NsdManager.DiscoveryListener> looking = new CopyOnWriteArrayList<>();
    private Adb adb;
    volatile boolean paired;
    /** Where the box with the code is listening, and where ADB itself is. 0 if we don't know. */
    volatile int pairPort, shellPort;
    /** Couldn't find one of them, so someone has to type it. */
    volatile boolean needsPort;

    Wireless(Context context) {
        nsd = context.getSystemService(NsdManager.class);
    }

    void look(Runnable changed) {
        pairPort = shellPort = 0;
        needsPort = false;
        look("_adb-tls-pairing._tcp", port -> { pairPort = port; changed.run(); });
        look("_adb-tls-connect._tcp", port -> { shellPort = port; changed.run(); });
        changed.run();
    }

    private void look(String type, IntConsumer found) {
        NsdManager.DiscoveryListener l = new NsdManager.DiscoveryListener() {
            private String ours;

            @Override public void onServiceFound(NsdServiceInfo service) { resolve(service, 10); }

            private void resolve(NsdServiceInfo service, int tries) {
                nsd.resolveService(service, new NsdManager.ResolveListener() {
                    // Android only does one of these at a time, and we want two.
                    @Override public void onResolveFailed(NsdServiceInfo s, int error) {
                        if (tries > 0) new Handler(Looper.getMainLooper()).postDelayed(() -> resolve(service, tries - 1), 300);
                    }

                    // Other headsets and phones on the same Wi-Fi show up too.
                    @Override public void onServiceResolved(NsdServiceInfo s) {
                        try {
                            if (NetworkInterface.getByInetAddress(s.getHost()) == null) return;
                        } catch (SocketException e) {
                            return;
                        }
                        ours = s.getServiceName();
                        found.accept(s.getPort());
                    }
                });
            }

            @Override public void onServiceLost(NsdServiceInfo s) { if (s.getServiceName().equals(ours)) found.accept(0); }
            @Override public void onDiscoveryStarted(String t) { }
            @Override public void onDiscoveryStopped(String t) { }
            @Override public void onStartDiscoveryFailed(String t, int error) { looking.remove(this); }
            @Override public void onStopDiscoveryFailed(String t, int error) { }
        };
        looking.add(l);
        nsd.discoverServices(type, NsdManager.PROTOCOL_DNS_SD, l);
    }

    void stopLooking() {
        for (NsdManager.DiscoveryListener l : looking) nsd.stopServiceDiscovery(l);
        looking.clear();
    }

    /** What went wrong, or null if it's paired and ready. A typed port is for whichever one we couldn't find. */
    String pair(String code, int typed) {
        try {
            if (adb == null) adb = new Adb();
            if (!paired) {
                int port = typed > 0 ? typed : pairPort;
                if (port == 0) {
                    needsPort = true;
                    return "Can't find the box. Is it still open? If it is, type the number after the : in it.";
                }
                adb.pair(port, code);
                paired = true;
                typed = 0;
            }
            for (int i = 0; i < 20 && shellPort == 0 && typed == 0; i++) Thread.sleep(250);
            if (typed > 0) shellPort = typed;
            if (shellPort == 0) {
                needsPort = true;
                return "Paired. Now close the box and type the number after the : under IP address & Port.";
            }
            try {
                adb.shell(shellPort, "true").waitFor();
            } catch (IOException e) {
                if (typed == 0) throw e;
                shellPort = 0;
                return "That number didn't work. It's the one after the : under IP address & Port, not the one in the box.";
            }
            return null;
        } catch (Adb.WrongCode e) {
            return "That code didn't work. Press Pair device with pairing code again to get a new one.";
        } catch (IOException e) {
            needsPort = true;
            paired = false;
            return "Couldn't connect. Close the box, press Pair device with pairing code again and use the new code.";
        } catch (GeneralSecurityException | InterruptedException e) {
            return "Couldn't pair: " + e;
        }
    }

    /** Hands the script over whole, so there's no file for it to trip over in the temp folder. It's a function so it can run itself again. */
    Process script(String script, String arguments) throws IOException {
        return adb.shell(shellPort, "slr() (\n" + script + "\n)\nslr wireless " + arguments + " </dev/null 2>&1");
    }

    boolean ready() {
        return paired && shellPort > 0;
    }

    /** It was only on for this. */
    void switchOff() {
        try {
            adb.shell(shellPort, "settings put global adb_wifi_enabled 0").waitFor();
        } catch (IOException e) {
            // Already off, or restarting. A restart switches it off too.
        }
        shellPort = 0;
    }
}
