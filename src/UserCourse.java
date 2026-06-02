import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;


public class UserCourse {
    private static Connection connection;
    private static Scanner scanner;

    public UserCourse(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }


    public void showUserCourse(String email) {
        String query = "SELECT u.full_name, c.course_name, c.course_fee " +
                "FROM user u " +
                "INNER JOIN user_courses uc ON u.email = uc.email " +
                "INNER JOIN courses c ON uc.course_id = c.course_id " +
                "WHERE u.email = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, email);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("Name: " + rs.getString("full_name"));
                System.out.println("Course: " + rs.getString("course_name"));
                System.out.println("Fee: ₹" + rs.getDouble("course_fee"));
            } else {
                System.out.println("You have not enrolled in any course!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    public void enrollCourse(String email) {
        System.out.println("Available Courses:");
        System.out.println("1. Basic Banking Course");
        System.out.println("2. Digital Payments Training");
        System.out.println("3. Loan Management Course");
        System.out.print("Enter course ID: ");
        int id = scanner.nextInt();

        String query = "INSERT INTO user_courses (email, course_id) VALUES (?, ?)";

        try {
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, email);
            stmt.setInt(2, id);

            if (stmt.executeUpdate() > 0) {
                System.out.println("Course enrolled successfully!");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

}
