import java.sql.*;
import java.util.Scanner;

public class ApplicationService {
    private Connection conn;
    private Scanner scanner;

    public ApplicationService(Connection conn, Scanner scanner) {
        this.conn = conn;
        this.scanner = scanner;
    }

    public void applyForJob(int userId) {
        try {
            // List available jobs
            JobService jobService = new JobService(conn, scanner);
            jobService.listAllJobs();

            System.out.print("Enter Job ID to apply: ");
            int jobId = scanner.nextInt();
            scanner.nextLine(); // consume newline

            // Check if already applied
            String checkSql = "SELECT * FROM applications WHERE user_id=? AND job_id=?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, userId);
            checkStmt.setInt(2, jobId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                System.out.println("You have already applied for this job!");
                return;
            }

            String sql = "INSERT INTO applications(user_id, job_id) VALUES(?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setInt(2, jobId);
            stmt.executeUpdate();

            System.out.println("Application submitted successfully!\n");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void viewMyApplications(int userId) {
        try {
            String sql = "SELECT a.id, j.title, j.description, a.status, a.applied_on " +
                         "FROM applications a JOIN jobs j ON a.job_id = j.id " +
                         "WHERE a.user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\n=== Your Applications ===");
            System.out.printf("%-5s %-30s %-50s %-15s %-20s\n", "ID", "Title", "Description", "Status", "Applied On");
            System.out.println("------------------------------------------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-5d %-30s %-50s %-15s %-20s\n", 
                    rs.getInt("id"), 
                    rs.getString("title"), 
                    rs.getString("description").substring(0, Math.min(rs.getString("description").length(), 45)) + "...", 
                    rs.getString("status"),
                    rs.getTimestamp("applied_on").toString());
            }
            System.out.println();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void viewAllApplications() {
        try {
            String sql = "SELECT a.id, u.username, j.title, a.status, a.applied_on " +
                         "FROM applications a " +
                         "JOIN users u ON a.user_id = u.id " +
                         "JOIN jobs j ON a.job_id = j.id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\n=== All Applications ===");
            System.out.printf("%-5s %-20s %-30s %-15s %-20s\n", "ID", "Applicant", "Job Title", "Status", "Applied On");
            System.out.println("-------------------------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-5d %-20s %-30s %-15s %-20s\n", 
                    rs.getInt("id"), 
                    rs.getString("username"), 
                    rs.getString("title"), 
                    rs.getString("status"),
                    rs.getTimestamp("applied_on").toString());
            }
            System.out.println();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void updateApplicationStatus() {
        try {
            viewAllApplications();
            
            System.out.print("Enter Application ID to update: ");
            int appId = scanner.nextInt();
            scanner.nextLine(); // consume newline
            
            System.out.print("Enter new status (PENDING/SHORTLISTED/REJECTED/HIRED): ");
            String status = scanner.nextLine().toUpperCase();

            String sql = "UPDATE applications SET status=? WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, status);
            stmt.setInt(2, appId);
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                System.out.println("Application status updated successfully!");
            } else {
                System.out.println("No application found with ID: " + appId);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}