package id.PesanTiket.tiket;
 
/**
 * Titik masuk untuk menjalankan dari JAR. Kelas ini sengaja TIDAK
 * mewarisi Application agar JavaFX bisa dimuat dari classpath.
 */
public final class Launcher {
 
    private Launcher() { }
 
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
