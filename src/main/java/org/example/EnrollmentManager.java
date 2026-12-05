/*
CSE 412 - Group 34 Project
Alfonso Barrera, John Ixcoy, Sultan Almotiri 

Enrollement file that handles multiple actions related to enrollment and student grades.
*/
package org.example;

import java.sql.*;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

public class EnrollmentManager {

    // returns all students and their enrolled courses. WHERE clauses appended to in different functions.
    private static final String ENROLLMENT_QUERY = """
            SELECT e.student_id, e.course_id,
                   s.first_name, s.last_name,
                   c.course_name, c.term, e.grade
            FROM enrolled e
            JOIN student s ON e.student_id = s.student_id
            JOIN course c ON e.course_id = c.course_id
            """;
    private final Connection connection;
    private final Scanner scanner;

    public EnrollmentManager(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // main menu funciton to determine user action
    public void menu() {
        boolean running = true;

        while (running) {
            System.out.println("\n==================================");
            System.out.println("  ENROLLMENT AND GRADE MANAGEMENT");
            System.out.println("==================================");
            System.out.println("1. Enroll Student in Course");
            System.out.println("2. View All Enrollments");
            System.out.println("3. View Student Grades");
            System.out.println("4. View Course Roster");
            System.out.println("5. Assign or Update Grade");
            System.out.println("6. Remove Enrollment");
            System.out.println("0. Return to Main Menu");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> { clearTerminal(); enrollStudent();    }
                    case "2" -> { clearTerminal(); viewEnrollments();  }
                    case "3" -> { clearTerminal(); viewStudentGrades();}
                    case "4" -> { clearTerminal(); viewCourseRoster(); }
                    case "5" -> { clearTerminal(); updateGrade();      }
                    case "6" -> { clearTerminal(); removeEnrollment(); }
                    case "0" -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("IDs and grades must be integers.");
            }
        }
	clearTerminal();
    }

    public static void clearTerminal() {
	System.out.print("\033[H\033[2J");
	System.out.flush();
    }

