package proto;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;

import java.time.LocalDate;

/** "Nuevo pedido" window. */
public class FormularioPedidoController {

    @FXML private ComboBox<String> producto;
    @FXML private DatePicker entrega;

    @FXML
    private void initialize() {
        producto.getItems().setAll(DatosDeEjemplo.NOMBRES_ACTIVOS);
        producto.setValue("Galleta con Leche");
        entrega.setValue(LocalDate.of(2026, 12, 16));
    }

    @FXML
    private void cerrar() {
        ((Stage) producto.getScene().getWindow()).close();
    }
}
