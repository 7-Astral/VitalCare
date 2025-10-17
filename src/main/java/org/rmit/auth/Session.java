package org.rmit.auth;

public final class Session {
    private static String staffId;
    private static String role;
    private Session() {}
    public static void login(String id, String roleName) { staffId = id; role = roleName; }
    public static String staffId() { return staffId; }
    public static String role() { return role; }
    public static boolean isManager() { return "Manager".equals(role); }
    public static boolean isDoctor()  { return "Doctor".equals(role); }
    public static boolean isNurse()   { return "Nurse".equals(role); }
    public static boolean loggedIn()  { return staffId != null; }
}
