import java.sql.*;
import java.util.Scanner;

public class UserService {
    private Connection conn;
    private Scanner scanner;

    public UserService(Connection conn, Scanner scanner) {
        this.conn = conn;
        this.scanner = scanner;
    }

    public void registerUser() {
        try {
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            // Check if username already exists
            String checkSql = "SELECT * FROM users WHERE username = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                System.out.println("Username already exists. Please choose another one.");
                return;
            }

            // Hash password before storing
            String hashedPassword = PasswordHasher.hashPassword(password);

            String sql = "INSERT INTO users(username, password) VALUES(?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, hashedPassword);
            stmt.executeUpdate();

            System.out.println("User registered successfully!\n");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public User loginUser() {
        try {
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            String hashedPassword = PasswordHasher.hashPassword(password);

            String sql = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, hashedPassword);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // Reset failed attempts on successful login
                resetFailedAttempts(username);
                
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setRole(rs.getString("role"));
                System.out.println("Login successful! Welcome, " + username + "\n");
                return user;
            } else {
                // Increment failed attempts
                incrementFailedAttempts(username);
                System.out.println("Invalid credentials. Try again.\n");
                return null;
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    private void incrementFailedAttempts(String username) throws SQLException {
        String sql = "UPDATE users SET failed_attempts = failed_attempts + 1 WHERE username = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, username);
        stmt.executeUpdate();

        // Check if account should be locked
        String checkSql = "SELECT failed_attempts FROM users WHERE username = ?";
        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
        checkStmt.setString(1, username);
        ResultSet rs = checkStmt.executeQuery();
        
        if (rs.next() && rs.getInt("failed_attempts") >= 3) {
            String lockSql = "UPDATE users SET is_locked = TRUE WHERE username = ?";
            PreparedStatement lockStmt = conn.prepareStatement(lockSql);
            lockStmt.setString(1, username);
            lockStmt.executeUpdate();
            System.out.println("Account locked due to too many failed attempts. Contact admin.");
        }
    }

    private void resetFailedAttempts(String username) throws SQLException {
        String sql = "UPDATE users SET failed_attempts = 0, is_locked = FALSE WHERE username = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, username);
        stmt.executeUpdate();
    }

    public void listUsers(User currentUser) {
        try {
            String sql = "SELECT id, username, role FROM users";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\n=== Registered Users ===");
            System.out.printf("%-5s %-20s %-10s\n", "ID", "Username", "Role");
            System.out.println("--------------------------------");
            while (rs.next()) {
                System.out.printf("%-5d %-20s %-10s\n", 
                    rs.getInt("id"), 
                    rs.getString("username"), 
                    rs.getString("role"));
            }
            System.out.println();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void deleteUser(int userId, int currentAdminId) {
        try {
            // Prevent self-deletion
            if (userId == currentAdminId) {
                System.out.println("⚠️ You cannot delete yourself.");
                return;
            }

            String sql = "DELETE FROM users WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                System.out.println("User deleted successfully!");
            } else {
                System.out.println("No user found with ID: " + userId);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void promoteUser(int userId) {
        try {
            String sql = "UPDATE users SET role='ADMIN' WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                System.out.println("User promoted to ADMIN successfully!");
            } else {
                System.out.println("No user found with ID: " + userId);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void demoteUser(int userId, int currentAdminId) {
        try {
            // Prevent self-demotion
            if (userId == currentAdminId) {
                System.out.println("⚠️ You cannot demote yourself.");
                return;
            }

            // Count total admins
            String countSql = "SELECT COUNT(*) FROM users WHERE role='ADMIN'";
            Statement countStmt = conn.createStatement();
            ResultSet rs = countStmt.executeQuery(countSql);
            int adminCount = 0;
            if (rs.next()) {
                adminCount = rs.getInt(1);
            }

            // Check if this user is an Admin
            String roleSql = "SELECT role FROM users WHERE id=?";
            PreparedStatement roleStmt = conn.prepareStatement(roleSql);
            roleStmt.setInt(1, userId);
            ResultSet roleRs = roleStmt.executeQuery();

            if (roleRs.next() && roleRs.getString("role").equals("ADMIN")) {
                if (adminCount <= 1) {
                    System.out.println("⚠️ Cannot demote this user. At least one admin must remain.");
                    return;
                }
            }

            // Demote user
            String sql = "UPDATE users SET role='USER' WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                System.out.println("User demoted to USER successfully!");
            } else {
                System.out.println("No user found with ID: " + userId);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}