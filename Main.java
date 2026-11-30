import banking.dao.DatabaseSeeder;
import banking.dao.DbConnector;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

// Starts the program: loads the screen designed in Scene Builder and shows it.
public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        DbConnector.createTables();       // create the tables the first time
        DatabaseSeeder.seedIfEmpty();     // insert the 10 sample records (only if the database is empty)
        Parent root = FXMLLoader.load(getClass().getResource("/login.fxml"));
        stage.setTitle("Banking System");
        Scene scene = new Scene(root);
        // Load shared styles if present
        if (getClass().getResource("/Style.css") != null) {
            scene.getStylesheets().add(getClass().getResource("/Style.css").toExternalForm());
        }
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
