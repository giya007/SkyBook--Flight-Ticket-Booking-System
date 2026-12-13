# ✈️ SkyBook: Flight Booking System

## Demo
[▶ Watch the demo video](https://drive.google.com/file/d/1sGjo68DWITRpNdVxJih44kOfp5hBqPti/view?usp=sharing)

A desktop flight booking application built with **Java Swing**, **JDBC** and **MySQL**. Users can register, search flights, book a seat, view an e-ticket and manage their bookings.

## Features

- **User accounts:** registration, login and profile updates
- **Flight search:** filter by origin, destination and travel date
- **Booking:** enter passenger details, choose a seat and receive a PNR
- **E-ticket:** view ticket details after booking or from booking history
- **My Bookings:** view and cancel bookings

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java |
| User interface | Java Swing (CardLayout) |
| Database | MySQL |
| Connectivity | JDBC (MySQL Connector/J) |

## How It Works

Each screen is a separate `JPanel`, and `MainFrame` switches between them using `CardLayout`. Database access is grouped into `UserDAO`, `FlightDAO` and `BookingDAO`, which use `PreparedStatement` for queries.

## Getting Started

### Prerequisites
- JDK 8 or later
- MySQL Server

### 1. Create the database

```sql
CREATE DATABASE skybook;
USE skybook;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    password VARCHAR(100) NOT NULL
);

CREATE TABLE flights (
    flight_number VARCHAR(10),
    airline VARCHAR(50),
    origin VARCHAR(30),
    destination VARCHAR(30),
    departure_time VARCHAR(10),
    arrival_time VARCHAR(10),
    travel_date VARCHAR(10),
    base_fare DECIMAL(10,2),
    flight_class VARCHAR(20)
);

CREATE TABLE bookings (
    pnr VARCHAR(10) PRIMARY KEY,
    flight_number VARCHAR(10),
    airline VARCHAR(50),
    origin VARCHAR(30),
    destination VARCHAR(30),
    passenger_name VARCHAR(50),
    passenger_email VARCHAR(100),
    travel_date VARCHAR(10),
    seat VARCHAR(5),
    total_paid DECIMAL(10,2),
    status VARCHAR(15),
    booking_date VARCHAR(10)
);

-- Sample flight
INSERT INTO flights VALUES
('AI101', 'Air India', 'Delhi', 'Mumbai', '09:00', '11:10', '20-12-2026', 5500.00, 'Economy');
```

### 2. Set your database credentials

In `MainFrame.java`, update `USER` and `PASSWORD` in the `DBConnection` class.

### 3. Compile and run

**Windows**
```bash
javac -cp "lib/*" MainFrame.java
java -cp ".;lib/*" MainFrame
```

**Linux / macOS**
```bash
javac -cp "lib/*" MainFrame.java
java -cp ".:lib/*" MainFrame
```

## Future Improvements

- Hash user passwords before storing them
- Prevent the same seat from being booked twice
- Keep cancelled bookings in history instead of deleting them
- Record the actual booking date
- Split the code into separate files and packages