    private void enrollStudent() throws SQLException {
        System.out.println("\n--- Enroll Student in Course ---");

        System.out.println("\nSelect the student to enroll.");
        Integer studentId = selectStudent();

        if (studentId == null) {
            return;
        }

        System.out.println("\nSelect the course to enroll the student in.");
        Integer courseId = selectCourse();

        if (courseId == null) {
            return;
        }

        String sql = """
                INSERT INTO enrolled (student_id, course_id, grade)
                VALUES (?, ?, NULL)
                ON CONFLICT (student_id, course_id) DO NOTHING
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.setInt(2, courseId);

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Student enrolled successfully!");
                System.out.println("Grade: Not assigned");
            } else {
                System.out.println("Student is already enrolled in this course.");
            }
        }
    }

    private void viewEnrollments() throws SQLException {
        System.out.println("\n--- All Enrollments ---");

        printEnrollments("", null);
    }

    private void viewStudentGrades() throws SQLException {
        System.out.println("\n--- View Student Grades ---");

        System.out.println("\nSelect a student to view their courses and grades.");
        Integer studentId = selectStudent();

        if (studentId == null) {
            return;
        }

        System.out.println("\n--- Student Grades ---");

        printEnrollments("WHERE e.student_id = ?", studentId);
    }

    private void viewCourseRoster() throws SQLException {
        System.out.println("\n--- View Course Roster ---");

        System.out.println("\nSelect a course to view its enrolled students.");
        Integer courseId = selectCourse();

        if (courseId == null) {
            return;
        }

        System.out.println("\n--- Course Roster ---");

        printEnrollments("WHERE e.course_id = ?", courseId);
    }

    private void updateGrade() throws SQLException {
        System.out.println("\n--- Assign or Update Grade ---");

        Enrollment enrollment = selectEnrollment();

        if (enrollment == null) {
            return;
        }

        displayEnrollment(enrollment);

        System.out.println("\nEnter a grade between 0 and 100.");
        System.out.println("Enter NULL to clear the grade.");
        System.out.println("Press Enter to retain the current grade.");

        System.out.print("New Grade [" + formatGrade(enrollment.grade()) + "]: ");
        String input = scanner.nextLine().trim();

        if (input.isEmpty()) {
            System.out.println("Grade unchanged.");
            return;
        }

        Integer grade = null;

        if (!input.equalsIgnoreCase("NULL")) {
            grade = Integer.parseInt(input);

            if (grade < 0 || grade > 100) {
                System.out.println("Grade must be between 0 and 100.");
                return;
            }
        }

        String sql = """
                UPDATE enrolled
                SET grade = ?
                WHERE student_id = ? AND course_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            if (grade == null) {
                statement.setNull(1, Types.INTEGER);
            } else {
                statement.setInt(1, grade);
            }

            statement.setInt(2, enrollment.studentId());
            statement.setInt(3, enrollment.courseId());

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Grade updated successfully!");
                System.out.println("Grade: " + formatGrade(grade));
            } else {
                System.out.println("Enrollment not found.");
            }
        }
    }

    private void removeEnrollment() throws SQLException {
        System.out.println("\n--- Remove Enrollment ---");

        Enrollment enrollment = selectEnrollment();

        if (enrollment == null) {
            return;
        }

        displayEnrollment(enrollment);

        System.out.println("\nRemoving this enrollment will also remove its grade.");
        System.out.print("Confirm removal (y/n): ");

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("y")) {
            System.out.println("Removal cancelled.");
            return;
        }

        String sql = """
                DELETE FROM enrolled
                WHERE student_id = ? AND course_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, enrollment.studentId());
            statement.setInt(2, enrollment.courseId());

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Enrollment removed successfully!");
            } else {
                System.out.println("Enrollment not found.");
            }
        }
    }

    private boolean printEnrollments(String condition, Integer id) throws SQLException {

        String sql = ENROLLMENT_QUERY + "\n" + condition + "\nORDER BY e.student_id, e.course_id";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            if (id != null) {
                statement.setInt(1, id);
            }

            try (ResultSet results = statement.executeQuery()) {

                System.out.printf("%-12s %-25s %-10s %-38s %-15s %-15s%n", "Student ID", "Student Name", "Course ID", "Course Name", "Term", "Grade");

                System.out.println("-".repeat(120));

                boolean found = false;

                while (results.next()) {
                    found = true;

                    System.out.printf("%-12d %-25s %-10d %-38s %-15s %-15s%n", results.getInt("student_id"), results.getString("first_name") + " " + results.getString("last_name"), results.getInt("course_id"), results.getString("course_name"), results.getString("term"), formatGrade(results.getObject("grade", Integer.class)));
                }

                if (!found) {
                    System.out.println("No enrollments found.");
                }

                return found;
            }
        }
    }

    private Enrollment selectEnrollment() throws SQLException {
        System.out.println("\nSelect an enrollment using its Student ID and Course ID.");

        if (!printEnrollments("", null)) {
            return null;
        }

        System.out.print("\nStudent ID: ");
        int studentId = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Course ID: ");
        int courseId = Integer.parseInt(scanner.nextLine().trim());

        String sql = ENROLLMENT_QUERY + "\nWHERE e.student_id = ? AND e.course_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.setInt(2, courseId);

            try (ResultSet results = statement.executeQuery()) {

                if (results.next()) {
                    return new Enrollment(results.getInt("student_id"), results.getString("first_name") + " " + results.getString("last_name"), results.getInt("course_id"), results.getString("course_name"), results.getString("term"), results.getObject("grade", Integer.class));
                }
            }
        }

        System.out.println("Enrollment not found.");
        return null;
    }

    private void displayEnrollment(Enrollment enrollment) {
        System.out.println("\n--- Selected Enrollment ---");
        System.out.println("Student ID: " + enrollment.studentId());
        System.out.println("Student Name: " + enrollment.studentName());
        System.out.println("Course ID: " + enrollment.courseId());
        System.out.println("Course Name: " + enrollment.courseName());
        System.out.println("Term: " + enrollment.term());
        System.out.println("Grade: " + formatGrade(enrollment.grade()));
    }

    private Integer selectStudent() throws SQLException {

        String sql = """
                SELECT student_id AS id,
                       first_name || ' ' || last_name AS name
                FROM student
                ORDER BY student_id
                """;

        return selectRecord("Student", sql);
    }

    private Integer selectCourse() throws SQLException {

        String sql = """
                SELECT course_id AS id,
                       course_name || ' (' || term || ')' AS name
                FROM course
                ORDER BY course_id
                """;

        return selectRecord("Course", sql);
    }

    private Integer selectRecord(String label, String sql) throws SQLException {

        System.out.println("\n--- Available " + label + "s ---");

        Set<Integer> availableIds = new HashSet<>();

        try (PreparedStatement statement = connection.prepareStatement(sql); ResultSet results = statement.executeQuery()) {

            System.out.printf("%-12s %-55s%n", label + " ID", label + " Name");

            System.out.println("-".repeat(68));

            while (results.next()) {
                int id = results.getInt("id");

                availableIds.add(id);

                System.out.printf("%-12d %-55s%n", id, results.getString("name"));
            }
        }

        if (availableIds.isEmpty()) {
            System.out.println("No " + label.toLowerCase() + " records available.");
            return null;
        }

        System.out.print("\n" + label + " ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        if (!availableIds.contains(id)) {
            System.out.println(label + " not found.");
            return null;
        }

        return id;
    }

    private String formatGrade(Integer grade) {
        return grade == null ? "Not assigned" : String.valueOf(grade);
    }

    private record Enrollment(int studentId, String studentName, int courseId, String courseName, String term,
                              Integer grade) {
    }
}
