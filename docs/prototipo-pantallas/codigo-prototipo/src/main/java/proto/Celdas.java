package proto;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Cells whose style depends on the value. FXML cannot express this, so it is the only styling done in Java.
 */
final class Celdas {

    private Celdas() {}

    /** Plain text cell that adds a CSS class ("texto-rojo", "texto-verde", "apagado") when the rule returns one. */
    static <T> Callback<TableColumn<T, String>, TableCell<T, String>> conClase(Function<String, String> clase) {
        return columna -> new TableCell<>() {
            @Override protected void updateItem(String valor, boolean vacio) {
                super.updateItem(valor, vacio);
                getStyleClass().removeAll("texto-rojo", "texto-verde", "apagado");
                setText(vacio ? null : valor);
                String c = vacio || valor == null ? null : clase.apply(valor);
                if (c != null) getStyleClass().add(c);
            }
        };
    }

    /** Order code followed by the URGENTE or ATRASADO tag when the row needs it. */
    static <T> Callback<TableColumn<T, String>, TableCell<T, String>> codigoConMarca(
            Predicate<T> urgente, Predicate<T> atrasado, boolean negrita) {
        return columna -> new TableCell<>() {
            @Override protected void updateItem(String codigo, boolean vacio) {
                super.updateItem(codigo, vacio);
                if (vacio) {
                    setGraphic(null);
                    return;
                }
                T fila = getTableView().getItems().get(getIndex());
                setGraphic(codigoConMarca(codigo, urgente.test(fila), atrasado.test(fila), negrita));
            }
        };
    }

    static HBox codigoConMarca(String codigo, boolean urgente, boolean atrasado, boolean negrita) {
        Label texto = new Label(codigo);
        if (negrita) texto.getStyleClass().add("negrita");
        HBox caja = new HBox(6, texto);
        if (urgente) caja.getChildren().add(marca("URGENTE"));
        if (atrasado) caja.getChildren().add(marca("ATRASADO"));
        caja.setAlignment(Pos.CENTER_LEFT);
        return caja;
    }

    private static Label marca(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("marca-urgente");
        return l;
    }
}
