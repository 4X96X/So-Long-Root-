package com.solongroot.app;

import android.annotation.TargetApi;
import android.net.ssl.SSLSockets;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPublicKey;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509ExtendedKeyManager;
import javax.net.ssl.X509TrustManager;

/** Does what adb on a PC does, but from the headset to itself, over its own wireless debugging. */
class Adb {
    private static final int CONNECT = 0x4e584e43, SECURE = 0x534c5453, OPEN = 0x4e45504f, OKAY = 0x59414b4f, CLOSE = 0x45534c43, WRITE = 0x45545257;

    static class WrongCode extends IOException { }

    // Made fresh every time and never saved. So once the app closes, being on the paired list is worth nothing.
    private final KeyPair key;
    private final SSLContext tls;

    Adb() throws GeneralSecurityException, IOException {
        KeyPairGenerator rsa = KeyPairGenerator.getInstance("RSA");
        rsa.initialize(2048);
        key = rsa.generateKeyPair();
        X509Certificate[] chain = {certificate(key)};
        tls = SSLContext.getInstance("TLSv1.3");
        tls.init(new KeyManager[] {new X509ExtendedKeyManager() {
            // The headset lists the names it knows, and Java's own would stay quiet because ours isn't one of them.
            @Override public String chooseClientAlias(String[] types, Principal[] issuers, Socket socket) { return "adb"; }
            @Override public X509Certificate[] getCertificateChain(String alias) { return chain; }
            @Override public PrivateKey getPrivateKey(String alias) { return key.getPrivate(); }
            @Override public String[] getClientAliases(String type, Principal[] issuers) { return new String[] {"adb"}; }
            @Override public String[] getServerAliases(String type, Principal[] issuers) { return null; }
            @Override public String chooseServerAlias(String type, Principal[] issuers, Socket socket) { return null; }
        }}, new TrustManager[] {new X509TrustManager() {
            // The headset signs its own, so there's nothing to check it against. When pairing, the code proves who it is.
            @Override public void checkClientTrusted(X509Certificate[] chain, String type) { }
            @Override public void checkServerTrusted(X509Certificate[] chain, String type) { }
            @Override public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
        }}, null);
    }

    /** With the code from Settings, tells the headset to trust our key. */
    void pair(int port, String code) throws IOException, GeneralSecurityException {
        try (SSLSocket socket = secure(open(port), port)) {
            ByteArrayOutputStream password = new ByteArrayOutputStream();
            password.write(code.getBytes());
            password.write(shared(socket));
            Spake spake = new Spake(password.toByteArray());
            DataInputStream in = new DataInputStream(socket.getInputStream());
            packet(socket.getOutputStream(), 0, spake.message);
            SecretKeySpec aes = new SecretKeySpec(spake.key(packet(in, 0)), "AES");
            byte[] name = publicKey((RSAPublicKey) key.getPublic()).getBytes(), us = new byte[8192];
            System.arraycopy(name, 0, us, 1, name.length);
            packet(socket.getOutputStream(), 1, crypt(Cipher.ENCRYPT_MODE, aes, us));
            byte[] them;
            try {
                them = packet(in, 1);
            } catch (IOException e) {
                throw new WrongCode(); // It hangs up when it can't read what we sent.
            }
            crypt(Cipher.DECRYPT_MODE, aes, them);
        } catch (AEADBadTagException e) {
            throw new WrongCode();
        }
    }

    /** Runs a command the way `adb shell` does. The headset has to be paired first. */
    Shell shell(int port, String command) throws IOException {
        Socket socket = open(port);
        try {
            send(socket.getOutputStream(), CONNECT, 0x01000001, 1 << 20, "host::\0".getBytes());
            Message m = new Message(socket.getInputStream());
            if (m.command == SECURE) {
                send(socket.getOutputStream(), SECURE, 0x01000000, 0, new byte[0]);
                socket = secure(socket, port);
                m = new Message(socket.getInputStream());
            }
            if (m.command != CONNECT) throw new IOException("ADB didn't let us in");
            send(socket.getOutputStream(), OPEN, 1, 0, ("shell,v2,raw:" + command + "\0").getBytes());
            m = new Message(socket.getInputStream());
            if (m.command != OKAY) throw new IOException("ADB wouldn't run it");
            socket.setSoTimeout(0); // It can go quiet for minutes while it looks around.
            return new Shell(socket, m.from);
        } catch (IOException e) {
            socket.close();
            throw e;
        }
    }

