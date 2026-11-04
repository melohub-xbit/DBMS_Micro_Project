import java.io.FileWriter;
import java.sql.*;
import java.util.Scanner;

import utils.BookOneWay;
import utils.BookRoundTrip;


import java.time.LocalDate;
import java.time.Period;

public class FlyMelo {

   static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
   static final String DB_URL = "jdbc:mysql://localhost:3306/air_transport_booking_db";

   static final String USER = "root";
   static final String PASSWORD = System.getenv("FLYMELO_DB_PASSWORD");

   private static void displayFlightSearchResults(ResultSet rs) throws SQLException {
      boolean foundResults = false;
      
      System.out.println("\n=== Search Results ===");
      
      while (rs.next()) {
          foundResults = true;
          System.out.println("\n--- Flight Details ---");
          System.out.println("Flight ID: " + rs.getInt("flight_id"));
          System.out.println("Source: " + rs.getString("source_id"));
          System.out.println("Destination: " + rs.getString("destination_id"));
          System.out.println("Date: " + rs.getString("date"));
          System.out.println("Available Seats: " + rs.getInt("seats_available"));
          System.out.println("Price: Rs" + rs.getDouble("price"));
          System.out.println("Airline: " + rs.getString("airline_id"));
          System.out.println("Flight Class: " + rs.getString("type"));
          System.out.println("----------------------");
      }
      
      if (!foundResults) {
          System.out.println("No flights found matching your criteria.");
      }
  }
  
