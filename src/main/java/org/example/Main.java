package org.example;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class Main {

    static JFrame window = new JFrame("College Database");
    static JTextArea output = new JTextArea();
    static JComboBox<String> tables = new JComboBox<>(
            new String[]{"Student", "Faculty", "Course", "Section", "Enrollment"});

    public static void main(String[] args) {
        window.setSize(700, 400);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.add(tables);

        for (String action : new String[]{"Add", "View", "Update", "Delete"}) {
            JButton button = new JButton(action);
            panel.add(button);
            button.addActionListener(e -> runAction(action));
        }

        window.add(panel, BorderLayout.NORTH);
        output.setEditable(false);
        window.add(new JScrollPane(output), BorderLayout.CENTER);

        tables.addActionListener(e -> showRecords());

        window.setLocationRelativeTo(null);
        window.setVisible(true);
        showRecords();
    }

    static String[] getInput(String table) {
        String[] columns = CollegeDB.getColumns(table);
        String[] values = new String[columns.length];

        for (int i = 0; i < columns.length; i++) {
            String value = JOptionPane.showInputDialog("Enter " + columns[i]);

            if (value == null) return null;
            values[i] = value.trim();
        }
        return values;
    }

    static void runAction(String action) {
        String table = (String) tables.getSelectedItem();

        try {
            if (action.equals("View")) {
                showRecords();
                return;
            }

            if (action.equals("Delete") && !table.equals("Enrollment")) {
                throw new IllegalArgumentException("Only enrollment can be deleted.");
            }

            int id = 0;

            if (action.equals("Update") || action.equals("Delete")) {
                String input = JOptionPane.showInputDialog("Enter ID");
                if (input == null) return;
                id = Integer.parseInt(input.trim());
                if (id <= 0) throw new IllegalArgumentException("Invalid ID.");
            }

            if (action.equals("Delete")) {
                int answer = JOptionPane.showConfirmDialog(
                        window, "Delete this enrollment?");

                if (answer != JOptionPane.YES_OPTION) return;
                CollegeDB.delete(id);
            } else {
                String[] values = getInput(table);
                if (values == null) return;

                if (action.equals("Add"))
                    CollegeDB.add(table, values);
                else
                    CollegeDB.update(table, id, values);
            }

            JOptionPane.showMessageDialog(window, "Done!");
            showRecords();

        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(window,
                    e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void showRecords() {
        try {
            String table = (String) tables.getSelectedItem();
            output.setText("");

            for (String record : CollegeDB.read(table)) {
                output.append(record + "\n\n");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(window, e.getMessage());
        }
    }
}