import service.UserService;
import exception.AuthenticationException;
import util.DBConnection;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.Scanner;
import model.User;

public class Main {

    public static void main(String[] args) {

        createUsersTable();

        UserService userService = new UserService();
        Scanner scanner = new Scanner(System.in);

        try {
            System.out.println("=== User Registration ===");

            System.out.print("Enter user ID: ");
            int id = Integer.parseInt(scanner.nextLine());

            System.out.print("Enter username: ");
            String username = scanner.nextLine();

            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            System.out.print("Enter role (USER / ADMIN): ");
            String role = scanner.nextLine();

            userService.registerUser(id, username, password, role);
            System.out.println("Registration successful.\n");

            System.out.println("=== Login ===");

            System.out.print("Enter username: ");
            String loginUsername = scanner.nextLine();

            System.out.print("Enter password: ");
            String loginPassword = scanner.nextLine();

            User loggedInUser = userService.login(loginUsername, loginPassword);

            System.out.println("\nLogin successful!");
            System.out.println("Welcome, " + loggedInUser.getUsername()
                    + " (" + loggedInUser.getRole() + ")");

        } catch (AuthenticationException e) {
            System.out.println("Login failed: " + e.getMessage());
        }catch (NumberFormatException e) {
            System.out.println("User ID must be a number.");

        }

         catch (IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());

        } catch (SQLException e) {
            System.out.println("Database error occurred.");

        } finally {
            scanner.close();
        }
    }

    private static void createUsersTable() {
        String sql = """
                CREATE TABLE users (
                    id INT PRIMARY KEY,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password_hash VARCHAR(256) NOT NULL,
                    role VARCHAR(20) NOT NULL
                )
                """;

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(sql);

        } catch (Exception e) {
            // Table already exists – safe to ignore
        }
    }
}
