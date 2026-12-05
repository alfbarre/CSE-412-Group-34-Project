/*
CSE 412 - Group 34 Project
Alfonso Barrera, John Ixcoy, Sultan Almotiri 

Hanles Student management actions
*/
package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class StudentManager {

    private final Connection connection;
    private final Scanner scanner;

    public StudentManager(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // main function to determine user action
    public void menu() {
        boolean running = true;

        while (running) {
            System.out.println("\n==============================");
            System.out.println("      STUDENT MANAGEMENT");
            System.out.println("==============================");
            System.out.println("1. Add Student");
            System.out.println("2. View Students");
            System.out.println("3. Update Student");
            System.out.println("4. Delete Student");
            System.out.println("0. Return to Main Menu");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> { clearTerminal(); addStudent(); }
                    case "2" -> { clearTerminal(); viewStudents(); }
                    case "3" -> { clearTerminal(); updateStudent(); }
                    case "4" -> { clearTerminal(); deleteStudent(); }
                    case "0" -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Student ID must be an integer.");
            }
        }
	clearTerminal();
    }

    public static void clearTerminal() {
	System.out.print("\033[H\033[2J");
	System.out.flush();
    }
    
    private void addStudent() throws SQLException {
        System.out.println("\n--- Add Student ---");

        System.out.print("First Name: ");
        String firstName = scanner.nextLine().trim();

        System.out.print("Last Name: ");
        String lastName = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        String sql = """
                INSERT INTO student
                (student_id, first_name, last_name, email)
                SELECT COALESCE(MAX(student_id), 0) + 1, ?, ?, ?
                FROM student
                RETURNING student_id
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, email);

            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    System.out.println("Student added successfully!");
                    System.out.println("Assigned Student ID: " + results.getInt("student_id"));
                }
            }
        }
    }

    private void viewStudents() throws SQLException {
        System.out.println("\n--- Student Records ---");

        String sql = """
                SELECT student_id, first_name, last_name, email
                FROM student
                ORDER BY student_id
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql); ResultSet results = statement.executeQuery()) {

            System.out.printf("%-12s %-20s %-20s %-30s%n", "Student ID", "First Name", "Last Name", "Email");

            System.out.println("-".repeat(85));

            while (results.next()) {
                System.out.printf("%-12d %-20s %-20s %-30s%n", results.getInt("student_id"), results.getString("first_name"), results.getString("last_name"), results.getString("email"));
            }
        }
    }

    private void updateStudent() throws SQLException {
        System.out.println("\n--- Update Student ---");

        viewStudents();

        System.out.print("\nStudent ID: ");
        int studentId = Integer.parseInt(scanner.nextLine().trim());

        Student student = findStudent(studentId);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        displayStudent(student);

        System.out.println("\nPress Enter to retain an existing value.");

        String firstName = prompt("First Name", student.firstName());
        String lastName = prompt("Last Name", student.lastName());
        String email = prompt("Email", student.email());

        String sql = """
                UPDATE student
                SET first_name = ?, last_name = ?, email = ?
                WHERE student_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, email);
            statement.setInt(4, studentId);

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Student updated successfully!");
            } else {
                System.out.println("Student not found.");
            }
        }
    }

    private void deleteStudent() throws SQLException {
        System.out.println("\n--- Delete Student ---");

        viewStudents();

        System.out.print("\nStudent ID: ");
        int studentId = Integer.parseInt(scanner.nextLine().trim());

        Student student = findStudent(studentId);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        displayStudent(student);

        System.out.print("\nConfirm deletion (y/n): ");
        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        String sql = """
                DELETE FROM student
                WHERE student_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Student deleted successfully!");
            } else {
                System.out.println("Student not found.");
            }
        }
    }

    private Student findStudent(int studentId) throws SQLException {
        String sql = """
                SELECT student_id, first_name, last_name, email
                FROM student
                WHERE student_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return new Student(results.getInt("student_id"), results.getString("first_name"), results.getString("last_name"), results.getString("email"));
                }
            }
        }

        return null;
    }

    private void displayStudent(Student student) {
        System.out.println("\n--- Selected Student ---");
        System.out.println("Student ID: " + student.id());
        System.out.println("First Name: " + student.firstName());
        System.out.println("Last Name: " + student.lastName());
        System.out.println("Email: " + student.email());
    }

    private String prompt(String label, String defaultValue) {
        System.out.print(label + " [" + defaultValue + "]: ");
        String input = scanner.nextLine().trim();

        return input.isEmpty() ? defaultValue : input;
    }

    private record Student(int id, String firstName, String lastName, String email) {
    }
}
