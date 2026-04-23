package CarRentalSim.GUI;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * StatisticsPanel – KPI cards, revenue line chart, customer type distribution.
 * Full glassmorphic dark-theme design.
 */
public class StatisticsPanel {

    // ── Palette ────────────────────────────────────────────────────────────────
    private static final String GLASS_BG =
        "-fx-background-color: rgba(255,255,255,0.05); " +
        "-fx-background-radius: 16; " +
        "-fx-border-color: rgba(255,255,255,0.10); " +
        "-fx-border-radius: 16;";

    // ── KPI labels ─────────────────────────────────────────────────────────────
    private Label totalRevenueVal;
    private Label dailyRevenueVal;
    private Label availableCarsVal;
    private Label activeRentalsVal;
    private Label completedRentalsVal;

    // ── Chart ──────────────────────────────────────────────────────────────────
    private LineChart<Number, Number>  revenueChart;
    private XYChart.Series<Number, Number> cumulSeries;
    private XYChart.Series<Number, Number> dailySeries;

    // ── Customer bars ──────────────────────────────────────────────────────────
    private Label businessVal, casualVal, regularVal;
    private StackPane businessBar, casualBar, regularBar;

    // ── Root ───────────────────────────────────────────────────────────────────
    private final VBox root;

    public StatisticsPanel() {
        root = new VBox(14);
        root.setPadding(new Insets(0));
        build();
    }

    // =========================================================================
    private void build() {
        root.getChildren().addAll(
            buildKpiRow(),
            buildDailyRevenueCard(),
            buildChartSection(),
            buildCustomerSection()
        );
    }

    // ── KPI row (4 cards) ─────────────────────────────────────────────────────
    private HBox buildKpiRow() {
        totalRevenueVal    = kpiValue("$0");
        availableCarsVal   = kpiValue("24");
        activeRentalsVal   = kpiValue("0");
        completedRentalsVal= kpiValue("0");

        VBox card1 = kpiCard("💰", "Total Revenue",    totalRevenueVal,    "#4FC3F7");
        VBox card2 = kpiCard("🚘", "Available",        availableCarsVal,   "#68D391");
        VBox card3 = kpiCard("🔑", "Active Rentals",   activeRentalsVal,   "#F6AD55");
        VBox card4 = kpiCard("✅", "Completed",        completedRentalsVal,"#B794F4");

        HBox row = new HBox(10, card1, card2, card3, card4);
        HBox.setHgrow(card1, Priority.ALWAYS);
        HBox.setHgrow(card2, Priority.ALWAYS);
        HBox.setHgrow(card3, Priority.ALWAYS);
        HBox.setHgrow(card4, Priority.ALWAYS);
        return row;
    }

