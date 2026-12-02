package view;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import model.User;

public class AdminView {
    private Stage stage;
    private User user;

    public AdminView(Stage stage, User user) {
        this.stage = stage;
        this.user = user;
    }

    public void show() {
        Label sapaan = new Label("Admin: " + user.getNama());
        Region spasi = new Region();
        HBox.setHgrow(spasi, Priority.ALWAYS);
        Button btnLogout = new Button("Logout");
        btnLogout.setOnAction(e -> new LoginView(stage).show());

        HBox atas = new HBox(10, sapaan, spasi, btnLogout);
        atas.setPadding(new Insets(10));

        Tab tabKonser = new Tab("Konser", new KonserPane());
        Tab tabPelanggan = new Tab("Pelanggan", new PelangganPane());
        Tab tabLaporan = new Tab("Laporan", new Label("Menyusul di minggu 2"));
        tabKonser.setClosable(false);
        tabPelanggan.setClosable(false);
        tabLaporan.setClosable(false);

        TabPane tabs = new TabPane(tabKonser, tabPelanggan, tabLaporan);

        BorderPane root = new BorderPane();
        root.setTop(atas);
        root.setCenter(tabs);

        stage.setScene(new Scene(root, 1000, 600));
    }
}
