package proto;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import proto.DatosDeEjemplo.Pedido;

/** Orders tab. */
public class PedidosController {

    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colUrgente;
    @FXML private Label contador;

    @FXML
    private void initialize() {
        tablaPedidos.setItems(FXCollections.observableArrayList(DatosDeEjemplo.PEDIDOS_PENDIENTES));
        colCodigo.setCellFactory(Celdas.codigoConMarca(p -> false, Pedido::isAtrasado, false));
        int pendientes = DatosDeEjemplo.PEDIDOS_PENDIENTES.size();
        contador.setText(pendientes + " de " + (pendientes + DatosDeEjemplo.PEDIDOS_PLANIFICADOS.size()) + " pedidos");
        colUrgente.setCellFactory(Celdas.conClase(v -> v.equals("Sí") ? "texto-rojo" : null));
    }

    @FXML
    private void abrirNuevoPedido() {
        PrototipoApp.abrirVentana("formulario-pedido.fxml", "Nuevo pedido", tablaPedidos.getScene().getWindow());
    }
}
