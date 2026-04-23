package CarRentalSim.GUI;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Popup;
import javafx.util.Duration;

import java.util.*;
import java.util.function.Consumer;

/**
 * SimulationPanel – Glassmorphic fleet grid + colour-coded activity log.
 *
 * Plate ←→ Car type mapping (mirrors CarStorage.populate()):
 *   pos % 5 == 1 → Economy   (🚙)
 *   pos % 5 == 2 → Minivan   (🚐)
 *   pos % 5 == 3 → Standard  (🚗)
 *   pos % 5 == 4 → SUV       (🛻)
 *   pos % 5 == 0 → Luxury    (🏎)
 */
public class SimulationPanel {

    // ── Palette ────────────────────────────────────────────────────────────────
    private static final String GLASS_BG     = "-fx-background-color: rgba(255,255,255,0.05); " +
                                               "-fx-background-radius: 16; " +
                                               "-fx-border-color: rgba(255,255,255,0.10); " +
                                               "-fx-border-radius: 16;";
    private static final String AVAIL_CARD   = "-fx-background-color: rgba(72,187,120,0.15); " +
                                               "-fx-background-radius: 12; " +
                                               "-fx-border-color: rgba(72,187,120,0.35); " +
                                               "-fx-border-radius: 12; -fx-cursor: hand;";
    private static final String RENTED_CARD  = "-fx-background-color: rgba(239,83,80,0.12); " +
                                               "-fx-background-radius: 12; " +
                                               "-fx-border-color: rgba(239,83,80,0.30); " +
                                               "-fx-border-radius: 12; -fx-cursor: hand;";

    // ── Types derived from plate index ─────────────────────────────────────────
    private static final String[] EMOJIS     = { "🚙", "🚐", "🚗", "🛻", "🏎" };
    private static final String[] TYPES      = { "Economy", "Minivan", "Standard", "SUV", "Luxury" };
    private static final String[] TYPE_COLOR = { "#4FC3F7", "#CE93D8", "#81C784", "#FFB74D", "#F48FB1" };

    // ── State ──────────────────────────────────────────────────────────────────
    private final VBox root;
    private final GridPane fleetGrid;
    private final VBox     logBox;
    private       Label    dayLabel;
    private       ProgressBar dayProgress;

    private final Map<String, VBox>  carCards  = new LinkedHashMap<>();
    private final Map<String, Label> statusLabels = new LinkedHashMap<>();

    private final Consumer<String> clickCallback;

    // ── Car popup ─────────────────────────────────────────────────────────────
    private Popup carPopup;

    public SimulationPanel(Consumer<String> clickCallback) {
        this.clickCallback = clickCallback;
        root      = new VBox(14);
        fleetGrid = new GridPane();
        logBox    = new VBox(6);
        build();
    }

    // =========================================================================
    private void build() {
        root.setPadding(new Insets(0));

        // ── Section: day progress header ───────────────────────────────────
        VBox daySection = buildDaySection();

        // ── Section: car fleet grid ────────────────────────────────────────
        VBox fleetSection = buildFleetSection();

        // ── Section: activity log ──────────────────────────────────────────
        VBox logSection = buildLogSection();
        VBox.setVgrow(logSection, Priority.ALWAYS);

        root.getChildren().addAll(daySection, fleetSection, logSection);
        VBox.setVgrow(root, Priority.ALWAYS);
    }

    // ── Day progress section ──────────────────────────────────────────────────
    private VBox buildDaySection() {
        dayLabel = new Label("Day  0 / 35");
        dayLabel.setStyle(
            "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;");

        dayProgress = new ProgressBar(0);
        dayProgress.setMaxWidth(Double.MAX_VALUE);
        dayProgress.setPrefHeight(8);
        dayProgress.setStyle(
            "-fx-accent: #4FC3F7; -fx-background-color: rgba(255,255,255,0.08); " +
            "-fx-background-radius: 4; -fx-border-radius: 4;");

        Label subtitle = new Label("Simulation Progress");
        subtitle.setStyle("-fx-font-size: 11px; -fx-text-fill: rgba(255,255,255,0.4);");

        VBox box = new VBox(8, dayLabel, dayProgress, subtitle);
        box.setPadding(new Insets(18, 20, 16, 20));
        box.setStyle(GLASS_BG);
        return box;
    }

    // ── Fleet grid section ─────────────────────────────────────────────────────
    private VBox buildFleetSection() {
        Label title = new Label("🚘  Car Fleet — 24 Vehicles");
        title.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: rgba(255,255,255,0.8);");

        // Legend
        HBox legend = new HBox(16,
            legendChip("Available", "#68D391"),
            legendChip("Rented",    "#FC8181"));
        legend.setAlignment(Pos.CENTER_LEFT);

        fleetGrid.setHgap(9);
        fleetGrid.setVgap(9);

        // 24 cars, 6 columns
        for (int i = 0; i < 24; i++) {
            String plate = String.valueOf(1001 + i);
            int typeIdx  = i % 5;          // Economy/Minivan/Standard/SUV/Luxury cycle
            VBox card    = buildCarCard(plate, typeIdx);
            fleetGrid.add(card, i % 6, i / 6);
            carCards.put(plate, card);
        }

        VBox box = new VBox(12, title, legend, fleetGrid);
        box.setPadding(new Insets(18, 20, 16, 20));
        box.setStyle(GLASS_BG);
        return box;
    }

