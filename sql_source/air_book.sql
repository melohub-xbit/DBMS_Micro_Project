CREATE TABLE airports (
    airport_id INT PRIMARY KEY,
    code VARCHAR(10),
    name VARCHAR(100),
    country VARCHAR(50),
    city VARCHAR(50)
);

CREATE TABLE airlines (
    airline_id INT PRIMARY KEY,
    code VARCHAR(10),
    name VARCHAR(100)
);

CREATE TABLE airplane (
    airplane_id INT PRIMARY KEY,
    model VARCHAR(50),
    airline_id INT,
    FOREIGN KEY (airline_id) REFERENCES airlines(airline_id) ON DELETE CASCADE
);

CREATE TABLE flights (
    flight_id INT PRIMARY KEY,
    airline_id INT,
    airplane_id INT,
    source_id INT,
    destination_id INT,
    date DATE,
    price INT,
    type int,
    seats_available INT,
    FOREIGN KEY (airline_id) REFERENCES airlines(airline_id) ON DELETE CASCADE,
    FOREIGN KEY (airplane_id) REFERENCES airplane(airplane_id) ON DELETE CASCADE,
    FOREIGN KEY (source_id) REFERENCES airports(airport_id) ON DELETE CASCADE,
    FOREIGN KEY (destination_id) REFERENCES airports(airport_id) ON DELETE CASCADE
);

CREATE TABLE users (
    user_id INT PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(100),
    dob DATE,
    phone VARCHAR(20),
    user_type_choice INT,
    age INT
);

CREATE TABLE discounts (
    discount_type INT PRIMARY KEY,
    discount_percentage INT
);

CREATE TABLE bookings (
    booking_id INT PRIMARY KEY,
    user_id INT,
    flight_id INT,
    ticket_type VARCHAR(20),
    ticket_price DECIMAL(10,2),
    discount DECIMAL(10,2),
    final_price DECIMAL(10,2),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (flight_id) REFERENCES flights(flight_id) ON DELETE CASCADE
);

CREATE TABLE passenger_bookings (
    passenger_booking_id INT PRIMARY KEY,
    booked_by_id INT,
    booking_id INT,
    FOREIGN KEY (booked_by_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE
);

CREATE TABLE bills (
    bill_id INT PRIMARY KEY,
    booking_user_id INT,
    total_price DECIMAL(10,2),
    payment_status VARCHAR(20),
    FOREIGN KEY (booking_user_id) REFERENCES users(user_id) ON DELETE CASCADE
);
