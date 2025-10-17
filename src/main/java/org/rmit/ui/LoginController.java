package org.rmit.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.rmit.controller.CareHome;
import org.rmit.model.Doctor;
import org.rmit.model.Manager;
import org.rmit.model.Nurse;
import org.rmit.model.Staff;

public class LoginController {
    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;
    @FXML private Label lblError;

    private final CareHome careHome = CareHome.getInstance();

    @FXML public void onLogin() {
        lblError.setText("");
        String user = txtUser.getText()==null ? "" : txtUser.getText().trim();
        String pass = txtPass.getText()==null ? "" : txtPass.getText().trim();
        if (user.isEmpty() || pass.isEmpty()) {
            lblError.setText("Username and password required.");
            return;
        }

        Staff found = careHome.getStaffDAO().findByUsername(user);
        if (found == null || !pass.equals(found.getPassword())) {
            lblError.setText("Invalid credentials.");
            return;
        }

        String role = (found instanceof Manager) ? "Manager" :
                (found instanceof Doctor)  ? "Doctor"  :
                        (found instanceof Nurse)   ? "Nurse"   : "Nurse";
        Session.login(found.getStaffId(), role);
        close();
    }

    @FXML public void onCancel() { close(); }

    private void close() {
        ((Stage) txtUser.getScene().getWindow()).close();
    }
}
