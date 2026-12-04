package proto;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

/**
 * Prototype only: static data, no business logic. It shows how the screens look in real JavaFX.
 * Run with "capturas <folder>" to save PNG snapshots and exit.
 */
public class PrototipoApp extends Application {

    record Tramo(String texto, int minutos, String estilo) {}
    record FilaCola(int pos, String pedido, boolean urgente, String producto, int lotes,
                    String limpieza, int minLimpieza, int minFabricacion, String termina, String despacho) {}

    /** The three states of the shift table shown in the prototype. */
    enum Modo { EDICION, SIN_PLAN_ANTERIOR, CONFIRMADO }
    record Pedido(String codigo, String producto, int lotes, String entrega, boolean urgente, String despacho, String estado) {}
    record Producto(String sku, String nombre, int minutosLote, String alergenos, String estado) {}

    private static final int TOTAL_PLAN = 545;
    private static final int TURNO = 480;

    private static final List<Tramo> TRAMOS = List.of(
            new Tramo("", 15, "tramo-cambio"),
            new Tramo("P-103", 50, "tramo-fabricacion"),
            new Tramo("Lavado profundo 180 min", 180, "tramo-lavado"),
            new Tramo("P-101", 120, "tramo-fabricacion"),
            new Tramo("", 15, "tramo-cambio"),
            new Tramo("P-104", 60, "tramo-fabricacion"),
            new Tramo("", 15, "tramo-cambio"),
            new Tramo("P-102", 90, "tramo-fabricacion"));

    private static final List<FilaCola> COLA = List.of(
            new FilaCola(1, "P-103", true, "Galleta con Leche y Maní", 1, "Cambio rápido", 15, 50, "09:05", "11:00 alcanza"),
            new FilaCola(2, "P-101", false, "Galleta de Agua Clásica", 2, "Lavado profundo", 180, 120, "14:05", ""),
            new FilaCola(3, "P-104", false, "Galleta de Agua Integral", 1, "Cambio rápido", 15, 60, "15:20", ""),
            new FilaCola(4, "P-102", false, "Galleta con Leche", 2, "Cambio rápido", 15, 90, "17:05", ""));

    private static final List<Pedido> PEDIDOS = List.of(
            new Pedido("P-100", "Galleta con Leche", 1, "14-12-2026", false, "", "Pendiente"),
            new Pedido("P-101", "Galleta de Agua Clásica", 2, "15-12-2026", false, "", "Pendiente"),
            new Pedido("P-102", "Galleta con Leche", 2, "15-12-2026", false, "", "Pendiente"),
            new Pedido("P-103", "Galleta con Leche y Maní", 1, "15-12-2026", true, "11:00", "Pendiente"),
            new Pedido("P-104", "Galleta de Agua Integral", 1, "15-12-2026", false, "", "Pendiente"),
            new Pedido("P-105", "Galleta de Agua Clásica", 3, "16-12-2026", false, "", "Pendiente"),
            new Pedido("P-106", "Galleta con Leche", 2, "16-12-2026", true, "10:00", "Pendiente"),
            new Pedido("P-107", "Galleta con Leche y Chocolate", 1, "17-12-2026", false, "", "Pendiente"),
            new Pedido("P-098", "Galleta de Agua Clásica", 2, "14-12-2026", false, "", "Completado"),
            new Pedido("P-099", "Galleta con Leche", 1, "14-12-2026", false, "", "Completado"));

    private static final List<Producto> PRODUCTOS = List.of(
            new Producto("GAL-001", "Galleta de Agua Clásica", 60, "", "Activo"),
            new Producto("GAL-002", "Galleta de Agua Integral", 60, "Gluten", "Activo"),
            new Producto("GAL-003", "Galleta con Leche", 45, "Leche", "Activo"),
            new Producto("GAL-004", "Galleta con Leche y Maní", 50, "Leche, Maní", "Activo"),
            new Producto("GAL-005", "Galleta con Leche y Chocolate", 45, "Leche", "Activo"),
            new Producto("GAL-006", "Galleta de Avena y Huevo", 55, "Huevo, Gluten", "Activo"),
            new Producto("GAL-007", "Galleta de Soya", 40, "Soya", "Desactivado"));