    private VBox kpiCard(String emoji, String title, Label valueLabel, String accentColor) {
        Label emojiLbl = new Label(emoji);
        emojiLbl.setStyle("-fx-font-size: 20px;");

        Label titleLbl = new Label(title);
        titleLbl.setStyle(
            "-fx-font-size: 10px; -fx-text-fill: rgba(255,255,255,0.45); -fx-font-weight: bold;");

        // Coloured accent bar at top
        Rectangle bar = new Rectangle();
        bar.setHeight(3);
        bar.setFill(Color.web(accentColor));
        bar.setArcWidth(3);
        bar.setArcHeight(3);
        bar.widthProperty().bind(
            // bind to card width – approximate
            valueLabel.widthProperty().add(40)
        );

        VBox card = new VBox(6, emojiLbl, valueLabel, titleLbl);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(14, 14, 14, 14));
        card.setStyle(
            "-fx-background-color: rgba(255,255,255,0.05); " +
            "-fx-background-radius: 14; " +
            "-fx-border-color: " + accentColor + "44; " +
            "-fx-border-radius: 14;");
        card.setEffect(new javafx.scene.effect.DropShadow(
            12, 0, 4, Color.web(accentColor + "33")));
        return card;
    }

    private Label kpiValue(String text) {
        Label lbl = new Label(text);
        lbl.setStyle(
            "-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        return lbl;
    }

    // ── Daily revenue card ────────────────────────────────────────────────────
    private VBox buildDailyRevenueCard() {
        dailyRevenueVal = new Label("$0  today");
        dailyRevenueVal.setStyle(
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #68D391;");

        Label title = new Label("📈  Today's Revenue");
        title.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: rgba(255,255,255,0.8);");

        VBox card = new VBox(6, title, dailyRevenueVal);
        card.setPadding(new Insets(14, 18, 14, 18));
        card.setStyle(GLASS_BG);
        return card;
    }

    // ── Revenue line chart ─────────────────────────────────────────────────────
    private VBox buildChartSection() {
        Label title = new Label("📊  Revenue Over Time");
        title.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: rgba(255,255,255,0.8);");

        NumberAxis xAxis = new NumberAxis(0, 35, 5);
        xAxis.setLabel("Day");
        xAxis.setStyle("-fx-tick-label-fill: rgba(255,255,255,0.45);");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Revenue ($)");
        yAxis.setAutoRanging(true);
        yAxis.setStyle("-fx-tick-label-fill: rgba(255,255,255,0.45);");

        revenueChart = new LineChart<>(xAxis, yAxis);
        revenueChart.setTitle(null);
        revenueChart.setAnimated(false);
        revenueChart.setCreateSymbols(false);
        revenueChart.setPrefHeight(200);
        revenueChart.setLegendVisible(true);
        revenueChart.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-plot-background-color: rgba(255,255,255,0.02);");

        // Apply dark chart CSS inline
        revenueChart.lookup(".chart-plot-background").setStyle(
            "-fx-background-color: rgba(255,255,255,0.02);");

        cumulSeries = new XYChart.Series<>();
        cumulSeries.setName("Cumulative");
        dailySeries = new XYChart.Series<>();
        dailySeries.setName("Daily");

        revenueChart.getData().addAll(cumulSeries, dailySeries);

        // Style series colours after data is added
        revenueChart.applyCss();
        revenueChart.layout();
        styleChartSeries();

        VBox section = new VBox(10, title, revenueChart);
        section.setPadding(new Insets(14, 18, 14, 18));
        section.setStyle(GLASS_BG);
        return section;
    }

    private void styleChartSeries() {
        // We use .setStyle on the Path nodes for the lines
        javafx.application.Platform.runLater(() -> {
            try {
                revenueChart.lookupAll(".chart-series-line").forEach(node -> {
                    String name = ((javafx.scene.chart.XYChart.Series<?,?>) node.getUserData()) != null
                        ? ""
                        : "";
                    // Colour by index – cumulative = cyan, daily = green
                });
                // Colour by series name
                for (var series : revenueChart.getData()) {
                    javafx.scene.Node line = series.getNode();
                    if (line != null) {
                        String color = series.getName().equals("Cumulative") ? "#4FC3F7" : "#68D391";
                        line.setStyle("-fx-stroke: " + color + "; -fx-stroke-width: 2.5;");
                    }
                }
            } catch (Exception ignored) {}
        });
    }

    // ── Customer distribution section ─────────────────────────────────────────
    private VBox buildCustomerSection() {
        Label title = new Label("👥  Customer Distribution");
        title.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: rgba(255,255,255,0.8);");

        businessVal = distValue("0");
        casualVal   = distValue("0");
        regularVal  = distValue("0");

        businessBar = distBar();
        casualBar   = distBar();
        regularBar  = distBar();

        VBox biz  = distRow("💼  Business",  "#F6AD55", businessVal, businessBar);
        VBox cas  = distRow("🧳  Casual",    "#4FC3F7", casualVal,   casualBar);
        VBox reg  = distRow("📋  Regular",   "#B794F4", regularVal,  regularBar);

        VBox section = new VBox(10, title, biz, cas, reg);
        section.setPadding(new Insets(14, 18, 14, 18));
        section.setStyle(GLASS_BG);
        return section;
    }

    private VBox distRow(String label, String color, Label valueLabel, StackPane bar) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 11px; -fx-text-fill: " + color + "; -fx-font-weight: bold;");
        lbl.setPrefWidth(110);

        HBox top = new HBox(10, lbl, valueLabel);
        top.setAlignment(Pos.CENTER_LEFT);

        // Bar track
        Rectangle track = new Rectangle(1, 8);
        track.setFill(Color.web("rgba(255,255,255,0.08)"));
        track.setArcWidth(4);
        track.setArcHeight(4);
        track.widthProperty().bind(bar.widthProperty());

        // Bar fill (inner)
        Rectangle fill = new Rectangle(0, 8);
        fill.setFill(Color.web(color));
        fill.setArcWidth(4);
        fill.setArcHeight(4);
        fill.setUserData(color);   // store for updates
        bar.getChildren().setAll(track, fill);
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);

        VBox row = new VBox(4, top, bar);
        return row;
    }

    private StackPane distBar() {
        StackPane pane = new StackPane();
        pane.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(pane, Priority.ALWAYS);
        return pane;
    }

    private Label distValue(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 13px; -fx-text-fill: white; -fx-font-weight: bold;");
        return lbl;
    }

    // =========================================================================
    // ── Public update API ──────────────────────────────────────────────────────

    public void updateStats(int day, double totalRevenue, double dailyRevenue,
                            int carsAvailable, int activeRentals, int completedRentals,
                            int business, int casual, int regular) {

        // KPI cards
        totalRevenueVal.setText(String.format("$%,.0f", totalRevenue));
        dailyRevenueVal.setText(String.format("$%,.0f  today", dailyRevenue));
        availableCarsVal.setText(String.valueOf(carsAvailable));
        activeRentalsVal.setText(String.valueOf(activeRentals));
        completedRentalsVal.setText(String.valueOf(completedRentals));

        // Chart data
        cumulSeries.getData().add(new XYChart.Data<>(day, totalRevenue));
        dailySeries.getData().add(new XYChart.Data<>(day, dailyRevenue));
        styleChartSeries();

        // Customer bars
        int total = Math.max(1, business + casual + regular);
        businessVal.setText(String.valueOf(business));
        casualVal.setText(String.valueOf(casual));
        regularVal.setText(String.valueOf(regular));
        updateBar(businessBar, business, total);
        updateBar(casualBar,   casual,   total);
        updateBar(regularBar,  regular,  total);
    }

    private void updateBar(StackPane bar, int count, int total) {
        if (bar.getChildren().size() < 2) return;
        Rectangle fill = (Rectangle) bar.getChildren().get(1);
        // Bind width proportionally – use runLater to let layout happen
        javafx.application.Platform.runLater(() -> {
            double maxW = bar.getWidth();
            if (maxW <= 0) maxW = 200;
            double w = (count / (double) total) * maxW;
            fill.setWidth(Math.max(4, w));
        });
    }

    public void showFinalSummary(double totalRevenue, int totalRentals,
                                 int business, int casual, int regular) {
        completedRentalsVal.setText(String.valueOf(totalRentals));
        totalRevenueVal.setText(String.format("$%,.0f", totalRevenue));
        // Final state of bars already updated via last updateStats call
    }

    public void reset() {
        totalRevenueVal.setText("$0");
        dailyRevenueVal.setText("$0  today");
        availableCarsVal.setText("24");
        activeRentalsVal.setText("0");
        completedRentalsVal.setText("0");
        businessVal.setText("0");
        casualVal.setText("0");
        regularVal.setText("0");
        cumulSeries.getData().clear();
        dailySeries.getData().clear();

        // Reset bars to 0 width
        resetBar(businessBar);
        resetBar(casualBar);
        resetBar(regularBar);
    }

    private void resetBar(StackPane bar) {
        if (bar.getChildren().size() >= 2) {
            ((Rectangle) bar.getChildren().get(1)).setWidth(0);
        }
    }

    public VBox getPanel() { return root; }
}
