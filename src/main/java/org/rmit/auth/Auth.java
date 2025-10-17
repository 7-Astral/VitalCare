package org.rmit.auth;

import javafx.scene.control.Alert;

public final class Auth {
    private Auth() {}

    private static boolean deny(String msg) {
        var a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Not authorized");
        a.setHeaderText("Permission denied");
        a.setContentText(msg);
        a.showAndWait();
        return false;
    }

    public static boolean requireLogin() {
        return Session.loggedIn() || deny("Please login first.");
    }
    public static boolean requireManager() {
        return Session.isManager() || deny("Only Managers can perform this action.");
    }
    public static boolean requireDoctor() {
        return Session.isDoctor() || deny("Only Doctors can perform this action.");
    }
    public static boolean requireNurse() {
        return Session.isNurse() || deny("Only Nurses can perform this action.");
    }
    public static boolean requireNurseOrDoctor() {
        return (Session.isNurse() || Session.isDoctor())
                || deny("Only Nurses or Doctors can perform this action.");
    }
}
