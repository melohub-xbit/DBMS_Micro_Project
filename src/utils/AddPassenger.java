package utils;
import java.sql.*;

public class AddPassenger {
    public static void addPassenger(Connection conn, Statement stmt, String name, String email, String phone, String dob, int age) {
        ResultSet rs;

        try {
            System.out.println("\n=== Add Passenger ===");
            // check if a passenger with given email + phone exists
            rs = stmt.executeQuery("SELECT * FROM users WHERE email = '" + email + "' AND phone = '" + phone + "'");
            if (rs.next()) {
                System.out.println("Passenger with given email and phone already exists.");
                System.out.println("Passenger email and phone together must be unique.");
                return;
            }
            // get count of users
            rs = stmt.executeQuery("SELECT MAX(user_id) AS max_id FROM users");
            int p_id = 0;
            while (rs.next()) {
                p_id = rs.getInt("max_id");
            }
            p_id++;

            // insert passenger into users table, with p_id as user_id
            stmt.executeUpdate("INSERT INTO users (user_id, name, email, phone, dob, age) VALUES (" + p_id + ", '" + name + "', '" + email + "', '" + phone + "', '" + dob + "', " + age + ")");
            System.out.println("Passenger added successfully.");
            System.out.println("-".repeat(50));

        } catch (SQLException se) {
            se.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
