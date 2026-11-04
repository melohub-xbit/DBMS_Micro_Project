package utils;
import java.sql.*;
import java.util.Scanner;

import java.time.LocalDate;
import java.time.Period;

public class BookRoundTrip {
    public static class Users {
        String name, email, dob, phone;
        int age;

        public Users(String name, String email, String dob, String phone, int age) {
            this.name = name;
            this.email = email;
            this.dob = dob;
            this.phone = phone;
            this.age = age;
        }
    }

    public static void bookroundtrip(Connection conn, Statement stmt, int CurrentUserID, int CurrentUserType) {
        Scanner scanner = new Scanner(System.in);
        ResultSet rs;

        try {
            System.out.println("\n=== Round Trip Flight Booking ===");
            System.out.println("Avaiable locations:");

            // show all cities and airport names from airports table
            rs = stmt.executeQuery("SELECT name, city FROM airports");

            // show table header for city and name
            System.out.println("\nCITY        |         AIRPORT NAME");
            System.out.println("-".repeat(50));

            while (rs.next()) {
                System.out.println(String.format("%-20s %s", rs.getString("city"), rs.getString("name")));
            }
            System.out.println("-".repeat(50));

            // take input for source city, source airport name, destination city, destination airport name, and date
            System.out.print("Enter source city: ");
            String source = scanner.nextLine();
            System.out.println("-".repeat(50));
            System.out.println("Enter source airport: ");
            String source_airport = scanner.nextLine();
            System.out.println("-".repeat(50));
            System.out.print("Enter destination: ");
            String destination = scanner.nextLine();
            System.out.println("-".repeat(50));
            System.out.println("Enter destination airport: ");
            String destination_airport = scanner.nextLine();
            System.out.println("-".repeat(50));
            
            String[] dates_travel = new String[2];
            for (int k=0; k<2; k++) {
                if (k == 0) System.out.println("Enter start date");
                else System.out.println("Enter return date: ");
                System.out.println("Enter date (YYYY-MM-DD): ");
                String date = scanner.nextLine();
                System.out.println("-".repeat(50));
                dates_travel[k] = date;
            }
            if (dates_travel[0].compareTo(dates_travel[1]) > 0) {
                System.out.println("Return date cannot be before start date.");
                scanner.close();
                return;
            }
            for (int j=0; j<2; j++) {
                String date = dates_travel[j];
                
                // check if source and destination are the same
                if (source_airport.equals(destination_airport) && source.equals(destination)) {
                    System.out.println("Source and destination cannot be the same.");
                    scanner.close();
                    return;
                }

                // input for type of ticket - economy, business or first class
                System.out.println("Select ticket type:");
                System.out.println("1: Economy");
                System.out.println("2: Business");
                System.out.println("3: First Class");
                int ticketType = scanner.nextInt();
                scanner.nextLine();
                System.out.println("-".repeat(50));

                // get ids of airports from airports table
                rs = stmt.executeQuery("SELECT airport_id FROM airports WHERE name = '" + source_airport + "' AND city = '" + source + "'");
                int source_id = 0;
                if (rs.next()) {
                    source_id = rs.getInt("airport_id");
                }
                rs = stmt.executeQuery("SELECT airport_id FROM airports WHERE name = '" + destination_airport + "' AND city = '" + destination + "'");
                int destination_id = 0;
                if (rs.next()) {
                    destination_id = rs.getInt("airport_id");
                }
                
                // ask user if he is the passenger, or if someone else is, and how many passengers there are
                System.out.println("Are you the only passenger? 1 for yes, 0 for no (or if booking for someone else): ");
                int passenger = scanner.nextInt();
                scanner.nextLine();
                System.out.println("-".repeat(50));

                // ask for how many passengers
                System.out.println("How many passengers? ");
                int passenger_count = scanner.nextInt();
                scanner.nextLine();
                System.out.println("-".repeat(50));

                // if user is the only passenger, book for him
                // if user is not the passenger or there are multiple passengers, ask for the passenger's name, email, phone, dob
                Users[] passenger_details = new Users[100];
                if (passenger == 1) {
                    // the user is the only passenger, so book a flight for him only
                }
                else if (passenger == 0) {
                    // the user is either not the only passenger, or booking for someone else
                    // ask for the passenger's name, email, phone, dob for passenger_count times
                    for (int i = 0; i < passenger_count; i++) {
                        System.out.println("Enter passenger " + (i+1) + " details: ");
                        System.out.println("*".repeat(50));
                        System.out.print("Name: ");
                        String name = scanner.nextLine();
                        System.out.println("#".repeat(50));
                        System.out.println("Email: ");
                        String email = scanner.nextLine();
                        System.out.println("#".repeat(50));
                        System.out.println("Phone: ");
                        String phone = scanner.nextLine();
                        System.out.println("#".repeat(50));
                        System.out.println("DOB: ");
                        String dob = scanner.nextLine();
                        System.out.println("#".repeat(50));

                        // calculate age from dob
                        LocalDate birthDate = LocalDate.parse(dob);
                        LocalDate currentDate = LocalDate.now();
                        int age = Period.between(birthDate, currentDate).getYears();

                        // store these details to passenger_details array
                        passenger_details[i] = new Users(name, email, phone, dob, age);
                    }
                }
                // show all flights from source to destination, on the chosen date, using the source and destination ids
                rs = stmt.executeQuery("SELECT * FROM flights WHERE source_id = " + source_id + " AND destination_id = " + destination_id + " AND date = '" + date + "'" + " AND seats_available >= " + passenger_count + " AND type = " + ticketType);

                while (rs.next()) {
                    // show flight details 
                    System.out.print("Flight: " + rs.getString("flight_id") + " | From: " + source_airport + " | To: " + destination_airport + " | Price: " + rs.getInt("price") + " | Seats Available: " + rs.getInt("seats_available") + " | Type: " + rs.getString("type"));
                    System.out.println("-".repeat(50));
                }
                // show the top 3 results:
                // 1. based on price
                // 2. based on seats available
                rs = stmt.executeQuery("SELECT * FROM flights WHERE source_id = " + source_id + " AND destination_id = " + destination_id + " AND date = '" + date + "'" + " AND seats_available >= " + passenger_count + " AND type = " + ticketType + " ORDER BY price ASC LIMIT 3");
                System.out.println("Top 3 flights based on lowest price:");
                while (rs.next()) {
                    // show flight details
                    System.out.print("Flight: " + rs.getString("flight_id") + " | From: " + source_airport + " | To: " + destination_airport + " | Price: " + rs.getInt("price") + " | Seats Available: " + rs.getInt("seats_available"));
                    System.out.println("-".repeat(50));
                }
                System.out.println("-".repeat(50));
                rs = stmt.executeQuery("SELECT * FROM flights WHERE source_id = " + source_id + " AND destination_id = " + destination_id + " AND date = '" + date + "'" + " AND seats_available >= " + passenger_count + " AND type = " + ticketType + " ORDER BY seats_available DESC LIMIT 3");
                System.out.println("Top 3 flights based on most seats available:");
                while (rs.next()) {
                    // show flight details
                    System.out.print("Flight: " + rs.getString("flight_id") + " | From: " + source_airport + " | To: " + destination_airport + " | Price: " + rs.getInt("price") + " | Seats Available: " + rs.getInt("seats_available"));
                    System.out.println("-".repeat(50));
                }
                System.out.println("-".repeat(50));

                // ask user to choose a flight ID from the list of flights and store it in a variable
                System.out.println("Choose a flight ID from the list of flights: ");
                int flight_id = scanner.nextInt();
                scanner.nextLine();

                // check if the flight ID is valid
                rs = stmt.executeQuery("SELECT * FROM flights WHERE flight_id = " + flight_id);
                if (!rs.next()) {
                    System.out.println("Invalid flight ID\nTerminating booking...");
                    scanner.close();
                    return;
                }

                // add passenger details to the database
                // email + phone must be unique, so for all passenger details given, check if a passenger already exists, otherwise add a new passenger, and maintain a user_id array
                int[] p_ids = new int[passenger_count];
                for (int i=0; i<passenger_count; i++) {
                    // check if a passenger with given email + phone exists
                    rs = stmt.executeQuery("SELECT * FROM passengers WHERE email = '" + passenger_details[i].email + "' AND phone = '" + passenger_details[i].phone + "'");
                    if (rs.next()) {
                        // passenger already exists, get the user_id
                        p_ids[i] = rs.getInt("user_id");
                    }
                    else {
                        // add a new passenger
                        AddPassenger.addPassenger(conn, stmt, passenger_details[i].name, passenger_details[i].email, passenger_details[i].phone, passenger_details[i].dob, passenger_details[i].age);
                    }
                    // get the user_id
                    rs = stmt.executeQuery("SELECT * FROM passengers WHERE email = '" + passenger_details[i].email + "' AND phone = '" + passenger_details[i].phone + "'");
                    if (rs.next()) {
                        p_ids[i] = rs.getInt("user_id");
                    }
                }

                // now in bookings table, add entries for each passenger: user_id, flight_id, ticket_type, ticket_price, discount, final_price
                // ticket_price is in flights table, discount is in discounts table
                //     based on age, if age <= 2, discount type is 1; if age <= 20, discount type is 2; if age >= 60, discount type is 3; otherwise, discount type is 0
                // based on, enter into discount column the discount percentage for the passenger, and based on that, calculate the final price

                // total price payable for this booking
                int totalPrice = 0;
                for (int i=0; i<passenger_count; i++) {
                    // get the discount type
                    int discount_type = 0;
                    if (passenger_details[i].age <= 2) {
                        discount_type = 1;
                    }
                    else if (passenger_details[i].age <= 20) {
                        discount_type = 2;
                    }
                    else if (passenger_details[i].age >= 60) {
                        discount_type = 3;
                    }
                    else {
                        discount_type = 0;
                    }

                    // get the discount percentage
                    rs = stmt.executeQuery("SELECT discount_percentage FROM discounts WHERE discount_type = " + discount_type);
                    int discount_percentage = 0;
                    discount_percentage = rs.getInt("discount_percentage");

                    // calculate the final price
                    int final_price = 0;
                    rs = stmt.executeQuery("SELECT price FROM flights WHERE flight_id = " + flight_id);

                    final_price = rs.getInt("price") - (rs.getInt("price") * discount_percentage / 100);

                    // insert into bookings table
                    // check if a booking with given user_id + flight_id exists
                    rs = stmt.executeQuery("SELECT * FROM bookings WHERE user_id = " + p_ids[i] + " AND flight_id = " + flight_id);
                    if (rs.next()) {
                        System.out.println("Booking already exists for this passenger and flight.");
                        continue;
                    }
                    // get bookings count for booking_id
                    rs = stmt.executeQuery("SELECT MAX(booking_id) AS bookings_count FROM bookings");
                    int bookings_count = rs.getInt("bookings_count") + 1;
                    stmt.executeUpdate("INSERT INTO bookings (booking_id, user_id, flight_id, ticket_type, ticket_price, discount, final_price) VALUES (" + bookings_count + ", " + p_ids[i] + ", " + flight_id + ", " + ticketType + ", " + rs.getInt("price") + ", " + discount_percentage + ", " + final_price + ")");

                    System.out.println("Booking successful.");
                    System.out.println("-".repeat(50));

                    // add these booking ids to the passenger_bookings table, which has passenger_bookings_id, booked_by_id, booking_id
                    // get passenger_bookings_id
                    rs = stmt.executeQuery("SELECT MAX(passenger_bookings_id) AS passenger_bookings_count FROM passenger_bookings");
                    int passenger_bookings_count = 0;
                    if (rs.next()) {
                        passenger_bookings_count = rs.getInt("passenger_bookings_count") + 1;
                    }
                    stmt.executeUpdate("INSERT INTO passenger_bookings (passenger_bookings_id, booked_by_id, booking_id) VALUES (" + passenger_bookings_count + ", " + CurrentUserID + ", " + bookings_count + ")");

                    System.out.println("Passenger bookings added successfully.");
                    System.out.println("-".repeat(50));

                    // add the final price for all passengers to the total price
                    totalPrice += final_price;
                }

                // update number of seats avaiable for the flight_id
                int rem_seats = 0;
                rs = stmt.executeQuery("SELECT * FROM flights WHERE flight_id = " + flight_id);
                if (rs.next()) {
                    rem_seats = rs.getInt("seats_available") - passenger_count;
                }
                stmt.executeUpdate("UPDATE flights SET seats_available = " + rem_seats + " WHERE flight_id = " + flight_id);
                System.out.println("Number of seats available for this flight updated successfully.");

                System.out.println("Total price for this booking: " + totalPrice);
                System.out.println("-".repeat(50));

                // create a new bill, with a new bill ID, booking_user_ID as CurrentUserID, total_price as totalPrice, and paymentStatus
                // get bill_id
                rs = stmt.executeQuery("SELECT MAX(bill_id) AS bill_count FROM bills");
                int bill_id = 0;
                if (rs.next()) {
                    bill_id = rs.getInt("bill_id") + 1;
                }

                // insert into bills table, but first ask user if he wants to pay the bill
                System.out.println("Do you want to pay the bill now? 1 for yes, 0 for no");
                int paymentStatus = scanner.nextInt();
                scanner.nextLine();

                // insert into bills table, if paymentStatus is 1, then paymentStatus is Paid (in bill table), else Pending in bills table
                if (paymentStatus == 1) {
                    stmt.executeUpdate("INSERT INTO bills (bill_id, booking_user_id, total_price, payment_status) VALUES (" + bill_id + ", " + CurrentUserID + ", " + totalPrice + ", 'Paid')");
                    System.out.println("Bill paid successfully.");
                    System.out.println("-".repeat(50));
                }
                else {
                    stmt.executeUpdate("INSERT INTO bills (bill_id, booking_user_id, total_price, payment_status) VALUES (" + bill_id + ", " + CurrentUserID + ", " + totalPrice + ", 'Pending')");
                    System.out.println("Bill added successfully.");
                    System.out.println("-".repeat(50));
                }
            }
            
        } catch (SQLException se) {
            System.out.println(se);
        } catch (Exception e) {
            System.out.println(e);
        } 
        scanner.close();
    }
}
