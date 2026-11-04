# Defining the database

* Users
  * Register users - types
    * Regular customer
    * Travel agents - the application itself is like a travel agent, but allow users to use the application to manage travel in flights for groups or individuals
    * Airline staff
  * Name
  * Contact
  * Email
  * Type
  * DOB
* Travel Agents table
  * Users may be affiliated to one or more TAs
* Airports
  * City
  * Name
  * Country
  * Address
  * Code
  * Domestic or International
* Airlines
  * Name
  * Code
  * Type of flights - domestic and/or international
  * Country of origin
* Airlines’ Services in Countries
  * Airline code
  * Country name
* Airplanes
  * ID
  * Model of flight
  * Capacity
  * Special support - Medical, Educational, Business, etc.
  * Airline ID
* Seats
  * Seat ID
  * Seat Number
  * Plane ID
  * Price
  * Booking status
* Flights
  * Flight ID
  * Airline ID
  * Airplane ID
  * Source Airport ID
  * Destination Airport ID
  * Departure time
  * Arrival Time
  * Category
  * Available seats
  * (Support for different purposes) Purpose_support
  * Schedule ID
* Schedule
  * Schedule ID
  * Flight ID
  * Date
* Passengers - the basic users who would fly, so set of users from users table who are regular customers
  * User ID
* Bookings - details of passengers and the flight they are on
  * Passenger ID (User ID)
  * Flight ID
  * Bill ID
* Bill
  * User ID
  * Bill ID
  * Bill Amount
  * Payment status
* Seats table
  * Seat ID
  * Seat number
  * Flight ID
  * Seat class
  * Booking status
  * Price


