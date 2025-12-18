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

public class AdminDashboard {

    public void show(Stage primaryStage) {
        primaryStage.setTitle("Dormitory System - Admin Panel");

        // 1. ÜST KISIM (Header)
        Label titleLabel = new Label("Admin Dashboard");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setPadding(new Insets(20));

        // 2. ORTA KISIM (Menü Butonları)
        VBox menuBox = new VBox(15); // Butonlar arası 15px boşluk
        menuBox.setAlignment(Pos.CENTER);
        menuBox.setPadding(new Insets(20));

        Button btnAddStudent = new Button("Manage Students (Add/Edit/Delete)");
        // Öğrenci Yönetim Sayfasını Aç
        btnAddStudent.setOnAction(e -> {
            StudentManagementPage studentPage = new StudentManagementPage();
            studentPage.show(primaryStage);
        });

        Button btnAddStaff = new Button("Manage Staff (Add/Edit/Delete)");
        // AdminDashboard.java içinde:
        btnAddStaff.setOnAction(e -> {
            StaffManagementPage staffPage = new StaffManagementPage();
            staffPage.show(primaryStage);
        });

        Button btnCafeteria = new Button("Update Cafeteria Menu");
        // AdminDashboard.java içinde:
        btnCafeteria.setOnAction(e -> {
            CafeteriaMenuPage menuPage = new CafeteriaMenuPage();
            menuPage.show(primaryStage);
        });


        Button btnLogout = new Button("Logout");

        // Buton genişlikleri
        btnAddStudent.setMinWidth(250);
        btnAddStaff.setMinWidth(250);
        btnCafeteria.setMinWidth(250);
        btnLogout.setMinWidth(250);

        // Logout'a basınca ne olsun? (Şimdilik sadece kapatsın veya Login'e dönsün)
        btnLogout.setOnAction(e -> {
            // Basitçe yeniden Login ekranını başlatıyoruz
            Main mainApp = new Main();
            mainApp.start(primaryStage);
        });

        menuBox.getChildren().addAll(btnAddStudent, btnAddStaff, btnCafeteria, btnLogout);

        // 3. ANA DÜZEN
        BorderPane root = new BorderPane();
        root.setTop(titleLabel); // Üste başlığı koy
        BorderPane.setAlignment(titleLabel, Pos.CENTER);
        root.setCenter(menuBox); // Ortaya menüyü koy

        // Sahneyi Göster
        Scene scene = new Scene(root, 600, 500);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}