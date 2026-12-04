package com.carrental.CarRentalFullStack;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;

    public BookingController(BookingRepository bookingRepository,
                             CarRepository carRepository,
                             CustomerRepository customerRepository) {
        this.bookingRepository = bookingRepository;
        this.carRepository = carRepository;
        this.customerRepository = customerRepository;
    }

    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody Booking booking) {

        if (booking.getCar() == null || booking.getCustomer() == null
                || booking.getStartDate() == null || booking.getEndDate() == null) {
            return ResponseEntity.badRequest()
                    .body("carId, customerId, startDate and endDate are required");
        }

        Car car = carRepository.findById(booking.getCar().getId()).orElse(null);
        if (car == null) {
            return ResponseEntity.badRequest().body("Car not found");
        }

        Customer customer = customerRepository
                .findById(booking.getCustomer().getId()).orElse(null);
        if (customer == null) {
            return ResponseEntity.badRequest().body("Customer not found");
        }

        LocalDate start = booking.getStartDate();
        LocalDate end = booking.getEndDate();

        if (end.isBefore(start)) {
            return ResponseEntity.badRequest()
                    .body("End date cannot be before start date");
        }

        if (start.isBefore(LocalDate.now())) {
            return ResponseEntity.badRequest()
                    .body("Start date cannot be in the past");
        }

        long overlaps = bookingRepository
                .countOverlappingBookings(car.getId(), start, end);
        if (overlaps > 0) {
            return ResponseEntity.status(409)
                    .body("Car is already booked for these dates");
        }

        long days = ChronoUnit.DAYS.between(start, end) + 1;

        booking.setCar(car);
        booking.setCustomer(customer);
        booking.setTotalPrice(days * car.getPricePerDay());
        booking.setStatus("BOOKED");

        return ResponseEntity.ok(bookingRepository.save(booking));
    }
}
