package DormitorySystem;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.time.LocalDate;

public class RequestLeavePage {

    // EKLENEN PARAMETRE: String role (student veya staff)
    public void show(Stage stage, String username, String role) {
        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        Text title = new Text(role.equals("staff") ? "Staff Leave Request" : "Student Leave Request");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        Label lblStart = new Label("Start Date:");
        DatePicker dateStart = new DatePicker();

        Label lblEnd = new Label("End Date:");
        DatePicker dateEnd = new DatePicker();

        grid.add(lblStart, 0, 0); grid.add(dateStart, 1, 0);
        grid.add(lblEnd, 0, 1);   grid.add(dateEnd, 1, 1);

        Button btnSubmit = new Button("Submit Request");
        Label lblStatus = new Label();

        Button btnBack = new Button("Back to Dashboard");

        // --- AKILLI GERİ DÖNÜŞ MANTIĞI ---
        btnBack.setOnAction(e -> {
            if (role.equals("staff")) {
                // Eğer giren Personel ise Personel paneline dön
                StaffDashboard dash = new StaffDashboard();
                dash.show(stage, username);
            } else {
                // Değilse (Öğrenciyse) Öğrenci paneline dön
                StudentDashboard dash = new StudentDashboard();
                dash.show(stage, username);
            }
        });

        root.getChildren().addAll(title, grid, btnSubmit, lblStatus, btnBack);

        btnSubmit.setOnAction(e -> {
            LocalDate start = dateStart.getValue();
            LocalDate end = dateEnd.getValue();

            if (start != null && end != null) {
                String result = DatabaseConnection.requestLeave(username, start, end);
                lblStatus.setText(result);

                if (result.startsWith("Success")) {
                    lblStatus.setStyle("-fx-text-fill: green;");
                } else {
                    lblStatus.setStyle("-fx-text-fill: red;");
                }
            } else {
                lblStatus.setText("Please select both dates!");
                lblStatus.setStyle("-fx-text-fill: red;");
            }
        });

        stage.setScene(new Scene(root, 500, 400));
        stage.setTitle("Leave Request");
    }
}