   public static void main(String[] args) {
      Connection conn = null;
      Statement stmt = null;
      Scanner scanner = new Scanner(System.in);

      
      try {
         Class.forName(JDBC_DRIVER);
      
         System.out.println("Connecting to database...");
         conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
         conn.setAutoCommit(true);
         
         System.out.println("Creating statement...");
         stmt = conn.createStatement();


         // int UserCount = 0;
         // int RegularUsers = 0;
         // int AirlineCounts = 0;
         // int TravelAgentCounts = 0;
         int CurrentUserID = -1;
         int CurrentUserType = -1;
         // int init_or_not;

         int flag_continue = 0;
         while (true) {
            
            if (flag_continue == 1) {
               break;
            }
            // Login or register
            System.out.println("1: Register as a new user\n2. Login to your account\n3. Login as Admin\n4. Exit");
            int login_or_reg = scanner.nextInt();
            scanner.nextLine();
   
            while (login_or_reg != 1 && login_or_reg != 2 && login_or_reg != 3) {
               System.out.println("Invalid input " + login_or_reg + ". Enter a valid choice");
               login_or_reg = scanner.nextInt();
               scanner.nextLine();
            }
            if (login_or_reg == 4) {
               System.out.println("Exiting...");
               break;
            }
   
            switch (login_or_reg) {
               case 1:
                  // Registration process
                  System.out.println("=== User Registration ===");
                  System.out.print("Enter your full name: ");
                  String name = scanner.nextLine();
                  
                  System.out.print("Enter your phone number: ");
                  String phone = scanner.nextLine();
                  
                  System.out.print("Enter your email: ");
                  String email = scanner.nextLine();
                  
                  System.out.print("Enter your date of birth (YYYY-MM-DD): ");
                  String dob = scanner.nextLine();
   
                  // check if email already exists
                  String check_email = "SELECT * FROM users WHERE email = '" + email + "'";
                  ResultSet rs = stmt.executeQuery(check_email);
                  if (rs.next()) {
                     System.out.println("Email already exists. Please try again.");
                     break;
                  }
                  
                  System.out.println("Select user type:");
                  System.out.println("1: Regular Customer");
                  System.out.println("2: Travel Agent");
                  System.out.println("3: Airline Staff");
                  int userTypeChoice = scanner.nextInt();
                  scanner.nextLine();               
                  String userType;
                  switch (userTypeChoice) {
                     case 1:
                        userType = "Regular";
                        // RegularUsers++;
                        CurrentUserType = 1;
                        break;
                     case 2:
                        userType = "TravelAgent";
                        // TravelAgentCounts++;
                        CurrentUserType = 2;
                        break;
                     case 3:
                        userType = "Airline";
                        // AirlineCounts++;
                        CurrentUserType = 3;
                        break;
                     default:
                        System.out.println("Invalid choice. Defaulting to Regular Customer.");
                        userType = "Regular";
                        // RegularUsers++;
                        CurrentUserType = 1;
                        break;
                  }
   
                  // UserCount++;
                  int id_to_use = 0;

                  // set id_to_use to the max id + 1 from users table
                  String selectMaxID = "SELECT MAX(user_id) FROM users";
                  ResultSet rs2 = stmt.executeQuery(selectMaxID);
                  if (rs2.next()) {
                     id_to_use = rs2.getInt(1) + 1;
                  }

                  System.out.println("User ID to use: " + id_to_use);

                  registerUser(scanner, conn, stmt, name, phone, email, dob, userTypeChoice, id_to_use);

                  if (CurrentUserType == 3) {
                     // select max airline_id from airlines table
                     String selectMaxAirlineID = "SELECT MAX(airline_id) AS mx FROM airlines";
                     ResultSet rsid = stmt.executeQuery(selectMaxAirlineID);
                     if (rsid.next()) {
                        CurrentUserID = rsid.getInt("mx") + 1;
                     }
                  }
                  else CurrentUserID = id_to_use;
   
                  System.out.println("*".repeat(50));
                  System.out.println("User logged in: " + CurrentUserID);
                  System.out.println("User Type: " + userType);
                  System.out.println("*".repeat(50));
                  flag_continue = 1;
                  break;
                  
                  case 2:
                     // Login process
                     System.out.println("=== User Login ===");
                     
                     System.out.println("Select user type:");
                     System.out.println("1: Regular Customer");
                     System.out.println("2: Travel Agent");
                     System.out.println("3: Airline Staff");
                     int loginUserType = scanner.nextInt();
                     scanner.nextLine();
                     
                     int loginUserID;
                     
                     if (loginUserType == 3) {
                        System.out.print("Enter your Airline ID: ");
                        loginUserID = scanner.nextInt();
                        scanner.nextLine();
                        
                        rs = stmt.executeQuery("SELECT * FROM airlines WHERE airline_id = " + loginUserID);
                        if (rs.next()) {
                           CurrentUserID = rs.getInt("airline_id");
                           CurrentUserType = 3;
                           System.out.println("Airline Staff logged in: " + CurrentUserID);
                           flag_continue = 1;
                        } else {
                           System.out.println("Invalid Airline ID. Please try again.");
                           flag_continue = 0;
                           break;
                        }
                     } else {
                        System.out.print("Enter your User ID: ");
                        loginUserID = scanner.nextInt();
                        scanner.nextLine();
                        
                        rs = stmt.executeQuery("SELECT * FROM users WHERE user_id = " + loginUserID + " AND user_type_choice = " + loginUserType);
                        if (rs.next()) {
                           CurrentUserID = rs.getInt("user_id");
                           CurrentUserType = loginUserType;
                           System.out.println("User logged in: " + CurrentUserID);
                           flag_continue = 1;
                        } else {
                           System.out.println("Invalid User ID or type mismatch. Please try again.");
                           flag_continue = 0;
                           break;
                        }
                     }
                     
                     break;
               

                  case 3:
                     System.out.println("=== Admin Query Interface ===");
                     while (true) {
                        System.out.println("\n1. Execute SELECT query");
                        System.out.println("2. Execute UPDATE/INSERT/DELETE query");
                        System.out.println("3. Exit Admin Mode");
                        
                        int queryType = scanner.nextInt();
                        scanner.nextLine();
                        
                        if (queryType == 3) {
                           flag_continue = 1;
                           break;
                        }
                        
                        System.out.println("Enter your SQL query:");
                        String query = scanner.nextLine();
                        
                        if (queryType == 1) {
                           rs = stmt.executeQuery(query);
                           ResultSetMetaData rsmd = rs.getMetaData();
                           int columnsNumber = rsmd.getColumnCount();
                           
                           while (rs.next()) {
                                 for (int i = 1; i <= columnsNumber; i++) {
                                    System.out.print(rs.getString(i) + " | ");
                                 }
                                 System.out.println();
                           }
                        } else if (queryType == 2) {
                           int result = stmt.executeUpdate(query);
                           System.out.println("Query executed. " + result + " rows affected.");
                        }
                     }
                     break;
              
                  default:
                     break;
            }
         }   

         // Main menu
         
            while (true) {
                if (CurrentUserType == 1 || CurrentUserType == 2) { // Regular Users and Travel Agents
                    System.out.println("\n===== Flight Booking System =====");
                    System.out.println("1. Book a one-way Flight");
                    System.out.println("10. Book a round trip");
                    System.out.println("2. View Available Flights");
                    System.out.println("3. Flight Schedule Calendar");
                    System.out.println("4. Manage Bookings");
                    System.out.println("5. Payment Center");
                    System.out.println("6. Reports and History");
                    System.out.println("7. Airport Information");
                    System.out.println("11. Choose parameters for Flight Search");
                    System.out.println("8. Logout");
                    
                    int choice = scanner.nextInt();
                    scanner.nextLine();
                    ResultSet rs;
                    
                    switch (choice) {
                        case 1:
                           System.out.println("\n=== Book a One-Way Flight ===");
                           BookOneWay.bookoneway(scanner, conn, stmt, CurrentUserID, CurrentUserType);
                           break;
                            
                        case 2:
                           // show details of all flights that have seats available - flight_id, source_id, destination_id, date, price, seats_availble, type
                           System.out.println("\n=== View Available Flights ===");
                           String currentDate = "";
                           rs = stmt.executeQuery("SELECT * FROM flights WHERE seats_available > 0 ORDER BY date");

                           while (rs.next()) {
                              String flightDate = rs.getString("date");
                              
                              if (!flightDate.equals(currentDate)) {
                                 System.out.println("\n" + flightDate + " ==================");
                                 currentDate = flightDate;
                              }
                              
                              System.out.println(String.format("Flight %s: From ID-%d To ID-%d | Price: %d | Seats: %d | Type: %s",
                                 rs.getString("flight_id"),
                                 rs.getInt("source_id"),
                                 rs.getInt("destination_id"),
                                 rs.getInt("price"),
                                 rs.getInt("seats_available"),
                                 rs.getString("type")));
                           }
                           break;
                            
                        case 3:
                           // show all flights on the calendar from 
                           System.out.println("\n=== Flight Schedule ===");
                           String SchedCurrentDate = "";
                           rs = stmt.executeQuery("SELECT * FROM flights ORDER BY date");
                           while (rs.next()) {
                              String flightDate = rs.getString("date");
                              
                              if (!flightDate.equals(SchedCurrentDate)) {
                                 System.out.println("\n" + flightDate + " ==================");
                                 SchedCurrentDate = flightDate;
                              }
                              
                              System.out.println(String.format("Flight %s: From ID-%d To ID-%d | Price: %d | Seats: %d | Type: %s",
                                 rs.getString("flight_id"),
                                 rs.getInt("source_id"),
                                 rs.getInt("destination_id"),
                                 rs.getInt("price"),
                                 rs.getInt("seats_available"),
                                 rs.getString("type")));
                           }
                           break;
                            
                        case 4:
                           System.out.println("\n=== Manage Bookings Made by User ===");
                           ResultSet passengerBookingsRs = stmt.executeQuery("SELECT * FROM passenger_bookings WHERE booked_by_id = " + CurrentUserID);
                           
                           while (passengerBookingsRs.next()) {
                              int bookingId = passengerBookingsRs.getInt("booking_id");
                              
                              ResultSet bookingDetailsRs = stmt.executeQuery("SELECT * FROM bookings WHERE booking_id = " + bookingId);
                              while (bookingDetailsRs.next()) {
                                 System.out.println(String.format("\nBooking ID: %d", bookingId));
                                 System.out.println(String.format("Passenger ID: %d", bookingDetailsRs.getInt("user_id")));
                                 System.out.println(String.format("Flight ID: %d", bookingDetailsRs.getInt("flight_id")));
                                 System.out.println(String.format("Ticket Type: %s", bookingDetailsRs.getString("ticket_type")));
                                 System.out.println(String.format("Original Price: %.2f", bookingDetailsRs.getDouble("ticket_price")));
                                 System.out.println(String.format("Discount Applied: %.2f", bookingDetailsRs.getDouble("discount")));
                                 System.out.println(String.format("Final Price: %.2f", bookingDetailsRs.getDouble("final_price")));
                                 System.out.println("-".repeat(50));
                              }
                           }
                           break;
                            
                        case 5:
                           System.out.println("\n=== Payment Center ===");
                           // First show all bills
                           rs = stmt.executeQuery("SELECT * FROM bills WHERE booking_user_id = " + CurrentUserID);
                           System.out.println("\nBills for user:");
                           System.out.println("-".repeat(50));
                           while (rs.next()) {
                              System.out.println("Bill ID: " + rs.getInt("bill_id") + 
                                                " | Total Amount: " + rs.getDouble("total_price") + 
                                                " | Status: " + rs.getString("payment_status"));
                           }
                           
                           System.out.print("\nWould you like to pay any bills? (1 for yes, 0 for no): ");
                           int paymentChoice = scanner.nextInt();
                           scanner.nextLine();
                           
                           if (paymentChoice == 1) {
                              System.out.print("How many bills would you like to pay? ");
                              int num_bills = scanner.nextInt();
                              scanner.nextLine();
                              
                              int[] bill_ids = new int[num_bills];
                              for (int i = 0; i < num_bills; i++) {
                                 System.out.print("Enter Bill ID " + (i+1) + ": ");
                                 bill_ids[i] = scanner.nextInt();
                                 scanner.nextLine();
                              }
                              
                              for (int billId : bill_ids) {
                                 rs = stmt.executeQuery("SELECT * FROM bills WHERE bill_id = " + billId + 
                                                      " AND booking_user_id = " + CurrentUserID + 
                                                      " AND payment_status = 'Pending'");
                                 
                                 if (rs.next()) {
                                       stmt.executeUpdate("UPDATE bills SET payment_status = 'Paid' WHERE bill_id = " + billId);
                                       System.out.println("Payment successful for Bill ID: " + billId);
                                 } else {
                                       System.out.println("Invalid bill ID or bill already paid: " + billId);
                                 }
                              }
                           }
                        
                           break;
                        
                        case 6:
                           System.out.println("\n=== Report Center ===");
                           
                           // show all bookings
                           ResultSet booking_report_ids = stmt.executeQuery("SELECT * FROM passenger_bookings WHERE booked_by_id = " + CurrentUserID);
                              
                           while (booking_report_ids.next()) {
                              int bookingId = booking_report_ids.getInt("booking_id");
                              
                              ResultSet bookingDetailsRs = stmt.executeQuery("SELECT * FROM bookings WHERE booking_id = " + bookingId);
                              while (bookingDetailsRs.next()) {
                                 System.out.println(String.format("\nBooking ID: %d", bookingId));
                                 System.out.println(String.format("Passenger ID: %d", bookingDetailsRs.getInt("user_id")));
                                 System.out.println(String.format("Flight ID: %d", bookingDetailsRs.getInt("flight_id")));
                                 System.out.println(String.format("Ticket Type: %s", bookingDetailsRs.getString("ticket_type")));
                                 System.out.println(String.format("Original Price: %.2f", bookingDetailsRs.getDouble("ticket_price")));
                                 System.out.println(String.format("Discount Applied: %.2f", bookingDetailsRs.getDouble("discount")));
                                 System.out.println(String.format("Final Price: %.2f", bookingDetailsRs.getDouble("final_price")));
                                 System.out.println("-".repeat(50));
                              }
                           }

                           // ask if user wants to save any bookings to a file
                           System.out.print("\nWould you like to save any bookings to a file? (1 for yes, 0 for no): ");
                           int saveChoice = scanner.nextInt();
                           scanner.nextLine();

                           if (saveChoice == 0) {
                              break;
                           }
                           else {
                              // First show all available bookings
                              booking_report_ids = stmt.executeQuery("SELECT * FROM passenger_bookings WHERE booked_by_id = " + CurrentUserID);
                              while (booking_report_ids.next()) {
                                 int bookingId = booking_report_ids.getInt("booking_id");
                                 ResultSet bookingDetailsRs = stmt.executeQuery("SELECT * FROM bookings WHERE booking_id = " + bookingId);
                                 while (bookingDetailsRs.next()) {
                                       System.out.println(String.format("\nBooking ID: %d", bookingId));
                                       System.out.println(String.format("Passenger ID: %d", bookingDetailsRs.getInt("user_id")));
                                       System.out.println(String.format("Flight ID: %d", bookingDetailsRs.getInt("flight_id")));
                                       System.out.println(String.format("Ticket Type: %s", bookingDetailsRs.getString("ticket_type")));
                                       System.out.println(String.format("Original Price: %.2f", bookingDetailsRs.getDouble("ticket_price")));
                                       System.out.println(String.format("Discount Applied: %.2f", bookingDetailsRs.getDouble("discount")));
                                       System.out.println(String.format("Final Price: %.2f", bookingDetailsRs.getDouble("final_price")));
                                       System.out.println("-".repeat(50));
                                 }
                              }

                              // Ask user for booking ID to save
                              while (true) {
                                 System.out.print("Enter the booking ID to save to a file: -1 to exit: ");
                                 int bookingId = scanner.nextInt();
                                 scanner.nextLine();
                                 
                                 if (bookingId == -1) {
                                       break;
                                 }

                                 ResultSet booking_to_save = stmt.executeQuery("SELECT * FROM bookings WHERE booking_id = " + bookingId);
                                 if (booking_to_save.next()) {
                                       int passengerId = booking_to_save.getInt("user_id");
                                       int flightId = booking_to_save.getInt("flight_id");
                                       
                                       String fileName = String.format("reports/booking_%d_%d_%d.txt", bookingId, passengerId, flightId);
                                       FileWriter writer = new FileWriter(fileName);
                                       writer.write(String.format("Booking Details\n================\n"));
                                       writer.write(String.format("Booking ID: %d\n", bookingId));
                                       writer.write(String.format("Passenger ID: %d\n", passengerId));
                                       writer.write(String.format("Flight ID: %d\n", flightId));
                                       writer.write(String.format("Ticket Type: %s\n", booking_to_save.getString("ticket_type")));
                                       writer.write(String.format("Original Price: %.2f\n", booking_to_save.getDouble("ticket_price")));
                                       writer.write(String.format("Discount Applied: %.2f\n", booking_to_save.getDouble("discount")));
                                       writer.write(String.format("Final Price: %.2f\n", booking_to_save.getDouble("final_price")));
                                       writer.close();
                                       
                                       System.out.println("Report saved successfully to " + fileName);
                                 } else {
                                       System.out.println("Invalid booking ID. Please try again.");
                                 }
                              }
                           }

                           break;
                        
                        case 7:
                           System.out.println("\n===== Airport Information =====");
                           rs = stmt.executeQuery("SELECT * FROM airports");
                           
                           System.out.println("-".repeat(50));
                           
                           while (rs.next()) {
                              System.out.printf("ID: %d | City: %s | Name: %s | Code: %s | Country: %s\n",
                                 rs.getInt("airport_id"),
                                 rs.getString("city"),
                                 rs.getString("name"),
                                 rs.getString("code"),
                                 rs.getString("country"));
                           }

                           break;
                           
                        case 8:
                           CurrentUserID = -1;
                           CurrentUserType = -1;
                           System.out.println("\nLogged out successfully.");
                           break;

                        case 10:
                           System.out.println("\n=== Book Round Trip Flights ===");
                           BookRoundTrip.bookroundtrip(conn, stmt, CurrentUserID, CurrentUserType);
                           break;
                        
                        case 11:
                           System.out.println("\n=== View Flights with Specified Parameters ===");
                           
                           // Display search options
                           System.out.println("Select search criteria:");
                           System.out.println("1. Source only");
                           System.out.println("2. Destination only");
                           System.out.println("3. Date only");
                           System.out.println("4. Source + Destination");
                           System.out.println("5. Source + Date");
                           System.out.println("6. Destination + Date");
                           System.out.print("Enter your choice (1-6): ");
                           
                           int searchChoice = scanner.nextInt();
                           scanner.nextLine(); // Consume newline
                           
                           int source = 0;
                           int destination = 0;
                           String date = "";
                           String query = "";
                           
                           switch (searchChoice) {
                                 case 1: // Source only
                                    System.out.print("Enter source ID: ");
                                    source = scanner.nextInt();
                                    scanner.nextLine();
                                    query = "SELECT * FROM flights WHERE source_id = " + source + "";
                                    try {
                                       stmt = conn.createStatement();
                                       rs = stmt.executeQuery(query);
                                       displayFlightSearchResults(rs);
                                    } catch (SQLException e) {
                                       System.out.println("Error searching flights by source: " + e.getMessage());
                                    }
                                    break;
                                    
                                 case 2: // Destination only
                                    System.out.print("Enter destination ID: ");
                                    destination = scanner.nextInt();
                                    scanner.nextLine();
                                    query = "SELECT * FROM flights WHERE destination_id = " + destination + "";
                                    try {
                                       stmt = conn.createStatement();
                                       rs = stmt.executeQuery(query);
                                       displayFlightSearchResults(rs);
                                    } catch (SQLException e) {
                                       System.out.println("Error searching flights by destination: " + e.getMessage());
                                    }
                                    break;
                                    
                                 case 3: // Date only
                                    System.out.print("Enter date (YYYY-MM-DD): ");
                                    date = scanner.nextLine();
                                    query = "SELECT * FROM flights WHERE date = '" + date + "'";
                                    try {
                                       stmt = conn.createStatement();
                                       rs = stmt.executeQuery(query);
                                       displayFlightSearchResults(rs);
                                    } catch (SQLException e) {
                                       System.out.println("Error searching flights by date: " + e.getMessage());
                                    }
                                    break;
                                    
                                 case 4: // Source + Destination
                                    System.out.print("Enter source ID: ");
                                    source = scanner.nextInt();
                                    scanner.nextLine();
                                    System.out.print("Enter destination ID: ");
                                    destination = scanner.nextInt();
                                    scanner.nextLine();
                                    query = "SELECT * FROM flights WHERE source_id = " + source + " AND destination_id = " + destination + "";
                                    try {
                                       stmt = conn.createStatement();
                                       rs = stmt.executeQuery(query);
                                       displayFlightSearchResults(rs);
                                    } catch (SQLException e) {
                                       System.out.println("Error searching flights by source and destination: " + e.getMessage());
                                    }
                                    break;
                                    
                                 case 5: // Source + Date
                                    System.out.print("Enter source ID: ");
                                    source = scanner.nextInt();
                                    scanner.nextLine();
                                    System.out.print("Enter date (YYYY-MM-DD): ");
                                    date = scanner.nextLine();
                                    query = "SELECT * FROM flights WHERE source_id = " + source + " AND date = '" + date + "'";
                                    try {
                                       stmt = conn.createStatement();
                                       rs = stmt.executeQuery(query);
                                       displayFlightSearchResults(rs);
                                    } catch (SQLException e) {
                                       System.out.println("Error searching flights by source and date: " + e.getMessage());
                                    }
                                    break;
                                    
                                 case 6: // Destination + Date
                                    System.out.print("Enter destination ID: ");
                                    destination = scanner.nextInt();
                                    scanner.nextLine();
                                    System.out.print("Enter date (YYYY-MM-DD): ");
                                    date = scanner.nextLine();
                                    query = "SELECT * FROM flights WHERE destination_id = " + destination + " AND date = '" + date + "'";
                                    try {
                                       stmt = conn.createStatement();
                                       rs = stmt.executeQuery(query);
                                       displayFlightSearchResults(rs);
                                    } catch (SQLException e) {
                                       System.out.println("Error searching flights by destination and date: " + e.getMessage());
                                    }
                                    break;
                                    
                                 default:
                                    System.out.println("Invalid choice. Please try again.");
                           }
                           break;
                       
                        
                        default:
                           System.out.println("Invalid choice. Please try again.");
                           break;
                    }
                    
                    if (choice == 8) break;
                    
                } else if (CurrentUserType == 3) { // Airline Staff
                    System.out.println("\n===== Airline Management System =====");
                    System.out.println("1. Manage Flights (Add, Update)");
                    System.out.println("2. View All Bookings");
                    System.out.println("3. Flight Schedule for Airline");
                    System.out.println("4. Airport Operations");
                    System.out.println("6. Logout");
                    
                    int choice = scanner.nextInt();
                    scanner.nextLine();
                    
                    switch (choice) {
                        case 1:
                           System.out.println("\n=== Flight Management ===");

                           // Show all flights for this airline
                           ResultSet rs = stmt.executeQuery("SELECT * FROM flights WHERE airline_id = " + CurrentUserID);
                           System.out.println("\nYour Current Flights:");
                           System.out.println("-".repeat(80));
                           while (rs.next()) {
                              System.out.println(String.format("Flight ID: %s | From: %d | To: %d | Date: %s | Price: %.2f | Type: %s | Seats: %d",
                                 rs.getString("flight_id"),
                                 rs.getInt("source_id"),
                                 rs.getInt("destination_id"),
                                 rs.getString("date"),
                                 rs.getDouble("price"),
                                 rs.getString("type"),
                                 rs.getInt("seats_available")));
                           }
                           
                           while (true) {
                              System.out.println("\n1. Add Flight");
                              System.out.println("2. Modify Flight Price");
                              System.out.print("Choose an option (1-2): (-1 to exit):");
                              int flight_choice = scanner.nextInt();
                              scanner.nextLine();
                              
                              if (flight_choice == -1) {
                                 break;
                              }

                              if (flight_choice == 1) {
                                 System.out.println("\nEnter New Flight Details:");
                                 System.out.print("Airplane ID: ");
                                 int airplaneId = scanner.nextInt();
                                 scanner.nextLine();
                                 System.out.print("Source Airport ID: ");
                                 int sourceId = scanner.nextInt();
                                 scanner.nextLine();
                                 System.out.print("Destination Airport ID: ");
                                 int destId = scanner.nextInt();
                                 scanner.nextLine();
                                 System.out.print("Date (YYYY-MM-DD): ");
                                 String date = scanner.nextLine();
                                 System.out.print("Price: ");
                                 double price = scanner.nextDouble();
                                 scanner.nextLine();
                                 System.out.print("Type (Economy/Business/First): ");
                                 String type = scanner.nextLine();
                                 System.out.print("Available Seats: ");
                                 int seats = scanner.nextInt();
                                 scanner.nextLine();
   
                                 // get flight_id from flights table, as counts of number of entries in the flights table
                                 ResultSet rs2 = stmt.executeQuery("SELECT MAX(flight_id) AS count_max FROM flights");
                                 int flight_id_insert = 0;
                                 if (rs2.next()) {
                                    flight_id_insert = rs2.getInt("count_max") + 1;
                                 }
                              
                                 String insertQuery = "INSERT INTO flights (flight_id, airline_id, airplane_id, source_id, destination_id, date, price, type, seats_available) VALUES (" + flight_id_insert + ", " +
                                                      CurrentUserID + ", " + airplaneId + ", " + sourceId + ", " + destId + ", '" + date + "', " + price + ", '" + type + "', " + seats + ")";
                                 stmt.executeUpdate(insertQuery);
                                 System.out.println("Flight added successfully!");
                              }
                              else if (flight_choice == 2) {
                                 System.out.print("Enter Flight ID to modify: ");
                                 String flightId = scanner.next();
   
                                 // check if flight exists
                                 ResultSet rs3 = stmt.executeQuery("SELECT * FROM flights WHERE flight_id = '" + flightId + "' AND airline_id = " + CurrentUserID);
                                 if (!rs3.next()) {
                                    System.out.println("Flight not found!");
                                    break;
                                 }
                                 System.out.print("Enter new price: ");
                                 int newPrice = scanner.nextInt();
                                 scanner.nextLine();
                                 
                                 stmt.executeUpdate("UPDATE flights SET price = " + newPrice + " WHERE flight_id = '" + flightId + "' AND airline_id = " + CurrentUserID);
                                 System.out.println("Flight price updated successfully!");
                              }
                           }
                           break;
                           
                            
                        case 2:
                           System.out.println("\n=== View All Bookings ===");
                           
                           // first, all flights for the current (airline) user
                           ResultSet rs4 = stmt.executeQuery("SELECT * FROM flights WHERE airline_id = " + CurrentUserID);

                           Statement innerStmt = conn.createStatement();

                           // for each of these flights, get the bookings from the bookings table and show booking_id, user_id, flight_id, ticket_type, ticket_price, discount, final_price
                           while (rs4.next()) {
                              int flight_id = rs4.getInt("flight_id");
                              ResultSet rs5 = innerStmt.executeQuery("SELECT * FROM bookings WHERE flight_id = " + flight_id);
                              while (rs5.next()) {
                                 int booking_id = rs5.getInt("booking_id");
                                 int user_id = rs5.getInt("user_id");
                                 String ticket_type = rs5.getString("ticket_type");
                                 double ticket_price = rs5.getDouble("ticket_price");
                                 double discount = rs5.getDouble("discount");
                                 double final_price = rs5.getDouble("final_price");
                                 System.out.println("Booking ID: " + booking_id + " | Passenger ID: " + user_id + " | Flight ID: " + flight_id + " | Ticket Type: " + ticket_type + " | Ticket Price: " + ticket_price + " | Discount: " + discount + " | Final Price: " + final_price);
                              }
                           }
                           innerStmt.close();
                           break;
                        
                        case 3:
                           // show all flights on the calendar, for the current airline user
                           System.out.println("\n=== Flight Schedule for Airline ===");
                           String SchedCurrentDate = "";
                           rs = stmt.executeQuery("SELECT * FROM flights WHERE airline_id = " + CurrentUserID + " ORDER BY date");
                           while (rs.next()) {
                              String flightDate = rs.getString("date");
                              
                              if (!flightDate.equals(SchedCurrentDate)) {
                                 System.out.println("\n" + flightDate + " ==================");
                                 SchedCurrentDate = flightDate;
                              }
                              
                              System.out.println(String.format("Flight %s: From ID-%d To ID-%d | Price: %d | Seats: %d | Type: %s",
                                 rs.getString("flight_id"),
                                 rs.getInt("source_id"),
                                 rs.getInt("destination_id"),
                                 rs.getInt("price"),
                                 rs.getInt("seats_available"),
                                 rs.getString("type")));
                           }
                           break;

                        case 4:
                           // show all airport details for which the current airline user has flights
                           System.out.println("\n=== Airport Operations ===");
                           
                           System.out.println("Airports in Your Flight Network:");
                           System.out.println("-".repeat(50));

                           rs = stmt.executeQuery("SELECT DISTINCT a.* FROM flights f, airports a " + 
                                                "WHERE airline_id = " + CurrentUserID + 
                                                " AND (a.airport_id = f.source_id OR a.airport_id = f.destination_id)");

                           while (rs.next()) {
                              System.out.printf("ID: %d | City: %s | Name: %s | Code: %s | Country: %s\n",
                                 rs.getInt("airport_id"),
                                 rs.getString("city"),
                                 rs.getString("name"),
                                 rs.getString("code"),
                                 rs.getString("country"));
                           }
                           break;
                            
                        case 6:
                            CurrentUserID = -1;
                            CurrentUserType = -1;
                            System.out.println("Logged out successfully");
                            break;
                    }
                    
                    if (choice == 6) break;
                }
            }

         stmt.close();
         conn.close();
      } catch (SQLException se) {
         se.printStackTrace();
      } catch (Exception e) {
         e.printStackTrace();
      } finally { 
         try {
            if (stmt != null)
               stmt.close();
         } catch (SQLException se2) {
         }
         try {
            if (conn != null)
               conn.close();
         } catch (SQLException se) {
            se.printStackTrace();
         } 
      } 
      System.out.println("End of Code");
      scanner.close();
   } 

