package cl.duoc.planner.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/**
 * Modal window that shows the plan's warnings (overtime, late urgent order) and asks the planner
 * to save it anyway. ShiftController reads the answer with isAccepted() after the window closes.
 */
public class PlanWarningController {
    @FXML private VBox warningsBox;
    @FXML private Label questionLabel;
    @FXML private Button acceptButton;
    @FXML private Button backButton;

    private boolean accepted;

    public void setWarnings(List<String> warnings, boolean exceeded) {
        for (String warning : warnings) {
            Label label = new Label(warning + ".");
            label.setWrapText(true);
            warningsBox.getChildren().add(label);
        }
        questionLabel.setText(exceeded ? "¿Desea guardarlo con horas extras?" : "¿Desea guardarlo igual?");
        acceptButton.setText(exceeded ? "Guardar con horas extras" : "Guardar igual");
    }

    public boolean isAccepted() {
        return accepted;
    }

    @FXML
    private void accept() {
        accepted = true;
        close();
    }

    @FXML
    private void close() {
        ((Stage) backButton.getScene().getWindow()).close();
    }
}
