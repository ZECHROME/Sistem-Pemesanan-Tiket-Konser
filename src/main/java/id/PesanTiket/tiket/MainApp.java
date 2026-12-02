package id.PesanTiket.tiket;
 
import id.PesanTiket.tiket.model.User;
import id.PesanTiket.tiket.view.LoginView;
import id.PesanTiket.tiket.view.MainView;
import id.PesanTiket.tiket.view.RegisterView;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
 
import java.util.Objects;
 
/** Kelas utama JavaFX: mengatur perpindahan antar layar. */
public class MainApp extends Application {
 
    private Stage stage;
 
    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        tampilkanLogin(null);
        stage.show();
    }
 
    public void tampilkanLogin(String usernameAwal) {
        stage.setTitle("PEMESANAN TIKET");
        ganti(new LoginView(this, usernameAwal), 1000, 650);
    }
 
    public void tampilkanRegister() {
        stage.setTitle("PEMESANAN TIKET");
        ganti(new RegisterView(this), 1000, 650);
    }
 
    public void tampilkanUtama(User user) {
        stage.setTitle(user.isAdmin() ? "Sistem Pemesanan Tiket Konser" : "PEMESANAN TIKET KONSER");
        ganti(new MainView(this, user), 1180, 760);
    }
 
    public Stage getStage() {
        return stage;
    }
 
    private void ganti(Parent root, double lebar, double tinggi) {
        boolean sudahTampil = stage.getScene() != null;
        Scene scene = new Scene(root, lebar, tinggi);
        scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());
        stage.setScene(scene);
        if (!sudahTampil) {
            stage.centerOnScreen();
        }
    }
 
    public static void main(String[] args) {
        launch(args);
    }
}
