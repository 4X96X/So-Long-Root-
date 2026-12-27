package com.solongroot.app;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.util.Arrays;
import java.util.Base64;

public class AdbTest {
    private static byte[] hex(String s) {
        return Arrays.copyOfRange(new BigInteger("1" + s, 16).toByteArray(), 1, 1 + s.length() / 2);
    }

    /** The answers come from BoringSSL, which is what the headset uses. */
    @Test
    public void pairingMatchesGoogles() throws Exception {
        byte[] random = new byte[64];
        for (int i = 0; i < 64; i++) random[i] = (byte) (i * 7 + 1);
        String[][] known = {
            {"123456", "16eccf999bbb16fb9667d4b3c8bd35024c54269c40893532dfd3442fa83c98d4", "a4256ed60134ec900e82e640113a735149159a796acf786856342151f029cec5", "b5176a825d6666938bef2693208d1011"},
            {"000000", "bcf90101f4ac8f04d1cc5bcea9127ca37853005fd3235c9ce64d5f06f7942f9f", "1a58d827addd1120b2fc16c0b7e771e6f03b348965ef4a7b664e3361f7bc6f41", "716f0b88dac4b92f4d75b16dc1181562"},
            {"abc", "e91db51a0eb0d5e15c5f0299870d8bf12dea3f428ccedee3fa46e639f57c3bb5", "aff455dd5b154227678da145c00090458352aefb26cf623864aa25b1b5f6e9f3", "60c686cee6df2633aa59bbf7d7d8ecec"},
        };
        for (String[] k : known) {
            Spake s = new Spake(k[0].getBytes(), random);
            assertArrayEquals(k[0], hex(k[1]), s.message);
            assertArrayEquals(k[0], hex(k[3]), s.key(hex(k[2])));
        }
    }

    @Test
    public void certificateHoldsOurKeyInAdbsFormat() throws Exception {
        KeyPairGenerator rsa = KeyPairGenerator.getInstance("RSA");
        rsa.initialize(2048);
        KeyPair key = rsa.generateKeyPair();
        Adb.certificate(key).verify(key.getPublic());
        String text = Adb.publicKey((RSAPublicKey) key.getPublic());
        assertEquals(" SoLongRoot\0", text.substring(text.indexOf(' ')));
        ByteBuffer b = ByteBuffer.wrap(Base64.getDecoder().decode(text.substring(0, text.indexOf(' ')))).order(ByteOrder.LITTLE_ENDIAN);
        assertEquals(524, b.remaining());
        assertEquals(64, b.getInt());
        BigInteger n = ((RSAPublicKey) key.getPublic()).getModulus();
        assertEquals(-1, b.getInt() * n.intValue()); // What makes n0inv n0inv.
    }

    private static byte[] message(int command, int from, int to, byte[] data) {
        return ByteBuffer.allocate(24 + data.length).order(ByteOrder.LITTLE_ENDIAN).putInt(command).putInt(from).putInt(to).putInt(data.length).putInt(0).putInt(~command).put(data).array();
    }

    private static byte[] read(InputStream in) throws IOException {
        byte[] head = new byte[24];
        new DataInputStream(in).readFully(head);
        byte[] data = new byte[ByteBuffer.wrap(head).order(ByteOrder.LITTLE_ENDIAN).getInt(12)];
        new DataInputStream(in).readFully(data);
        return data;
    }

    /** Runs "x" against a pretend headset that sends its output cut up into pieces this big. */
    private static Adb.Shell run(byte[] packets, int piece) throws Exception {
        ServerSocket server = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"));
        new Thread(() -> {
            try (Socket s = server.accept()) {
                OutputStream out = s.getOutputStream();
                read(s.getInputStream());
                out.write(message(0x4e584e43, 0x01000001, 1 << 20, "device::".getBytes()));
                assertEquals("shell,v2,raw:x\0", new String(read(s.getInputStream())));
                out.write(message(0x59414b4f, 7, 1, new byte[0]));
                for (int i = 0; i < packets.length; i += piece) {
                    out.write(message(0x45545257, 7, 1, Arrays.copyOfRange(packets, i, Math.min(packets.length, i + piece))));
                    read(s.getInputStream()); // It waits for an OKAY before it sends more, like the real one.
                }
                out.write(message(0x45534c43, 7, 1, new byte[0]));
            } catch (IOException e) {
                // We closed it first.
            }
        }).start();
        return new Adb().shell(server.getLocalPort(), "x");
    }

    @Test
    public void readsOutputAndExitCodeHoweverItsCutUp() throws Exception {
        byte[] packets = {1, 4, 0, 0, 0, 'o', 'n', 'e', '\n', 2, 0, 0, 0, 0, 2, 3, 0, 0, 0, 't', 'w', 'o', 3, 1, 0, 0, 0, 3};
        for (int piece : new int[] {1, 3, 5, 7, 100}) {
            Adb.Shell shell = run(packets, piece);
            ByteArrayOutputStream all = new ByteArrayOutputStream();
            byte[] part = new byte[6];
            for (int n; (n = shell.getInputStream().read(part)) >= 0; ) all.write(part, 0, n);
            assertEquals("one\ntwo", all.toString());
            assertEquals(3, shell.waitFor());
        }
        // The headset restarts, or wireless debugging goes off.
        assertEquals(-1, run(Arrays.copyOf(packets, 12), 100).waitFor());
    }
}
