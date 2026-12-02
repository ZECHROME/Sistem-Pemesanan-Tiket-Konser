package id.PesanTiket.tiket.view;
 
import id.PesanTiket.tiket.MainApp;
import id.PesanTiket.tiket.dao.UserDAO;
import id.PesanTiket.tiket.util.Alerts;
import id.PesanTiket.tiket.util.AppException;
import id.PesanTiket.tiket.util.Validator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
 
/** Layar "User Register". */
public class RegisterView extends StackPane {
 
    private final MainApp app;
    private final UserDAO userDAO = new UserDAO();
 
    private final TextField tfUsername = new TextField();
    private final PasswordField pfPassword = new PasswordField();
 
    public RegisterView(MainApp app) {
        this.app = app;
 
        Label judul = new Label("User Register");
        judul.getStyleClass().add("page-title");
        Label sub = new Label("Masukkan username dan password Anda");
        sub.getStyleClass().add("subtitle");
        VBox kepala = new VBox(4, judul, sub);
        kepala.setAlignment(Pos.CENTER);
 
        tfUsername.setPromptText("Masukkan username...");
        pfPassword.setPromptText("Minimal 6 karakter");
 
        Button btnBack = new Button("Back");
        Button btnRegister = new Button("Register");
        btnRegister.setDefaultButton(true);
        btnBack.setPrefWidth(110);
        btnRegister.setPrefWidth(110);
        btnBack.setOnAction(e -> app.tampilkanLogin(null));
        btnRegister.setOnAction(e -> prosesRegister());
        HBox tombol = new HBox(14, btnBack, btnRegister);
        tombol.setAlignment(Pos.CENTER);
 
        VBox kartu = new VBox(10,
                kepala,
                new Label("Username:"), tfUsername,
                new Label("Password:"), pfPassword,
                new Separator(), tombol);
        kartu.getStyleClass().add("login-card");
        kartu.setMaxWidth(440);
        kartu.setPadding(new Insets(28, 40, 28, 40));
 
        setAlignment(Pos.CENTER);
        getChildren().add(kartu);
    }
 
    private void prosesRegister() {
        String username = tfUsername.getText().trim();
        String password = pfPassword.getText();
        if (!Validator.usernameValid(username)) {
            Alerts.peringatan("Register",
                    "Username 4-30 karakter, hanya huruf, angka, dan garis bawah (_).");
            return;
        }
        if (!Validator.passwordValid(password)) {
            Alerts.peringatan("Register", "Password minimal 6 karakter.");
            return;
        }
        try {
            userDAO.register(username, password);
            Alerts.info("Register", "Registrasi berhasil. Silakan login.");
            app.tampilkanLogin(username);
        } catch (AppException ex) {
            Alerts.error("Register gagal", ex.getMessage());
        }
    }
}
