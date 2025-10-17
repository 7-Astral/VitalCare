package org.rmit.ui;

public final class Auth {
    private Auth() {}
    public static boolean requireManager() {
        if (!Session.isManager()) { Ui.error("Only Managers can perform this action."); return false; }
        return true;
    }
    public static boolean requireDoctor() {
        if (!(Session.isDoctor() || Session.isManager())) { Ui.error("Only Doctors (or Managers) can perform this."); return false; }
        return true;
    }
    public static boolean requireNurse() {
        if (!(Session.isNurse() || Session.isManager())) { Ui.error("Only Nurses (or Managers) can perform this."); return false; }
        return true;
    }
    public static boolean requireNurseOrDoctor() {
        if (!(Session.isNurse() || Session.isDoctor() || Session.isManager())) {
            Ui.error("Only Nurses or Doctors (or Managers) can perform this.");
            return false;
        }
        return true;
    }
}
