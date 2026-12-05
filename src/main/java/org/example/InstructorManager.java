/*
CSE 412 - Group 34 Project
Alfonso Barrera, John Ixcoy, Sultan Almotiri 

Hanldes all Instructor related actions.
*/
package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class InstructorManager {

    private final Connection connection;
    private final Scanner scanner;

    public InstructorManager(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // main function to determine user action
    public void menu() {
        boolean running = true;

        while (running) {
            System.out.println("\n==============================");
            System.out.println("    INSTRUCTOR MANAGEMENT");
            System.out.println("==============================");
            System.out.println("1. Add Instructor");
            System.out.println("2. View Instructors");
            System.out.println("3. Update Instructor");
            System.out.println("4. Delete Instructor");
            System.out.println("0. Return to Main Menu");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> { clearTerminal(); addInstructor(); }
                    case "2" -> { clearTerminal(); viewInstructors(); }
                    case "3" -> { clearTerminal(); updateInstructor(); }
                    case "4" -> { clearTerminal(); deleteInstructor(); }
                    case "0" -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Instructor ID must be an integer.");
            }
        }
	clearTerminal();
    }

    public static void clearTerminal() {
	System.out.print("\033[H\033[2J");
	System.out.flush();
    }

    private void addInstructor() throws SQLException {
        System.out.println("\n--- Add Instructor ---");

        System.out.print("First Name: ");
        String firstName = scanner.nextLine().trim();

        System.out.print("Last Name: ");
        String lastName = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        String sql = """
                INSERT INTO instructor
                (instructor_id, first_name, last_name, email)
                SELECT COALESCE(MAX(instructor_id), 0) + 1, ?, ?, ?
                FROM instructor
                RETURNING instructor_id
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, email);

            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    System.out.println("Instructor added successfully!");
                    System.out.println("Assigned Instructor ID: " + results.getInt("instructor_id"));
                }
            }
        }
    }

    private void viewInstructors() throws SQLException {
        System.out.println("\n--- Instructor Records ---");

        String sql = """
                SELECT instructor_id, first_name, last_name, email
                FROM instructor
                ORDER BY instructor_id
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql); ResultSet results = statement.executeQuery()) {

            System.out.printf("%-15s %-20s %-20s %-30s%n", "Instructor ID", "First Name", "Last Name", "Email");

            System.out.println("-".repeat(88));

            while (results.next()) {
                System.out.printf("%-15d %-20s %-20s %-30s%n", results.getInt("instructor_id"), results.getString("first_name"), results.getString("last_name"), results.getString("email"));
            }
        }
    }

    private void updateInstructor() throws SQLException {
        System.out.println("\n--- Update Instructor ---");

        viewInstructors();

        System.out.print("\nInstructor ID: ");
        int instructorId = Integer.parseInt(scanner.nextLine().trim());

        Instructor instructor = findInstructor(instructorId);

        if (instructor == null) {
            System.out.println("Instructor not found.");
            return;
        }

        displayInstructor(instructor);

        System.out.println("\nPress Enter to retain an existing value.");

        String firstName = prompt("First Name", instructor.firstName());
        String lastName = prompt("Last Name", instructor.lastName());
        String email = prompt("Email", instructor.email());

        String sql = """
                UPDATE instructor
                SET first_name = ?, last_name = ?, email = ?
                WHERE instructor_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, email);
            statement.setInt(4, instructorId);

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Instructor updated successfully!");
            } else {
                System.out.println("Instructor not found.");
            }
        }
    }

    private void deleteInstructor() throws SQLException {
        System.out.println("\n--- Delete Instructor ---");

        viewInstructors();

        System.out.print("\nInstructor ID: ");
        int instructorId = Integer.parseInt(scanner.nextLine().trim());

        Instructor instructor = findInstructor(instructorId);

        if (instructor == null) {
            System.out.println("Instructor not found.");
            return;
        }

        displayInstructor(instructor);

        System.out.print("\nConfirm deletion (y/n): ");
        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        String sql = """
                DELETE FROM instructor
                WHERE instructor_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, instructorId);

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Instructor deleted successfully!");
            } else {
                System.out.println("Instructor not found.");
            }
        }
    }

    private Instructor findInstructor(int instructorId) throws SQLException {

        String sql = """
                SELECT instructor_id, first_name, last_name, email
                FROM instructor
                WHERE instructor_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, instructorId);

            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return new Instructor(results.getInt("instructor_id"), results.getString("first_name"), results.getString("last_name"), results.getString("email"));
                }
            }
        }

        return null;
    }

    private void displayInstructor(Instructor instructor) {
        System.out.println("\n--- Selected Instructor ---");
        System.out.println("Instructor ID: " + instructor.id());
        System.out.println("First Name: " + instructor.firstName());
        System.out.println("Last Name: " + instructor.lastName());
        System.out.println("Email: " + instructor.email());
    }

    private String prompt(String label, String defaultValue) {
        System.out.print(label + " [" + defaultValue + "]: ");
        String input = scanner.nextLine().trim();

        return input.isEmpty() ? defaultValue : input;
    }

    private record Instructor(int id, String firstName, String lastName, String email) {
    }
}
