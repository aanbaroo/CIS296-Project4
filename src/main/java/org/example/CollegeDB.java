package org.example;

import java.sql.*;
import java.util.ArrayList;

public class CollegeDB {

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:college.db");
    }

    public static String[] getColumns(String table) {
        switch (table) {
            case "Student":
                return new String[]{"FirstName", "LastName", "Major", "GPA"};
            case "Faculty":
                return new String[]{"FirstName", "LastName", "Department"};
            case "Course":
                return new String[]{"Department", "Number", "Title", "Credits"};
            case "Section":
                return new String[]{"CourseID", "FacultyID", "Semester",
                        "Day", "StartTime", "EndTime", "Modality"};
            case "Enrollment":
                return new String[]{"SectionID", "StudentID", "Grade"};
            default:
                throw new IllegalArgumentException("Invalid table");
        }
    }

    public static ArrayList<String> read(String table) throws SQLException {
        ArrayList<String> records = new ArrayList<>();
        String[] columns = getColumns(table);

        try (Connection db = getConnection();
             Statement stmt = db.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM " + table)) {

            while (rs.next()) {
                String row = "ID: " + rs.getInt("ID");

                for (String column : columns) {
                    row += " | " + column + ": " + rs.getString(column);
                }
                records.add(row);
            }
        }
        return records;
    }

    public static void add(String table, String[] values) throws SQLException {
        String[] columns = getColumns(table);
        checkValues(columns, values);

        String sql = "INSERT INTO " + table + " (" +
                String.join(", ", columns) + ") VALUES (" +
                "?,".repeat(columns.length - 1) + "?)";

        try (Connection db = getConnection();
             PreparedStatement stmt = db.prepareStatement(sql)) {

            setValues(stmt, values);
            stmt.executeUpdate();
        }
    }

    public static void update(String table, int id, String[] values) throws SQLException {
        String[] columns = getColumns(table);
        checkValues(columns, values);

        String sql = "UPDATE " + table + " SET ";

        for (String column : columns) {
            sql += column + "=?,";
        }

        sql = sql.substring(0, sql.length() - 1) + " WHERE ID=?";

        try (Connection db = getConnection();
             PreparedStatement stmt = db.prepareStatement(sql)) {

            setValues(stmt, values);
            stmt.setInt(values.length + 1, id);

            if (stmt.executeUpdate() == 0)
                throw new SQLException("Record not found.");
        }
    }

    public static void delete(int id) throws SQLException {
        try (Connection db = getConnection();
             PreparedStatement stmt = db.prepareStatement(
                     "DELETE FROM Enrollment WHERE ID=?")) {

            stmt.setInt(1, id);

            if (stmt.executeUpdate() == 0)
                throw new SQLException("Enrollment not found.");
        }
    }

    private static void setValues(PreparedStatement stmt, String[] values)
            throws SQLException {

        for (int i = 0; i < values.length; i++) {
            String value = values[i].trim();

            if (value.isEmpty())
                stmt.setNull(i + 1, Types.NULL);
            else
                stmt.setString(i + 1, value);
        }
    }

    private static void checkValues(String[] columns, String[] values) {
        if (values == null || values.length != columns.length)
            throw new IllegalArgumentException("Invalid information.");

        for (int i = 0; i < values.length; i++) {
            if (values[i] == null)
                throw new IllegalArgumentException(columns[i] + " is missing.");
        }
    }
}