package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// Mengubah password menjadi hash SHA-256 (teks hex 64 karakter)
public class PasswordUtil {

    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hasil = md.digest(password.getBytes(StandardCharsets.UTF_8));
            String teks = "";
            for (int i = 0; i < hasil.length; i++) {
                teks = teks + String.format("%02x", hasil[i]);
            }
            return teks;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 tidak tersedia", e);
        }
    }
}