    private static Socket open(int port) throws IOException {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress(InetAddress.getByAddress(new byte[] {127, 0, 0, 1}), port), 3000);
        socket.setSoTimeout(10000);
        return socket;
    }

    private SSLSocket secure(Socket socket, int port) throws IOException {
        SSLSocket secure = (SSLSocket) tls.getSocketFactory().createSocket(socket, "localhost", port, true);
        secure.startHandshake();
        return secure;
    }

    /** Ties the code to this one connection, so nobody can sit in the middle. */
    @TargetApi(31)
    byte[] shared(SSLSocket socket) throws IOException {
        return SSLSockets.exportKeyingMaterial(socket, "adb-label\0", null, 64);
    }

    private static void packet(OutputStream out, int type, byte[] data) throws IOException {
        out.write(ByteBuffer.allocate(6 + data.length).put((byte) 1).put((byte) type).putInt(data.length).put(data).array());
    }

    private static byte[] packet(DataInputStream in, int type) throws IOException {
        int version = in.read(), got = in.read(), length = in.readInt();
        if (version != 1 || got != type || length < 1 || length > 16384) throw new IOException("Not a pairing message");
        byte[] data = new byte[length];
        in.readFully(data);
        return data;
    }

    private static byte[] crypt(int mode, SecretKeySpec key, byte[] data) throws GeneralSecurityException {
        Cipher aes = Cipher.getInstance("AES/GCM/NoPadding");
        // It counts up from 0 for every message, and there's only ever one each way.
        aes.init(mode, key, new GCMParameterSpec(128, new byte[12]));
        return aes.doFinal(data);
    }

    /** Android's own way of writing down an RSA key, ending in the name that shows up in Settings. */
    static String publicKey(RSAPublicKey key) {
        BigInteger n = key.getModulus(), word = BigInteger.ONE.shiftLeft(32);
        byte[] out = ByteBuffer.allocate(524).order(ByteOrder.LITTLE_ENDIAN).putInt(64).putInt(word.subtract(n.modInverse(word)).intValue())
            .put(Spake.little(n, 256)).put(Spake.little(BigInteger.ONE.shiftLeft(4096).mod(n), 256)).putInt(key.getPublicExponent().intValue()).array();
        return Base64.getEncoder().encodeToString(out) + " SoLongRoot\0";
    }

    /** Android has no public way to make a certificate, so this writes the smallest one there is. */
    static X509Certificate certificate(KeyPair key) throws GeneralSecurityException, IOException {
        byte[] sha256rsa = der(0x30, new byte[] {6, 9, 0x2a, (byte) 0x86, 0x48, (byte) 0x86, (byte) 0xf7, 0x0d, 1, 1, 11, 5, 0});
        byte[] name = der(0x30, der(0x31, der(0x30, new byte[] {6, 3, 0x55, 4, 3}, der(12, "SoLongRoot".getBytes()))));
        byte[] body = der(0x30, new byte[] {2, 1, 1}, sha256rsa, name, der(0x30, der(23, "260101000000Z".getBytes()), der(23, "491231000000Z".getBytes())), name, key.getPublic().getEncoded());
        Signature s = Signature.getInstance("SHA256withRSA");
        s.initSign(key.getPrivate());
        s.update(body);
        byte[] all = der(0x30, body, sha256rsa, der(3, new byte[1], s.sign()));
        return (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(new java.io.ByteArrayInputStream(all));
    }

    private static byte[] der(int tag, byte[]... parts) throws IOException {
        ByteArrayOutputStream in = new ByteArrayOutputStream(), out = new ByteArrayOutputStream();
        for (byte[] p : parts) in.write(p);
        out.write(tag);
        if (in.size() > 255) out.write(new byte[] {(byte) 0x82, (byte) (in.size() >> 8)});
        else if (in.size() > 127) out.write(0x81);
        out.write(in.size());
        in.writeTo(out);
        return out.toByteArray();
    }

    private static void send(OutputStream out, int command, int from, int to, byte[] data) throws IOException {
        int sum = 0;
        for (byte b : data) sum += b & 0xff;
        out.write(ByteBuffer.allocate(24 + data.length).order(ByteOrder.LITTLE_ENDIAN).putInt(command).putInt(from).putInt(to)
            .putInt(data.length).putInt(sum).putInt(~command).put(data).array());
    }

    private static class Message {
        final int command, from;
        final byte[] data;

        Message(InputStream stream) throws IOException {
            DataInputStream in = new DataInputStream(stream);
            byte[] head = new byte[24];
            in.readFully(head);
            ByteBuffer b = ByteBuffer.wrap(head).order(ByteOrder.LITTLE_ENDIAN);
            command = b.getInt();
            from = b.getInt();
            b.getInt();
            int length = b.getInt();
            b.getInt();
            if (b.getInt() != ~command || length < 0 || length > 1 << 20) throw new IOException("Not ADB");
            in.readFully(data = new byte[length]);
        }
    }

    /** A command that's running. What it prints comes with its exit code mixed in, in little packets of its own. */
    static class Shell extends Process {
        private final Socket socket;
        private final InputStream output;
        private int code = -1;

        Shell(Socket socket, int theirs) {
            this.socket = socket;
            DataInputStream raw = new DataInputStream(new InputStream() {
                private byte[] data = new byte[0];
                private int at;

                @Override
                public int read() throws IOException {
                    while (at == data.length) {
                        Message m = new Message(socket.getInputStream());
                        if (m.command == CLOSE) throw new EOFException();
                        if (m.command != WRITE) continue;
                        data = m.data;
                        at = 0;
                        send(socket.getOutputStream(), OKAY, 1, theirs, new byte[0]);
                    }
                    return data[at++] & 0xff;
                }
            });
            output = new InputStream() {
                private int left;

                @Override
                public int read() throws IOException {
                    while (left == 0) {
                        int type;
                        byte[] length = new byte[4];
                        try {
                            type = raw.read();
                            raw.readFully(length);
                        } catch (IOException e) {
                            return -1; // Restarting, or wireless debugging went off.
                        }
                        left = ByteBuffer.wrap(length).order(ByteOrder.LITTLE_ENDIAN).getInt();
                        if (type != 3) continue;
                        code = raw.read();
                        return -1;
                    }
                    left--;
                    return raw.read();
                }

                // Hands over what's there, or it would wait for a full buffer before showing anything.
                @Override
                public int read(byte[] to, int from, int length) throws IOException {
                    int first = length == 0 ? 0 : read();
                    if (first < 0) return -1;
                    int n = 0;
                    if (length > 0) to[from + n++] = (byte) first;
                    while (n < length && left > 0) {
                        left--;
                        to[from + n++] = (byte) raw.read();
                    }
                    return n;
                }
            };
        }

        @Override public InputStream getInputStream() { return output; }
        @Override public InputStream getErrorStream() { return new java.io.ByteArrayInputStream(new byte[0]); }
        @Override public OutputStream getOutputStream() { throw new UnsupportedOperationException(); }

        /** -1 if the connection went before it was done. */
        @Override
        public int waitFor() {
            byte[] rest = new byte[4096];
            try {
                while (output.read(rest) >= 0) { }
            } catch (IOException e) {
                // Gone, so there's nothing left to wait for.
            }
            destroy();
            return code;
        }

        @Override public int exitValue() { return code; }

        @Override
        public void destroy() {
            try {
                socket.close();
            } catch (IOException e) {
                // It was closed already.
            }
        }
    }
}
