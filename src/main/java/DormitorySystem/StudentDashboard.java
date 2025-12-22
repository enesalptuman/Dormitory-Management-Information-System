package DormitorySystem;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class StudentDashboard {

    public void show(Stage primaryStage, String username) {
        primaryStage.setTitle("Dormitory System - Student Panel");

        // 1. BAŞLIK
        Label titleLabel = new Label("Student Dashboard (" + username + ")");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setPadding(new Insets(20));

        // 2. MENÜ BUTONLARI
        VBox menuBox = new VBox(15);
        menuBox.setAlignment(Pos.CENTER);
        menuBox.setPadding(new Insets(20));

        Button btnMenu = new Button("Cafeteria Menu"); // YENİ
        btnMenu.setMinWidth(250);
        btnMenu.setOnAction(e -> {
            CafeteriaMenuViewer viewer = new CafeteriaMenuViewer();
            viewer.show(primaryStage, username, "student");
        });

        Button btnViewInfo = new Button("My Information");
        // 1. Bilgilerim Butonu
        btnViewInfo.setOnAction(e -> {
            StudentInfoPage infoPage = new StudentInfoPage();
            infoPage.show(primaryStage, username);
        });

        Button btnRequestLeave = new Button("Request Leave (İzin Al)");
        // 2. İzin Al Butonu
        btnRequestLeave.setOnAction(e -> {
            RequestLeavePage leavePage = new RequestLeavePage();
            // Rol olarak "student" gönderiyoruz
            leavePage.show(primaryStage, username, "student");
        });

        Button btnReportFault = new Button("Report Fault (Arıza Bildir)");
        // 3. Arıza Bildirme Butonu
        btnReportFault.setOnAction(e -> {
            ReportFaultPage faultPage = new ReportFaultPage();
            faultPage.show(primaryStage, username);
        });

        Button btnLogout = new Button("Logout");

        // Genişlik ayarı
        btnViewInfo.setMinWidth(250);
        btnRequestLeave.setMinWidth(250);
        btnReportFault.setMinWidth(250);
        btnLogout.setMinWidth(250);

        btnLogout.setOnAction(e -> {
            Main mainApp = new Main();
            mainApp.start(primaryStage);
        });

        menuBox.getChildren().addAll(btnViewInfo, btnRequestLeave, btnMenu, btnReportFault, btnLogout);

        // 3. DÜZEN
        BorderPane root = new BorderPane();
        root.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);
        root.setCenter(menuBox);

        Scene scene = new Scene(root, 600, 500);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}