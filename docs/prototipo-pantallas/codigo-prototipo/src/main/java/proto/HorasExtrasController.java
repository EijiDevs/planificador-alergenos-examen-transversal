package proto;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;

/** Overtime dialog shown when confirming a plan longer than the shift. */
public class HorasExtrasController {

    @FXML private Button volverALaMesa;

    @FXML
    private void cerrar() {
        ((Stage) volverALaMesa.getScene().getWindow()).close();
    }
}
