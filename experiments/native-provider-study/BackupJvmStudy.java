// Host source-mode Java 21 interoperability study, never a production codec.
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HexFormat;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

class BackupJvmStudy {
    private static final byte[] MAGIC = bytes("BNGRTEST");
    private static final byte[] CONTEXT = bytes("BANGER BACKUP STUDY v1/wrap");
    private static final int HEADER = 86, WRAPPED = 48, TAG = 16, MAX = 4096;
    private static final byte[][] FIXTURES = {
        bytes("{\"manifest\":1,\"records\":[]}"),
        bytes("{\"manifest\":1,\"records\":[{\"id\":\"synthetic-1\",\"value\":\"fixture\"}]}")
    };
    private static final HexFormat HEX = HexFormat.of();
    private static final SecureRandom RNG = new SecureRandom();

    private static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.US_ASCII);
    }

    private static byte[] concat(byte[] a, byte[] b) {
        ByteBuffer result = ByteBuffer.allocate(a.length + b.length);
        return result.put(a).put(b).array();
    }

    private static byte[] random(int n) {
        byte[] result = new byte[n];
        RNG.nextBytes(result);
        return result;
    }

    private static byte[] hmac(byte[] key, byte[] data) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(data);
    }

    // RFC 5869 extract plus exactly one SHA-256 expand block (32 bytes).
    // Study-only composition of JCA HMAC, not a general KDF implementation.
    private static byte[] hkdf32(byte[] ikm, byte[] salt, byte[] info)
            throws GeneralSecurityException {
        return hmac(hmac(salt, ikm), concat(info, new byte[]{1}));
    }

    private static byte[] publicFixtureSecret() throws GeneralSecurityException {
        return MessageDigest.getInstance("SHA-256").digest(bytes("PUBLIC 07D7 INTEROP FIXTURE"));
    }

    private static byte[] gcm(int mode, byte[] key, byte[] nonce, byte[] aad, byte[] body)
            throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, nonce));
        cipher.updateAAD(aad);
        return cipher.doFinal(body);
    }

    private static byte[] take(ByteBuffer buffer, int n) {
        byte[] result = new byte[n];
        buffer.get(result);
        return result;
    }

    private static byte[] seal(int index) throws GeneralSecurityException {
        byte[] payload = FIXTURES[index], id = random(16), salt = random(32);
        byte[] wn = random(12), pn = random(12), dek = random(32);
        byte[] header = ByteBuffer.allocate(HEADER).put(MAGIC).put((byte)1).put((byte)1)
            .put(id).put(salt).put(wn).put(pn).putInt(payload.length).array();
        byte[] wrapped = gcm(Cipher.ENCRYPT_MODE,
            hkdf32(publicFixtureSecret(), salt, concat(CONTEXT, id)), wn, header, dek);
        byte[] aad = concat(header, wrapped);
        return concat(aad, gcm(Cipher.ENCRYPT_MODE, dek, pn, aad, payload));
    }

    private static byte[] unseal(byte[] blob) throws GeneralSecurityException {
        if (blob.length < HEADER + WRAPPED + TAG || blob.length > HEADER + WRAPPED + MAX + TAG)
            throw new IllegalArgumentException();
        ByteBuffer b = ByteBuffer.wrap(blob);
        if (!Arrays.equals(take(b, 8), MAGIC) || b.get() != 1 || b.get() != 1)
            throw new IllegalArgumentException();
        byte[] id = take(b, 16), salt = take(b, 32), wn = take(b, 12), pn = take(b, 12);
        int length = b.getInt();
        if (length <= 0 || length > MAX || blob.length != HEADER + WRAPPED + length + TAG)
            throw new IllegalArgumentException();
        byte[] wrapped = take(b, WRAPPED);
        byte[] dek = gcm(Cipher.DECRYPT_MODE,
            hkdf32(publicFixtureSecret(), salt, concat(CONTEXT, id)), wn,
            Arrays.copyOf(blob, HEADER), wrapped);
        byte[] result = gcm(Cipher.DECRYPT_MODE, dek, pn,
            Arrays.copyOf(blob, HEADER + WRAPPED), take(b, length + TAG));
        for (byte[] allowed : FIXTURES)
            if (Arrays.equals(allowed, result)) return result;
        throw new IllegalArgumentException();
    }

    public static void main(String[] args) {
        try {
            if (args.length == 1 && args[0].equals("kat")) {
                byte[] ikm = new byte[22];
                Arrays.fill(ikm, (byte)0x0b);
                System.out.println(HEX.formatHex(hkdf32(ikm,
                    HEX.parseHex("000102030405060708090a0b0c"),
                    HEX.parseHex("f0f1f2f3f4f5f6f7f8f9"))));
                return;
            }
            if (args.length != 2) throw new IllegalArgumentException();
            byte[] result;
            if (args[0].equals("seal") && (args[1].equals("0") || args[1].equals("1")))
                result = seal(Integer.parseInt(args[1]));
            else if (args[0].equals("unseal") && args[1].length() <= 2 * (HEADER + WRAPPED + MAX + TAG))
                result = unseal(HEX.parseHex(args[1]));
            else throw new IllegalArgumentException();
            System.out.println(HEX.formatHex(result));
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            System.err.println("backup rejected");
            System.exit(2);
        }
    }
}
