package proto;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.TabPane;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

/**
 * Starts the prototype: loads the main window from principal.fxml.
 * Run with "capturas <folder>" to save PNG snapshots of every screen and exit.
 */
public class PrototipoApp extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Planificación de producción");
        stage.setScene(new Scene(cargar("principal.fxml"), 1366, 768));
        stage.show();

        List<String> args = getParameters().getRaw();
        if (args.size() == 2 && args.get(0).equals("capturas")) {
            Platform.runLater(() -> capturar(new File(args.get(1))));
        }
    }

    /** Loads a view from src/main/resources/proto. */
    static Parent cargar(String fxml) {
        try {
            return FXMLLoader.load(PrototipoApp.class.getResource(fxml));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Opens a secondary window (form or dialog) as modal over its owner. */
    static void abrirVentana(String fxml, String titulo, Window dueno) {
        Stage ventana = new Stage();
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.initOwner(dueno);
        ventana.setTitle(titulo);
        ventana.setResizable(false);
        ventana.setScene(new Scene(cargar(fxml)));
        ventana.show();
    }

    // ---------- Capturas ----------

    private void capturar(File carpeta) {
        carpeta.mkdirs();
        // Name of the PNG, FXML shown in the "Mesa del turno" tab and selected tab.
        String[][] vistas = {
                {"1-mesa", "mesa.fxml", "0"},
                {"1-mesa-sin-plan-anterior", "mesa-sin-plan-anterior.fxml", "0"},
                {"1-mesa-plan-confirmado", "mesa-plan-confirmado.fxml", "0"},
                {"2-pedidos", "mesa.fxml", "1"},
                {"3-catalogo", "mesa.fxml", "2"}};
        for (int ancho : new int[]{1366, 1920}) {
            for (String[] v : vistas) {
                TabPane principal = (TabPane) cargar("principal.fxml");
                principal.getTabs().get(0).setContent(cargar(v[1]));
                principal.getSelectionModel().select(Integer.parseInt(v[2]));
                new Scene(principal, ancho, ancho == 1366 ? 768 : 1080);
                guardar(principal, new File(carpeta, v[0] + "-" + ancho + ".png"));
            }
        }
        guardar(new Scene(cargar("horas-extras.fxml")).getRoot(), new File(carpeta, "1-mesa-horas-extras.png"));
        guardar(new Scene(cargar("formulario-pedido.fxml")).getRoot(), new File(carpeta, "2-pedidos-formulario.png"));
        guardar(new Scene(cargar("formulario-producto.fxml")).getRoot(), new File(carpeta, "3-catalogo-formulario.png"));
        Platform.exit();
    }

    private static void guardar(Parent raiz, File archivo) {
        raiz.applyCss();
        raiz.layout();
        WritableImage img = raiz.snapshot(new SnapshotParameters(), null);
        int w = (int) img.getWidth(), h = (int) img.getHeight();
        BufferedImage b = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        PixelReader pr = img.getPixelReader();
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) b.setRGB(x, y, pr.getArgb(x, y));
        try {
            ImageIO.write(b, "png", archivo);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
