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

public class StaffManagementPage {

    private TableView<Staff> table = new TableView<>();
    private ObservableList<Staff> staffData = FXCollections.observableArrayList();

    TextField txtUsername = new TextField();
    TextField txtPassword = new TextField();
    TextField txtFullName = new TextField();
    TextField txtPosition = new TextField();
    TextField txtSalary = new TextField();
    TextField txtShiftStart = new TextField();
    TextField txtShiftEnd = new TextField();
    Label lblStatus = new Label();

    public void show(Stage stage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // --- FORM ---
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(10));

        Text title = new Text("Staff Management");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        grid.add(title, 0, 0, 2, 1);

        grid.add(new Label("Username:"), 0, 1); grid.add(txtUsername, 1, 1);
        grid.add(new Label("Password:"), 0, 2); grid.add(txtPassword, 1, 2);
        grid.add(new Label("Full Name:"), 0, 3); grid.add(txtFullName, 1, 3);
        grid.add(new Label("Position:"), 0, 4); grid.add(txtPosition, 1, 4);
        grid.add(new Label("Salary:"), 0, 5);   grid.add(txtSalary, 1, 5);
        grid.add(new Label("Shift Start:"), 0, 6); grid.add(txtShiftStart, 1, 6);
        grid.add(new Label("Shift End:"), 0, 7);   grid.add(txtShiftEnd, 1, 7);

        Button btnSave = new Button("Add New");
        Button btnUpdate = new Button("Update Selected"); // Güncelle butonu
        HBox formBtns = new HBox(10, btnSave, btnUpdate);

        grid.add(formBtns, 1, 8);
        grid.add(lblStatus, 1, 9);

        // --- TABLO ---
        VBox rightBox = new VBox(10);

        TableColumn<Staff, String> colUser = new TableColumn<>("Username");
        colUser.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<Staff, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<Staff, String> colPos = new TableColumn<>("Position");
        colPos.setCellValueFactory(new PropertyValueFactory<>("position"));

        TableColumn<Staff, Double> colSalary = new TableColumn<>("Salary");
        colSalary.setCellValueFactory(new PropertyValueFactory<>("salary"));

        table.getColumns().addAll(colUser, colName, colPos, colSalary);
        table.setItems(staffData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Tablo Seçim Olayı (Formu Doldur)
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtUsername.setText(newSel.getUsername());
                txtUsername.setDisable(true);
                txtPassword.setDisable(true);
                txtFullName.setText(newSel.getFullName());
                txtPosition.setText(newSel.getPosition());
                txtSalary.setText(String.valueOf(newSel.getSalary()));
                txtShiftStart.setText(newSel.getShiftStart());
                txtShiftEnd.setText(newSel.getShiftEnd());
            }
        });

        Button btnDelete = new Button("Delete Selected");
        Button btnClear = new Button("Clear Form");
        Button btnBack = new Button("Back");
        HBox actionBox = new HBox(10, btnDelete, btnClear, btnBack);

        rightBox.getChildren().addAll(new Text("Staff List"), table, actionBox);

        // --- BUTONLAR ---

        // Ekleme
        btnSave.setOnAction(e -> {
            try {
                boolean success = DatabaseConnection.addStaff(
                        txtUsername.getText(), txtPassword.getText(), txtFullName.getText(),
                        txtPosition.getText(), Double.parseDouble(txtSalary.getText()),
                        txtShiftStart.getText(), txtShiftEnd.getText()
                );
                if (success) { loadData(); clearForm(); lblStatus.setText("Added!"); }
                else lblStatus.setText("Error!");
            } catch (Exception ex) { lblStatus.setText("Invalid Input!"); }
        });

        // Güncelleme
        btnUpdate.setOnAction(e -> {
            try {
                boolean success = DatabaseConnection.updateStaff(
                        txtUsername.getText(), txtFullName.getText(), txtPosition.getText(),
                        Double.parseDouble(txtSalary.getText()), txtShiftStart.getText(), txtShiftEnd.getText()
                );
                if (success) { loadData(); clearForm(); lblStatus.setText("Updated!"); }
                else lblStatus.setText("Error!");
            } catch (Exception ex) { lblStatus.setText("Invalid Salary!"); }
        });

        // Silme
        btnDelete.setOnAction(e -> {
            Staff sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) { DatabaseConnection.deleteStaff(sel.getUsername()); loadData(); clearForm(); }
        });

        // Temizle
        btnClear.setOnAction(e -> clearForm());

        btnBack.setOnAction(e -> {
            AdminDashboard adminDash = new AdminDashboard();
            adminDash.show(stage);
        });

        loadData();
        root.setLeft(grid);
        root.setCenter(rightBox);
        stage.setScene(new Scene(root, 1000, 600));
        stage.setTitle("Staff Management");
    }

    private void loadData() {
        staffData.clear();
        staffData.addAll(DatabaseConnection.getAllStaff());
    }

    private void clearForm() {
        txtUsername.clear(); txtUsername.setDisable(false);
        txtPassword.clear(); txtPassword.setDisable(false);
        txtFullName.clear(); txtPosition.clear(); txtSalary.clear();
        txtShiftStart.clear(); txtShiftEnd.clear();
        table.getSelectionModel().clearSelection();
    }
}