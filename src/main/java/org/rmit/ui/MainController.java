package org.rmit.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.StackPane;
import org.rmit.controller.CareHome;
import org.rmit.exceptions.ComplianceException;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import org.rmit.util.JsonBackupService;
import java.time.LocalDate;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;

public class MainController {
    @FXML
    private StackPane content;
    @FXML
    private javafx.scene.control.Label lblStatus;
    @FXML
    private javafx.scene.control.Button btnStaff, btnResidents, btnBeds, btnShifts,
            btnPrescriptions, btnLogs, btnCompliance, btnAutoRoster;
    private final CareHome careHome = CareHome.getInstance();
    @FXML private javafx.scene.control.MenuItem menuImport;
    @FXML private Label lblUser;

    @FXML
    public void initialize() {
        load("/ui/DashboardView.fxml");

        if (menuImport != null) {
            menuImport.setVisible(Session.isManager());
        }
        boolean isMgr = Session.isManager();
        boolean isDoc = Session.isDoctor();
        boolean isNurse = Session.isNurse();

        btnStaff.setDisable(!isMgr);
        btnShifts.setDisable(Session.isLoggedIn() && !isMgr);
        btnCompliance.setDisable(!isMgr);
        btnAutoRoster.setDisable(!isMgr);
        btnPrescriptions.setDisable(!(isDoc || isNurse));

        lblStatus.setText("Logged in: " + Session.staffId() + " (" + Session.role() + ")");
    }

    @FXML
    public void navDashboard() {
        load("/ui/DashboardView.fxml");
    }

    @FXML
    public void navStaff() {
        load("/ui/StaffView.fxml");
    }

    @FXML
    public void navResidents() {
        load("/ui/ResidentsView.fxml");
    }

    @FXML
    public void navBeds() {
        load("/ui/BedsView.fxml");
    }

    @FXML
    public void navLogs() {
        load("/ui/LogsView.fxml");
    }

    private void load(String fxmlPath) {
        try {
            var url = getClass().getResource(fxmlPath);
            if (url == null) throw new IllegalStateException("Missing view: " + fxmlPath);
            Node view = FXMLLoader.load(url);
            content.getChildren().setAll(view);
            lblStatus.setText(fxmlPath.substring(fxmlPath.lastIndexOf('/') + 1).replace(".fxml", ""));
        } catch (Exception e) {
            error(e.getMessage());
        }
    }

    @FXML
    public void onCompliance() {
        try {
            careHome.checkCompliance();
            toast("Compliance PASS");
        } catch (ComplianceException ex) {
            error(ex.getMessage());
        } catch (Exception ex) {
            error(ex.getMessage());
        }
    }

    @FXML
    public void onAutoRoster() {
        try {
            var d1 = new TextInputDialog(LocalDate.now().toString());
            d1.setHeaderText("Week start (YYYY-MM-DD)");
            Optional<String> wk = d1.showAndWait();
            if (wk.isEmpty()) return;

            var d2 = new TextInputDialog("M001");
            d2.setHeaderText("Manager ID");
            Optional<String> mg = d2.showAndWait();
            if (mg.isEmpty()) return;

            var nurses = careHome.getAllNurseIds();
            var doctors = careHome.getAllDoctorIds();
            if (nurses.isEmpty() || doctors.isEmpty()) {
                error("Need ≥1 Nurse and ≥1 Doctor.");
                return;
            }

            careHome.autoAssignWeeklyCoverage(LocalDate.parse(wk.get()), nurses, doctors, mg.get());
            toast("Auto-rostered week " + wk.get());
        } catch (Exception ex) {
            error(ex.getMessage());
        }
    }

    public static void toast(String msg) {
        var a = new Alert(Alert.AlertType.INFORMATION, msg);
        a.setHeaderText(null);
        a.show();
    }

    public static void error(String msg) {
        var a = new Alert(Alert.AlertType.ERROR, msg);
        a.setHeaderText("Error");
        a.show();
    }

    private void setVisibleManaged(javafx.scene.Node n, boolean v) {
        n.setVisible(v);
        n.setManaged(v);
    }

    private void applyRoleVisibility() {
        if (!Session.isLoggedIn()) {
            setVisibleManaged(btnStaff, false);
            setVisibleManaged(btnShifts, false);
            setVisibleManaged(btnPrescriptions, false);
            return;
        }
        if (Session.isManager()) {
            setVisibleManaged(btnStaff, true);
            setVisibleManaged(btnShifts, true);
            setVisibleManaged(btnPrescriptions, false);
            return;
        }
        if (Session.isDoctor()) {
            setVisibleManaged(btnStaff, false);
            setVisibleManaged(btnShifts, false);
            setVisibleManaged(btnPrescriptions, true);
            return;
        }
        if (Session.isNurse()) {
            setVisibleManaged(btnStaff, false);
            setVisibleManaged(btnShifts, false);
            setVisibleManaged(btnPrescriptions, true);
        }
    }

    private void onLoginSuccess(String staffId, String roleName) {
        Session.login(staffId, roleName);
        if (lblStatus != null) lblStatus.setText("Logged in as " + staffId + " (" + roleName + ")");
        applyRoleVisibility();
        navDashboard();
    }

    @FXML
    public void navShifts() {
        loadContent("/ui/ShiftView.fxml");
    }

    @FXML public void navPrescriptions() {
        if (!(Session.isDoctor() || Session.isNurse()))  return;
        loadContent("/ui/PrescriptionsView.fxml");
    }

    private void loadContent(String absoluteFxmlPath) {
        try {
            var url = getClass().getResource(absoluteFxmlPath);
            if (url == null) {
                throw new IllegalStateException("FXML not found on classpath: " + absoluteFxmlPath);
            }
            Node node = FXMLLoader.load(url);
            content.getChildren().setAll(node);
        } catch (Exception e) {
            Ui.error("Failed to load view:\n" + absoluteFxmlPath + "\n\n" + e.getMessage());
        }
    }

    @FXML
    public void exportJson() {
        try {
            var chooser = new FileChooser();
            chooser.setTitle("Export Database to JSON");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON", "*.json"));
            File out = chooser.showSaveDialog(content.getScene().getWindow());
            if (out == null) return;

            String json = new JsonBackupService().exportAll();
            try (var fos = new FileOutputStream(out)) {
                fos.write(json.getBytes(StandardCharsets.UTF_8));
            }

            var a = new Alert(Alert.AlertType.INFORMATION);
            a.setHeaderText("Export complete");
            a.setContentText("Saved to: " + out.getAbsolutePath());
            a.showAndWait();
        } catch (Exception ex) {
            var a = new Alert(Alert.AlertType.ERROR);
            a.setHeaderText("Export failed");
            a.setContentText(ex.getMessage());
            a.showAndWait();
        }
    }

    @FXML
    public void importJson() {
        if (!Auth.requireManager()) return;
        try {
            var chooser = new FileChooser();
            chooser.setTitle("Import Database from JSON");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON", "*.json"));
            File in = chooser.showOpenDialog(content.getScene().getWindow());
            if (in == null) return;

            try (var is = new java.io.FileInputStream(in)) {
                new JsonBackupService().importAll(is);
            }

            var a = new Alert(Alert.AlertType.INFORMATION);
            a.setHeaderText("Import complete");
            a.setContentText("Imported from: " + in.getAbsolutePath());
            a.showAndWait();
        } catch (Exception ex) {
            var a = new Alert(Alert.AlertType.ERROR);
            a.setHeaderText("Import failed");
            a.setContentText(ex.getMessage());
            a.showAndWait();
        }
    }


}
