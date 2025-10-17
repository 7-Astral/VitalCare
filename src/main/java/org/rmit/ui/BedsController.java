package org.rmit.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.rmit.controller.CareHome;
import org.rmit.model.MedicineEntry;
import org.rmit.model.Prescription;
import org.rmit.model.Resident;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import javafx.scene.control.Tooltip;


public class BedsController {

    @FXML private ComboBox<String> cmbWard;
    @FXML private ComboBox<String> cmbRoom;
    @FXML private TilePane tileBeds;

    @FXML private Label lblBedId, lblWard, lblRoom, lblStatus, lblResident;
    @FXML private TextField txtMoveToBed;

    @FXML private TableView<MedRow> tblMeds;
    @FXML private TableColumn<MedRow,String> colRxId, colMed, colDose, colTime;
    @FXML private TableColumn<MedRow,Void> colActions;

    @FXML private TextField txtRxId, txtDoctorId, txtMedName, txtDose, txtTime;
    @FXML private ListView<String> lstNewMeds;

    @FXML private TableView<org.rmit.db.AdministrationDAO.Row> tblAdminHistory;
    @FXML private TableColumn<org.rmit.db.AdministrationDAO.Row,String> colAdmWhen, colAdmMed, colAdmDose, colAdmNurse, colAdmNotes;

    private final CareHome ch = CareHome.getInstance();

    private String currentWardId;
    private String currentRoomId;
    private String currentBedId;
    private Resident currentResident;
    private final List<MedicineEntry> newRxMeds = new ArrayList<>();
    private static final String ALL_ROOMS = "-";
    @FXML private Button btnMove;
    @FXML private TitledPane paneAddRx;

    @FXML
    public void initialize() {
        var wards = ch.listWardIds();
        cmbWard.setItems(FXCollections.observableArrayList());
        cmbWard.getItems().setAll(wards);
        if (wards != null && !wards.isEmpty()) {
            cmbWard.getSelectionModel().select(0);
            onWardChanged();
        }

        colRxId.setCellValueFactory(c -> c.getValue().rxId);
        colMed.setCellValueFactory(c -> c.getValue().medicine);
        colDose.setCellValueFactory(c -> c.getValue().dose);
        colTime.setCellValueFactory(c -> c.getValue().time);
        colActions.setCellFactory(c -> new TableCell<>() {
            private final Button btn = new Button("Give");
            {
                btn.setOnAction(evt -> {
                    var row = getTableView().getItems().get(getIndex());
                    onAdminister(row.rxId.get(), row.medicine.get());
                });
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    btn.setDisable(!(Session.isNurse() || Session.isDoctor() || Session.isManager()));
                    setGraphic(btn);
                }
            }
        });
        colAdmWhen .setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().administeredAt));
        colAdmMed  .setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().medicineName));
        colAdmDose .setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().dose));
        colAdmNurse.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().nurseId));
        colAdmNotes.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().notes == null ? "" : c.getValue().notes));

        if (txtDoctorId != null && Session.isDoctor()) txtDoctorId.setText(Session.staffId());
        if (btnMove != null) btnMove.setDisable(!(Session.isNurse() || Session.isManager()));
