package com.solongroot.app;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * SPAKE2, which is how wireless debugging turns the 6 digit code into a key without anyone listening being able to guess it.
 * Matches BoringSSL's version (crypto/curve25519/spake25519.cc), because that's what the headset uses. We're always the client.
 * shortcut: BigInteger isn't constant time. Fine for a code that works once and never leaves the headset, not for anything else.
 */
final class Spake {
    private static final BigInteger ONE = BigInteger.ONE, P = ONE.shiftLeft(255).subtract(BigInteger.valueOf(19)),
        D = BigInteger.valueOf(-121665).multiply(BigInteger.valueOf(121666).modInverse(P)).mod(P),
        ROOT = BigInteger.valueOf(2).modPow(P.shiftRight(2), P), // Of -1.
        ORDER = ONE.shiftLeft(252).add(new BigInteger("27742317777372353535851937790883648493"));
    // Ed25519's own point, then the two that hide each side's message.
    private static final BigInteger[] BASE = point(bytes("5866666666666666666666666666666666666666666666666666666666666666")),
        CLIENT = point(bytes("5ada7e4bf6ddd9adb6626d32131c6b5c51a1e347a3478f53cfcf441b88eed12e")),
        SERVER = point(bytes("10e3df0ae37d8e7a99b5fe74b44672103dbddcbd06af680d71329a11693bc778"));

    private final byte[] hash;
    private final BigInteger secret, scalar;
    final byte[] message;

    Spake(byte[] password) throws GeneralSecurityException {
        this(password, random());
    }

    Spake(byte[] password, byte[] random) throws GeneralSecurityException {
        hash = MessageDigest.getInstance("SHA-512").digest(password);
        secret = number(random).mod(ORDER).shiftLeft(3);
        BigInteger s = number(hash).mod(ORDER);
        // BoringSSL forgot to clear these three bits at first. This is how it does it without breaking older versions.
        for (int i = 0; i < 3; i++) if (s.testBit(i)) s = s.add(ORDER.shiftLeft(i));
        scalar = s;
        message = bytes(add(times(BASE, secret), times(CLIENT, scalar)));
    }

    /** The 16 byte key both sides end up with, if they had the same code. */
    byte[] key(byte[] theirs) throws GeneralSecurityException, IOException {
        BigInteger[] masked = point(theirs), mask = times(SERVER, scalar);
        if (masked == null) throw new IOException("Not a pairing message");
        mask[0] = P.subtract(mask[0]);
        mask[3] = P.subtract(mask[3]);
        ByteArrayOutputStream all = new ByteArrayOutputStream();
        for (byte[] part : new byte[][] {"adb pair client\0".getBytes(), "adb pair server\0".getBytes(), message, theirs, bytes(times(add(masked, mask), secret)), hash}) {
            all.write(ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(part.length).array());
            all.write(part);
        }
        byte[] key = hmac(new byte[32], MessageDigest.getInstance("SHA-512").digest(all.toByteArray()));
        return Arrays.copyOf(hmac(key, "adb pairing_auth aes-128-gcm key\1".getBytes()), 16);
    }

    private static byte[] random() {
        byte[] random = new byte[64];
        new SecureRandom().nextBytes(random);
        return random;
    }

    private static byte[] hmac(byte[] key, byte[] data) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(data);
    }

    // Points are x, y, z, t with the real x = x/z, y = y/z and t = xy/z.
    private static BigInteger[] add(BigInteger[] p, BigInteger[] q) {
        BigInteger a = p[1].subtract(p[0]).multiply(q[1].subtract(q[0])), b = p[1].add(p[0]).multiply(q[1].add(q[0])),
            c = p[3].multiply(q[3]).shiftLeft(1).mod(P).multiply(D), d = p[2].multiply(q[2]).shiftLeft(1),
            e = b.subtract(a).mod(P), f = d.subtract(c).mod(P), g = d.add(c).mod(P), h = b.add(a).mod(P);
        return new BigInteger[] {e.multiply(f).mod(P), g.multiply(h).mod(P), f.multiply(g).mod(P), e.multiply(h).mod(P)};
    }

    private static BigInteger[] times(BigInteger[] p, BigInteger n) {
        BigInteger[] sum = {BigInteger.ZERO, ONE, ONE, BigInteger.ZERO};
        for (int i = n.bitLength() - 1; i >= 0; i--) {
            sum = add(sum, sum);
            if (n.testBit(i)) sum = add(sum, p);
        }
        return sum;
    }

    /** Null if it isn't on the curve. */
    private static BigInteger[] point(byte[] encoded) {
        if (encoded.length != 32) return null;
        BigInteger all = number(encoded), y = all.clearBit(255), yy = y.multiply(y);
        BigInteger xx = yy.subtract(ONE).multiply(D.multiply(yy).add(ONE).modInverse(P)).mod(P);
        BigInteger x = xx.modPow(P.add(BigInteger.valueOf(3)).shiftRight(3), P);
        if (!x.multiply(x).mod(P).equals(xx)) x = x.multiply(ROOT).mod(P);
        if (!x.multiply(x).mod(P).equals(xx)) return null;
        if (x.testBit(0) != all.testBit(255)) x = P.subtract(x);
        return new BigInteger[] {x, y, ONE, x.multiply(y).mod(P)};
    }

    private static byte[] bytes(BigInteger[] p) {
        BigInteger z = p[2].modInverse(P), y = p[1].multiply(z).mod(P);
        return little(p[0].multiply(z).mod(P).testBit(0) ? y.setBit(255) : y, 32);
    }

    /** Lowest byte first, which is how all of this is sent. */
    static byte[] little(BigInteger n, int length) {
        byte[] out = new byte[length];
        for (int i = 0; i < length; i++) out[i] = n.shiftRight(8 * i).byteValue();
        return out;
    }

    private static BigInteger number(byte[] little) {
        byte[] big = new byte[little.length];
        for (int i = 0; i < big.length; i++) big[i] = little[big.length - 1 - i];
        return new BigInteger(1, big);
    }

    private static byte[] bytes(String hex) {
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) out[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        return out;
    }
}
