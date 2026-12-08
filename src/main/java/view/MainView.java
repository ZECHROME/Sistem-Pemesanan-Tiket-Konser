package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import model.User;

public class MainView {
    private final Stage stage;
    private final User user;

    public MainView(Stage stage, User user) {
        this.stage = stage;
        this.user = user;
    }

    public void tampil() {
        TabPane tabs = new TabPane();
        if (user.isAdmin()) {
            tabs.getTabs().addAll(new KonserView(), new TiketView(), new PelangganView(), new LaporanView());
        } else {
            tabs.getTabs().addAll(new TransaksiView(user), new PelangganView(), new LaporanView());
        }

        Label lblUser = new Label("Login sebagai: " + user.getNama() + " (" + user.getRole() + ")");
        Button btnLogout = new Button("Logout");
        btnLogout.setOnAction(e -> new LoginView(stage).tampil());

        Label lblJudul = new Label("Sistem Pemesanan Tiket Konser");
        lblJudul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        HBox atas = new HBox(30, lblJudul, lblUser, btnLogout);
        atas.setPadding(new Insets(10));
        atas.setAlignment(Pos.CENTER_LEFT);

        BorderPane root = new BorderPane();
        root.setTop(atas);
        root.setCenter(tabs);

        stage.setTitle("Sistem Pemesanan Tiket Konser");
        stage.setScene(new Scene(root, 1050, 600));
        stage.sizeToScene();
        stage.centerOnScreen();
    }
}
