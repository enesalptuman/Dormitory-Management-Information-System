package DormitorySystem;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class ReportFaultPage {

    public void show(Stage stage, String username) {
        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        Text title = new Text("Report Room Fault");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        Label lblDesc = new Label("Describe the problem:");
        TextArea txtDesc = new TextArea();
        txtDesc.setPromptText("Ex: The heater is not working...");
        txtDesc.setMaxWidth(300);
        txtDesc.setPrefHeight(100);

        Button btnSubmit = new Button("Send Report");
        Label lblStatus = new Label();

        Button btnBack = new Button("Back");
        btnBack.setOnAction(e -> {
            StudentDashboard dash = new StudentDashboard();
            dash.show(stage, username);
        });

        // --- BUTON İŞLEVİ ---
        btnSubmit.setOnAction(e -> {
            String desc = txtDesc.getText();
            if (!desc.isEmpty()) {
                boolean success = DatabaseConnection.createFaultRequest(username, desc);
                if (success) {
                    lblStatus.setText("Fault reported successfully!");
                    lblStatus.setStyle("-fx-text-fill: green;");
                    txtDesc.clear();
                } else {
                    lblStatus.setText("Error! (Check if you are assigned to a room)");
                    lblStatus.setStyle("-fx-text-fill: red;");
                }
            } else {
                lblStatus.setText("Please write a description!");
                lblStatus.setStyle("-fx-text-fill: red;");
            }
        });

        root.getChildren().addAll(title, lblDesc, txtDesc, btnSubmit, lblStatus, btnBack);
        stage.setScene(new Scene(root, 500, 450));
        stage.setTitle("Report Fault");
    }
}