//        if (paneAddRx != null) {
////            boolean show = Session.isDoctor() || Session.isManager();
//            paneAddRx.setVisible(show);
//            paneAddRx.setManaged(show);
//        }
        applyRoleUI();
    }

    private void loadWards() {
        var wards = ch.listWardIds();
        cmbWard.setItems(FXCollections.observableArrayList());
        if (wards != null) cmbWard.getItems().setAll(wards);
        if (wards != null && !wards.isEmpty()) {
            cmbWard.getSelectionModel().select(0);
            onWardChanged();
        }
    }

    @FXML public void onWardChanged() {
        currentWardId = cmbWard.getValue();
        if (currentWardId == null) return;

        var rooms = ch.listRoomsInWard(currentWardId);
        cmbRoom.setItems(FXCollections.observableArrayList());
        cmbRoom.getItems().add(ALL_ROOMS);
        if (rooms != null) cmbRoom.getItems().addAll(rooms);
        cmbRoom.getSelectionModel().select(0);
        renderWardOverview(currentWardId);
        if (tblAdminHistory != null) tblAdminHistory.getItems().clear();
    }


    @FXML public void onRoomChanged() {
        currentRoomId = cmbRoom.getValue();
        if (currentRoomId == null) return;

        if (ALL_ROOMS.equals(currentRoomId)) {
            renderWardOverview(currentWardId);
        } else {
            renderRoomView(currentRoomId);
        }
        if (tblAdminHistory != null) tblAdminHistory.getItems().clear();
    }

    @FXML public void refresh() { onWardChanged(); }

    private void renderBeds() {
        tileBeds.getChildren().clear();
        var beds = ch.listBedsInRoom(currentRoomId);
        if (beds == null) return;
        for (String bedId : beds) tileBeds.getChildren().add(createBedTile(bedId));
    }

    private Node createBedTile(String bedId) {
        var resident = ch.getResidentForBed(bedId);

        var box = new VBox(4);
        box.setPadding(new Insets(10));
        box.setPrefSize(120, 80);
        box.getStyleClass().add("bed-card");

        var title = new Label(bedId);
        title.setStyle("-fx-font-weight: bold;");

        String status = (resident == null) ? "Empty"
                : resident.getName() + " (" + resident.getGender() + ")";

        var lbl = new Label(status);

        String bg = "#e5e7eb";
        if (resident != null) {
            if ("M".equalsIgnoreCase(resident.getGender())) bg = "#bfdbfe";
            else if ("F".equalsIgnoreCase(resident.getGender())) bg = "#fecaca";
            else bg = "#ddd";
        }
        box.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 10; -fx-border-color:#d1d5db; -fx-border-radius:10;");

        box.getChildren().addAll(title, lbl);
        box.setOnMouseClicked(e -> loadBedDetails(bedId));
        return box;
    }

    private void loadBedDetails(String bedId) {
        currentBedId = bedId;
        lblBedId.setText(bedId);

        String[] parts = bedId.split("-");
        lblWard.setText(parts.length > 0 ? parts[0] : "?");
        lblRoom.setText(parts.length > 1 ? parts[0] + "-" + parts[1] : "?");

        currentResident = ch.getResidentForBed(bedId);
        if (currentResident == null) {
            lblStatus.setText("Empty");
            lblResident.setText("—");
            tblMeds.setItems(FXCollections.observableArrayList());
            if (tblAdminHistory != null) {
                tblAdminHistory.getItems().clear();
            }
        } else {
            lblStatus.setText("Occupied");
            lblResident.setText(currentResident.getResidentId() + " — " + currentResident.getName());
            loadMedTable(currentResident.getResidentId());
            loadAdminHistory(currentResident.getResidentId());
        }
    }

    private void loadMedTable(String residentId) {
        var rows = FXCollections.<MedRow>observableArrayList();
        for (Prescription p : ch.getPrescriptionsForResident(residentId)) {
            for (MedicineEntry m : p.getMedicines()) {
                rows.add(MedRow.of(p.getPrescriptionId(), m));
            }
        }
        tblMeds.setItems(rows);
    }

    @FXML public void onMoveResident() {
        if (!Auth.requireNurse()) return;
        if (currentResident == null) { Ui.error("No resident in the selected bed."); return; }

        String target = txtMoveToBed.getText() == null ? "" : txtMoveToBed.getText().trim();
        if (target.isBlank()) { Ui.error("Target bed ID is required."); return; }
        if (!Ui.confirm("Move Resident", "Move " + currentResident.getName() + " to " + target + "?")) return;

        try {
            ch.moveResident(currentResident.getResidentId(), target, Session.staffId());
            Ui.info("Resident moved.");
            renderBeds();
            loadBedDetails(target);
        } catch (Exception e) {
            Ui.error("Failed to move resident.\n\nDetails: " + e.getMessage());
        }
    }

    private void onAdminister(String rxId, String medicineName) {
        if (!Auth.requireNurseOrDoctor()) return;
        if (currentResident == null) { Ui.error("Select an occupied bed first."); return; }
        if (!Ui.confirm("Administer", "Administer " + medicineName + " to " + currentResident.getName() + "?")) return;
        try {
            ch.administerMedicine(currentResident.getResidentId(), rxId, medicineName, Session.staffId());
            Ui.info("Medication administered.");
            if (currentResident != null) {
                loadAdminHistory(currentResident.getResidentId());
            }
        } catch (Exception e) {
            Ui.error("Failed to administer.\n\nDetails: " + e.getMessage());
        }
    }


    @FXML public void onAddMedToNewRx() {
        if (!Auth.requireDoctor()) return;
        var name = safe(txtMedName.getText());
        var dose = safe(txtDose.getText());
        var timeStr = safe(txtTime.getText());
        if (name.isBlank() || dose.isBlank() || timeStr.isBlank()) {
            Ui.error("Medicine name, dose and time are required.");
            return;
        }
        LocalTime t;
        try { t = LocalTime.parse(timeStr); }
        catch (Exception e) { Ui.error("Time must be HH:MM"); return; }

        var med = new MedicineEntry(name, dose, t);
        newRxMeds.add(med);
        lstNewMeds.getItems().add(name + " (" + dose + ") @ " + t);
        txtMedName.clear(); txtDose.clear(); txtTime.clear();
    }

    @FXML public void onSavePrescription() {
        if (!Auth.requireDoctor()) return;
        if (currentResident == null) { Ui.error("Select an occupied bed first."); return; }

        String rxId = safe(txtRxId.getText());
        String docId = safe(txtDoctorId.getText());
        if (rxId.isBlank()) { Ui.error("Prescription ID is required."); return; }
        if (docId.isBlank()) docId = Session.staffId(); // default to logged-in doctor

        if (newRxMeds.isEmpty()) { Ui.error("Add at least one medicine to the prescription."); return; }

        try {
            var rx = new Prescription(rxId, docId);
            newRxMeds.forEach(rx::addMedicine);
            ch.attachPrescription(currentResident.getResidentId(), rx, docId);
            Ui.info("Prescription saved.");
            newRxMeds.clear();
            lstNewMeds.getItems().clear();
            loadMedTable(currentResident.getResidentId());
        } catch (Exception e) {
            Ui.error("Failed to save prescription.\n\nDetails: " + e.getMessage());
        }
    }

    private static String safe(String s){ return s==null? "": s.trim(); }

    public static class MedRow {
        public final javafx.beans.property.SimpleStringProperty rxId, medicine, dose, time;
        public MedRow(String rx, String m, String d, String t) {
            this.rxId = new javafx.beans.property.SimpleStringProperty(rx);
            this.medicine = new javafx.beans.property.SimpleStringProperty(m);
            this.dose = new javafx.beans.property.SimpleStringProperty(d);
            this.time = new javafx.beans.property.SimpleStringProperty(t);
        }
        public static MedRow of(String rxId, MedicineEntry m) {
            return new MedRow(rxId, m.getMedicineName(), m.getDose(), String.valueOf(m.getAdministrationTime()));
        }
    }

    private void renderWardOverview(String wardId) {
        tileBeds.getChildren().clear();

        var rooms = ch.listRoomsInWard(wardId);
        if (rooms == null || rooms.isEmpty()) return;

        var stack = new VBox(12);
        stack.setPadding(new Insets(12));

        for (String roomId : rooms) {
            stack.getChildren().add(buildRoomCard(roomId));
        }

        tileBeds.getChildren().add(stack);
    }

    private void renderRoomView(String roomId) {
        tileBeds.getChildren().clear();
        var beds = ch.listBedsInRoom(roomId);
        if (beds == null) return;
        for (String bedId : beds) {
            tileBeds.getChildren().add(createBedTile(bedId));
        }
    }
    private VBox buildRoomCard(String roomId) {
        var card = new VBox(8);
        card.setStyle("""
        -fx-background-color: white;
        -fx-background-radius: 10;
        -fx-border-color: #d1d5db;
        -fx-border-radius: 10;
        -fx-padding: 12;
    """);

        var title = new Label("Room " + roomId);
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        var beds = ch.listBedsInRoom(roomId);

        var grid = new GridPane();
        grid.setHgap(6);
        grid.setVgap(6);

        int cols = (beds == null) ? 2 : (beds.size() <= 2 ? 2 : 3);
        if (beds != null) {
            for (int i = 0; i < beds.size(); i++) {
                String bedId = beds.get(i);
                Region square = makeBedSquare(bedId);
                int r = i / cols, c = i % cols;
                grid.add(square, c, r);
            }
        }
        card.setOnMouseClicked(e -> {
            cmbRoom.getSelectionModel().select(roomId);
            renderRoomView(roomId);
        });

        card.getChildren().addAll(title, grid);
        return card;
    }

    private Region makeBedSquare(String bedId) {
            var square = new Region();
            square.setPrefSize(28, 28);
            square.setMinSize(28, 28);
            square.setMaxSize(28, 28);
            square.setStyle("-fx-background-radius:4; -fx-border-radius:4; -fx-border-color:#9ca3af;");

            var resident = ch.getResidentForBed(bedId);
            String color = "#e5e7eb"; // empty
            if (resident != null) {
                if ("M".equalsIgnoreCase(resident.getGender())) color = "#60a5fa";   // blue
                else if ("F".equalsIgnoreCase(resident.getGender())) color = "#f87171"; // red
                else color = "#a3a3a3";
            }
            square.setStyle(square.getStyle() + "; -fx-background-color: " + color + ";");

            Tooltip.install(square, new Tooltip(
                    (resident == null ? "Empty" : resident.getName() + " (" + resident.getGender() + ")")
                            + "\n" + bedId));

            square.setOnMouseClicked(e -> loadBedDetails(bedId));
            return square;
        }
    private void applyRoleUI() {
        if (btnMove != null) {
            boolean nurse = Session.isNurse();
            btnMove.setVisible(nurse);
            btnMove.setManaged(nurse);
            if (txtMoveToBed != null) { txtMoveToBed.setVisible(nurse); txtMoveToBed.setManaged(nurse); }
        }

        if (paneAddRx != null) {
            boolean doctor = Session.isDoctor();
            paneAddRx.setVisible(doctor);
            paneAddRx.setManaged(doctor);
            paneAddRx.setDisable(!doctor);
        }
    }
    private void loadAdminHistory(String residentId) {
        var rows = ch.listAdministrationsForResident(residentId);
        tblAdminHistory.setItems(FXCollections.observableArrayList(rows));
    }
}
