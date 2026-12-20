package com.qa.framework.db;

import com.qa.framework.config.ConfigReader;
import io.qameta.allure.Allure;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Small JDBC helper.
 * - Connection details come from config (overridable by env vars in CI)
 * - Every query uses PreparedStatement with ? parameters (no string concatenation, no SQL injection)
 * - try-with-resources closes Connection, Statement and ResultSet every time
 */
public class DbClient {

    private final String url;
    private final String user;
    private final String password;

    public DbClient() {
        this(ConfigReader.get("db.url"), ConfigReader.get("db.user"), ConfigReader.get("db.password"));
    }

    public DbClient(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public boolean isReachable() {
        try (Connection ignored = connect()) {
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    /** Runs a SELECT and returns each row as column-name -> value. */
    public List<Map<String, Object>> query(String sql, Object... params) {
        Allure.addAttachment("SQL", "text/plain", sql + paramsText(params));
        try (Connection conn = connect();
             PreparedStatement ps = prepare(conn, sql, params);
             ResultSet rs = ps.executeQuery()) {
            return toRows(rs);
        } catch (SQLException e) {
            throw new IllegalStateException("Query failed: " + sql, e);
        }
    }

    /** Runs a query that returns a single value, e.g. SELECT COUNT(*). */
    public Object queryForValue(String sql, Object... params) {
        List<Map<String, Object>> rows = query(sql, params);
        if (rows.isEmpty()) {
            return null;
        }
        return rows.get(0).values().iterator().next();
    }

    /** INSERT / UPDATE / DELETE. Returns the number of rows changed. */
    public int update(String sql, Object... params) {
        Allure.addAttachment("SQL", "text/plain", sql + paramsText(params));
        try (Connection conn = connect();
             PreparedStatement ps = prepare(conn, sql, params)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Update failed: " + sql, e);
        }
    }

    /**
     * Reads a .sql file and returns its queries keyed by the "-- name: xyz" line above each one.
     * Lets tests run the exact queries that live in the sql/ folder.
     */
    public static Map<String, String> loadNamedQueries(Path sqlFile) {
        Map<String, String> queries = new LinkedHashMap<>();
        String currentName = null;
        StringBuilder current = new StringBuilder();
        try {
            for (String line : Files.readAllLines(sqlFile, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (trimmed.startsWith("-- name:")) {
                    if (currentName != null) {
                        queries.put(currentName, clean(current));
                    }
                    currentName = trimmed.substring("-- name:".length()).trim();
                    current.setLength(0);
                } else if (currentName != null && !trimmed.startsWith("--")) {
                    current.append(line).append('\n');
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + sqlFile, e);
        }
        if (currentName != null) {
            queries.put(currentName, clean(current));
        }
        return queries;
    }

    private static String clean(StringBuilder sql) {
        String s = sql.toString().trim();
        return s.endsWith(";") ? s.substring(0, s.length() - 1) : s;
    }

    private static PreparedStatement prepare(Connection conn, String sql, Object... params) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps;
    }

    private static List<Map<String, Object>> toRows(ResultSet rs) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        ResultSetMetaData meta = rs.getMetaData();
        while (rs.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int c = 1; c <= meta.getColumnCount(); c++) {
                row.put(meta.getColumnLabel(c), rs.getObject(c));
            }
            rows.add(row);
        }
        return rows;
    }

    private static String paramsText(Object... params) {
        if (params.length == 0) {
            return "";
        }
        return "\n-- params: " + java.util.Arrays.toString(params);
    }
}
