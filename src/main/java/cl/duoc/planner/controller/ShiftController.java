package cl.duoc.planner.controller;

import cl.duoc.planner.App;
import cl.duoc.planner.BusinessRuleException;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.dao.oracle.AllergenDAOOracle;
import cl.duoc.planner.dao.oracle.OrderDAOOracle;
import cl.duoc.planner.dao.oracle.ProductDAOOracle;
import cl.duoc.planner.dao.oracle.ShiftPlanDAOOracle;
import cl.duoc.planner.model.Allergen;
import cl.duoc.planner.model.Cleaning;
import cl.duoc.planner.model.DeepWash;
import cl.duoc.planner.model.Order;
import cl.duoc.planner.model.PlanItem;
import cl.duoc.planner.model.Product;
import cl.duoc.planner.model.ShiftPlan;
import cl.duoc.planner.service.CatalogService;
import cl.duoc.planner.service.ShiftPlanner;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/**
 * Shift tab: the planning table where the day's queue is built and confirmed.
 * The rules (cleanings, times, which plan can be created or changed) live in ShiftPlanner and ShiftPlan;
 * this controller only passes the planner's actions to them and shows the result.
 */
public class ShiftController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter DAY_MONTH_FORMAT = DateTimeFormatter.ofPattern("dd-MM");
    private static final String CLEAN_LINE = "Línea limpia";

    private final ShiftPlanner shiftPlanner = new ShiftPlanner(new ShiftPlanDAOOracle(), new OrderDAOOracle());
    private final CatalogService catalogService = new CatalogService(new ProductDAOOracle(), new AllergenDAOOracle());

    @FXML private DatePicker datePicker;
    @FXML private HBox startingBox;
    @FXML private Label startingProductLabel;
    @FXML private ComboBox<String> startingProductBox;
    @FXML private Label startingNoteLabel;
    @FXML private Label messageLabel;
    @FXML private Label planStatusLabel;

    @FXML private VBox pendingPanel;
    @FXML private ListView<Order> pendingList;
    @FXML private Button addButton;

    @FXML private HBox planBlocks;
    @FXML private HBox shiftBlocks;
    @FXML private Pane hourAxis;

    @FXML private TableView<PlanItem> queueTable;
    @FXML private TableColumn<PlanItem, String> orderColumn;
    @FXML private TableColumn<PlanItem, String> productColumn;
    @FXML private TableColumn<PlanItem, String> allergensColumn;
    @FXML private TableColumn<PlanItem, String> batchesColumn;
    @FXML private TableColumn<PlanItem, String> cleaningColumn;
    @FXML private TableColumn<PlanItem, String> productionColumn;
    @FXML private TableColumn<PlanItem, String> endTimeColumn;
    @FXML private TableColumn<PlanItem, String> dispatchColumn;
    @FXML private HBox queueButtons;
    @FXML private Button moveUpButton;
    @FXML private Button moveDownButton;
    @FXML private Button removeButton;

    @FXML private Label productionLabel;
    @FXML private Label cleaningLabel;
    @FXML private Label totalLabel;
    @FXML private Label endTimeLabel;
    @FXML private Label shiftStatusLabel;
    @FXML private Button confirmButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private final ObservableList<Order> availableOrders = FXCollections.observableArrayList();
    private final ObservableList<PlanItem> queueItems = FXCollections.observableArrayList();
    /** Products of the starting product combo, in the same order, after the "Línea limpia" option. */
    private final List<Product> startingProducts = new ArrayList<>();

    /** The plan on the table: a confirmed one, or the one being built. Null when the date cannot have a plan. */
    private ShiftPlan plan;
    /** The confirmed plan of the day before the selected date, or null. */
    private ShiftPlan previousPlan;
    /** True while the queue can be changed (new plan, or a confirmed plan reopened with Edit). */
    private boolean editing;
    /** True when the confirmed plan on the table can be edited or deleted. */
    private boolean canModify;

    @FXML
    private void initialize() {
        pendingList.setItems(availableOrders);
        pendingList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Order order, boolean empty) {
                super.updateItem(order, empty);
                if (empty || order == null) {
                    setGraphic(null);
                    return;
                }
                setGraphic(new VBox(codeWithTags(order, order.isLate(plan.getDate()), false), new Label(orderDetail(order))));
            }
        });

        queueTable.setItems(queueItems);
        orderColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrder().getCode()));
        orderColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String code, boolean empty) {
                super.updateItem(code, empty);
                setGraphic(empty ? null : codeWithTags(getTableView().getItems().get(getIndex()).getOrder(), false, true));
            }
        });
        productColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrder().getProduct().getName()));
        allergensColumn.setCellValueFactory(c -> new SimpleStringProperty(allergenNames(c.getValue().getOrder().getProduct())));
        batchesColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getOrder().getBatches())));
        cleaningColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCleaning().getDescription()));
        cleaningColumn.setCellFactory(redWhen(item -> item.getCleaning() instanceof DeepWash));
        productionColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrder().getProductionMinutes() + " min"));
        endTimeColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEndTime().toString()));
        endTimeColumn.setCellFactory(redWhen(PlanItem::isOverTime));
        dispatchColumn.setCellValueFactory(c -> new SimpleStringProperty(dispatchText(c.getValue())));
        dispatchColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                getStyleClass().removeAll("texto-rojo", "texto-verde");
                setText(empty ? null : text);
                if (!empty && !text.isEmpty()) {
                    boolean meets = getTableView().getItems().get(getIndex()).meetsDispatch();
                    getStyleClass().add(meets ? "texto-verde" : "texto-rojo");
                }
            }
        });

        addButton.disableProperty().bind(pendingList.getSelectionModel().selectedItemProperty().isNull());
        moveUpButton.disableProperty().bind(queueTable.getSelectionModel().selectedItemProperty().isNull());
        moveDownButton.disableProperty().bind(queueTable.getSelectionModel().selectedItemProperty().isNull());
        removeButton.disableProperty().bind(queueTable.getSelectionModel().selectedItemProperty().isNull());

        startingProductBox.getSelectionModel().selectedIndexProperty().addListener((obs, old, index) -> changeStartingProduct(index.intValue()));
        // The planner usually plans the next day's shift before it starts.
        datePicker.setValue(LocalDate.now().plusDays(1));
        datePicker.valueProperty().addListener((obs, old, date) -> loadDate());
        loadDate();
    }

    /** Reloads the tab's data from the database. Called when the tab is opened. A queue being built is kept. */
    public void refresh() {
        if (editing) {
            reloadAvailableOrders();
        } else {
            loadDate();
        }
    }

    /** Shows the confirmed plan of the selected date or, if it has none, starts a new one when the date allows it. */
    private void loadDate() {
        plan = null;
        previousPlan = null;
        editing = false;
        canModify = false;
        availableOrders.clear();
        messageLabel.setText("");
        LocalDate date = datePicker.getValue();

        if (date != null) {
            try {
                previousPlan = shiftPlanner.findPreviousDayPlan(date);
                plan = shiftPlanner.findPlan(date);
                if (plan != null) {
                    canModify = shiftPlanner.canModify(date);
                } else {
                    plan = shiftPlanner.newPlan(date);
                    startEditing();
                }
            } catch (BusinessRuleException e) {
                messageLabel.setText("No hay plan confirmado para esta fecha. " + e.getMessage() + ".");
            } catch (PersistenceException e) {
                plan = null;
                showError(e.getMessage());
            }
        }

        showPlan();
    }

    /**
     * Opens the queue for changes and loads the pending orders. Without a plan the day before,
     * it also fills the starting product combo and selects the plan's current start.
     */
    private void startEditing() throws PersistenceException {
        availableOrders.setAll(shiftPlanner.findAvailableOrders(plan));
        if (previousPlan == null) {
            startingProducts.clear();
            startingProducts.addAll(catalogService.findAll());
            startingProductBox.getItems().clear();
            startingProductBox.getItems().add(CLEAN_LINE);
            int selected = 0;
            for (Product p : startingProducts) {
                startingProductBox.getItems().add(p.getName());
                if (plan.getStartingProduct() != null && p.getSku().equals(plan.getStartingProduct().getSku())) {
                    selected = startingProductBox.getItems().size() - 1;
                }
            }
            startingProductBox.getSelectionModel().select(selected);
        }
        // Set last, so filling the combo above does not count as the planner changing the start.
        editing = true;
    }

    private void reloadAvailableOrders() {
        try {
            availableOrders.setAll(shiftPlanner.findAvailableOrders(plan));
        } catch (PersistenceException e) {
            showError(e.getMessage());
        }
    }

    /** Puts the plan and the state of the table on screen: header, pending orders, queue, bar and totals. */
    private void showPlan() {
        boolean confirmed = plan != null && !editing;

        show(startingBox, plan != null);
        show(messageLabel, plan == null);
        show(pendingPanel, editing);
        show(queueButtons, editing);
        show(confirmButton, editing);
        show(editButton, confirmed && canModify);
        show(deleteButton, confirmed && canModify);

        if (confirmed) {
            planStatusLabel.setText(canModify ? "Plan confirmado" : "Plan confirmado, solo lectura");
        } else if (editing && canModify) {
            planStatusLabel.setText("Editando el plan confirmado");
        } else {
            planStatusLabel.setText("");
        }

        queueItems.setAll(plan == null ? List.of() : plan.getItems());
        showStartingProduct();
        showTotals();
        showShiftBar();
    }

    private void showStartingProduct() {
        if (plan == null) {
            return;
        }
        String previousDay = plan.getDate().minusDays(1).format(DATE_FORMAT);
        boolean chooses = editing && previousPlan == null;

        show(startingProductBox, chooses);
        show(startingProductLabel, !chooses);
        if (previousPlan != null) {
            startingNoteLabel.setText("(último producto del plan del " + previousDay + ")");
        } else {
            startingNoteLabel.setText("(no hay plan confirmado del " + previousDay + ")");
        }

        if (!chooses) {
            Product start = plan.getStartingProduct();
            startingProductLabel.setText(start == null ? CLEAN_LINE : start.getName());
        }
    }

    /** The planner picked how the line starts (only when the day before has no plan): index 0 is a clean line. */
    private void changeStartingProduct(int index) {
        if (!editing || previousPlan != null || index < 0) {
            return;
        }
        plan.setStartingProduct(index == 0 ? null : startingProducts.get(index - 1));
        showPlan();
    }

    private void showTotals() {
        shiftStatusLabel.getStyleClass().removeAll("estado-ok", "estado-excedido", "estado-aceptado");
        if (plan == null) {
            productionLabel.setText("");
            cleaningLabel.setText("");
            totalLabel.setText("");
            endTimeLabel.setText("");
            shiftStatusLabel.setText("");
            return;
        }

        productionLabel.setText(plan.getProductionMinutes() + " min");
        cleaningLabel.setText(plan.getCleaningMinutes() + " min");
        totalLabel.setText(plan.getTotalMinutes() + " de " + ShiftPlan.SHIFT_MINUTES + " min");
        endTimeLabel.setText(plan.getEndTime().toString());

        if (!plan.isExceeded()) {
            shiftStatusLabel.setText("Alcanza, sobran " + (ShiftPlan.SHIFT_MINUTES - plan.getTotalMinutes()) + " min");
            shiftStatusLabel.getStyleClass().add("estado-ok");
        } else if (editing) {
            shiftStatusLabel.setText("Excedido por " + plan.getOvertimeMinutes() + " min");
            shiftStatusLabel.getStyleClass().add("estado-excedido");
        } else {
            shiftStatusLabel.setText("Con " + plan.getOvertimeMinutes() + " min de horas extras");
            shiftStatusLabel.getStyleClass().add("estado-aceptado");
        }
    }

    /**
     * Fills the shift bar: one block per cleaning and per order, each as wide as its minutes,
     * then the normal shift and the overtime, and an hour every 60 minutes below.
     */
    private void showShiftBar() {
        planBlocks.getChildren().clear();
        shiftBlocks.getChildren().clear();
        hourAxis.getChildren().clear();
        if (plan == null) {
            return;
        }
        int scale = Math.max(plan.getTotalMinutes(), ShiftPlan.SHIFT_MINUTES);

        for (PlanItem item : plan.getItems()) {
            Cleaning cleaning = item.getCleaning();
            if (cleaning.getMinutes() > 0) {
                boolean deepWash = cleaning instanceof DeepWash;
                String text = deepWash ? cleaning.getName() + " " + cleaning.getMinutes() + " min" : "";
                planBlocks.getChildren().add(barBlock(planBlocks, text, cleaning.getMinutes(), scale, "barra-tramo", deepWash ? "tramo-lavado" : "tramo-cambio"));
            }
            planBlocks.getChildren().add(barBlock(planBlocks, item.getOrder().getCode(), item.getOrder().getProductionMinutes(), scale, "barra-tramo", "tramo-fabricacion"));
        }

        shiftBlocks.getChildren().add(barBlock(shiftBlocks, "Turno normal 08:00 a 16:00", ShiftPlan.SHIFT_MINUTES, scale, "tramo-turno"));
        if (plan.isExceeded()) {
            shiftBlocks.getChildren().add(barBlock(shiftBlocks, "+" + plan.getOvertimeMinutes() + " min", plan.getOvertimeMinutes(), scale, "tramo-extra"));
        }

        for (int minute = 0; minute <= scale; minute += 60) {
            Label hour = new Label(ShiftPlan.SHIFT_START.plusMinutes(minute).toString());
            hour.getStyleClass().add("hora-eje");
            hour.layoutXProperty().bind(hourAxis.widthProperty().multiply((double) minute / scale));
            // An hour too close to the right edge is drawn to the left of its mark, so it is not cut.
            if (minute > scale - 30) {
                hour.translateXProperty().bind(hour.widthProperty().negate());
            }
            hourAxis.getChildren().add(hour);
        }
    }

    /** A block of the bar whose width is its share of the scale (so the row always fills the panel). */
    private Label barBlock(HBox row, String text, int minutes, int scale, String... styleClasses) {
        Label block = new Label(text);
        block.setMinWidth(0);
        block.setMaxHeight(Double.MAX_VALUE);
        block.getStyleClass().addAll(styleClasses);
        block.prefWidthProperty().bind(row.widthProperty().multiply((double) minutes / scale));
        return block;
    }

    @FXML
    private void addToQueue() {
        Order selected = pendingList.getSelectionModel().getSelectedItem();
        try {
            plan.addOrder(selected);
            reloadAvailableOrders();
            showPlan();
            queueTable.getSelectionModel().select(queueItems.size() - 1);
        } catch (BusinessRuleException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void removeFromQueue() {
        plan.removeOrder(queueTable.getSelectionModel().getSelectedIndex());
        reloadAvailableOrders();
        showPlan();
    }

    @FXML
    private void moveUp() {
        int index = queueTable.getSelectionModel().getSelectedIndex();
        plan.moveUp(index);
        showPlan();
        queueTable.getSelectionModel().select(Math.max(index - 1, 0));
    }

    @FXML
    private void moveDown() {
        int index = queueTable.getSelectionModel().getSelectedIndex();
        plan.moveDown(index);
        showPlan();
        queueTable.getSelectionModel().select(Math.min(index + 1, queueItems.size() - 1));
    }

    @FXML
    private void sortByLadder() {
        plan.sortByAllergenLadder();
        showPlan();
    }

    /** Confirms the plan. If it exceeds the shift or leaves an urgent order late, the planner must accept it first. */
    @FXML
    private void confirmPlan() {
        try {
            List<String> warnings = shiftPlanner.getWarnings(plan);
            boolean accepted = false;
            if (!plan.isEmpty() && !warnings.isEmpty()) {
                accepted = askToAcceptWarnings(warnings);
                if (!accepted) {
                    return;
                }
            }
            shiftPlanner.confirm(plan, accepted);
            loadDate();
        } catch (BusinessRuleException | IllegalArgumentException | PersistenceException e) {
            showError(e.getMessage());
        }
    }

    /** Opens the warning window (modal) and returns true if the planner chose to save anyway. */
    private boolean askToAcceptWarnings(List<String> warnings) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/plan-warning-view.fxml"));
            Parent root = loader.load();
            PlanWarningController warningController = loader.getController();
            warningController.setWarnings(warnings, plan.isExceeded());

            Stage stage = new Stage();
            stage.setTitle("Confirmar plan");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(queueTable.getScene().getWindow());
            stage.setResizable(false);
            stage.setScene(new Scene(root));
            stage.showAndWait();
            return warningController.isAccepted();
        } catch (IOException e) {
            showError("No se pudo abrir la ventana de confirmación");
            return false;
        }
    }

    /** Reopens the confirmed plan's queue in the same table. */
    @FXML
    private void editPlan() {
        try {
            startEditing();
        } catch (PersistenceException e) {
            showError(e.getMessage());
        }
        showPlan();
    }

    @FXML
    private void deletePlan() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Sus pedidos vuelven a quedar pendientes.", ButtonType.YES, ButtonType.NO);
        alert.setTitle("Eliminar plan");
        alert.setHeaderText("¿Eliminar el plan del " + plan.getDate().format(DATE_FORMAT) + "?");
        // Enter must not delete by accident: the default button is "No".
        ((Button) alert.getDialogPane().lookupButton(ButtonType.YES)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.NO)).setDefaultButton(true);
        if (alert.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            shiftPlanner.delete(plan.getDate());
        } catch (BusinessRuleException | PersistenceException e) {
            showError(e.getMessage());
        }
        loadDate();
    }

    /** Order code followed by the URGENTE and ATRASADO tags when they apply. */
    private HBox codeWithTags(Order order, boolean late, boolean bold) {
        Label code = new Label(bold ? order.getCode() : order.getCode() + "  " + order.getProduct().getName());
        if (bold) {
            code.getStyleClass().add("negrita");
        }
        HBox box = new HBox(6, code);
        box.setAlignment(Pos.CENTER_LEFT);
        if (order.isUrgent()) {
            box.getChildren().add(tag("URGENTE"));
        }
        if (late) {
            box.getChildren().add(tag("ATRASADO"));
        }
        return box;
    }

    private Label tag(String text) {
        Label tag = new Label(text);
        tag.getStyleClass().add("marca-urgente");
        return tag;
    }

    /** Second line of a pending order: batches, delivery date and, if urgent, dispatch time. */
    private String orderDetail(Order order) {
        String detail = order.getBatches() + (order.getBatches() == 1 ? " lote" : " lotes")
                + ", entrega " + order.getDeliveryDate().format(DAY_MONTH_FORMAT);
        if (order.isUrgent()) {
            detail += ", despacho " + order.getDispatchTime();
        }
        return detail;
    }

    private String allergenNames(Product product) {
        if (product.getAllergens().isEmpty()) {
            return "Sin alérgenos";
        }
        List<Allergen> allergens = new ArrayList<>(product.getAllergens());
        allergens.sort(Comparator.comparingInt(Allergen::getId));
        List<String> names = new ArrayList<>();
        for (Allergen a : allergens) {
            names.add(a.getName());
        }
        return String.join(", ", names);
    }

    /** For an urgent order, its dispatch time and whether it gets there; empty for the rest. */
    private String dispatchText(PlanItem item) {
        if (!item.getOrder().isUrgent()) {
            return "";
        }
        return item.getOrder().getDispatchTime() + (item.meetsDispatch() ? " alcanza" : " no alcanza");
    }

    /** Text cell shown in red when the rule holds for its row. */
    private Callback<TableColumn<PlanItem, String>, TableCell<PlanItem, String>> redWhen(Predicate<PlanItem> rule) {
        return column -> new TableCell<>() {
            @Override
            protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                getStyleClass().remove("texto-rojo");
                setText(empty ? null : text);
                if (!empty && rule.test(getTableView().getItems().get(getIndex()))) {
                    getStyleClass().add("texto-rojo");
                }
            }
        };
    }

    /** Shows or hides a node, and frees its space when hidden. */
    private void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
