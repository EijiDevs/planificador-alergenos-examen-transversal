package proto;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import proto.DatosDeEjemplo.FilaCola;

/** Shift bar and queue table (cola-del-turno.fxml), shared by the three shift table views. */
public class ColaDelTurnoController {

    /** Length of the example plan and minutes of each block, in the same order as in the FXML. */
    private static final double TOTAL_PLAN = 545;
    private static final int[] MINUTOS_BLOQUES = {15, 50, 180, 120, 15, 60, 15, 90};
    private static final int[] MINUTOS_TURNO = {480, 65};

    @FXML private HBox bloques;
    @FXML private HBox turno;
    @FXML private Pane eje;
    @FXML private TableView<FilaCola> tablaCola;
    @FXML private TableColumn<FilaCola, String> colPedido;
    @FXML private TableColumn<FilaCola, String> colLimpieza;
    @FXML private TableColumn<FilaCola, String> colTermina;
    @FXML private TableColumn<FilaCola, String> colDespacho;

    @FXML
    private void initialize() {
        anchoProporcional(bloques, MINUTOS_BLOQUES);
        anchoProporcional(turno, MINUTOS_TURNO);
        for (int h = 0; h < eje.getChildren().size(); h++) {
            Label hora = (Label) eje.getChildren().get(h);
            hora.layoutXProperty().bind(eje.widthProperty().multiply(h * 60 / TOTAL_PLAN));
            if (h == eje.getChildren().size() - 1) hora.translateXProperty().bind(hora.widthProperty().negate());
        }

        tablaCola.setItems(FXCollections.observableArrayList(DatosDeEjemplo.COLA));
        colPedido.setCellFactory(Celdas.codigoConMarca(FilaCola::isUrgente, f -> false, true));
        colLimpieza.setCellFactory(Celdas.conClase(v -> v.startsWith("Lavado profundo") ? "texto-rojo" : null));
        colTermina.setCellFactory(Celdas.conClase(v -> v.compareTo("16:00") > 0 ? "texto-rojo" : null));
        colDespacho.setCellFactory(Celdas.conClase(v -> v.contains("no alcanza") ? "texto-rojo" : v.contains("alcanza") ? "texto-verde" : null));
    }

    /** Selects the first row, as in the editable table. */
    void seleccionarPrimera() {
        tablaCola.getSelectionModel().select(0);
    }

    private static void anchoProporcional(HBox fila, int[] minutos) {
        for (int i = 0; i < minutos.length; i++) {
            Node n = fila.getChildren().get(i);
            ((Region) n).prefWidthProperty().bind(fila.widthProperty().multiply(minutos[i] / TOTAL_PLAN));
        }
    }
}