    private TabPane pestanas;

    @Override
    public void start(Stage stage) throws Exception {
        pestanas = new TabPane(
                new Tab("Mesa del turno", mesa(Modo.EDICION)),
                new Tab("Pedidos", pedidos()),
                new Tab("Catálogo", catalogo()));
        pestanas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Scene escena = conEstilos(new Scene(pestanas, 1366, 768));
        stage.setTitle("Planificación de producción");
        stage.setScene(escena);
        stage.show();

        List<String> args = getParameters().getRaw();
        if (args.size() == 2 && args.get(0).equals("capturas")) {
            Platform.runLater(() -> capturar(stage, new File(args.get(1))));
        }
    }

    // ---------- Mesa del turno ----------

    private Parent mesa(Modo modo) {
        DatePicker fecha = new DatePicker(LocalDate.of(2026, 12, 15));
        fecha.setPrefWidth(130);
        HBox cabecera = new HBox(10, new Label("Fecha de producción"), fecha, separadorVertical(), new Label("La línea parte con"));
        if (modo == Modo.SIN_PLAN_ANTERIOR) {
            // No confirmed plan the day before: the planner says how the line starts.
            ComboBox<String> arrastre = new ComboBox<>(FXCollections.observableArrayList("Línea limpia"));
            arrastre.getItems().addAll(PRODUCTOS.stream().filter(p -> p.estado().equals("Activo")).map(Producto::nombre).toList());
            arrastre.getSelectionModel().select("Galleta de Agua Clásica");
            cabecera.getChildren().addAll(arrastre, apagado("(no hay plan confirmado del 14-12-2026)"));
        } else {
            Label arrastre = new Label("Galleta de Agua Clásica");
            arrastre.getStyleClass().add("negrita");
            cabecera.getChildren().addAll(arrastre, apagado("(último producto del plan del 14-12-2026)"));
        }
        if (modo == Modo.CONFIRMADO) {
            Label confirmado = new Label("Plan confirmado");
            confirmado.getStyleClass().add("negrita");
            cabecera.getChildren().addAll(espacio(), confirmado);
        }
        cabecera.setAlignment(Pos.CENTER_LEFT);

        if (modo == Modo.CONFIRMADO) {
            // Read only: same queue and bar, no reordering and no pending orders to add.
            // Edit and delete are disabled for plans that are not the latest or whose date has passed.
            TableView<FilaCola> cola = tablaCola();
            VBox.setVgrow(cola, Priority.ALWAYS);
            VBox panelCola = panel("Cola del turno", barraDelTurno(), cola);
            VBox.setVgrow(panelCola, Priority.ALWAYS);
            Label estado = new Label("Con 65 min de horas extras");
            estado.getStyleClass().add("estado-aceptado");
            VBox raiz = new VBox(cabecera, panelCola,
                    franjaTotales(estado, new Button("Editar plan"), new Button("Eliminar plan")));
            raiz.getStyleClass().add("contenido");
            return raiz;
        }

        // Pendientes
        ListView<Pedido> pendientes = new ListView<>(FXCollections.observableArrayList(
                PEDIDOS.stream().filter(p -> List.of("P-100", "P-105", "P-106", "P-107").contains(p.codigo())).toList()));
        pendientes.setCellFactory(l -> new ListCell<>() {
            @Override protected void updateItem(Pedido p, boolean vacio) {
                super.updateItem(p, vacio);
                setText(null);
                setGraphic(null);
                if (vacio || p == null) return;
                HBox arriba = new HBox(6, new Label(p.codigo() + "  " + p.producto()));
                arriba.getChildren().addAll(marcas(p.urgente(), atrasado(p)));
                arriba.setAlignment(Pos.CENTER_LEFT);
                String abajo = p.lotes() + (p.lotes() == 1 ? " lote" : " lotes") + ", entrega " + p.entrega().substring(0, 5)
                        + (p.urgente() ? ", despacho " + p.despacho() : "");
                setGraphic(new VBox(arriba, new Label(abajo)));
            }
        });
        VBox.setVgrow(pendientes, Priority.ALWAYS);
        Button agregar = new Button("Agregar a la cola");
        agregar.setMaxWidth(Double.MAX_VALUE);
        VBox panelPendientes = panel("Pedidos pendientes", pendientes, agregar);
        panelPendientes.setPrefWidth(300);

        // Cola
        VBox barra = barraDelTurno();
        TableView<FilaCola> cola = tablaCola();
        cola.getSelectionModel().select(0);
        VBox.setVgrow(cola, Priority.ALWAYS);
        Button escalera = new Button("Ordenar por escalera");
        HBox acciones = new HBox(8, new Button("Subir"), new Button("Bajar"), new Button("Quitar de la cola"), espacio(), escalera);
        VBox panelCola = panel("Cola del turno", barra, cola, acciones);
        HBox.setHgrow(panelCola, Priority.ALWAYS);

        HBox centro = new HBox(10, panelPendientes, panelCola);
        VBox.setVgrow(centro, Priority.ALWAYS);

        Button confirmar = new Button("Confirmar plan");
        confirmar.getStyleClass().add("btn-primario");
        confirmar.setOnAction(e -> mostrar(dialogoHorasExtras(), "Confirmar plan"));

        Label estado = new Label("Excedido por 65 min");
        estado.getStyleClass().add("estado-excedido");
        VBox raiz = new VBox(cabecera, centro, franjaTotales(estado, confirmar));
        raiz.getStyleClass().add("contenido");
        return raiz;
    }

