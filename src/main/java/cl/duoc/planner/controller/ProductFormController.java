package cl.duoc.planner.controller;

import cl.duoc.planner.BusinessRuleException;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.model.Allergen;
import cl.duoc.planner.model.Product;
import cl.duoc.planner.service.CatalogService;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Product form, for a new product or to edit one. The catalog tab opens it as a modal window
 * and, once it closes, reads the saved product with getSavedProduct().
 */
public class ProductFormController {
    @FXML private TextField skuField;
    @FXML private TextField nameField;
    @FXML private Spinner<Integer> minutesSpinner;
    @FXML private HBox allergensBox;
    @FXML private CheckBox activeCheck;
    @FXML private Label errorLabel;

    private CatalogService catalogService;
    private boolean editing;
    private Product savedProduct;

    // One check box per allergen read from the database, in the catalog's order.
    private final Map<Allergen, CheckBox> allergenChecks = new LinkedHashMap<>();

    /**
     * Fills the form. Called by the catalog tab right after loading the FXML.
     *
     * @param product the product to edit, or null for a new one
     */
    public void setUp(CatalogService catalogService, List<Allergen> allergens, Product product) {
        this.catalogService = catalogService;
        this.editing = product != null;

        for (Allergen allergen : allergens) {
            CheckBox check = new CheckBox(allergen.getName());
            check.setMinWidth(CheckBox.USE_PREF_SIZE);
            allergenChecks.put(allergen, check);
            allergensBox.getChildren().add(check);
        }

        if (editing) {
            skuField.setText(product.getSku());
            skuField.setDisable(true); // The SKU identifies the product and its orders: it is not changed.
            nameField.setText(product.getName());
            minutesSpinner.getValueFactory().setValue(product.getMinutesPerBatch());
            activeCheck.setSelected(product.isActive());
            for (Allergen allergen : product.getAllergens()) {
                CheckBox check = allergenChecks.get(allergen);
                if (check != null) {
                    check.setSelected(true);
                }
            }
        }
    }

    /** @return the product that was saved, or null if the window was closed without saving. */
    public Product getSavedProduct() {
        return savedProduct;
    }

    @FXML
    private void onSave() {
        Set<Allergen> selectedAllergens = new HashSet<>();
        for (Map.Entry<Allergen, CheckBox> entry : allergenChecks.entrySet()) {
            if (entry.getValue().isSelected()) {
                selectedAllergens.add(entry.getKey());
            }
        }

        try {
            Product product = new Product(
                    skuField.getText().trim(),
                    nameField.getText().trim(),
                    minutesSpinner.getValue(),
                    selectedAllergens,
                    activeCheck.isSelected());

            if (editing) {
                catalogService.update(product);
            } else {
                catalogService.add(product);
            }
            savedProduct = product;
            close();
        } catch (BusinessRuleException | IllegalArgumentException | PersistenceException e) {
            // The window stays open so the user can fix the data.
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        close();
    }

    private void close() {
        ((Stage) skuField.getScene().getWindow()).close();
    }
}
