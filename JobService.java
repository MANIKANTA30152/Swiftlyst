import java.sql.*;
import java.util.Scanner;

public class JobService {
    private Connection conn;
    private Scanner scanner;

    public JobService(Connection conn, Scanner scanner) {
        this.conn = conn;
        this.scanner = scanner;
    }

    public void postJob(int userId) {
        try {
            System.out.print("Enter Job Title: ");
            String title = scanner.nextLine();
            System.out.print("Enter Job Description: ");
            String desc = scanner.nextLine();
            System.out.print("Enter Location: ");
            String location = scanner.nextLine();

            String sql = "INSERT INTO jobs(title, description, location, posted_by) VALUES(?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, title);
            stmt.setString(2, desc);
            stmt.setString(3, location);
            stmt.setInt(4, userId);
            stmt.executeUpdate();

            System.out.println("Job posted successfully!\n");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void searchJobs() {
        try {
            System.out.print("Enter keyword to search jobs (title/description/location): ");
            String keyword = scanner.nextLine();

            String sql = "SELECT * FROM jobs WHERE title LIKE ? OR description LIKE ? OR location LIKE ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + keyword + "%");
            stmt.setString(2, "%" + keyword + "%");
            stmt.setString(3, "%" + keyword + "%");
            ResultSet rs = stmt.executeQuery();

            System.out.println("\n=== Available Jobs ===");
            System.out.printf("%-5s %-30s %-50s %-20s\n", "ID", "Title", "Description", "Location");
            System.out.println("----------------------------------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-5d %-30s %-50s %-20s\n", 
                    rs.getInt("id"), 
                    rs.getString("title"), 
                    rs.getString("description").substring(0, Math.min(rs.getString("description").length(), 45)) + "...", 
                    rs.getString("location"));
            }
            System.out.println();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void listAllJobs() {
        try {
            String sql = "SELECT * FROM jobs";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\n=== Available Jobs ===");
            System.out.printf("%-5s %-30s %-50s %-20s\n", "ID", "Title", "Description", "Location");
            System.out.println("----------------------------------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-5d %-30s %-50s %-20s\n", 
                    rs.getInt("id"), 
                    rs.getString("title"), 
                    rs.getString("description").substring(0, Math.min(rs.getString("description").length(), 45)) + "...", 
                    rs.getString("location"));
            }
            System.out.println();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void deleteJob(int jobId) {
        try {
            String sql = "DELETE FROM jobs WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, jobId);
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                System.out.println("Job deleted successfully!");
            } else {
                System.out.println("No job found with ID: " + jobId);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}