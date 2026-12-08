package proto;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import proto.DatosDeEjemplo.Producto;

/** Catalog tab. */
public class CatalogoController {

    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, String> colEstado;

    @FXML
    private void initialize() {
        tablaProductos.setItems(FXCollections.observableArrayList(DatosDeEjemplo.PRODUCTOS));
        colEstado.setCellFactory(Celdas.conClase(v -> v.equals("Desactivado") ? "apagado" : null));
    }

    @FXML
    private void abrirNuevoProducto() {
        PrototipoApp.abrirVentana("formulario-producto.fxml", "Nuevo producto", tablaProductos.getScene().getWindow());
    }
}
