/*
CSE 412 - Group 34 Project
Alfonso Barrera, John Ixcoy, Sultan Almotiri 

Main file to handle conenction to database and show the start view.
*/
package org.example;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        System.out.println("Student Grade Manager");

        try (Scanner scanner = new Scanner(System.in); Connection connection = Database.connect(scanner)) {

            if (connection == null) {
                System.out.println("Goodbye!");
                return;
            }

            System.out.println("Database connected successfully!");

            StudentManager studentManager = new StudentManager(connection, scanner);

            InstructorManager instructorManager = new InstructorManager(connection, scanner);

            CourseManager courseManager = new CourseManager(connection, scanner);

            EnrollmentManager enrollmentManager = new EnrollmentManager(connection, scanner);

            boolean running = true;

            while (running) {
                System.out.println("\n==============================");
                System.out.println("    STUDENT GRADE MANAGER");
                System.out.println("==============================");
                System.out.println("1. Manage Students");
                System.out.println("2. Manage Instructors");
                System.out.println("3. Manage Courses");
                System.out.println("4. Manage Enrollments and Grades");
                System.out.println("0. Exit");
                System.out.print("Enter your choice: ");

                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1" -> { clearTerminal(); studentManager.menu(); }
                    case "2" -> { clearTerminal(); instructorManager.menu(); }
                    case "3" -> { clearTerminal(); courseManager.menu(); } 
                    case "4" -> { clearTerminal(); enrollmentManager.menu(); } 
                    case "0" -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            }

            System.out.println("Goodbye!");

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void clearTerminal() {
	System.out.print("\033[H\033[2J");
	System.out.flush();
    }
}
