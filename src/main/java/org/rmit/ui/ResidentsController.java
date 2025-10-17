package org.rmit.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import org.rmit.controller.CareHome;
import org.rmit.model.Resident;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import org.rmit.db.ArchiveDAO;
import org.rmit.ui.Session;
import org.rmit.auth.Auth;
import javafx.scene.control.Alert;
import javafx.beans.binding.Bindings;

public class ResidentsController {
    @FXML private TextField txtSearch, txtMoveBed, txtMover;
    @FXML private TableView<Resident> tblResidents;
    @FXML private TableColumn<Resident, String> colId, colName, colGender, colBed;
    @FXML private TableColumn<Resident, Number> colAge;
    @FXML private HBox paneMove;
    @FXML private Button btnAddResident, btnDischarge, btnMoveSelected, btnRefresh;

    private final CareHome careHome = CareHome.getInstance();
    private final ObservableList<Resident> data = FXCollections.observableArrayList();

    @FXML public void initialize() {
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getResidentId()));
        colName.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));
        colAge.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getAge()));
        colGender.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getGender()));
        tblResidents.setItems(data);
        refresh();
        applyRoleUI();
        wireSelectionState();
        addRowContextMenu();
    }

    @FXML public void onSearch() {
        String q = txtSearch.getText().trim().toLowerCase();
        if (q.isEmpty()) { refresh(); return; }
        data.setAll(careHome.listResidents().stream()
                .filter(r -> r.getResidentId().toLowerCase().contains(q) || r.getName().toLowerCase().contains(q))
                .toList());
    }

    @FXML public void onOpenAddDialog() {
        if (!( Session.isManager() || Session.isNurse())) return;
        try {
            var url = getClass().getResource("/ui/AddResidentDialog.fxml");
            if (url == null) {
                MainController.error("Missing FXML: /ui/AddResidentDialog.fxml");
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Parent content = loader.load();

            Dialog<ButtonType> dlg = new Dialog<>();
            dlg.setTitle("Add Resident");
            dlg.getDialogPane().setContent(content);
            dlg.getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);
            dlg.showAndWait();
            refresh();
        } catch (Exception ex) {
            MainController.error(ex.getMessage());
        }
    }

    @FXML public void onMoveSelected() {
        if (!(Session.isManager() || Session.isNurse())) return;
        var r = tblResidents.getSelectionModel().getSelectedItem();
        if (r == null) { MainController.error("Select a resident."); return; }
        var bed = txtMoveBed.getText().trim();
        var nurse = txtMover.getText().trim();
        if (bed.isEmpty() || nurse.isEmpty()) { MainController.error("Enter Target Bed and Nurse ID."); return; }
        try {
            careHome.moveResident(r.getResidentId(), bed, nurse);
            MainController.toast("Moved " + r.getName() + " to " + bed);
            refresh();
        } catch (Exception ex) { MainController.error(ex.getMessage()); }
    }

    @FXML public void onRefresh() { refresh(); }

    private void refresh() { data.setAll(careHome.listResidents()); }

    private void applyRoleUI() {
        boolean nurse = Session.isNurse();
        if (paneMove != null) { paneMove.setVisible(nurse); paneMove.setManaged(nurse); txtMoveBed.setVisible(nurse); }
    }

    @FXML
    public void dischargeSelectedResident() {
        if (!Session.isManager()) return;
        var resident = tblResidents.getSelectionModel().getSelectedItem();
        if (resident == null) { MainController.error("Select a resident."); return; }

        var confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Discharge & Archive");
        confirm.setHeaderText("Discharge resident " + resident.getResidentId() + " (" + resident.getName() + ")?");
        confirm.setContentText("This will archive all data for: " + resident.getResidentId());
        confirm.setContentText(
                "This will archive the resident record and all associated clinical data "
                        + "(prescriptions, administrations, logs) and free the bed."
                        + "\n\nThis action is manager-only and cannot be undone."
        );
        var res = confirm.showAndWait();
        if (res.isEmpty() || res.get().getButtonData().isCancelButton()) return;

        try {
            var summary = new ArchiveDAO().dischargeAndArchive(resident.getResidentId(), Session.staffId());
//            var ok = new Alert(Alert.AlertType.INFORMATION);
//            ok.setHeaderText("Discharged & archived");
//            ok.setContentText(resident.getResidentId() + " has been archived for auditing.");
//
//            ok.showAndWait();
            refresh();
            Ui.info("Discharged & archived.\nRx: " + summary.rxCount +
                    " • Medicines: " + summary.medCount +
                    " • Administrations: " + summary.adminCount);
        } catch (Exception ex) {
            ex.printStackTrace();
            var a = new Alert(Alert.AlertType.ERROR);
            a.setHeaderText("Archive failed");
            a.setContentText(ex.getMessage());
            a.showAndWait();
        }
    }

    private void wireSelectionState() {
        if (btnDischarge != null) {
            btnDischarge.disableProperty().bind(
                    tblResidents.getSelectionModel().selectedItemProperty().isNull()
                            .or(Bindings.createBooleanBinding(() -> !Session.isManager()))
            );
        }
        if (btnMoveSelected != null) {
            btnMoveSelected.disableProperty().bind(
                    Bindings.createBooleanBinding(() -> !Session.isManager())
            );
        }
        if (btnAddResident != null) {
            btnAddResident.disableProperty().bind(
                    Bindings.createBooleanBinding(() -> !Session.isManager())
            );
        }
    }
    private void addRowContextMenu() {
        tblResidents.setRowFactory(tv -> {
            TableRow<Resident> row = new TableRow<>();
            MenuItem discharge = new MenuItem("Discharge…");
            discharge.setOnAction(e -> dischargeSelectedResident());
            ContextMenu cm = new ContextMenu(discharge);
            row.contextMenuProperty().bind(
                    Bindings.when(row.emptyProperty()
                                    .or(Bindings.createBooleanBinding(() -> !Session.isManager())))
                            .then((ContextMenu)null)
                            .otherwise(cm)
            );
            return row;
        });
    }
}
