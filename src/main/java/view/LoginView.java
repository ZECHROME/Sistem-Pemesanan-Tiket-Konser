package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.User;
import service.AuthService;
import util.AlertUtil;

import java.util.Optional;

public class LoginView {
    private final Stage stage;
    private final AuthService auth = new AuthService();

    public LoginView(Stage stage) {
        this.stage = stage;
    }

    public void tampil() {
        TextField txtUser = new TextField();
        PasswordField txtPass = new PasswordField();
        Button btnLogin = new Button("Login");
        Button btnRegister = new Button("Register Petugas");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);
        form.addRow(0, new Label("Username"), txtUser);
        form.addRow(1, new Label("Password"), txtPass);

        btnLogin.setOnAction(e -> {
            Optional<User> user = auth.login(txtUser.getText().trim(), txtPass.getText());
            if (user.isPresent()) {
                new MainView(stage, user.get()).tampil();
            } else {
                AlertUtil.error("Login Gagal", "Username atau password salah");
            }
        });
        btnRegister.setOnAction(e -> new RegisterView().tampil());

        Label judul = new Label("Sistem Pemesanan Tiket Konser");
        judul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        HBox tombol = new HBox(10, btnLogin, btnRegister);
        tombol.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, judul, form, tombol);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        stage.setTitle("Login - Tiket Konser");
        stage.setScene(new Scene(root, 400, 300));
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.show();
    }
}
