import java.sql.*;
import java.util.Scanner;

public class JobPortalApp {
    public static void main(String[] args) {
        try {
            Connection conn = DBConnection.getConnection();
            Scanner scanner = new Scanner(System.in);
            
            UserService userService = new UserService(conn, scanner);
            JobService jobService = new JobService(conn, scanner);
            ApplicationService appService = new ApplicationService(conn, scanner);
            
            System.out.println("==== Job Portal Application ====");
            
            User currentUser = null;
            
            while (true) {
                if (currentUser == null) {
                    System.out.println("\n1. Register");
                    System.out.println("2. Login");
                    System.out.println("3. Exit");
                    System.out.print("Enter choice: ");
                    int choice = scanner.nextInt();
                    scanner.nextLine(); // consume newline

                    switch (choice) {
                        case 1 -> userService.registerUser();
                        case 2 -> currentUser = userService.loginUser();
                        case 3 -> {
                            System.out.println("Exiting application...");
                            conn.close();
                            System.exit(0);
                        }
                        default -> System.out.println("Invalid choice. Try again.\n");
                    }
                } else {
                    if (currentUser.getRole().equals("ADMIN")) {
                        System.out.println("\n=== ADMIN MENU ===");
                        System.out.println("1. Post Job");
                        System.out.println("2. Search Jobs");
                        System.out.println("3. List All Jobs");
                        System.out.println("4. Delete Job");
                        System.out.println("5. List Users");
                        System.out.println("6. Delete User");
                        System.out.println("7. Promote User");
                        System.out.println("8. Demote User");
                        System.out.println("9. View All Applications");
                        System.out.println("10. Update Application Status");
                        System.out.println("11. Logout");
                        System.out.print("Enter choice: ");
                        int choice = scanner.nextInt();
                        scanner.nextLine(); // consume newline

                        switch (choice) {
                            case 1 -> jobService.postJob(currentUser.getId());
                            case 2 -> jobService.searchJobs();
                            case 3 -> jobService.listAllJobs();
                            case 4 -> {
                                System.out.print("Enter Job ID to delete: ");
                                int jobId = scanner.nextInt();
                                scanner.nextLine(); // consume newline
                                jobService.deleteJob(jobId);
                            }
                            case 5 -> userService.listUsers(currentUser);
                            case 6 -> {
                                System.out.print("Enter User ID to delete: ");
                                int userId = scanner.nextInt();
                                scanner.nextLine(); // consume newline
                                userService.deleteUser(userId, currentUser.getId());
                            }
                            case 7 -> {
                                System.out.print("Enter User ID to promote: ");
                                int promoteId = scanner.nextInt();
                                scanner.nextLine(); // consume newline
                                userService.promoteUser(promoteId);
                            }
                            case 8 -> {
                                System.out.print("Enter User ID to demote: ");
                                int demoteId = scanner.nextInt();
                                scanner.nextLine(); // consume newline
                                userService.demoteUser(demoteId, currentUser.getId());
                            }
                            case 9 -> appService.viewAllApplications();
                            case 10 -> appService.updateApplicationStatus();
                            case 11 -> currentUser = null;
                            default -> System.out.println("Invalid choice. Try again.\n");
                        }
                    } else {
                        System.out.println("\n=== USER MENU ===");
                        System.out.println("1. Search Jobs");
                        System.out.println("2. List All Jobs");
                        System.out.println("3. Apply for Job");
                        System.out.println("4. View My Applications");
                        System.out.println("5. Logout");
                        System.out.print("Enter choice: ");
                        int choice = scanner.nextInt();
                        scanner.nextLine(); // consume newline

                        switch (choice) {
                            case 1 -> jobService.searchJobs();
                            case 2 -> jobService.listAllJobs();
                            case 3 -> appService.applyForJob(currentUser.getId());
                            case 4 -> appService.viewMyApplications(currentUser.getId());
                            case 5 -> currentUser = null;
                            default -> System.out.println("Invalid choice. Try again.\n");
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}