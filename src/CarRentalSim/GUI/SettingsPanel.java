package CarRentalSim.GUI;

import CarRentalSim.Simulator;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * SettingsPanel – Configuration for the simulation.
 */
public class SettingsPanel {

    private final VBox root;
    private final GUIController controller;
    
    private ComboBox<String> seasonBox;
    private ComboBox<String> pricingBox;

    public SettingsPanel(GUIController controller) {
        this.controller = controller;
        root = new VBox(20);
        build();
    }

    private void build() {
        Label title = new Label("⚙️ Simulation Settings");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label warning = new Label("Note: Settings take effect when you Start a new simulation.");
        warning.setStyle("-fx-font-size: 12px; -fx-text-fill: #F6AD55;");

        // Season
        Label seasonLabel = new Label("Seasonal Demand:");
        seasonLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: rgba(255,255,255,0.8);");
        seasonBox = new ComboBox<>();
        seasonBox.getItems().addAll("SUMMER (High Demand)", "WINTER (Low Demand)", "REGULAR (Normal Demand)");
        seasonBox.setValue("REGULAR (Normal Demand)");
        seasonBox.setStyle("-fx-font-size: 14px;");

        // Pricing
        Label pricingLabel = new Label("Pricing Strategy:");
        pricingLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: rgba(255,255,255,0.8);");
        pricingBox = new ComboBox<>();
        pricingBox.getItems().addAll("Flat Pricing (Standard)", "Discount Pricing (10% off)");
        pricingBox.setValue("Flat Pricing (Standard)");
        pricingBox.setStyle("-fx-font-size: 14px;");

        VBox form = new VBox(15, seasonLabel, seasonBox, pricingLabel, pricingBox);
        form.setPadding(new Insets(20));
        form.setStyle(
            "-fx-background-color: rgba(255,255,255,0.05);" +
            "-fx-border-color: rgba(255,255,255,0.1);" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;"
        );

        root.getChildren().addAll(title, warning, form);
    }

    public void applyToSimulator(Simulator simulator) {
        // Placeholders for expanded functionality later.
        System.out.println("Settings applied to simulator (Mock).");
    }

    public VBox getPanel() { return root; }
}
