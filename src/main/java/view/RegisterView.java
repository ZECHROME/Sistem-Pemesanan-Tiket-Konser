package view;

import dao.DataAksesException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import service.AuthService;

public class RegisterView {
    private Stage stage;
    private AuthService auth = new AuthService();

    private TextField txtUsername = new TextField();
    private PasswordField txtPassword = new PasswordField();

    public RegisterView(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        Label judul = new Label("Register Akun Petugas");
        judul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        txtUsername.setPromptText("Username");
        txtPassword.setPromptText("Password");

        Button btnBack = new Button("Back");
        Button btnRegister = new Button("Register");
        btnBack.setOnAction(e -> new LoginView(stage).show());
        btnRegister.setOnAction(e -> prosesRegister());

        HBox tombol = new HBox(10, btnBack, btnRegister);
        tombol.setAlignment(Pos.CENTER);

        VBox isi = new VBox(10, judul, txtUsername, txtPassword, tombol);
        isi.setPadding(new Insets(30));
        isi.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(isi, 380, 300));
    }

    private void prosesRegister() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        try {
            String hasil = auth.register(username, password);
            if (hasil.equals("OK")) {
                Pesan.info("Registrasi berhasil, silakan login");
                new LoginView(stage).show();
            } else {
                Pesan.error(hasil);
            }
        } catch (DataAksesException e) {
            Pesan.error(e.getMessage());
        }
    }
}
