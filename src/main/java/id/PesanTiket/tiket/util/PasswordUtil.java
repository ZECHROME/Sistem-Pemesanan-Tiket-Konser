package id.PesanTiket.tiket.util;
 
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
 
/** Hash password: SHA-256(salt + password), ditulis heksadesimal huruf kecil. */
public final class PasswordUtil {
 
    private static final SecureRandom RANDOM = new SecureRandom();
 
    private PasswordUtil() { }
 
    /** Salt acak 16 byte (32 karakter heksadesimal). */
    public static String buatSalt() {
        byte[] b = new byte[16];
        RANDOM.nextBytes(b);
        return toHex(b);
    }
 
    public static String hash(String salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] out = md.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return toHex(out);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }
 
    public static boolean cocok(String salt, String password, String hashTersimpan) {
        byte[] a = hash(salt, password).getBytes(StandardCharsets.UTF_8);
        byte[] b = hashTersimpan.toLowerCase().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }
 
    private static String toHex(byte[] data) {
        StringBuilder sb = new StringBuilder(data.length * 2);
        for (byte x : data) {
            sb.append(String.format("%02x", x));
        }
        return sb.toString();
    }
}
