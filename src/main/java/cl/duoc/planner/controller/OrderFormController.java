package cl.duoc.planner.controller;

import cl.duoc.planner.BusinessRuleException;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.dao.oracle.AllergenDAOOracle;
import cl.duoc.planner.dao.oracle.OrderDAOOracle;
import cl.duoc.planner.dao.oracle.ProductDAOOracle;
import cl.duoc.planner.model.Order;
import cl.duoc.planner.model.Product;
import cl.duoc.planner.service.CatalogService;
import cl.duoc.planner.service.OrderService;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * "Nuevo pedido" / "Editar pedido" window. It saves the order itself, so an error
 * (a repeated code, a bad time) keeps the window open with the data typed so far.
 * OrderController reads getSavedOrder() after the window closes.
 */
public class OrderFormController {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("H:mm");

    @FXML private TextField codeField;
    @FXML private ComboBox<Product> productCombo;
    @FXML private Spinner<Integer> batchesSpinner;
    @FXML private DatePicker deliveryDatePicker;
    @FXML private CheckBox urgentCheck;
    @FXML private TextField dispatchTimeField;
    @FXML private Label errorLabel;

    private final OrderService orderService = new OrderService(new OrderDAOOracle());
    private final CatalogService catalogService = new CatalogService(new ProductDAOOracle(), new AllergenDAOOracle());

    private Order editingOrder;
    private Order savedOrder;

    @FXML
    private void initialize() {
        // The dispatch time only applies to urgent orders.
        dispatchTimeField.disableProperty().bind(urgentCheck.selectedProperty().not());

        try {
            productCombo.getItems().setAll(catalogService.findActive());
        } catch (PersistenceException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    /** Fills the form with an existing order. The code is the key, so it can't be changed. */
    public void setOrder(Order order) {
        editingOrder = order;
        codeField.setText(order.getCode());
        codeField.setDisable(true);
        batchesSpinner.getValueFactory().setValue(order.getBatches());
        deliveryDatePicker.setValue(order.getDeliveryDate());
        urgentCheck.setSelected(order.isUrgent());
        if (order.getDispatchTime() != null) {
            dispatchTimeField.setText(order.getDispatchTime().toString());
        }

        // Only active products are listed; if the order's product was deactivated, the user picks another one.
        for (Product p : productCombo.getItems()) {
            if (p.getSku().equals(order.getProduct().getSku())) {
                productCombo.setValue(p);
            }
        }
    }

    /** The order saved in this window, or null if it was closed without saving. */
    public Order getSavedOrder() {
        return savedOrder;
    }

    @FXML
    private void save() {
        errorLabel.setText("");
        dispatchTimeField.getStyleClass().remove("campo-error");

        if (deliveryDatePicker.getValue() == null) {
            errorLabel.setText("Elige la fecha de entrega.");
            return;
        }

        try {
            Order order = new Order(codeField.getText().trim(), productCombo.getValue(), batchesSpinner.getValue(),
                    deliveryDatePicker.getValue(), urgentCheck.isSelected(), readDispatchTime());

            if (editingOrder == null) {
                orderService.add(order);
            } else {
                orderService.update(order);
            }

            savedOrder = order;
            close();
        } catch (BusinessRuleException | IllegalArgumentException | PersistenceException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    /**
     * Null when the order isn't urgent or the field is empty (the Order itself rejects urgent without time).
     * Marks the field in red when an urgent order has no valid time.
     */
    private LocalTime readDispatchTime() {
        String text = dispatchTimeField.getText().trim();
        if (!urgentCheck.isSelected()) {
            return null;
        }
        if (text.isEmpty()) {
            dispatchTimeField.getStyleClass().add("campo-error");
            return null;
        }

        try {
            return LocalTime.parse(text, TIME_FORMAT);
        } catch (DateTimeParseException e) {
            dispatchTimeField.getStyleClass().add("campo-error");
            throw new IllegalArgumentException("La hora de despacho no es válida: escríbela como HH:mm, por ejemplo 09:30.");
        }
    }

    @FXML
    private void close() {
        ((Stage) codeField.getScene().getWindow()).close();
    }
}
