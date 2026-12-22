package com.demo.tdb_guesthouse_backend.controller;

import com.demo.tdb_guesthouse_backend.dto.ApiResponse;
import com.demo.tdb_guesthouse_backend.dto.BookingDTO;
import com.demo.tdb_guesthouse_backend.dto.BookingRequest;
import com.demo.tdb_guesthouse_backend.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getAllBookings() {
        List<BookingDTO> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(ApiResponse.success("Bookings retrieved successfully", bookings));
    }

    @GetMapping("/night/{night}")
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getBookingsByNight(@PathVariable LocalDate night) {
        List<BookingDTO> bookings = bookingService.getBookingsByNight(night);
        return ResponseEntity.ok(ApiResponse.success("Bookings for night " + night + " retrieved successfully", bookings));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingDTO>> getBookingById(@PathVariable Long id) {
        BookingDTO booking = bookingService.getBookingById(id);
        return ResponseEntity.ok(ApiResponse.success("Booking retrieved successfully", booking));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BookingDTO>> createBooking(@RequestBody BookingRequest bookingRequest) {
        BookingDTO created = bookingService.createBooking(bookingRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Booking created successfully", created));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancelBooking(@PathVariable Long id) {
        bookingService.cancelBooking(id);
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled successfully", null));
    }
}