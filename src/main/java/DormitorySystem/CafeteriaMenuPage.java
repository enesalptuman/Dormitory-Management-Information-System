package DormitorySystem;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class CafeteriaMenuPage {

    private TableView<CafeteriaMenu> table = new TableView<>();
    private ObservableList<CafeteriaMenu> menuData = FXCollections.observableArrayList();

    // Gün Seçimi İçin ComboBox
    ComboBox<String> cmbDays = new ComboBox<>();
    TextArea txtMenuItems = new TextArea(); // Uzun metin için TextArea
    Label lblStatus = new Label();

    public void show(Stage stage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // --- SOL: FORM ---
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(10));
        grid.setStyle("-fx-border-color: #ccc; -fx-border-width: 1px; -fx-padding: 10;");

        Text title = new Text("Edit Weekly Menu");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        grid.add(title, 0, 0, 2, 1);

        // Günler Listesi
        cmbDays.getItems().addAll("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");
        cmbDays.setPromptText("Select Day");

        grid.add(new Label("Day:"), 0, 1);
        grid.add(cmbDays, 1, 1);

        grid.add(new Label("Menu Items:"), 0, 2);
        txtMenuItems.setPrefRowCount(5); // Yüksekliğini ayarla
        txtMenuItems.setPromptText("Soup, Main Dish, Salad...");
        grid.add(txtMenuItems, 1, 2);

        Button btnSave = new Button("Save / Update Menu");
        grid.add(btnSave, 1, 3);
        grid.add(lblStatus, 1, 4);

        // --- SAĞ: LİSTE ---
        VBox rightBox = new VBox(10);

        TableColumn<CafeteriaMenu, String> colDay = new TableColumn<>("Day");
        colDay.setCellValueFactory(new PropertyValueFactory<>("day"));

        TableColumn<CafeteriaMenu, String> colItems = new TableColumn<>("Menu Content");
        colItems.setCellValueFactory(new PropertyValueFactory<>("menuItems"));

        table.getColumns().addAll(colDay, colItems);
        table.setItems(menuData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button btnDelete = new Button("Delete Selected Day");
        Button btnBack = new Button("Back to Dashboard");

        rightBox.getChildren().addAll(new Text("Current Menu List"), table, btnDelete, btnBack);

        // --- BUTON OLAYLARI ---

        btnSave.setOnAction(e -> {
            String day = cmbDays.getValue();
            String items = txtMenuItems.getText();

            if (day != null && !items.isEmpty()) {
                boolean success = DatabaseConnection.saveMenu(day, items);
                if (success) {
                    lblStatus.setText("Menu Saved!");
                    lblStatus.setStyle("-fx-text-fill: green;");
                    loadData();
                    txtMenuItems.clear();
                } else {
                    lblStatus.setText("Error!");
                }
            } else {
                lblStatus.setText("Select day and enter items!");
                lblStatus.setStyle("-fx-text-fill: red;");
            }
        });

        btnDelete.setOnAction(e -> {
            CafeteriaMenu selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                DatabaseConnection.deleteMenu(selected.getDay());
                loadData();
            }
        });

        btnBack.setOnAction(e -> {
            AdminDashboard adminDash = new AdminDashboard();
            adminDash.show(stage);
        });

        loadData();

        root.setLeft(grid);
        root.setCenter(rightBox);
        stage.setScene(new Scene(root, 800, 500));
        stage.setTitle("Cafeteria Menu Management");
    }

    private void loadData() {
        menuData.clear();
        menuData.addAll(DatabaseConnection.getAllMenus());
    }
}