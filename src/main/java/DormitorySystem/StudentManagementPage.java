package DormitorySystem;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class StudentManagementPage {

    private TableView<Student> table = new TableView<>();
    private ObservableList<Student> studentData = FXCollections.observableArrayList();

    TextField txtUsername = new TextField();
    TextField txtPassword = new TextField();
    TextField txtFullName = new TextField();
    TextField txtTcNo = new TextField();
    TextField txtPhone = new TextField();
    TextField txtRoom = new TextField();

    // YENİLİK 1: Kan Grubu ComboBox
    ComboBox<String> cmbBlood = new ComboBox<>();

    Label lblStatus = new Label();

    public void show(Stage stage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // --- SOL: FORM ---
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(10));

        Text title = new Text("Student Management");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        grid.add(title, 0, 0, 2, 1);

        grid.add(new Label("Username:"), 0, 1); grid.add(txtUsername, 1, 1);
        grid.add(new Label("Password:"), 0, 2); grid.add(txtPassword, 1, 2);
        grid.add(new Label("Name:"), 0, 3);     grid.add(txtFullName, 1, 3);
        grid.add(new Label("TC No:"), 0, 4);    grid.add(txtTcNo, 1, 4);
        grid.add(new Label("Phone:"), 0, 5);    grid.add(txtPhone, 1, 5);
        grid.add(new Label("Room:"), 0, 6);     grid.add(txtRoom, 1, 6);

        // Kan Grubu Ayarı
        grid.add(new Label("Blood Type:"), 0, 7);
        cmbBlood.getItems().addAll("A+", "A-", "B+", "B-", "AB+", "AB-", "0+", "0-");
        cmbBlood.setPromptText("Select");
        grid.add(cmbBlood, 1, 7);

        Button btnSave = new Button("Add New");
        Button btnUpdate = new Button("Update Selected"); // YENİLİK 2: Güncelle Butonu

        HBox formButtons = new HBox(10, btnSave, btnUpdate);
        grid.add(formButtons, 1, 8);
        grid.add(lblStatus, 1, 9);

        // --- SAĞ: TABLO ---
        VBox rightBox = new VBox(10);

        TableColumn<Student, String> colUser = new TableColumn<>("Username");
        colUser.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<Student, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Student, String> colRoom = new TableColumn<>("Room");
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));

        TableColumn<Student, String> colBlood = new TableColumn<>("Blood");
        colBlood.setCellValueFactory(new PropertyValueFactory<>("bloodType"));

        table.getColumns().addAll(colUser, colName, colRoom, colBlood);
        table.setItems(studentData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // YENİLİK 3: Tabloya Tıklayınca Verileri Forma Doldur
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                txtUsername.setText(newSelection.getUsername());
                txtUsername.setDisable(true); // Güncellerken kullanıcı adı değişmez!
                txtPassword.setDisable(true); // Şifre buradan güncellenmez (güvenlik)
                txtFullName.setText(newSelection.getName());
                txtTcNo.setText(newSelection.getTcNo());
                txtPhone.setText(newSelection.getPhone());
                txtRoom.setText(String.valueOf(newSelection.getRoomNumber()));
                cmbBlood.setValue(newSelection.getBloodType());
            }
        });

        Button btnDelete = new Button("Delete Selected");
        Button btnClear = new Button("Clear Form"); // Formu temizleyip yeni kayıt moduna geçmek için
        Button btnBack = new Button("Back");

        HBox actionBox = new HBox(10, btnDelete, btnClear, btnBack);
        rightBox.getChildren().addAll(new Text("Student List"), table, actionBox);

        // --- BUTON OLAYLARI ---

        // EKLEME
        // EKLEME BUTONU
        btnSave.setOnAction(e -> {
            try {
                // 1. Önce Oda Numarasını Sayıya Çevirmeyi Dene
                int roomNo = Integer.parseInt(txtRoom.getText());

                // 2. Metodu çağır (Artık int gönderiyoruz)
                boolean success = DatabaseConnection.addStudent(
                        txtUsername.getText(), txtPassword.getText(), txtFullName.getText(),
                        txtTcNo.getText(), txtPhone.getText(), roomNo, cmbBlood.getValue()
                );

                if (success) {
                    lblStatus.setText("Added!");
                    lblStatus.setStyle("-fx-text-fill: green;");
                    loadData();
                    clearForm();
                } else {
                    // Veritabanında olmayan bir oda girilirse burası çalışır
                    lblStatus.setText("Error! Room ID not found in database.");
                    lblStatus.setStyle("-fx-text-fill: red;");
                }

            } catch (NumberFormatException ex) {
                // Eğer kullanıcı "101" yerine "abc" yazarsa burası çalışır
                lblStatus.setText("Room Number must be a number!");
                lblStatus.setStyle("-fx-text-fill: red;");
            }
        });

        // GÜNCELLEME
// GÜNCELLEME BUTONU
        btnUpdate.setOnAction(e -> {
            try {
                // 1. Önce Oda Numarasını Sayıya Çeviriyoruz
                // Eğer kutu boşsa veya sayı değilse hata verecektir (catch bloğuna düşer)
                int roomNo = Integer.parseInt(txtRoom.getText().trim());

                // 2. Metodu çağır (Artık int gönderiyoruz)
                boolean success = DatabaseConnection.updateStudent(
                        txtUsername.getText(),
                        txtFullName.getText(),
                        txtTcNo.getText(),
                        txtPhone.getText(),
                        roomNo, // <-- Dönüştürdüğümüz sayı
                        cmbBlood.getValue()
                );

                if (success) {
                    lblStatus.setText("Updated!");
                    lblStatus.setStyle("-fx-text-fill: blue;");
                    loadData();
                    clearForm();
                } else {
                    // Veritabanında olmayan bir oda girilirse (örn: 999) burası çalışır
                    lblStatus.setText("Update Failed! (Check Room ID)");
                    lblStatus.setStyle("-fx-text-fill: red;");
                }
            } catch (NumberFormatException ex) {
                lblStatus.setText("Room Number must be a valid integer!");
                lblStatus.setStyle("-fx-text-fill: red;");
            }
        });

        // SİLME
        btnDelete.setOnAction(e -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                DatabaseConnection.deleteStudent(selected.getUsername());
                loadData();
                clearForm();
            }
        });

        // TEMİZLEME (Yeni Kayıt Moduna Geçiş)
        btnClear.setOnAction(e -> clearForm());

        btnBack.setOnAction(e -> {
            AdminDashboard adminDash = new AdminDashboard();
            adminDash.show(stage);
        });

        loadData();
        root.setLeft(grid);
        root.setCenter(rightBox);
        stage.setScene(new Scene(root, 950, 600));
        stage.setTitle("Student Management");
    }

    private void loadData() {
        studentData.clear();
        studentData.addAll(DatabaseConnection.getAllStudents());
    }

    private void clearForm() {
        txtUsername.clear(); txtUsername.setDisable(false); // Yeni kayıtta aktif olsun
        txtPassword.clear(); txtPassword.setDisable(false);
        txtFullName.clear();
        txtTcNo.clear();
        txtPhone.clear();
        txtRoom.clear();
        cmbBlood.setValue(null);
        table.getSelectionModel().clearSelection();
    }
}