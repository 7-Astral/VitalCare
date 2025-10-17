package org.rmit.ui;

public final class Session {
    private static String staffId;
    private static String role;
    private Session() {}
    public static void login(String id, String roleName) { staffId = id; role = roleName; }
    public static String staffId() { return staffId; }
    public static String role() { return role; }
    public static boolean isManager() { return "MANAGER".equals(norm(role)); }
    public static boolean isDoctor()  { return "DOCTOR".equals(norm(role)); }
    public static boolean isNurse()   { return "NURSE".equals(norm(role)); }
    public static boolean isLoggedIn()  { return staffId != null; }
    public static boolean loggedIn()  { return staffId != null && role != null; }
    private static String norm(String s) {
        return s == null ? null : s.trim().toUpperCase();
    }
}
