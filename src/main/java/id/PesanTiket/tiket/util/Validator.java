package id.PesanTiket.tiket.util;
 
import java.util.regex.Pattern;
 
/** Validasi input form. */
public final class Validator {
 
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{4,30}$");
    private static final Pattern NO_HP    = Pattern.compile("^08\\d{8,12}$");
    private static final Pattern EMAIL    = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
 
    private Validator() { }
 
    public static boolean kosong(String s) {
        return s == null || s.trim().isEmpty();
    }
 
    public static boolean usernameValid(String s) {
        return s != null && USERNAME.matcher(s).matches();
    }
 
    public static boolean passwordValid(String s) {
        return s != null && s.length() >= 6;
    }
 
    public static boolean noHpValid(String s) {
        return s != null && NO_HP.matcher(s).matches();
    }
 
    public static boolean emailValid(String s) {
        return s != null && EMAIL.matcher(s).matches();
    }
}
