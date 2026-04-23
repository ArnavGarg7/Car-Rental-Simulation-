package CarRentalSim.GUI;

import CarRentalSim.Simulator;
import CarRentalSim.Store.RentalRecord;
import CarRentalSim.Store.Store;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Main GUI Controller – Refactored for a multiple-page Navbar layout.
 */
public class GUIController {

    private BorderPane root;
    private StackPane contentArea;

    // ── Pages ─────────────────────────────────────────────────────────────────
    private VBox dashboardPage;
    private SimulationPanel simulationPanel;
    private ControlPanel controlPanel;

    private VBox analyticsPage;
    private StatisticsPanel statisticsPanel;

    private VBox recordsPage;
    private RecordsPanel recordsPanel;

    private VBox settingsPage;
    private SettingsPanel settingsPanel;

    // ── Simulation state ──────────────────────────────────────────────────────
    private Simulator simulator;
    private Thread simulationThread;
    private volatile boolean running;
    private volatile boolean paused;
    private final Object pauseLock = new Object();

    // ── Metrics tracking ──────────────────────────────────────────────────────
    private int lastCompletedCount = 0;
    private int lastActiveCount = 0;
    private double prevTotalRevenue = 0.0;
    private int businessCount = 0;
    private int casualCount = 0;
    private int regularCount = 0;

    public GUIController() {
        initComponents();
        layoutComponents();
    }

    private void initComponents() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #080C18;");
        contentArea = new StackPane();

        // Initialize panels
        simulationPanel = new SimulationPanel(this::showCarDetails);
        controlPanel = new ControlPanel(this);
        statisticsPanel = new StatisticsPanel();
        recordsPanel = new RecordsPanel();
        settingsPanel = new SettingsPanel(this);

        // Build pages
        dashboardPage = new VBox(14);
        dashboardPage.getChildren().addAll(simulationPanel.getPanel(), controlPanel.getPanel());
        VBox.setVgrow(simulationPanel.getPanel(), Priority.ALWAYS);

        analyticsPage = new VBox(14);
        analyticsPage.getChildren().add(statisticsPanel.getPanel());
        VBox.setVgrow(statisticsPanel.getPanel(), Priority.ALWAYS);
        analyticsPage.setPadding(new Insets(16));

        recordsPage = new VBox(14);
        recordsPage.getChildren().add(recordsPanel.getPanel());
        VBox.setVgrow(recordsPanel.getPanel(), Priority.ALWAYS);
        recordsPage.setPadding(new Insets(16));

        settingsPage = new VBox(14);
        settingsPage.getChildren().add(settingsPanel.getPanel());
        VBox.setVgrow(settingsPanel.getPanel(), Priority.ALWAYS);
        settingsPage.setPadding(new Insets(16));

