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
import model.User;
import service.AuthService;

public class LoginView {
    private Stage stage;
    private AuthService auth = new AuthService();

    private TextField txtUsername = new TextField();
    private PasswordField txtPassword = new PasswordField();

    public LoginView(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        Label judul = new Label("User Login");
        judul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        txtUsername.setPromptText("Username");
        txtPassword.setPromptText("Password");

        Button btnLogin = new Button("Login");
        Button btnRegister = new Button("Register");
        btnLogin.setOnAction(e -> prosesLogin());
        btnRegister.setOnAction(e -> new RegisterView(stage).show());

        HBox tombol = new HBox(10, btnRegister, btnLogin);
        tombol.setAlignment(Pos.CENTER);

        VBox isi = new VBox(10, judul, txtUsername, txtPassword, tombol);
        isi.setPadding(new Insets(30));
        isi.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(isi, 380, 300));
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            Pesan.error("Username dan password wajib diisi");
            return;
        }

        try {
            User user = auth.login(username, password);
            if (user == null) {
                Pesan.error("Username atau password salah");
            } else if (user.getRole().equals("ADMIN")) {
                new AdminView(stage, user).show();
            } else {
                new PetugasView(stage, user).show();
            }
        } catch (DataAksesException e) {
            Pesan.error(e.getMessage());
        }
    }
}
