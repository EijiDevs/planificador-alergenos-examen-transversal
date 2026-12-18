package cl.duoc.planner.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/**
 * Main window. When the user switches tabs, the tab that opens reloads its data,
 * so a change made in one tab (a new product, a confirmed plan) shows up in the others.
 */
public class MainController {
    @FXML private TabPane tabs;
    @FXML private Tab shiftTab;
    @FXML private Tab orderTab;
    @FXML private Tab catalogTab;

    // Injected by fx:include: the fx:id of each include plus "Controller".
    @FXML private ShiftController shiftViewController;
    @FXML private OrderController orderViewController;
    @FXML private CatalogController catalogViewController;

    @FXML
    private void initialize() {
        tabs.getSelectionModel().selectedItemProperty().addListener((obs, previous, selected) -> {
            if (selected == shiftTab) {
                shiftViewController.refresh();
            } else if (selected == orderTab) {
                orderViewController.refresh();
            } else if (selected == catalogTab) {
                catalogViewController.refresh();
            }
        });
    }
}
