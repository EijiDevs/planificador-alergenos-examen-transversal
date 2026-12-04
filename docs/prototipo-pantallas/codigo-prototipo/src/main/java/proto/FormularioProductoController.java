package proto;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/** "Nuevo producto" window. All its example values are in the FXML. */
public class FormularioProductoController {

    @FXML private TextField sku;

    @FXML
    private void cerrar() {
        ((Stage) sku.getScene().getWindow()).close();
    }
}
