/*
CSE 412 - Group 34 Project
Alfonso Barrera, John Ixcoy, Sultan Almotiri 

Handles course management view and functionality given user choice.
*/
package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class CourseManager {

    private final Connection connection;
    private final Scanner scanner;

    public CourseManager(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // main function to determine user action
    public void menu() {
        boolean running = true;

        while (running) {
            System.out.println("\n==============================");
            System.out.println("      COURSE MANAGEMENT");
            System.out.println("==============================");
            System.out.println("1. Add Course");
            System.out.println("2. View Courses");
            System.out.println("3. Update Course");
            System.out.println("4. Delete Course");
            System.out.println("0. Return to Main Menu");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> { clearTerminal(); addCourse();   }
                    case "2" -> { clearTerminal(); viewCourses(); }
                    case "3" -> { clearTerminal(); updateCourse();}
                    case "4" -> { clearTerminal(); deleteCourse();}
                    case "0" -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("ID must be an integer.");
            }
        }
	clearTerminal();
    }

    public static void clearTerminal() {
	System.out.print("\033[H\033[2J");
	System.out.flush();
    }

    private void addCourse() throws SQLException {
        System.out.println("\n--- Add Course ---");

        System.out.print("Course Name: ");
        String courseName = scanner.nextLine().trim();

        System.out.print("Term: ");
        String term = scanner.nextLine().trim();

        System.out.println("\nSelect an instructor to assign to this course.");
        viewInstructors();

        System.out.print("\nInstructor ID: ");
        int instructorId = Integer.parseInt(scanner.nextLine().trim());

        if (!instructorExists(instructorId)) {
            System.out.println("Instructor not found.");
            return;
        }

        String sql = """
                INSERT INTO course
                (course_id, course_name, term, instructor_id)
                SELECT COALESCE(MAX(course_id), 0) + 1, ?, ?, ?
                FROM course
                RETURNING course_id
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, courseName);
            statement.setString(2, term);
            statement.setInt(3, instructorId);

            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    System.out.println("Course added successfully!");
                    System.out.println("Assigned Course ID: " + results.getInt("course_id"));
                }
            }
        }
    }

    private void viewCourses() throws SQLException {
        System.out.println("\n--- Course Records ---");

        String sql = """
                SELECT c.course_id, c.course_name, c.term,
                       i.instructor_id, i.first_name, i.last_name
                FROM course c
                JOIN instructor i
                    ON c.instructor_id = i.instructor_id
                ORDER BY c.course_id
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql); ResultSet results = statement.executeQuery()) {

            System.out.printf("%-10s %-38s %-15s %-15s %-30s%n", "Course ID", "Course Name", "Term", "Instructor ID", "Instructor Name");

            System.out.println("-".repeat(112));

            while (results.next()) {
                System.out.printf("%-10d %-38s %-15s %-15d %-30s%n", results.getInt("course_id"), results.getString("course_name"), results.getString("term"), results.getInt("instructor_id"), results.getString("first_name") + " " + results.getString("last_name"));
            }
        }
    }

    private void updateCourse() throws SQLException {
        System.out.println("\n--- Update Course ---");

        viewCourses();

        System.out.print("\nCourse ID: ");
        int courseId = Integer.parseInt(scanner.nextLine().trim());

        Course course = findCourse(courseId);

        if (course == null) {
            System.out.println("Course not found.");
            return;
        }

        displayCourse(course);

        System.out.println("\nPress Enter to retain an existing value.");

        String courseName = prompt("Course Name", course.name());
        String term = prompt("Term", course.term());

        System.out.println("\nSelect an instructor to assign to this course, or press Enter to retain the current instructor.");
        viewInstructors();

        int instructorId = Integer.parseInt(prompt("Instructor ID", String.valueOf(course.instructorId())));

        if (!instructorExists(instructorId)) {
            System.out.println("Instructor not found.");
            return;
        }

        String sql = """
                UPDATE course
                SET course_name = ?, term = ?, instructor_id = ?
                WHERE course_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, courseName);
            statement.setString(2, term);
            statement.setInt(3, instructorId);
            statement.setInt(4, courseId);

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Course updated successfully!");
            } else {
                System.out.println("Course not found.");
            }
        }
    }

    private void deleteCourse() throws SQLException {
        System.out.println("\n--- Delete Course ---");

        viewCourses();

        System.out.print("\nCourse ID: ");
        int courseId = Integer.parseInt(scanner.nextLine().trim());

        Course course = findCourse(courseId);

        if (course == null) {
            System.out.println("Course not found.");
            return;
        }

        displayCourse(course);

        System.out.print("\nConfirm deletion (y/n): ");
        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        String sql = """
                DELETE FROM course
                WHERE course_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, courseId);

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Course deleted successfully!");
            } else {
                System.out.println("Course not found.");
            }
        }
    }

    private Course findCourse(int courseId) throws SQLException {
        String sql = """
                SELECT c.course_id, c.course_name, c.term,
                       i.instructor_id, i.first_name, i.last_name
                FROM course c
                JOIN instructor i
                    ON c.instructor_id = i.instructor_id
                WHERE c.course_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, courseId);

            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return new Course(results.getInt("course_id"), results.getString("course_name"), results.getString("term"), results.getInt("instructor_id"), results.getString("first_name") + " " + results.getString("last_name"));
                }
            }
        }

        return null;
    }

    private void displayCourse(Course course) {
        System.out.println("\n--- Selected Course ---");
        System.out.println("Course ID: " + course.id());
        System.out.println("Course Name: " + course.name());
        System.out.println("Term: " + course.term());
        System.out.println("Instructor ID: " + course.instructorId());
        System.out.println("Instructor Name: " + course.instructorName());
    }

    private void viewInstructors() throws SQLException {
        System.out.println("\n--- Available Instructors ---");

        String sql = """
                SELECT instructor_id, first_name, last_name
                FROM instructor
                ORDER BY instructor_id
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql); ResultSet results = statement.executeQuery()) {

            System.out.printf("%-15s %-20s %-20s%n", "Instructor ID", "First Name", "Last Name");

            System.out.println("-".repeat(57));

            while (results.next()) {
                System.out.printf("%-15d %-20s %-20s%n", results.getInt("instructor_id"), results.getString("first_name"), results.getString("last_name"));
            }
        }
    }

    private boolean instructorExists(int instructorId) throws SQLException {

        String sql = """
                SELECT instructor_id
                FROM instructor
                WHERE instructor_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, instructorId);

            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    private String prompt(String label, String defaultValue) {
        System.out.print(label + " [" + defaultValue + "]: ");
        String input = scanner.nextLine().trim();

        return input.isEmpty() ? defaultValue : input;
    }

    private record Course(int id, String name, String term, int instructorId, String instructorName) {
    }
}
