package util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class AlertUtil {

    public static void error(String judul, String pesan) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(judul);
        a.setHeaderText(judul);
        a.setContentText(pesan);
        a.showAndWait();
    }

    public static void info(String judul, String pesan) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(judul);
        a.setHeaderText(judul);
        a.setContentText(pesan);
        a.showAndWait();
    }

    public static boolean konfirmasi(String pesan) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, pesan);
        a.setHeaderText("Konfirmasi");
        return a.showAndWait().filter(r -> r == ButtonType.OK).isPresent();
    }
}
