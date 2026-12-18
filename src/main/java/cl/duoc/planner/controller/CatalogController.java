package cl.duoc.planner.controller;

import cl.duoc.planner.BusinessRuleException;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.dao.oracle.AllergenDAOOracle;
import cl.duoc.planner.dao.oracle.ProductDAOOracle;
import cl.duoc.planner.model.Allergen;
import cl.duoc.planner.model.Product;
import cl.duoc.planner.service.CatalogService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Catalog tab: products and their allergens. */
public class CatalogController {
    @FXML private TextField searchField;
    @FXML private CheckBox showInactiveCheck;
    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, Integer> minutesColumn;
    @FXML private TableColumn<Product, String> allergensColumn;
    @FXML private TableColumn<Product, String> stateColumn;
    @FXML private Button editButton;
    @FXML private Button deactivateButton;
    @FXML private Button deleteButton;

    private final CatalogService catalogService = new CatalogService(new ProductDAOOracle(), new AllergenDAOOracle());

    // The table shows products -> filteredProducts (search) -> sortedProducts (column headers).
    private final ObservableList<Product> products = FXCollections.observableArrayList();
    private final FilteredList<Product> filteredProducts = new FilteredList<>(products);
    private List<Allergen> allergens = new ArrayList<>();

    @FXML
    private void initialize() {
        // The column keeps the number, so it sorts as a number; the cell only adds " min".
        minutesColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer minutes, boolean empty) {
                super.updateItem(minutes, empty);
                setText(empty || minutes == null ? null : minutes + " min");
            }
        });
        allergensColumn.setCellValueFactory(data -> new SimpleStringProperty(allergensText(data.getValue())));
        stateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().isActive() ? "Activo" : "Desactivado"));
        // "Desactivado" in gray, as in the prototype.
        stateColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String state, boolean empty) {
                super.updateItem(state, empty);
                setText(empty ? null : state);
                getStyleClass().remove("apagado");
                if (!empty && "Desactivado".equals(state)) {
                    getStyleClass().add("apagado");
                }
            }
        });

        SortedList<Product> sortedProducts = new SortedList<>(filteredProducts);
        sortedProducts.comparatorProperty().bind(productTable.comparatorProperty());
        productTable.setItems(sortedProducts);

        // Live filter: no search button, the table updates while the user types or ticks the box.
        searchField.textProperty().addListener((obs, oldText, newText) -> applyFilter());
        showInactiveCheck.selectedProperty().addListener((obs, oldValue, newValue) -> applyFilter());

        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldProduct, selected) -> {
            editButton.setDisable(selected == null);
            deactivateButton.setDisable(selected == null || !selected.isActive());
            deleteButton.setDisable(selected == null);
        });
    }

    /** Reloads the tab's data from the database. Called when the tab is opened. */
    public void refresh() {
        try {
            allergens = catalogService.findAllergens();
            products.setAll(catalogService.findAll());
        } catch (PersistenceException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onNewProduct() {
        openForm(null);
    }

    @FXML
    private void onEditProduct() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            openForm(selected);
        }
    }

    /** The case says a product with orders is never deleted, only deactivated. It can be reactivated from "Editar". */
    @FXML
    private void onDeactivateProduct() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            catalogService.deactivate(selected);
        } catch (PersistenceException e) {
            showError(e.getMessage());
        }
        refresh();
        selectProduct(selected.getSku());
    }

    /** Deletes the product if it has no orders; CatalogService rejects it otherwise. */
    @FXML
    private void onDeleteProduct() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Se borra del catálogo junto con sus alérgenos. Un producto con pedidos no se elimina, solo se desactiva.",
                ButtonType.YES, ButtonType.NO);
        alert.setTitle("Eliminar producto");
        alert.setHeaderText("¿Eliminar el producto " + selected.getSku() + " (" + selected.getName() + ")?");
        // Enter must not delete by accident: the default button is "No".
        ((Button) alert.getDialogPane().lookupButton(ButtonType.YES)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.NO)).setDefaultButton(true);
        if (alert.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            catalogService.delete(selected);
        } catch (BusinessRuleException | PersistenceException e) {
            showError(e.getMessage());
        }
        refresh();
    }

    /** Opens the product form as a modal window; product is null for a new one. */
    private void openForm(Product product) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/planner/view/product-form.fxml"));
            Parent root = loader.load();
            ProductFormController form = loader.getController();
            form.setUp(catalogService, allergens, product);

            Stage stage = new Stage();
            stage.setTitle(product == null ? "Nuevo producto" : "Editar producto");
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(productTable.getScene().getWindow());
            stage.setResizable(false);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            // The form returns the saved product, or null if the user cancelled.
            Product saved = form.getSavedProduct();
            if (saved != null) {
                refresh();
                selectProduct(saved.getSku());
            }
        } catch (IOException e) {
            showError("No se pudo abrir el formulario del producto.");
        }
    }

    private void applyFilter() {
        String text = searchField.getText().trim().toLowerCase();
        boolean showInactive = showInactiveCheck.isSelected();

        filteredProducts.setPredicate(product ->
                (showInactive || product.isActive())
                        && (product.getSku().toLowerCase().contains(text)
                        || product.getName().toLowerCase().contains(text)));
    }

    private void selectProduct(String sku) {
        for (Product product : productTable.getItems()) {
            if (product.getSku().equals(sku)) {
                productTable.getSelectionModel().select(product);
                productTable.scrollTo(product);
                return;
            }
        }
    }

    /** Allergen names in the catalog's order (by id), or "Sin alérgenos". */
    private String allergensText(Product product) {
        List<String> names = new ArrayList<>();
        for (Allergen allergen : allergens) {
            if (product.getAllergens().contains(allergen)) {
                names.add(allergen.getName());
            }
        }
        return names.isEmpty() ? "Sin alérgenos" : String.join(", ", names);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
