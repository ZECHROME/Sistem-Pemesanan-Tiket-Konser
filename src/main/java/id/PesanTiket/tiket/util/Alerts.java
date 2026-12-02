package id.PesanTiket.tiket.util;
 
import java.util.Optional;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
 
/** Dialog sederhana. Semua dipanggil dari thread JavaFX. */
public final class Alerts {
 
    private Alerts() { }
 
    public static void info(String judul, String pesan) {
        tampil(Alert.AlertType.INFORMATION, judul, pesan);
    }
 
    public static void peringatan(String judul, String pesan) {
        tampil(Alert.AlertType.WARNING, judul, pesan);
    }
 
    public static void error(String judul, String pesan) {
        tampil(Alert.AlertType.ERROR, judul, pesan);
    }
 
    public static boolean konfirmasi(String judul, String pesan) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.YES, ButtonType.NO);
        a.setTitle(judul);
        a.setHeaderText(null);
        Optional<ButtonType> hasil = a.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.YES;
    }
 
    private static void tampil(Alert.AlertType tipe, String judul, String pesan) {
        Alert a = new Alert(tipe, pesan, ButtonType.OK);
        a.setTitle(judul);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
