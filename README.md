# Air Travel - Booking

# FlyMelo

### Actors

* Regular customers
* Managers of different types that manage travel for different groups or individuals
  * Travel agents / Travel planners
  * Personal assistants
  * Used by airline staff to handle and manage the details of flights
    * User based
* Airlines to use the platform to reach out to users for bookings
* The application itself is provided by people to act as online travel agents for flight bookings, who provide their application as a platform for airlines to show their flights for booking

## Actions

### Basic Actions

* User based services in the application
  * Different services for different kinds of users
* Different entities involved
  * Air ports
  * Airlines
  * Airplane details independently and their use by airlines
    * Seat-based pricing
    * Seat management - allot seats and allow booking only in those with seats available
    * Age-based booking support - for kids, must be accompanied by adults
  * A calendar for schedule of flights
  * A user specific schedule manager - requires a user management system
    * Simple one - User and passenger details
  * Payment options
  * Bookings list
    * Source(s) and Destination(s)
    * Dates
    * Bill Details
  * Billing Details
* Domestic flights
* Round trips
* Out of all available flights, suggest the best options based on different parameters
  * Price
  * Availability of seats
  * Suitability to use case
* Category based booking
  * Variation in flight prices
  * Discount codes based on user profile
  * Maintain a bookings count for users
* Purpose of flying
  * Provide some specific support and show those flights that have any kind of specific support for the traveller purpose
* Multiple bookings
  * For multiple passengers
* Optimal routing to different destinations

### Advanced Actions

* A trip planner - but this application handles the travel part - specifically air travel
* International flight booking
  * Optimal routing based on available flights


### Flow


1. Register as a user - Regular, Travel Agent, Airline

   
   1. If Regular, add to Passenger table also
   2. If Airline, ask to add details of their planes - Yes, take details, add; else continue
   3. If TA, ask to add passenger details or skip
2. Login as a user
3. Based on user type, show what commands are accessible
4. For Regular users and travel agents:

   
    1. Book a flight

       
       1. Select source, destination
    2. View available flights
    3. Access flight sched calendar
    4. User sched management
    5. Manage passenger details
    6. Payment

       
       1. Show remaining bills, and finished transactions
    7. View bookings
    8. Save chosen bill details to a text file
    9. Domestic flight booking
   10. Round trip bookings
   11. Suggest best flights

       
       1. Prices
       2. Availability of seats
       3. Based on the type of booking or purpose
   12. Book based on category

       
       1. Price based categories - economy, business, first class
       2. Purpose based
       3. Availing special discounts
   13. Apply applicable and valid discount codes
   14. History of bookings
   15. Specify purpose for travel

       
       1. Maybe there are flights that provide services for this purpose
   16. Multi passenger booking
   17. International bookings
5. For Airlines:

   
   1. Airline and airplane management
   2. Manage seat allotment
6. For all users:

   
   1. Flight sched calendar
   2. Bookings list - different views for different type of user
   3. Domestic and International flights
   4. Airport info


