package view;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

// Kumpulan dialog sederhana
public class Pesan {

    public static void info(String teks) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, teks);
        a.showAndWait();
    }

    public static void error(String teks) {
        Alert a = new Alert(Alert.AlertType.ERROR, teks);
        a.showAndWait();
    }

    // true kalau pengguna menekan OK
    public static boolean konfirmasi(String teks) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, teks);
        ButtonType pilihan = a.showAndWait().orElse(ButtonType.CANCEL);
        return pilihan == ButtonType.OK;
    }
}
