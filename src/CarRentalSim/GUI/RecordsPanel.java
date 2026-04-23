package CarRentalSim.GUI;

import CarRentalSim.Store.RentalRecord;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;

import java.util.List;

/**
 * RecordsPanel – Displays rental database interactively.
 */
public class RecordsPanel {

    private final VBox root;
    private final TableView<RentalRecord> table;
    private final ObservableList<RentalRecord> data;

    public RecordsPanel() {
        root = new VBox(14);
        data = FXCollections.observableArrayList();
        table = new TableView<>(data);
        build();
    }

    private void build() {
        Label title = new Label("🗃️ Rental Database Records");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        // Styling the table for glassmorphism
        table.setStyle(
            "-fx-background-color: rgba(255,255,255,0.05);" +
            "-fx-border-color: rgba(255,255,255,0.1);" +
            "-fx-border-radius: 10;" +
            "-fx-control-inner-background: transparent;" +
            "-fx-table-cell-border-color: transparent;" +
            "-fx-table-header-border-color: transparent;" +
            "-fx-padding: 5;"
        );

        TableColumn<RentalRecord, String> idCol = new TableColumn<>("Customer Type");
        idCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCustomer().getClass().getSimpleName()));
        idCol.setPrefWidth(150);

        TableColumn<RentalRecord, String> carsCol = new TableColumn<>("Cars Rented");
        carsCol.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getCars().size())));
        carsCol.setPrefWidth(100);

        TableColumn<RentalRecord, String> durCol = new TableColumn<>("Duration");
        durCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDuration() + " nights"));
        durCol.setPrefWidth(100);

        TableColumn<RentalRecord, String> costCol = new TableColumn<>("Cost ($)");
        costCol.setCellValueFactory(cell -> new SimpleStringProperty(String.format("%.2f", cell.getValue().getCost())));
        costCol.setPrefWidth(100);

        TableColumn<RentalRecord, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().isActive() ? "ACTIVE" : "RETURNED"));
        statusCol.setPrefWidth(100);

        table.getColumns().addAll(idCol, carsCol, durCol, costCol, statusCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        root.getChildren().addAll(title, table);
    }

    public void setRecords(List<RentalRecord> records, int day) {
        data.setAll(records);
    }

    public void clearRecords() {
        data.clear();
    }

    public VBox getPanel() { return root; }
}
