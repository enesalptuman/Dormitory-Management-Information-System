package DormitorySystem;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Dormitory Management System - Login");

        // 1. DÜZEN
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        // 2. BAŞLIK
        Text sceneTitle = new Text("System Login");
        sceneTitle.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
        grid.add(sceneTitle, 0, 0, 2, 1);

        // 3. KULLANICI ADI
        Label userName = new Label("Username:");
        grid.add(userName, 0, 1);

        TextField userTextField = new TextField();
        grid.add(userTextField, 1, 1);

        // 4. ŞİFRE
        Label pw = new Label("Password:");
        grid.add(pw, 0, 2);

        PasswordField pwBox = new PasswordField();
        grid.add(pwBox, 1, 2);

        // 5. BUTON
        Button btn = new Button("Sign in");
        grid.add(btn, 1, 4);

        final Text actiontarget = new Text();
        grid.add(actiontarget, 1, 6);

        // 6. BUTON TIKLAMA OLAYI (GÜNCELLENMİŞ KISIM)
        btn.setOnAction(e -> {
            String username = userTextField.getText();
            String password = pwBox.getText();

            actiontarget.setText("Verifying...");

            // ESKİSİ: DatabaseConnection.checkLogin(...) -> HATALIYDI
            // YENİSİ: DatabaseConnection.validateLogin(...) -> DOĞRU
            String role = DatabaseConnection.validateLogin(username, password);

            if (role != null) {
                // Giriş Başarılı
                actiontarget.setFill(Color.GREEN);
                actiontarget.setText("Welcome, " + role + "!");
                System.out.println("Login Successful. User Role: " + role);

                // Main.java içindeki switch bloğu:
                switch (role) {
                    case "admin":
                        System.out.println(">> Redirecting to Admin Dashboard...");
                        AdminDashboard adminPage = new AdminDashboard();
                        adminPage.show(primaryStage);
                        break;

                    case "staff":
                        System.out.println(">> Redirecting to Staff Dashboard...");
                        StaffDashboard staffPage = new StaffDashboard();
                        // Staff sayfasına kimin girdiğini (username) de gönderiyoruz
                        staffPage.show(primaryStage, username);
                        break;

                    case "student":
                        System.out.println(">> Redirecting to Student Dashboard...");
                        StudentDashboard studentPage = new StudentDashboard();
                        // Öğrenci sayfasına kimin girdiğini (username) de gönderiyoruz
                        studentPage.show(primaryStage, username);
                        break;

                    default:
                        System.out.println("Unknown role: " + role);
                }

            } else {
                // Giriş Başarısız
                actiontarget.setFill(Color.FIREBRICK);
                actiontarget.setText("Invalid Username or Password!");
            }
        });

        Scene scene = new Scene(grid, 400, 350);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}