    private VBox barraDelTurno() {
        HBox tramos = new HBox();
        for (Tramo t : TRAMOS) {
            Label bloque = new Label(t.texto());
            bloque.getStyleClass().addAll("barra-tramo", t.estilo());
            bloque.setMinWidth(0);
            bloque.prefWidthProperty().bind(tramos.widthProperty().multiply(t.minutos() / (double) TOTAL_PLAN));
            tramos.getChildren().add(bloque);
        }

        HBox turno = new HBox();
        Label normal = new Label("Turno normal 08:00 a 16:00");
        normal.getStyleClass().add("tramo-turno");
        Label extra = new Label("+65 min");
        extra.getStyleClass().add("tramo-extra");
        for (Label l : List.of(normal, extra)) {
            l.setMinWidth(0);
            l.setMaxHeight(Double.MAX_VALUE);
        }
        normal.prefWidthProperty().bind(turno.widthProperty().multiply(TURNO / (double) TOTAL_PLAN));
        extra.prefWidthProperty().bind(turno.widthProperty().multiply((TOTAL_PLAN - TURNO) / (double) TOTAL_PLAN));
        turno.getChildren().addAll(normal, extra);

        Pane eje = new Pane();
        eje.setPrefHeight(16);
        for (int h = 0; h <= 9; h++) {
            Label hora = new Label(String.format("%02d:00", 8 + h));
            hora.getStyleClass().add("hora-eje");
            int minuto = h * 60;
            hora.layoutXProperty().bind(eje.widthProperty().multiply(minuto / (double) TOTAL_PLAN));
            if (h == 9) hora.translateXProperty().bind(hora.widthProperty().negate());
            eje.getChildren().add(hora);
        }

        HBox leyenda = new HBox(14,
                itemLeyenda("tramo-fabricacion", "Fabricación"),
                itemLeyenda("tramo-cambio", "Cambio rápido 15 min"),
                itemLeyenda("tramo-lavado", "Lavado profundo 180 min"));
        return new VBox(4, leyenda, tramos, turno, eje);
    }

