/*
CSE 412 - Group 34 Project
Alfonso Barrera, John Ixcoy, Sultan Almotiri 

Database file that determines manual or saved configuration, depending on user choice.
*/
package org.example;

import java.io.Console;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.Scanner;

public class Database {

    // returns connection to main upon a succesful manual or saved configuration.
    public static Connection connect(Scanner scanner) {

        while (true) {
            System.out.println("\n--- Database Connection ---");
            System.out.println("1. Connect using saved configuration");
            System.out.println("2. Connect manually");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        return connectFromProperties();
                    }
                    case "2" -> {
                        return connectManually(scanner);
                    }
                    case "0" -> {
                        return null;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("Database connection failed.");
                System.out.println(e.getMessage());
            } catch (IOException e) {
                System.out.println("Unable to read db.properties.");
                System.out.println("Please connect manually or check your configuration file.");
            }
        }
    }

    private static Connection connectFromProperties() throws SQLException, IOException {

        Properties properties = new Properties();

        try (FileInputStream input = new FileInputStream("db.properties")) {
            properties.load(input);
        }

        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.user");
        String password = properties.getProperty("db.password");

        if (url == null || username == null || password == null) {
            throw new SQLException("Missing connection settings in db.properties.");
        }

        return DriverManager.getConnection(url, username, password);
    }

    private static Connection connectManually(Scanner scanner) throws SQLException {

        System.out.println("\nDatabase Configuration");

        String host = prompt(scanner, "Host", "localhost");
        String port = prompt(scanner, "Port", "5432");
        String database = prompt(scanner, "Database", "CSE412_Group34");
        String username = prompt(scanner, "Username", "postgres");

        String password;
        Console console = System.console();

        if (console != null) {
            password = new String(console.readPassword("Password: "));
        } else {
            System.out.print("Password (visible): ");
            password = scanner.nextLine();
        }

        String url = "jdbc:postgresql://" + host + ":" + port + "/" + database;

        return DriverManager.getConnection(url, username, password);
    }

    private static String prompt(Scanner scanner, String label, String defaultValue) {

        System.out.print(label + " [" + defaultValue + "]: ");
        String input = scanner.nextLine().trim();

        return input.isEmpty() ? defaultValue : input;
    }
}
