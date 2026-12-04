package proto;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import proto.DatosDeEjemplo.Pedido;

import java.time.LocalDate;

/**
 * Shift table. The same controller serves mesa.fxml, mesa-sin-plan-anterior.fxml and mesa-plan-confirmado.fxml;
 * a field is null when its view does not have that component.
 */
public class MesaController {

    @FXML private DatePicker fecha;
    @FXML private ComboBox<String> arrastre;       // only without a previous plan
    @FXML private ListView<Pedido> pendientes;     // not in the confirmed plan
    @FXML private ColaDelTurnoController colaController;

    @FXML
    private void initialize() {
        fecha.setValue(LocalDate.of(2026, 12, 15));

        if (arrastre != null) {
            arrastre.getItems().add("Línea limpia");
            arrastre.getItems().addAll(DatosDeEjemplo.NOMBRES_ACTIVOS);
            arrastre.setValue("Galleta de Agua Clásica");
        }

        if (pendientes != null) {
            pendientes.setItems(FXCollections.observableArrayList(DatosDeEjemplo.FUERA_DE_LA_COLA));
            pendientes.setCellFactory(lista -> new ListCell<>() {
                @Override protected void updateItem(Pedido p, boolean vacio) {
                    super.updateItem(p, vacio);
                    if (vacio || p == null) {
                        setGraphic(null);
                        return;
                    }
                    String detalle = p.getLotes() + (p.getLotes().equals("1") ? " lote" : " lotes")
                            + ", entrega " + p.getEntrega().substring(0, 5)
                            + (p.getUrgente().isEmpty() ? "" : ", despacho " + p.getDespacho());
                    setGraphic(new VBox(
                            Celdas.codigoConMarca(p.getCodigo() + "  " + p.getProducto(), !p.getUrgente().isEmpty(), p.isAtrasado(), false),
                            new Label(detalle)));
                }
            });
            colaController.seleccionarPrimera();
        }
    }

    @FXML
    private void confirmarPlan() {
        PrototipoApp.abrirVentana("horas-extras.fxml", "Confirmar plan", fecha.getScene().getWindow());
    }
}
