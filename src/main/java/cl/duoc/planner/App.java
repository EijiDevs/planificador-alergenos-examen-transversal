package cl.duoc.planner;

import cl.duoc.planner.connection.DatabaseInitializer;
import cl.duoc.planner.dao.PersistenceException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Prepares the database and opens the main window defined in main-view.fxml.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        try {
            DatabaseInitializer.initialize();
        } catch (PersistenceException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage());
            alert.setHeaderText("No hay conexión con la base de datos");
            alert.showAndWait();
        }

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        stage.setTitle("Planificador de alérgenos");
        stage.setScene(new Scene(loader.load()));
        stage.show();
    }
}