   public static void registerUser(Scanner scanner, Connection conn, Statement stmt, String name, String phone, String email, String dob, int userTypeChoice, int id_to_use) {
      try{
         // calculate age based on dob
         LocalDate dobDate = LocalDate.parse(dob);
         LocalDate currentDate = LocalDate.now();
         int age = Period.between(dobDate, currentDate).getYears();
         String insertUser = String.format("INSERT into users(user_id, name, phone, email, dob, user_type_choice, age) VALUES (%d, '%s', '%s', '%s', '%s', %d, %d)", id_to_use, name, phone, email, dob, userTypeChoice, age);
   
         stmt.executeUpdate(insertUser);

         if (userTypeChoice == 3) {
            // ask user for a code for their airline, and add to the airlines table
            System.out.println("Enter a code for your airline:");
            String airlineCode = scanner.nextLine();

            int airlineid_to_use = 0;
            // get max id in airlines table
            ResultSet rs = stmt.executeQuery("SELECT MAX(airline_id) FROM airlines");
            if (rs.next()) {
               airlineid_to_use = rs.getInt(1) + 1;
            }
            String insertAirline = String.format("INSERT INTO airlines(airline_id, code, name) VALUES (%d, '%s', '%s')", airlineid_to_use, airlineCode, name);

            // insert
            stmt.executeUpdate(insertAirline);
         }

         // // Add to the specific type table based on userTypeChoice
         // switch (userTypeChoice) {
         //    case 1: // Regular Customer
         //       String insertPassenger = String.format("INSERT INTO passengers(user_id, user_id, name) VALUES (%d, %d, '%s')", UserCount, RegularUsers, name);
         //       stmt.executeUpdate(insertPassenger);
         //       break;
               
         //    case 2: // Travel Agent
         //       String insertAgent = String.format("INSERT INTO agents(user_id, agent_id, name) VALUES (%d, %d, '%s')", UserCount, TravelAgentCounts, name);
         //       stmt.executeUpdate(insertAgent);
         //       break;
               
         //    case 3: // Airline Staff
         //       String insertAirline = String.format("INSERT INTO airlines(user_id, airline_id, name) VALUES (%d, %d, '%s')", UserCount, AirlineCounts, name);
         //       stmt.executeUpdate(insertAirline);
         //       break;
               
         //    default:
         //       // Default to Regular Customer if invalid choice
         //       String defaultInsertPassenger = String.format("INSERT INTO passengers(user_id, user_id, name) VALUES (%d, %d, '%s')", UserCount, RegularUsers, name);
         //       stmt.executeUpdate(defaultInsertPassenger);
         // }

         System.out.println("*".repeat(50));
         System.out.println("Registration successful");
         System.out.print("Your User ID is: ");
         System.out.print(id_to_use);
         System.out.print("\n");
         System.out.println("*".repeat(50));

      } catch (SQLException se) {
         System.err.println("Error registering a new user");
         se.printStackTrace();
      } catch (Exception e) {
         System.err.println("Error registering a new user");
         e.printStackTrace();
      }

   }
} 