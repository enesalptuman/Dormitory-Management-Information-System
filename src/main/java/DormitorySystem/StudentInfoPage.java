package DormitorySystem;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class StudentInfoPage {

    public void show(Stage stage, String username) {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Text title = new Text("My Information");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        // Veritabanından bilgileri çek
        Student s = DatabaseConnection.getStudentByUsername(username);

        GridPane grid = new GridPane();
        grid.setHgap(15); grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);
        grid.setStyle("-fx-background-color: #f4f4f4; -fx-padding: 20; -fx-background-radius: 10;");

        if (s != null) {
            // Bilgileri Listele
            addInfo(grid, "Full Name:", s.getName(), 0);
            addInfo(grid, "TC No:", s.getTcNo(), 1);
            addInfo(grid, "Phone:", s.getPhone(), 2);
            addInfo(grid, "Room Number:", String.valueOf(s.getRoomNumber()), 3);
            addInfo(grid, "Blood Type:", s.getBloodType() == null ? "-" : s.getBloodType(), 4);

            // İzin Hakkını Vurgulu Göster
            Label lblLeave = new Label("Remaining Leave Days:");
            lblLeave.setFont(Font.font("Arial", FontWeight.BOLD, 14));

            Label valLeave = new Label(s.getRemainingLeaveDays() + " Days");
            valLeave.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            valLeave.setStyle("-fx-text-fill: blue;");

            grid.add(lblLeave, 0, 5);
            grid.add(valLeave, 1, 5);

        } else {
            grid.add(new Label("Error: Student info not found!"), 0, 0);
        }

        Button btnBack = new Button("Back to Dashboard");
        btnBack.setOnAction(e -> {
            StudentDashboard dash = new StudentDashboard();
            dash.show(stage, username);
        });

        root.getChildren().addAll(title, grid, btnBack);
        stage.setScene(new Scene(root, 500, 500));
        stage.setTitle("My Profile");
    }

    // Kod tekrarını önlemek için yardımcı metod
    private void addInfo(GridPane grid, String label, String value, int row) {
        Label lbl = new Label(label);
        lbl.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        grid.add(lbl, 0, row);
        grid.add(new Label(value), 1, row);
    }
}