package DormitorySystem;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class CafeteriaMenuViewer {

    public void show(Stage stage, String username, String role) {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Text title = new Text("Weekly Cafeteria Menu");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        TableView<CafeteriaMenu> table = new TableView<>();

        // Sütunlar
        TableColumn<CafeteriaMenu, String> colDay = new TableColumn<>("Day");
        colDay.setCellValueFactory(new PropertyValueFactory<>("day"));
        colDay.setMinWidth(100);
        colDay.setMaxWidth(120);

        TableColumn<CafeteriaMenu, String> colItems = new TableColumn<>("Menu Content");
        colItems.setCellValueFactory(new PropertyValueFactory<>("menuItems"));

        table.getColumns().addAll(colDay, colItems);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Verileri Çek
        table.setItems(FXCollections.observableArrayList(DatabaseConnection.getAllMenus()));

        Button btnBack = new Button("Back to Dashboard");
        btnBack.setOnAction(e -> {
            if (role.equals("staff")) {
                StaffDashboard dash = new StaffDashboard();
                dash.show(stage, username);
            } else {
                StudentDashboard dash = new StudentDashboard();
                dash.show(stage, username);
            }
        });

        root.getChildren().addAll(title, table, btnBack);
        stage.setScene(new Scene(root, 700, 500));
        stage.setTitle("Cafeteria Menu");
    }
}