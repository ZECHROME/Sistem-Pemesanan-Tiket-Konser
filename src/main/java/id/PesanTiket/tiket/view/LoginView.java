package id.PesanTiket.tiket.view;
 
import id.PesanTiket.tiket.MainApp;
import id.PesanTiket.tiket.dao.UserDAO;
import id.PesanTiket.tiket.model.User;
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
 
/** Layar "User Login". */
public class LoginView extends StackPane {
 
    private final MainApp app;
    private final UserDAO userDAO = new UserDAO();
 
    private final TextField tfUsername = new TextField();
    private final PasswordField pfPassword = new PasswordField();
 
    public LoginView(MainApp app, String usernameAwal) {
        this.app = app;
 
        Label judul = new Label("User Login");
        judul.getStyleClass().add("page-title");
        Label sub = new Label("Masukkan username dan password Anda");
        sub.getStyleClass().add("subtitle");
        VBox kepala = new VBox(4, judul, sub);
        kepala.setAlignment(Pos.CENTER);
 
        tfUsername.setPromptText("Masukkan username...");
        pfPassword.setPromptText("Masukkan password...");
        if (usernameAwal != null) {
            tfUsername.setText(usernameAwal);
        }
 
        Button btnRegister = new Button("Register");
        Button btnLogin = new Button("Login");
        btnLogin.setDefaultButton(true);
        btnRegister.setPrefWidth(110);
        btnLogin.setPrefWidth(110);
        btnRegister.setOnAction(e -> app.tampilkanRegister());
        btnLogin.setOnAction(e -> prosesLogin());
        HBox tombol = new HBox(14, btnRegister, btnLogin);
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
 
    private void prosesLogin() {
        String username = tfUsername.getText().trim();
        String password = pfPassword.getText();
        if (Validator.kosong(username) || password.isEmpty()) {
            Alerts.peringatan("Login", "Username dan password wajib diisi.");
            return;
        }
        try {
            User user = userDAO.login(username, password);
            if (user == null) {
                Alerts.error("Login gagal", "Username atau password salah.");
                pfPassword.clear();
                pfPassword.requestFocus();
                return;
            }
            app.tampilkanUtama(user);
        } catch (AppException ex) {
            Alerts.error("Kesalahan", ex.getMessage());
        }
    }
}
