package org.rmit.util;

import org.rmit.db.DatabaseManager;

import java.io.*;
import java.sql.*;
import java.util.*;

public final class JsonBackupService {
    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public String exportAll() throws SQLException {
        // 1) discover live tables from sqlite_master (skip *_archive and sqlite internals)
        java.util.List<String> tables = new java.util.ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("""
        SELECT name FROM sqlite_master
        WHERE type='table'
          AND name NOT LIKE 'sqlite_%'
          AND name NOT LIKE '%_archive'
        ORDER BY name
    """);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) tables.add(rs.getString(1));
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{");
        for (int t = 0; t < tables.size(); t++) {
            String table = tables.get(t);
            sb.append("\"").append(escape(table)).append("\":[");
            boolean firstRow = true;

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM " + table)) {
                ResultSetMetaData md = rs.getMetaData();
                int cols = md.getColumnCount();

                while (rs.next()) {
                    if (!firstRow) sb.append(",");
                    firstRow = false;
                    sb.append("{");
                    for (int c = 1; c <= cols; c++) {
                        if (c > 1) sb.append(",");
                        String col = md.getColumnName(c);
                        Object val = rs.getObject(c);
                        sb.append("\"").append(escape(col)).append("\":");
                        if (val == null) sb.append("null");
                        else if (val instanceof Number || val instanceof Boolean) sb.append(val.toString());
                        else sb.append("\"").append(escape(String.valueOf(val))).append("\"");
                    }
                    sb.append("}");
                }
            } catch (SQLException tableEx) {

            }

            sb.append("]");
            if (t < tables.size() - 1) sb.append(",");
        }
        sb.append("}");
        return sb.toString();
    }


    public void importAll(InputStream jsonStream) throws Exception {

        String json = new String(jsonStream.readAllBytes());
        Map<String, List<Map<String, String>>> data = SimpleJson.parseTopLevel(json);

        conn.setAutoCommit(false);
        try {
            for (var e : data.entrySet()) {
                String table = e.getKey();
                List<Map<String, String>> rows = e.getValue();
                if (rows.isEmpty()) continue;

                var cols = new ArrayList<>(rows.get(0).keySet());
                String placeholders = String.join(",", Collections.nCopies(cols.size(), "?"));
                String sql = "INSERT OR REPLACE INTO " + table + " (" + String.join(",", cols) + ") VALUES (" + placeholders + ")";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    for (var row : rows) {
                        for (int i = 0; i < cols.size(); i++) {
                            ps.setString(i + 1, row.get(cols.get(i)));
                        }
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
            conn.commit();
        } catch (Exception ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n","\\n").replace("\r","\\r");
    }

    static final class SimpleJson {
        static Map<String, List<Map<String, String>>> parseTopLevel(String json) throws Exception {
            Map<String, List<Map<String, String>>> out = new LinkedHashMap<>();
            int i = skipWs(json, 0);
            if (json.charAt(i++) != '{') throw new IllegalArgumentException("Invalid JSON");
            while (true) {
                i = skipWs(json, i);
                if (json.charAt(i) == '}') { i++; break; }
                if (json.charAt(i) != '"') throw new IllegalArgumentException("Expected key");
                int j = json.indexOf('"', i + 1);
                String key = json.substring(i + 1, j);
                i = skipWs(json, j + 1);
                if (json.charAt(i++) != ':') throw new IllegalArgumentException("Expected ':'");
                i = skipWs(json, i);
                // value must be an array
                if (json.charAt(i++) != '[') throw new IllegalArgumentException("Expected '['");
                List<Map<String, String>> arr = new ArrayList<>();
                i = skipWs(json, i);
                if (json.charAt(i) != ']') {
                    while (true) {
                        i = skipWs(json, i);
                        if (json.charAt(i++) != '{') throw new IllegalArgumentException("Expected '{'");
                        Map<String, String> obj = new LinkedHashMap<>();
                        while (true) {
                            i = skipWs(json, i);
                            if (json.charAt(i) == '}') { i++; break; }
                            if (json.charAt(i++) != '"') throw new IllegalArgumentException("Expected key");
                            int k2 = json.indexOf('"', i);
                            String col = json.substring(i, k2);
                            i = skipWs(json, k2 + 1);
                            if (json.charAt(i++) != ':') throw new IllegalArgumentException("Expected ':'");
                            i = skipWs(json, i);
                            if (json.charAt(i) == 'n') { // null
                                if (!json.startsWith("null", i)) throw new IllegalArgumentException("Bad null");
                                obj.put(col, null); i += 4;
                            } else if (json.charAt(i) == '"') {
                                int k3 = json.indexOf('"', i + 1);
                                String val = json.substring(i + 1, k3)
                                        .replace("\\n","\n").replace("\\r","\r").replace("\\\"","\"").replace("\\\\","\\");
                                obj.put(col, val); i = k3 + 1;
                            } else {
                                // number/bool (stored as string for simplicity)
                                int k3 = i;
                                while (k3 < json.length() && ",}] \t\r\n".indexOf(json.charAt(k3)) < 0) k3++;
                                obj.put(col, json.substring(i, k3));
                                i = k3;
                            }
                            i = skipWs(json, i);
                            if (json.charAt(i) == ',') { i++; continue; }
                            if (json.charAt(i) == '}') { i++; break; }
                            throw new IllegalArgumentException("Bad object");
                        }
                        arr.add(obj);
                        i = skipWs(json, i);
                        if (json.charAt(i) == ',') { i++; continue; }
                        if (json.charAt(i) == ']') { i++; break; }
                        throw new IllegalArgumentException("Bad array");
                    }
                } else {
                    i++;
                }
                out.put(key, arr);
                i = skipWs(json, i);
                if (json.charAt(i) == ',') { i++; continue; }
                if (json.charAt(i) == '}') { i++; break; }
                throw new IllegalArgumentException("Bad top-level");
            }
            return out;
        }

        private static int skipWs(String s, int i) {
            while (i < s.length()) {
                char c = s.charAt(i);
                if (c==' '||c=='\t'||c=='\r'||c=='\n') i++; else break;
            }
            return i;
        }
    }
}