        // Start on dashboard
        contentArea.getChildren().setAll(dashboardPage);
    }

    private void layoutComponents() {
        VBox sidebar = buildSidebar();
        
        root.setLeft(sidebar);
        root.setCenter(contentArea);
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(20, 16, 20, 16));
        sidebar.setPrefWidth(240);
        sidebar.setStyle(
            "-fx-background-color: rgba(255,255,255,0.02);" +
            "-fx-border-color: transparent rgba(255,255,255,0.05) transparent transparent;" +
            "-fx-border-width: 1;"
        );

        Label logo = new Label("🚗 Rent-A-Ride");
        logo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        VBox.setMargin(logo, new Insets(0, 0, 30, 0));

        Button btnDash = navButton("🚘  Dashboard", true);
        Button btnAnal = navButton("📊  Analytics", false);
        Button btnRecs = navButton("🗃️  Records", false);
        Button btnSets = navButton("⚙️  Settings", false);

        btnDash.setOnAction(e -> { switchPage(dashboardPage); setActiveNav(btnDash, btnAnal, btnRecs, btnSets); });
        btnAnal.setOnAction(e -> { switchPage(analyticsPage); setActiveNav(btnAnal, btnDash, btnRecs, btnSets); });
        btnRecs.setOnAction(e -> { switchPage(recordsPage); setActiveNav(btnRecs, btnDash, btnAnal, btnSets); });
        btnSets.setOnAction(e -> { switchPage(settingsPage); setActiveNav(btnSets, btnDash, btnAnal, btnRecs); });

        // Status indicator
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Label statusPill = new Label("● READY");
        statusPill.setId("statusPill");
        statusPill.setStyle(
            "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #A0AEC0;" +
            "-fx-background-color: rgba(255,255,255,0.07); -fx-background-radius: 20;" +
            "-fx-padding: 6 14 6 14;"
        );

        sidebar.getChildren().addAll(logo, btnDash, btnAnal, btnRecs, btnSets, spacer, statusPill);
        return sidebar;
    }

    private void switchPage(VBox page) {
        contentArea.getChildren().setAll(page);
    }

    private Button navButton(String text, boolean active) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(12, 16, 12, 16));
        setButtonActive(btn, active);
        
        btn.setOnMouseEntered(e -> {
            if (btn.getUserData() != null && !(boolean)btn.getUserData()) {
                btn.setStyle("-fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 10; -fx-cursor: hand; -fx-alignment: center-left;");
            }
        });
        btn.setOnMouseExited(e -> {
            boolean isActive = btn.getUserData() != null && (boolean)btn.getUserData();
            setButtonActive(btn, isActive);
        });

        return btn;
    }

    private void setActiveNav(Button target, Button... others) {
        setButtonActive(target, true);
        for(Button b : others) setButtonActive(b, false);
    }

    private void setButtonActive(Button btn, boolean active) {
        btn.setUserData(active);
        if (active) {
            btn.setStyle("-fx-background-color: rgba(79,195,247,0.15); -fx-text-fill: #4FC3F7; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 10; -fx-alignment: center-left;");
        } else {
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: rgba(255,255,255,0.7); -fx-font-size: 14px; -fx-background-radius: 10; -fx-cursor: hand; -fx-alignment: center-left;");
        }
    }

    // =========================================================================
    // ── Simulation lifecycle ──────────────────────────────────────────────────

    public void startSimulation() {
        if (running && paused) {
            synchronized (pauseLock) {
                paused = false;
                pauseLock.notifyAll();
            }
            updateStatusPill("● RUNNING", "#68D391", "rgba(72,187,120,0.15)");
            return;
        }
        if (running) return;

        running = true;
        paused = false;
        lastCompletedCount = 0;
        lastActiveCount = 0;
        prevTotalRevenue = 0.0;
        businessCount = 0;
        casualCount = 0;
        regularCount = 0;

        simulationThread = new Thread(() -> {
            try {
                simulator = new Simulator();
                // Apply settings before starting
                settingsPanel.applyToSimulator(simulator);
                simulator.setup();

                final Store store = simulator.getStore();

                Platform.runLater(() -> {
                    simulationPanel.reset();
                    statisticsPanel.reset();
                    recordsPanel.clearRecords();
                    simulationPanel.addLogEntry("Simulation started", LogLevel.INFO);
                    updateStatusPill("● RUNNING", "#68D391", "rgba(72,187,120,0.15)");
                });

                for (int day = 1; day <= 35 && running; day++) {
                    synchronized (pauseLock) {
                        while (paused && running) pauseLock.wait();
                    }
                    if (!running) break;

                    setCurrentDay(day);
                    final int currentDay = day;

                    store.open();
                    store.close();

                    final double totalRevenue = store.getRevenue();
                    final double dailyRevenue = computeDailyRevenue(store, totalRevenue);

                    final ArrayList<RentalRecord> allRentals = new ArrayList<>(store.getAllRentals());
                    int completed = 0, active = 0;
                    ArrayList<String> availablePlates = new ArrayList<>();

                    businessCount = 0; casualCount = 0; regularCount = 0;

                    for (RentalRecord r : allRentals) {
                        if (r.isActive()) active++; else completed++;
                        String type = r.getCustomer().getClass().getSimpleName();
                        if (type.equals("BusinessCustomer")) businessCount++;
                        else if (type.equals("CasualCustomer")) casualCount++;
                        else if (type.equals("RegularCustomer")) regularCount++;
                    }
                    for (var car : store.getCarsAvailable()) availablePlates.add(car.getLicensePlate());

                    final int fCompleted = completed, fActive = active, fBusiness = businessCount, fCasual = casualCount, fRegular = regularCount;
                    final ArrayList<String> fPlates = availablePlates;

                    Platform.runLater(() -> {
                        simulationPanel.updateDay(currentDay);
                        simulationPanel.updateCarGrid(fPlates);
                        recordsPanel.setRecords(allRentals, currentDay);

                        if (fCompleted > lastCompletedCount) {
                            simulationPanel.addLogEntry("Day " + currentDay + " · " + (fCompleted - lastCompletedCount) + " returned", LogLevel.SUCCESS);
                            lastCompletedCount = fCompleted;
                        }
                        if (fActive > lastActiveCount) {
                            simulationPanel.addLogEntry("Day " + currentDay + " · " + (fActive - lastActiveCount) + " rented", LogLevel.ACCENT);
                            lastActiveCount = fActive;
                        } else if (fActive < lastActiveCount) lastActiveCount = fActive;

                        statisticsPanel.updateStats(currentDay, totalRevenue, dailyRevenue, fPlates.size(), fActive, fCompleted, fBusiness, fCasual, fRegular);
                    });

                    Thread.sleep(controlPanel.getSimulationSpeed());
                }

                if (running) {
                    final double finalRevenue = simulator.getStore().getRevenue();
                    final int finalRentals = simulator.getStore().getAllRentals().size();
                    Platform.runLater(() -> {
                        controlPanel.onSimulationComplete();
                        simulationPanel.addLogEntry("Simulation complete! Total revenue $" + String.format("%.0f", finalRevenue), LogLevel.INFO);
                        updateStatusPill("✓ COMPLETE", "#68D391", "rgba(72,187,120,0.15)");
                        statisticsPanel.showFinalSummary(finalRevenue, finalRentals, businessCount, casualCount, regularCount);
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                running = false;
                paused = false;
            }
        });

        simulationThread.setDaemon(true);
        simulationThread.start();
    }

    public void pauseSimulation() {
        if (!running) return;
        paused = true;
        updateStatusPill("⏸ PAUSED", "#F6C90E", "rgba(246,201,14,0.12)");
    }

    public void stopSimulation() {
        running = false;
        synchronized (pauseLock) {
            paused = false;
            pauseLock.notifyAll();
        }
        if (simulationThread != null) simulationThread.interrupt();
        Platform.runLater(() -> {
            simulationPanel.reset();
            statisticsPanel.reset();
            recordsPanel.clearRecords();
            updateStatusPill("● READY", "#A0AEC0", "rgba(255,255,255,0.07)");
        });
    }

    public void shutdown() { stopSimulation(); }

    public void showCarDetails(String plate) {
        if (simulator == null || simulator.getStore() == null) return;
        Store store = simulator.getStore();
        StringBuilder sb = new StringBuilder();
        for (var record : store.getAllRentals()) {
            for (var car : record.getCars()) {
                if (car.getLicensePlate().equals(plate)) {
                    sb.append("Status: ").append(record.isActive() ? "ACTIVE" : "RETURNED").append("\n");
                    sb.append("Customer: ").append(record.getCustomer().getClass().getSimpleName()).append("\n");
                    sb.append("Duration: ").append(record.getDuration()).append(" nights\n");
                    if (record.isActive()) sb.append("Days Left: ").append(record.getDaysLeft()).append("\n");
                    sb.append("Car: ").append(car.getDescription()).append("\n");
                    sb.append("Cost: $").append(String.format("%.2f", record.getCost()));
                    simulationPanel.showCarPopup(plate, sb.toString());
                    return;
                }
            }
        }
        for (var car : store.getCarsAvailable()) {
            if (car.getLicensePlate().equals(plate)) {
                simulationPanel.showCarPopup(plate, "Status: AVAILABLE\nCar: " + car.getDescription());
                return;
            }
        }
        simulationPanel.showCarPopup(plate, "Car not found.");
    }

    private double computeDailyRevenue(Store store, double currentTotal) {
        double daily = currentTotal - prevTotalRevenue;
        prevTotalRevenue = currentTotal;
        return Math.max(daily, 0);
    }

    private void setCurrentDay(int day) {
        try {
            Field f = Simulator.class.getDeclaredField("currentDay");
            f.setAccessible(true); f.setInt(null, day);
        } catch (Exception ignored) { }
    }

    private void updateStatusPill(String text, String dotColor, String bg) {
        if (root == null) return;
        javafx.scene.Node pill = root.lookup("#statusPill");
        if (pill instanceof Label lbl) {
            lbl.setText(text);
            lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + dotColor + "; -fx-background-color: " + bg + "; -fx-background-radius: 20; -fx-padding: 6 14 6 14;");
        }
    }

    public Parent getRoot() { return root; }
    public boolean isRunning() { return running; }
    public boolean isPaused() { return paused; }
}
