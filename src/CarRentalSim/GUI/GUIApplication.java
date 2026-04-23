package CarRentalSim.GUI;

import CarRentalSim.Logger;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 * Main JavaFX Application for Car Rental Simulation – Glassmorphic Dashboard
 * Entry point for GUI mode.
 */
public class GUIApplication extends Application {

    private GUIController controller;

    @Override
    public void start(Stage primaryStage) {
        try {
            // Suppress console output when GUI is active
            Logger.quiet = true;

            controller = new GUIController();

            Scene scene = new Scene(controller.getRoot(), 1440, 900);
            scene.setFill(Color.web("#080C18"));

            primaryStage.setTitle("Rent-A-Ride  ·  Fleet Management Dashboard");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1100);
            primaryStage.setMinHeight(700);

            primaryStage.setOnCloseRequest(e -> {
                controller.shutdown();
                System.exit(0);
            });

            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
