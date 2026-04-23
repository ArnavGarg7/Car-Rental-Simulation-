package CarRentalSim.GUI;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/**
 * ControlPanel – Glassmorphic bottom bar with Start / Pause / Stop,
 * simulation speed slider, and a live status indicator.
 */
public class ControlPanel {

    private static final String GLASS_BG =
        "-fx-background-color: rgba(255,255,255,0.05); " +
        "-fx-background-radius: 16; " +
        "-fx-border-color: rgba(255,255,255,0.10); " +
        "-fx-border-radius: 16;";

    // ── Widgets ────────────────────────────────────────────────────────────────
    private final HBox   root;
    private Button       startBtn;
    private Button       pauseBtn;
    private Button       stopBtn;
    private Slider       speedSlider;
    private Label        speedLabel;
    private Circle       liveDot;
    private Label        liveLabel;

    private final GUIController controller;

    public ControlPanel(GUIController controller) {
        this.controller = controller;
        root = new HBox(20);
        build();
    }

    // =========================================================================
    private void build() {
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(16, 24, 16, 24));
        root.setStyle(GLASS_BG);

        // ── Buttons ────────────────────────────────────────────────────────
        startBtn = styledButton("▶  Start",  "#68D391", "#276749");
        pauseBtn = styledButton("⏸  Pause",  "#F6AD55", "#744210");
        stopBtn  = styledButton("⏹  Stop",   "#FC8181", "#742A2A");

        pauseBtn.setDisable(true);
        stopBtn.setDisable(true);

        startBtn.setOnAction(e -> onStart());
        pauseBtn.setOnAction(e -> onPause());
        stopBtn.setOnAction(e -> onStop());

        // ── Divider ────────────────────────────────────────────────────────
        Label div = new Label("|");
        div.setStyle("-fx-text-fill: rgba(255,255,255,0.15); -fx-font-size: 22px;");

        // ── Speed control ──────────────────────────────────────────────────
        Label speedTitle = new Label("⚡  Speed");
        speedTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: rgba(255,255,255,0.5); -fx-font-weight: bold;");

        speedSlider = new Slider(50, 2000, 400);
        speedSlider.setPrefWidth(180);
        speedSlider.setShowTickMarks(false);
        speedSlider.setStyle(
            "-fx-control-inner-background: rgba(255,255,255,0.08);" +
            "-fx-accent: #4FC3F7;");

        speedLabel = new Label("0.4s/day");
        speedLabel.setPrefWidth(66);
        speedLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #4FC3F7; -fx-font-weight: bold;");

        speedSlider.valueProperty().addListener((obs, o, n) -> {
            speedLabel.setText(String.format("%.1fs/day", n.doubleValue() / 1000.0));
        });

        VBox speedBox = new VBox(6, speedTitle, new HBox(10, speedSlider, speedLabel));
        ((HBox) speedBox.getChildren().get(1)).setAlignment(Pos.CENTER_LEFT);
        speedBox.setAlignment(Pos.CENTER_LEFT);

        // ── Live dot ───────────────────────────────────────────────────────
        Label div2 = new Label("|");
        div2.setStyle("-fx-text-fill: rgba(255,255,255,0.15); -fx-font-size: 22px;");

        liveDot = new Circle(6, Color.web("#A0AEC0"));
        liveLabel = new Label("IDLE");
        liveLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #A0AEC0; -fx-font-weight: bold;");
        HBox liveBox = new HBox(8, liveDot, liveLabel);
        liveBox.setAlignment(Pos.CENTER);

        // ── Spacers ────────────────────────────────────────────────────────
        Region spacerL = new Region();
        Region spacerR = new Region();
        HBox.setHgrow(spacerL, Priority.ALWAYS);
        HBox.setHgrow(spacerR, Priority.ALWAYS);

        // ── Assemble ───────────────────────────────────────────────────────
        root.getChildren().addAll(
            spacerL,
            startBtn, pauseBtn, stopBtn,
            div,
            speedBox,
            div2,
            liveBox,
            spacerR
        );
    }

    // ── Button factory ─────────────────────────────────────────────────────────
    private Button styledButton(String text, String fg, String bgDark) {
        Button btn = new Button(text);
        String base =
            "-fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + fg + ";" +
            "-fx-background-color: rgba(255,255,255,0.06);" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: " + fg + "55;" +
            "-fx-border-radius: 10;" +
            "-fx-padding: 10 24 10 24;" +
            "-fx-cursor: hand;";
        String hovered =
            "-fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + fg + ";" +
            "-fx-background-color: " + fg + "22;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: " + fg + "99;" +
            "-fx-border-radius: 10;" +
            "-fx-padding: 10 24 10 24;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, " + fg + "55, 14, 0, 0, 0);";

        btn.setStyle(base);
        btn.setOnMouseEntered(e -> { if (!btn.isDisabled()) btn.setStyle(hovered); });
        btn.setOnMouseExited(e -> { if (!btn.isDisabled()) btn.setStyle(base); });

        // Store base style for restore after enable/disable
        btn.setUserData(new String[]{base, hovered});
        return btn;
    }

    // ── Event handlers ─────────────────────────────────────────────────────────
    private void onStart() {
        if (controller.isRunning() && controller.isPaused()) {
            // Resume
            controller.startSimulation();
            startBtn.setText("▶  Start");
            startBtn.setDisable(true);
            pauseBtn.setDisable(false);
            setLive("RUNNING", "#68D391");
        } else {
            controller.startSimulation();
            startBtn.setDisable(true);
            pauseBtn.setDisable(false);
            stopBtn.setDisable(false);
            setLive("RUNNING", "#68D391");
        }
    }

    private void onPause() {
        controller.pauseSimulation();
        startBtn.setText("▶  Resume");
        startBtn.setDisable(false);
        pauseBtn.setDisable(true);
        setLive("PAUSED", "#F6AD55");
    }

    private void onStop() {
        controller.stopSimulation();
        startBtn.setText("▶  Start");
        startBtn.setDisable(false);
        pauseBtn.setDisable(true);
        stopBtn.setDisable(true);
        setLive("IDLE", "#A0AEC0");
    }

    public void onSimulationComplete() {
        startBtn.setText("▶  Start");
        startBtn.setDisable(false);
        pauseBtn.setDisable(true);
        stopBtn.setDisable(true);
        setLive("DONE", "#B794F4");
    }

    // ── Helpers ────────────────────────────────────────────────────────────────
    private void setLive(String text, String hex) {
        liveDot.setFill(Color.web(hex));
        liveLabel.setText(text);
        liveLabel.setStyle(
            "-fx-font-size: 11px; -fx-text-fill: " + hex + "; -fx-font-weight: bold;");

        // Pulse animation on the dot
        FadeTransition pulse = new FadeTransition(Duration.millis(500), liveDot);
        pulse.setFromValue(1.0);
        pulse.setToValue(0.3);
        pulse.setCycleCount(4);
        pulse.setAutoReverse(true);
        pulse.play();
    }

    public long getSimulationSpeed() {
        return (long) speedSlider.getValue();
    }

    public HBox getPanel() { return root; }
}
