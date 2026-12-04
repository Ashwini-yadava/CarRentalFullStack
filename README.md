# Car Rental System

A full stack car rental web application built with Java, Spring Boot and MySQL.

## Features
- Add, view and delete cars
- Customer management
- Car booking with automatic price calculation done on the server
- Double booking prevention for overlapping dates
- Web page to view cars and book them

## Tech Stack
- Java, Spring Boot, Spring Data JPA (Hibernate)
- MySQL
- HTML, CSS, JavaScript
- Maven

## How to Run
1. Create a MySQL database named `car_rental_fullstack`
2. Create `src/main/resources/application-local.properties` with:
   `spring.datasource.password=YOUR_MYSQL_PASSWORD`
3. Run `mvn spring-boot:run`
4. Open http://localhost:8080

## API Endpoints
- GET/POST `/api/cars`, DELETE `/api/cars/{id}`
- GET/POST `/api/customers`, DELETE `/api/customers/{id}`
- GET/POST `/api/bookings`