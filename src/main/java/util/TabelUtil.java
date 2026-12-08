package util;

import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

public class TabelUtil {

    public static <S, T> TableColumn<S, T> kolom(String judul, String properti) {
        TableColumn<S, T> c = new TableColumn<>(judul);
        c.setCellValueFactory(new PropertyValueFactory<>(properti));
        return c;
    }
}
