package cl.duoc.planner.controller;

import cl.duoc.planner.BusinessRuleException;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.dao.oracle.OrderDAOOracle;
import cl.duoc.planner.model.Order;
import cl.duoc.planner.service.OrderService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Orders tab: the tray of orders. */
public class OrderController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private DatePicker deliveryFilter;
    @FXML private Label counterLabel;

    @FXML private TableView<Order> orderTable;
    @FXML private TableColumn<Order, String> codeColumn;
    @FXML private TableColumn<Order, String> deliveryColumn;
    @FXML private TableColumn<Order, String> urgentColumn;
    @FXML private TableColumn<Order, String> dispatchColumn;
    @FXML private TableColumn<Order, String> statusColumn;

    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private final OrderService orderService = new OrderService(new OrderDAOOracle());

    private final ObservableList<Order> orders = FXCollections.observableArrayList();
    private final FilteredList<Order> filteredOrders = new FilteredList<>(orders);

    @FXML
    private void initialize() {
        // Code, product and batches are shown as they are (PropertyValueFactory in the FXML);
        // these columns need formatting.
        deliveryColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDeliveryDate().format(DATE_FORMAT)));
        urgentColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().isUrgent() ? "Sí" : ""));
        dispatchColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getDispatchTime() == null ? "" : cell.getValue().getDispatchTime().toString()));
        statusColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus().getLabel()));
        codeColumn.setCellFactory(column -> new CodeCell());

        // The table shows the filtered list; SortedList keeps the column headers sortable.
        SortedList<Order> sortedOrders = new SortedList<>(filteredOrders);
        sortedOrders.comparatorProperty().bind(orderTable.comparatorProperty());
        orderTable.setItems(sortedOrders);

        // Live filter: any change in the three filters recalculates the table, no button needed.
        searchField.textProperty().addListener((obs, oldValue, newValue) -> applyFilter());
        statusFilter.valueProperty().addListener((obs, oldValue, newValue) -> applyFilter());
        deliveryFilter.valueProperty().addListener((obs, oldValue, newValue) -> applyFilter());
        applyFilter();

        // A planned order can't be edited or deleted, so its buttons stay disabled.
        orderTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            boolean locked = selected == null || !selected.isEditable();
            editButton.setDisable(locked);
            deleteButton.setDisable(locked);
        });
    }

    /** Reloads the tab's data from the database. Called when the tab is opened. */
    public void refresh() {
        try {
            orders.setAll(orderService.findAll());
        } catch (PersistenceException e) {
            showError(e.getMessage());
        }
        updateCounter();
    }

    private void applyFilter() {
        String text = searchField.getText().trim().toLowerCase();
        String status = statusFilter.getValue();
        LocalDate delivery = deliveryFilter.getValue();

        filteredOrders.setPredicate(order -> {
            boolean matchesText = order.getCode().toLowerCase().contains(text)
                    || order.getProduct().getName().toLowerCase().contains(text);
            boolean matchesStatus = status == null || status.equals("Todos") || status.equals(order.getStatus().getLabel());
            boolean matchesDelivery = delivery == null || delivery.equals(order.getDeliveryDate());
            return matchesText && matchesStatus && matchesDelivery;
        });
        updateCounter();
    }

    private void updateCounter() {
        counterLabel.setText(filteredOrders.size() + " de " + orders.size() + " pedidos");
    }

    @FXML
    private void openNewOrder() {
        openForm(null);
    }

    @FXML
    private void openEditOrder() {
        Order selected = orderTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            openForm(selected);
        }
    }

    /** Opens the order form as a modal window. With an order it edits it; with null it creates a new one. */
    private void openForm(Order order) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/planner/view/order-form.fxml"));
            Scene scene = new Scene(loader.load());
            OrderFormController form = loader.getController();
            if (order != null) {
                form.setOrder(order);
            }

            Stage stage = new Stage();
            stage.setTitle(order == null ? "Nuevo pedido" : "Editar pedido " + order.getCode());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(orderTable.getScene().getWindow());
            stage.setResizable(false);
            stage.setScene(scene);
            stage.showAndWait();

            // The form returns the saved order; null means it was cancelled.
            Order saved = form.getSavedOrder();
            if (saved != null) {
                refresh();
                selectOrder(saved.getCode());
            }
        } catch (IOException e) {
            showError("No se pudo abrir el formulario del pedido.");
        }
    }

    @FXML
    private void deleteOrder() {
        Order selected = orderTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el pedido " + selected.getCode() + " (" + selected.getProduct().getName() + ")?",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Eliminar pedido");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            orderService.delete(selected);
        } catch (BusinessRuleException | PersistenceException e) {
            showError(e.getMessage());
        }
        refresh();
    }

    private void selectOrder(String code) {
        for (Order o : orderTable.getItems()) {
            if (o.getCode().equals(code)) {
                orderTable.getSelectionModel().select(o);
                orderTable.scrollTo(o);
            }
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText("No se pudo completar la acción");
        alert.showAndWait();
    }

    /** Order code followed by an ATRASADO tag when a pending order's delivery date has passed. */
    private static class CodeCell extends TableCell<Order, String> {
        @Override
        protected void updateItem(String code, boolean empty) {
            super.updateItem(code, empty);
            if (empty || code == null) {
                setGraphic(null);
                return;
            }

            Order order = getTableView().getItems().get(getIndex());
            HBox box = new HBox(6, new Label(code));
            if (order.isLate(LocalDate.now())) {
                Label tag = new Label("ATRASADO");
                tag.getStyleClass().add("marca-urgente");
                box.getChildren().add(tag);
            }
            setGraphic(box);
        }
    }
}