    private TableView<FilaCola> tablaCola() {
        TableView<FilaCola> t = new TableView<>(FXCollections.observableArrayList(COLA));
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        t.getColumns().add(columna("#", 36, FilaCola::pos));
        TableColumn<FilaCola, FilaCola> pedido = new TableColumn<>("Pedido");
        pedido.setPrefWidth(120);
        pedido.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        pedido.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(FilaCola f, boolean vacio) {
                super.updateItem(f, vacio);
                setText(null);
                setGraphic(null);
                if (vacio || f == null) return;
                Label codigo = new Label(f.pedido());
                codigo.getStyleClass().add("negrita");
                HBox caja = new HBox(6, codigo);
                caja.getChildren().addAll(marcas(f.urgente(), false));
                caja.setAlignment(Pos.CENTER_LEFT);
                setGraphic(caja);
            }
        });
        t.getColumns().add(pedido);
        t.getColumns().add(columna("Producto", 210, FilaCola::producto));
        t.getColumns().add(columna("Lotes", 60, FilaCola::lotes));
        TableColumn<FilaCola, String> limpieza = columna("Limpieza previa", 190, f -> f.limpieza() + ", " + f.minLimpieza() + " min");
        limpieza.setCellFactory(c -> celdaTexto(v -> v.startsWith("Lavado profundo") ? "texto-rojo" : null));
        t.getColumns().add(limpieza);
        t.getColumns().add(columna("Min fabricación", 110, f -> f.minFabricacion() + " min"));
        TableColumn<FilaCola, String> termina = columna("Termina", 80, FilaCola::termina);
        termina.setCellFactory(c -> celdaTexto(v -> v.compareTo("16:00") > 0 ? "texto-rojo" : null));
        t.getColumns().add(termina);
        TableColumn<FilaCola, String> despacho = columna("Despacho", 120, FilaCola::despacho);
        despacho.setCellFactory(c -> celdaTexto(v -> v.contains("no alcanza") ? "texto-rojo" : v.contains("alcanza") ? "texto-verde" : null));
        t.getColumns().add(despacho);
        return t;
    }

    /** URGENTE and ATRASADO tags, same style, next to an order code. */
    private static List<Label> marcas(boolean urgente, boolean atrasado) {
        List<Label> l = new java.util.ArrayList<>();
        if (urgente) l.add(new Label("URGENTE"));
        if (atrasado) l.add(new Label("ATRASADO"));
        l.forEach(m -> m.getStyleClass().add("marca-urgente"));
        return l;
    }

    /** Pending order whose delivery date is before the plan date (fixed at 15-12-2026 in the prototype). */
    private static boolean atrasado(Pedido p) {
        LocalDate entrega = LocalDate.parse(p.entrega(), java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        return p.estado().equals("Pendiente") && entrega.isBefore(LocalDate.of(2026, 12, 15));
    }

    private HBox franjaTotales(Label estado, Button... botones) {
        VBox bloqueEstado = new VBox(2, etiqueta("Estado del turno"), estado);
        HBox acciones = new HBox(8, botones);
        acciones.setAlignment(Pos.CENTER_RIGHT);

        HBox franja = new HBox(
                dato("Fabricación", "320 min"),
                dato("Limpieza", "225 min"),
                dato("Total del plan", "545 de 480 min"),
                dato("La línea termina", "17:05"),
                bloqueEstado, espacio(), acciones);
        franja.getStyleClass().add("franja");
        return franja;
    }

    private Parent dialogoHorasExtras() {
        Label titulo = new Label("Este plan excede el turno normal por 65 minutos.");
        titulo.getStyleClass().add("titulo-panel");
        Label detalle = new Label("El plan dura 545 minutos y el turno es de 480. La línea terminaría a las 17:05.");
        Label pregunta = new Label("¿Desea guardarlo con horas extras?");
        Button volver = new Button("Volver a la mesa");
        volver.setDefaultButton(true);
        Button guardar = new Button("Guardar con horas extras");
        HBox botones = new HBox(8, espacio(), guardar, volver);
        VBox caja = new VBox(12, titulo, new VBox(2, detalle, pregunta), botones);
        caja.setPadding(new Insets(20));
        return caja;
    }

    // ---------- Pedidos ----------

    private Parent pedidos() {
        TextField buscar = new TextField();
        buscar.setPromptText("Buscar por código o producto");
        buscar.setPrefWidth(260);
        ComboBox<String> estado = new ComboBox<>(FXCollections.observableArrayList("Todos", "Pendiente", "Planificado", "Completado"));
        estado.getSelectionModel().select("Pendiente");
        DatePicker entrega = new DatePicker();
        entrega.setPromptText("Fecha de entrega");
        HBox filtros = new HBox(10, buscar, new Label("Estado"), estado, entrega, espacio(), apagado("8 de 10 pedidos"));
        filtros.setAlignment(Pos.CENTER_LEFT);

        TableView<Pedido> tabla = new TableView<>(FXCollections.observableArrayList(
                PEDIDOS.stream().filter(p -> p.estado().equals("Pendiente")).toList()));
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        TableColumn<Pedido, Pedido> codigo = new TableColumn<>("Código");
        codigo.setPrefWidth(140);
        codigo.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        codigo.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Pedido p, boolean vacio) {
                super.updateItem(p, vacio);
                setText(null);
                setGraphic(null);
                if (vacio || p == null) return;
                HBox caja = new HBox(6, new Label(p.codigo()));
                caja.getChildren().addAll(marcas(false, atrasado(p)));
                caja.setAlignment(Pos.CENTER_LEFT);
                setGraphic(caja);
            }
        });
        tabla.getColumns().add(codigo);
        tabla.getColumns().add(columna("Producto", 260, Pedido::producto));
        tabla.getColumns().add(columna("Lotes", 60, Pedido::lotes));
        tabla.getColumns().add(columna("Entrega", 100, Pedido::entrega));
        TableColumn<Pedido, String> urgente = columna("Urgente", 80, p -> p.urgente() ? "Sí" : "");
        urgente.setCellFactory(c -> celdaTexto(v -> v.equals("Sí") ? "texto-rojo" : null));
        tabla.getColumns().add(urgente);
        tabla.getColumns().add(columna("Despacho", 90, Pedido::despacho));
        tabla.getColumns().add(columna("Estado", 110, Pedido::estado));
        VBox.setVgrow(tabla, Priority.ALWAYS);

        Button nuevo = new Button("Nuevo pedido");
        nuevo.getStyleClass().add("btn-primario");
        nuevo.setOnAction(e -> mostrar(formularioPedido(), "Nuevo pedido"));
        HBox acciones = new HBox(8, nuevo, new Button("Editar"), new Button("Eliminar"));

        VBox raiz = new VBox(filtros, tabla, acciones);
        raiz.getStyleClass().add("contenido");
        return raiz;
    }

    private Parent formularioPedido() {
        GridPane g = formulario();
        TextField codigo = new TextField("P-108");
        ComboBox<String> producto = new ComboBox<>(FXCollections.observableArrayList(
                PRODUCTOS.stream().filter(p -> p.estado().equals("Activo")).map(Producto::nombre).toList()));
        producto.getSelectionModel().select("Galleta con Leche");
        producto.setMaxWidth(Double.MAX_VALUE);
        Spinner<Integer> lotes = new Spinner<>(1, 99, 2);
        DatePicker entrega = new DatePicker(LocalDate.of(2026, 12, 16));
        CheckBox urgente = new CheckBox("Es urgente");
        urgente.setSelected(true);
        TextField despacho = new TextField();
        despacho.setPromptText("HH:MM");
        despacho.getStyleClass().add("campo-error");
        Label error = new Label("Un pedido urgente necesita la hora de despacho.");
        error.getStyleClass().add("mensaje-error");

        int f = 0;
        g.addRow(f++, new Label("Código"), codigo);
        g.addRow(f++, new Label("Producto"), producto);
        g.addRow(f++, new Label("Cantidad de lotes"), lotes);
        g.addRow(f++, new Label("Fecha de entrega"), entrega);
        g.add(urgente, 1, f++);
        g.addRow(f++, new Label("Hora de despacho"), despacho);
        g.add(error, 1, f++);
        g.add(botonesFormulario("Guardar pedido"), 0, f, 2, 1);
        return g;
    }

    // ---------- Catálogo ----------

    private Parent catalogo() {
        TextField buscar = new TextField();
        buscar.setPromptText("Buscar por SKU o nombre");
        buscar.setPrefWidth(260);
        CheckBox desactivados = new CheckBox("Mostrar desactivados");
        desactivados.setSelected(true);
        HBox filtros = new HBox(10, buscar, desactivados);
        filtros.setAlignment(Pos.CENTER_LEFT);

        TableView<Producto> tabla = new TableView<>(FXCollections.observableArrayList(PRODUCTOS));
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.getColumns().add(columna("SKU", 90, Producto::sku));
        tabla.getColumns().add(columna("Nombre", 260, Producto::nombre));
        tabla.getColumns().add(columna("Min por lote", 100, p -> p.minutosLote() + " min"));
        tabla.getColumns().add(columna("Alérgenos", 200, p -> p.alergenos().isEmpty() ? "Sin alérgenos" : p.alergenos()));
        TableColumn<Producto, String> estado = columna("Estado", 110, Producto::estado);
        estado.setCellFactory(c -> celdaTexto(v -> v.equals("Desactivado") ? "apagado" : null));
        tabla.getColumns().add(estado);
        VBox.setVgrow(tabla, Priority.ALWAYS);

        Button nuevo = new Button("Nuevo producto");
        nuevo.getStyleClass().add("btn-primario");
        nuevo.setOnAction(e -> mostrar(formularioProducto(), "Nuevo producto"));
        HBox acciones = new HBox(8, nuevo, new Button("Editar"), new Button("Desactivar"));

        VBox raiz = new VBox(filtros, tabla, acciones);
        raiz.getStyleClass().add("contenido");
        return raiz;
    }

    private Parent formularioProducto() {
        GridPane g = formulario();
        TextField sku = new TextField("GAL-003");
        sku.getStyleClass().add("campo-error");
        Label error = new Label("Ya existe un producto con el SKU GAL-003.");
        error.getStyleClass().add("mensaje-error");
        TextField nombre = new TextField("Galleta de Leche y Huevo");
        Spinner<Integer> minutos = new Spinner<>(1, 600, 50);
        HBox alergenos = new HBox(12);
        for (String a : List.of("Leche", "Huevo", "Maní", "Soya", "Gluten")) {
            CheckBox c = new CheckBox(a);
            c.setMinWidth(Region.USE_PREF_SIZE);
            c.setSelected(a.equals("Leche") || a.equals("Huevo"));
            alergenos.getChildren().add(c);
        }
        CheckBox activo = new CheckBox("Activo");
        activo.setSelected(true);

        int f = 0;
        g.addRow(f++, new Label("SKU"), sku);
        g.add(error, 1, f++);
        g.addRow(f++, new Label("Nombre"), nombre);
        g.addRow(f++, new Label("Minutos por lote"), minutos);
        g.addRow(f++, new Label("Alérgenos"), alergenos);
        g.add(activo, 1, f++);
        g.add(botonesFormulario("Guardar producto"), 0, f, 2, 1);
        return g;
    }

    // ---------- Piezas comunes ----------

    private static <T, V> TableColumn<T, V> columna(String titulo, double ancho, Function<T, V> valor) {
        TableColumn<T, V> c = new TableColumn<>(titulo);
        c.setPrefWidth(ancho);
        c.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(valor.apply(d.getValue())));
        return c;
    }

    private static <T> TableCell<T, String> celdaTexto(Function<String, String> estilo) {
        return new TableCell<>() {
            @Override protected void updateItem(String v, boolean vacio) {
                super.updateItem(v, vacio);
                getStyleClass().removeAll("texto-rojo", "texto-verde", "apagado");
                setText(vacio ? null : v);
                if (!vacio && v != null && estilo.apply(v) != null) getStyleClass().add(estilo.apply(v));
            }
        };
    }

    private static GridPane formulario() {
        GridPane g = new GridPane();
        g.getStyleClass().add("formulario");
        ColumnConstraints etiquetas = new ColumnConstraints(130);
        ColumnConstraints campos = new ColumnConstraints(360);
        g.getColumnConstraints().addAll(etiquetas, campos);
        return g;
    }

    private static HBox botonesFormulario(String guardar) {
        Button ok = new Button(guardar);
        ok.getStyleClass().add("btn-primario");
        HBox h = new HBox(8, espacio(), new Button("Cancelar"), ok);
        h.setPadding(new Insets(12, 0, 0, 0));
        return h;
    }

    private static VBox panel(String titulo, Node... hijos) {
        Label t = new Label(titulo);
        t.getStyleClass().add("titulo-panel");
        VBox v = new VBox(t);
        v.getChildren().addAll(hijos);
        v.getStyleClass().add("panel");
        return v;
    }

    private static VBox dato(String etiqueta, String valor) {
        Label v = new Label(valor);
        v.getStyleClass().add("dato-valor");
        return new VBox(2, etiqueta(etiqueta), v);
    }

    private static Label etiqueta(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("dato-etiqueta");
        return l;
    }

    private static Label apagado(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("apagado");
        return l;
    }

    private static HBox itemLeyenda(String estilo, String texto) {
        Region cuadro = new Region();
        cuadro.getStyleClass().addAll("leyenda-cuadro", estilo);
        Label l = new Label(texto);
        l.getStyleClass().add("hora-eje");
        HBox h = new HBox(5, cuadro, l);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    private static Region espacio() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    private static Separator separadorVertical() {
        return new Separator(javafx.geometry.Orientation.VERTICAL);
    }

    private Scene conEstilos(Scene s) {
        s.getStylesheets().add(getClass().getResource("/proto/estilos.css").toExternalForm());
        return s;
    }

    private Stage mostrar(Parent contenido, String titulo) {
        Stage s = new Stage();
        s.initModality(Modality.APPLICATION_MODAL);
        s.initOwner(pestanas.getScene().getWindow());
        s.setTitle(titulo);
        s.setResizable(false);
        s.setScene(conEstilos(new Scene(contenido)));
        s.show();
        return s;
    }

    // ---------- Capturas ----------

    private void capturar(Stage stage, File carpeta) {
        carpeta.mkdirs();
        String[] nombres = {"1-mesa", "1-mesa-sin-plan-anterior", "1-mesa-plan-confirmado", "2-pedidos", "3-catalogo"};
        Modo[] modos = {Modo.EDICION, Modo.SIN_PLAN_ANTERIOR, Modo.CONFIRMADO, Modo.EDICION, Modo.EDICION};
        int[] pestana = {0, 0, 0, 1, 2};
        for (int ancho : new int[]{1366, 1920}) {
            for (int i = 0; i < nombres.length; i++) {
                TabPane copia = new TabPane(
                        new Tab("Mesa del turno", mesa(modos[i])), new Tab("Pedidos", pedidos()), new Tab("Catálogo", catalogo()));
                copia.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
                copia.getSelectionModel().select(pestana[i]);
                conEstilos(new Scene(copia, ancho, ancho == 1366 ? 768 : 1080));
                guardar(copia, new File(carpeta, nombres[i] + "-" + ancho + ".png"));
            }
        }
        guardar(conEstilos(new Scene(dialogoHorasExtras())).getRoot(), new File(carpeta, "1-mesa-horas-extras.png"));
        guardar(conEstilos(new Scene(formularioPedido())).getRoot(), new File(carpeta, "2-pedidos-formulario.png"));
        guardar(conEstilos(new Scene(formularioProducto())).getRoot(), new File(carpeta, "3-catalogo-formulario.png"));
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
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
