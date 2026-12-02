package view;

import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Sistem Pemesanan Tiket Konser");
        new LoginView(stage).show();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
