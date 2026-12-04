package proto;

import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/**
 * Main window. Each tab loads its own view and controller through fx:include, so there is nothing to fill here.
 */
public class PrincipalController {

    @FXML private TabPane pestanas;
    @FXML private Tab pestanaMesa;
    @FXML private Tab pestanaPedidos;
    @FXML private Tab pestanaCatalogo;
}