    private VBox buildCarCard(String plate, int typeIdx) {
        String emoji = EMOJIS[typeIdx];
        String type  = TYPES[typeIdx];
        String color = TYPE_COLOR[typeIdx];

        Label emojiLbl = new Label(emoji);
        emojiLbl.setStyle("-fx-font-size: 18px;");

        Label typeLbl = new Label(type);
        typeLbl.setStyle("-fx-font-size: 9px; -fx-text-fill: " + color + "; -fx-font-weight: bold;");

        Label plateLbl = new Label(plate);
        plateLbl.setStyle("-fx-font-size: 10px; -fx-text-fill: rgba(255,255,255,0.55);");

        Circle dot = new Circle(4, Color.web("#68D391"));

        Label status = new Label("FREE");
        status.setStyle("-fx-font-size: 8px; -fx-text-fill: #68D391; -fx-font-weight: bold;");
        statusLabels.put(plate, status);

        HBox dotRow = new HBox(4, dot, status);
        dotRow.setAlignment(Pos.CENTER);

        VBox card = new VBox(2, emojiLbl, typeLbl, plateLbl, dotRow);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(8, 6, 8, 6));
        card.setPrefWidth(86);
        card.setStyle(AVAIL_CARD);

        card.setOnMouseClicked(e -> { if (clickCallback != null) clickCallback.accept(plate); });
        card.setOnMouseEntered(e -> card.setStyle(card.getStyle() +
            "-fx-effect: dropshadow(gaussian, rgba(79,195,247,0.4), 12, 0, 0, 0);"));
        card.setOnMouseExited(e -> {
            // re-apply base style without effect
            boolean avail = status.getText().equals("FREE");
            card.setStyle(avail ? AVAIL_CARD : RENTED_CARD);
        });

        return card;
    }

    private HBox legendChip(String label, String color) {
        Circle dot = new Circle(5, Color.web(color));
        Label  lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 11px; -fx-text-fill: rgba(255,255,255,0.55);");
        HBox chip = new HBox(6, dot, lbl);
        chip.setAlignment(Pos.CENTER_LEFT);
        return chip;
    }

    // ── Activity log section ──────────────────────────────────────────────────
    private VBox buildLogSection() {
        Label title = new Label("📋  Activity Log");
        title.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: rgba(255,255,255,0.8);");

        logBox.setPadding(new Insets(4));

        ScrollPane scroll = new ScrollPane(logBox);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(180);
        scroll.setStyle(
            "-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox box = new VBox(10, title, scroll);
        box.setPadding(new Insets(16, 20, 16, 20));
        box.setStyle(GLASS_BG);
        VBox.setVgrow(box, Priority.ALWAYS);
        return box;
    }

    // =========================================================================
    // ── Public update API ──────────────────────────────────────────────────────

    public void updateDay(int day) {
        dayLabel.setText(String.format("Day  %d / 35", day));
        dayProgress.setProgress(day / 35.0);
    }

    public void updateCarGrid(List<String> availablePlates) {
        for (Map.Entry<String, VBox> entry : carCards.entrySet()) {
            String plate  = entry.getKey();
            VBox   card   = entry.getValue();
            Label  status = statusLabels.get(plate);
            boolean avail = availablePlates.contains(plate);

            if (avail) {
                card.setStyle(AVAIL_CARD);
                status.setText("FREE");
                status.setStyle("-fx-font-size: 8px; -fx-text-fill: #68D391; -fx-font-weight: bold;");
            } else {
                card.setStyle(RENTED_CARD);
                status.setText("OUT");
                status.setStyle("-fx-font-size: 8px; -fx-text-fill: #FC8181; -fx-font-weight: bold;");
            }
        }
    }

    public void addLogEntry(String message, LogLevel level) {
        String color = switch (level) {
            case INFO    -> "#4FC3F7";
            case SUCCESS -> "#68D391";
            case ACCENT  -> "#B794F4";
            case WARN    -> "#F6AD55";
            case LOG     -> "rgba(255,255,255,0.35)";
        };
        String prefix = switch (level) {
            case INFO    -> "ℹ";
            case SUCCESS -> "✓";
            case ACCENT  -> "→";
            case WARN    -> "⚠";
            case LOG     -> "·";
        };

        Label entry = new Label(prefix + "  " + message);
        entry.setStyle(
            "-fx-font-size: 11px; -fx-text-fill: " + color + ";" +
            "-fx-padding: 3 8 3 8;" +
            "-fx-background-color: rgba(255,255,255,0.03);" +
            "-fx-background-radius: 6;");
        entry.setWrapText(true);
        entry.setMaxWidth(Double.MAX_VALUE);

        // Fade-in animation
        FadeTransition ft = new FadeTransition(Duration.millis(300), entry);
        ft.setFromValue(0);
        ft.setToValue(1);

        logBox.getChildren().add(0, entry);
        ft.play();

        // Keep log trimmed
        if (logBox.getChildren().size() > 120)
            logBox.getChildren().remove(120, logBox.getChildren().size());
    }

    public void showCarPopup(String plate, String details) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Car Details — Plate #" + plate);
        alert.setHeaderText(null);
        alert.setContentText(details);
        // Style the dialog if possible
        alert.getDialogPane().setStyle(
            "-fx-background-color: #131929; -fx-border-color: rgba(79,195,247,0.4); " +
            "-fx-border-radius: 12; -fx-background-radius: 12;");
        alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: white;");
        alert.showAndWait();
    }

    public void reset() {
        dayLabel.setText("Day  0 / 35");
        dayProgress.setProgress(0);
        logBox.getChildren().clear();
        for (Map.Entry<String, VBox> e : carCards.entrySet()) {
            e.getValue().setStyle(AVAIL_CARD);
            statusLabels.get(e.getKey()).setText("FREE");
            statusLabels.get(e.getKey()).setStyle("-fx-font-size: 8px; -fx-text-fill: #68D391; -fx-font-weight: bold;");
        }
        addLogEntry("Ready — press Start to begin the simulation", LogLevel.INFO);
    }

    public VBox getPanel() { return root; }
}
