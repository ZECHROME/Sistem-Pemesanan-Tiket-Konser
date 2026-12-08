import javafx.application.Application;
import javafx.stage.Stage;
import view.LoginView;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        new LoginView(stage).tampil();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
