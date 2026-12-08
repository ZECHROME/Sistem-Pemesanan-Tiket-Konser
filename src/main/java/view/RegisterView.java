package view;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import service.AuthService;
import util.AlertUtil;
import exception.DataAksesException;

public class RegisterView {
    private final AuthService auth = new AuthService();

    public void tampil() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Register Petugas Baru");

        TextField txtNama = new TextField();
        TextField txtUser = new TextField();
        PasswordField txtPass = new PasswordField();
        Button btnSimpan = new Button("Simpan");

        btnSimpan.setOnAction(e -> {
            try {
                auth.register(txtNama.getText().trim(), txtUser.getText().trim(), txtPass.getText());
                AlertUtil.info("Berhasil", "Petugas baru berhasil didaftarkan");
                dialog.close();
            } catch (IllegalArgumentException | DataAksesException ex) {
                AlertUtil.error("Registrasi Gagal", ex.getMessage());
            }
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(20));
        form.addRow(0, new Label("Nama Lengkap"), txtNama);
        form.addRow(1, new Label("Username"), txtUser);
        form.addRow(2, new Label("Password"), txtPass);
        form.add(btnSimpan, 1, 3);

        dialog.setScene(new Scene(form));
        dialog.showAndWait();
    }
}
