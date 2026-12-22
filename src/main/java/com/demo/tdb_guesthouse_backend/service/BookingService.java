package com.demo.tdb_guesthouse_backend.service;

import com.demo.tdb_guesthouse_backend.dto.BookingDTO;
import com.demo.tdb_guesthouse_backend.dto.BookingRequest;
import com.demo.tdb_guesthouse_backend.entity.Booking;
import com.demo.tdb_guesthouse_backend.entity.RoomType;
import com.demo.tdb_guesthouse_backend.repository.BookingRepository;
import com.demo.tdb_guesthouse_backend.repository.RoomTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RoomTypeRepository roomTypeRepository;

    public List<BookingDTO> getAllBookings() {
        List<Booking> bookings = bookingRepository.findAll();
        return bookings.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<BookingDTO> getBookingsByNight(LocalDate night) {
        List<Booking> bookings = bookingRepository.findAll().stream()
                .filter(b -> b.getNight().equals(night))
                .collect(Collectors.toList());
        return bookings.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public BookingDTO getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
        return convertToDTO(booking);
    }

    public BookingDTO createBooking(BookingRequest bookingRequest) {
        // P3: Idempotency - if a key is provided, check for existing booking
        if (bookingRequest.getIdempotencyKey() != null && !bookingRequest.getIdempotencyKey().isBlank()) {
            var existing = bookingRepository.findByIdempotencyKey(bookingRequest.getIdempotencyKey());
            if (existing.isPresent()) {
                return convertToDTO(existing.get());
            }
        }

        // P2: Pessimistic lock on RoomType to prevent double booking across concurrent requests
        RoomType roomType = roomTypeRepository.findByIdForUpdate(bookingRequest.getRoomTypeId());
        if (roomType == null) {
            throw new RuntimeException("Room type not found with id: " + bookingRequest.getRoomTypeId());
        }

        if (!roomType.getNight().equals(bookingRequest.getNight())) {
            throw new RuntimeException("Room type night does not match booking night");
        }

        Integer bookedRooms = bookingRepository.sumNumberOfRoomsByRoomTypeAndNight(
                bookingRequest.getRoomTypeId(), bookingRequest.getNight());
        Integer totalBooked = bookedRooms == null ? 0 : bookedRooms;
        Integer remainingRooms = roomType.getTotalRooms() - totalBooked;

        if (bookingRequest.getNumberOfRooms() > remainingRooms) {
            throw new RuntimeException("Not enough rooms available. Requested: " +
                    bookingRequest.getNumberOfRooms() + ", Available: " + remainingRooms);
        }

        String idempotencyKey = bookingRequest.getIdempotencyKey();
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            idempotencyKey = UUID.randomUUID().toString();
        }

        Booking booking = new Booking();
        booking.setRoomType(roomType);
        booking.setNight(bookingRequest.getNight());
        booking.setDevoteeName(bookingRequest.getDevoteeName());
        booking.setDevoteePhone(bookingRequest.getDevoteePhone());
        booking.setNumberOfRooms(bookingRequest.getNumberOfRooms());
        booking.setTotalPrice(roomType.getBasePrice().multiply(BigDecimal.valueOf(bookingRequest.getNumberOfRooms())));
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus("CONFIRMED");
        booking.setIdempotencyKey(idempotencyKey);

        Booking saved = bookingRepository.save(booking);
        return convertToDTO(saved);
    }

    public void cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));

        // P4: If already cancelled, treat as idempotent (no-op, success)
        if ("CANCELLED".equals(booking.getStatus())) {
            return;
        }

        // P4: Check if check-in time has passed
        RoomType roomType = booking.getRoomType();
        LocalDateTime checkInDateTime = roomType.getNight().atTime(roomType.getCheckInTime());
        if (LocalDateTime.now().isAfter(checkInDateTime)) {
            throw new RuntimeException("Cannot cancel booking: check-in time has passed for this night");
        }

        // P4: Soft cancel - set status to CANCELLED so rooms become available again
        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);
    }

    private BookingDTO convertToDTO(Booking booking) {
        return new BookingDTO(
                booking.getId(),
                booking.getRoomType().getId(),
                booking.getRoomType().getName(),
                booking.getNight(),
                booking.getDevoteeName(),
                booking.getDevoteePhone(),
                booking.getNumberOfRooms(),
                booking.getTotalPrice(),
                booking.getBookingDate(),
                booking.getStatus()
        );
    }
}