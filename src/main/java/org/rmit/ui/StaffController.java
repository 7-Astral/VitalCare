package org.rmit.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.rmit.controller.CareHome;
import org.rmit.model.*;

public class StaffController {
    @FXML private TextField txtId, txtName, txtUser, txtTargetId, txtMgrId, chgId,chgPass,chgMId;
    @FXML private PasswordField txtPass, txtNewPass;
    @FXML private ComboBox<String> cmbRole;

    @FXML private TableView<Staff> tblStaff;
    @FXML private TableColumn<Staff, String> colId, colName, colUser, colRole;

    private final CareHome careHome = CareHome.getInstance();
    private final ObservableList<Staff> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cmbRole.setItems(FXCollections.observableArrayList("Manager","Doctor","Nurse"));
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStaffId()));
        colName.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));
        colUser.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getUsername()));
        colRole.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getRole()));
        tblStaff.setItems(data);
        refresh();
    }

    @FXML public void onAdd() {
        try {
            String id = txtId.getText().trim(), name = txtName.getText().trim(),
                    user = txtUser.getText().trim(), pass = txtPass.getText().trim();
            String role = cmbRole.getValue();
            if (id.isEmpty() || name.isEmpty() || user.isEmpty() || pass.isEmpty() || role == null) {
                MainController.toast("Fill all staff fields.");
                return;
            }
            Staff s = switch (role) {
                case "Manager" -> new Manager(id, name, user, pass);
                case "Doctor" -> new Doctor(id, name, user, pass);
                default -> new Nurse(id, name, user, pass);
            };
            careHome.addStaff(s);
            clearAddForm();
            refresh();
            MainController.toast("Staff added.");
        } catch (Exception ex) { MainController.error(ex.getMessage()); }
    }

    @FXML public void onChangePass() {
        try {
            if (txtTargetId.getText().isBlank() || txtNewPass.getText().isBlank() || txtMgrId.getText().isBlank()) {
                MainController.toast("Provide StaffID, NewPass, ManagerID.");
                return;
            }
            careHome.modifyStaffPassword(txtTargetId.getText().trim(), txtNewPass.getText().trim(), txtMgrId.getText().trim());
            MainController.toast("Password changed.");

        } catch (Exception ex) { MainController.error(ex.getMessage()); }
    }

    @FXML public void onRefresh() { refresh(); }

    private void refresh() {
        data.setAll(careHome.listStaff());
    }
    private void clearAddForm() {
        if (txtId != null) txtId.clear();
        if (txtName != null) txtName.clear();
        if (txtUser != null) txtUser.clear();
        if (txtPass != null) txtPass.clear();
        if (cmbRole != null) cmbRole.getSelectionModel().clearSelection();
    }
    private void clearChangeForm(){
        if (txtTargetId != null) txtTargetId.clear();
        if (txtNewPass != null) txtNewPass.clear();
        if (txtMgrId != null) txtMgrId.clear();
    }
}
