package com.demo.tdb_guesthouse_backend;

import com.demo.tdb_guesthouse_backend.dto.BookingDTO;
import com.demo.tdb_guesthouse_backend.dto.BookingRequest;
import com.demo.tdb_guesthouse_backend.dto.RoomTypeDTO;
import com.demo.tdb_guesthouse_backend.entity.RoomType;
import com.demo.tdb_guesthouse_backend.repository.BookingRepository;
import com.demo.tdb_guesthouse_backend.repository.RoomTypeRepository;
import com.demo.tdb_guesthouse_backend.service.BookingService;
import com.demo.tdb_guesthouse_backend.service.RoomTypeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BookingAcceptanceTest {

    @Autowired
    private RoomTypeRepository roomTypeRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RoomTypeService roomTypeService;

    @Autowired
    private BookingService bookingService;

    private RoomType createRoomType(String name, LocalDate night, int totalRooms, LocalTime checkInTime) {
        RoomType roomType = new RoomType();
        roomType.setName(name);
        roomType.setNight(night);
        roomType.setCheckInTime(checkInTime);
        roomType.setTotalRooms(totalRooms);
        roomType.setBasePrice(new BigDecimal("75.00"));
        roomType.setDescription("Test room type");
        return roomTypeRepository.save(roomType);
    }

    private BookingRequest createBookingRequest(Long roomTypeId, LocalDate night, String name, String phone, int numberOfRooms) {
        BookingRequest request = new BookingRequest();
        request.setRoomTypeId(roomTypeId);
        request.setNight(night);
        request.setDevoteeName(name);
        request.setDevoteePhone(phone);
        request.setNumberOfRooms(numberOfRooms);
        return request;
    }

    @Test
    void testBookingTwoOfEightLeavesSixRemaining() {
        // Arrange: Create a room type with 8 total rooms for a specific night
        LocalDate night = LocalDate.of(2026, 12, 25);
        RoomType roomType = createRoomType("Standard", night, 8, LocalTime.of(14, 0));

        // Act: Book 2 rooms
        BookingRequest request = createBookingRequest(roomType.getId(), night, "John Devotee", "1234567890", 2);
        bookingService.createBooking(request);

        // Assert: Remaining rooms should be 6 (8 - 2)
        List<RoomTypeDTO> roomTypes = roomTypeService.getRoomTypesByNight(night);
        RoomTypeDTO standardDTO = roomTypes.stream()
                .filter(rt -> rt.getName().equals("Standard"))
                .findFirst()
                .orElseThrow();

        assertEquals(8, standardDTO.getTotalRooms());
        assertEquals(6, standardDTO.getRemainingRooms());
    }

    @Test
    void testBookingMoreThanRemainingIsRejected() {
        // Arrange: Create a room type with 8 total rooms for a specific night
        LocalDate night = LocalDate.of(2026, 12, 25);
        RoomType roomType = createRoomType("Deluxe", night, 8, LocalTime.of(14, 0));

        // Act & Assert: Try to book 9 rooms (more than 8 available) - should throw exception
        BookingRequest request = createBookingRequest(roomType.getId(), night, "John Devotee", "1234567890", 9);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.createBooking(request);
        });

        assertTrue(exception.getMessage().contains("Not enough rooms available"));
    }

    @Test
    void testMultipleBookingsAccumulateCorrectly() {
        // Arrange: Create a room type with 10 total rooms
        LocalDate night = LocalDate.of(2026, 12, 26);
        RoomType roomType = createRoomType("Standard", night, 10, LocalTime.of(14, 0));

        // Act: Book 3 rooms, then book 2 more rooms
        BookingRequest request1 = createBookingRequest(roomType.getId(), night, "Devotee One", "1111111111", 3);
        bookingService.createBooking(request1);

        BookingRequest request2 = createBookingRequest(roomType.getId(), night, "Devotee Two", "2222222222", 2);
        bookingService.createBooking(request2);

        // Assert: Remaining rooms should be 5 (10 - 3 - 2)
        List<RoomTypeDTO> roomTypes = roomTypeService.getRoomTypesByNight(night);
        RoomTypeDTO standardDTO = roomTypes.stream()
                .filter(rt -> rt.getName().equals("Standard"))
                .findFirst()
                .orElseThrow();

        assertEquals(10, standardDTO.getTotalRooms());
        assertEquals(5, standardDTO.getRemainingRooms());
    }

    // P2 - No Double Booking: 50 simultaneous requests for 1 room each against a night with 10 rooms
    @Test
    void testP2NoDoubleBooking50ConcurrentRequests10Rooms() throws Exception {
        // Arrange: Create a room type with 10 total rooms for a future night
        LocalDate night = LocalDate.of(2027, 6, 15);
        RoomType roomType = createRoomType("Standard", night, 10, LocalTime.of(14, 0));

        int totalRequests = 50;
        int roomsAvailable = 10;
        ExecutorService executor = Executors.newFixedThreadPool(totalRequests);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(totalRequests);
        List<Future<Boolean>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < totalRequests; i++) {
                final int index = i;
                futures.add(executor.submit(() -> {
                    startLatch.await();
                    try {
                        BookingRequest request = createBookingRequest(
                                roomType.getId(), night,
                                "Concurrent Devotee " + index,
                                "000000000" + index,
                                1);
                        bookingService.createBooking(request);
                        return true;
                    } catch (RuntimeException e) {
                        return false;
                    }
                }));
            }

            startLatch.countDown();
            doneLatch.await(30, TimeUnit.SECONDS);

            int successCount = 0;
            int rejectedCount = 0;
            for (Future<Boolean> future : futures) {
                if (future.get()) {
                    successCount++;
                } else {
                    rejectedCount++;
                }
            }

            // Assert: Exactly 10 succeed, 40 rejected
            assertEquals(roomsAvailable, successCount, "Exactly 10 bookings should succeed");
            assertEquals(totalRequests - roomsAvailable, rejectedCount, "Exactly 40 bookings should be rejected");

            // Assert: Database shows 10 rooms booked
            Integer bookedRooms = bookingRepository.sumNumberOfRoomsByRoomTypeAndNight(roomType.getId(), night);
            assertEquals(roomsAvailable, bookedRooms, "Database should show exactly 10 rooms booked");
        } finally {
            executor.shutdown();
        }
    }

    // P3 - Safe Retries: Sending the same booking request twice creates one booking, both calls return the same booking
    @Test
    void testP3SafeRetriesSameIdempotencyKeyCreatesOneBooking() {
        // Arrange: Create a room type with 10 total rooms
        LocalDate night = LocalDate.of(2027, 7, 20);
        RoomType roomType = createRoomType("Standard", night, 10, LocalTime.of(14, 0));

        String idempotencyKey = "retry-key-001";

        // Act: Send the same booking request twice with the same idempotency key
        BookingRequest request1 = createBookingRequest(roomType.getId(), night, "Retry Devotee", "9999999999", 2);
        request1.setIdempotencyKey(idempotencyKey);
        BookingDTO firstResult = bookingService.createBooking(request1);

        BookingRequest request2 = createBookingRequest(roomType.getId(), night, "Retry Devotee", "9999999999", 2);
        request2.setIdempotencyKey(idempotencyKey);
        BookingDTO secondResult = bookingService.createBooking(request2);

        // Assert: Both calls return the same booking (same ID)
        assertNotNull(firstResult);
        assertNotNull(secondResult);
        assertEquals(firstResult.getId(), secondResult.getId(), "Both calls should return the same booking ID");

        // Assert: Only one booking exists in the database
        Integer bookedRooms = bookingRepository.sumNumberOfRoomsByRoomTypeAndNight(roomType.getId(), night);
        assertEquals(2, bookedRooms, "Only 2 rooms should be booked (one booking of 2 rooms)");

        // Assert: Only one booking with this idempotency key exists
        assertEquals(1, bookingRepository.findByIdempotencyKey(idempotencyKey).size() == 1 ? 1 : 0,
                "Only one booking should exist with this idempotency key");
    }

    // P4 - Cancellation: Cancelling a 2-room booking on a fully booked night makes 2 rooms available again
    @Test
    void testP4CancellationFreesRoomsOnFullyBookedNight() {
        // Arrange: Create a room type with 10 total rooms
        LocalDate night = LocalDate.of(2027, 8, 10);
        RoomType roomType = createRoomType("Standard", night, 10, LocalTime.of(14, 0));

        // Book 8 rooms first
        BookingRequest book8 = createBookingRequest(roomType.getId(), night, "Booker Eight", "8888888888", 8);
        bookingService.createBooking(book8);

        // Book 2 more rooms (total 10 - fully booked)
        BookingRequest book2 = createBookingRequest(roomType.getId(), night, "Booker Two", "7777777777", 2);
        BookingDTO booking2 = bookingService.createBooking(book2);

        // Verify fully booked
        List<RoomTypeDTO> roomTypes = roomTypeService.getRoomTypesByNight(night);
        RoomTypeDTO standardDTO = roomTypes.stream()
                .filter(rt -> rt.getName().equals("Standard"))
                .findFirst()
                .orElseThrow();
        assertEquals(0, standardDTO.getRemainingRooms(), "Should be fully booked before cancellation");

        // Act: Cancel the 2-room booking
        bookingService.cancelBooking(booking2.getId());

        // Assert: 2 rooms should be available again
        roomTypes = roomTypeService.getRoomTypesByNight(night);
        standardDTO = roomTypes.stream()
                .filter(rt -> rt.getName().equals("Standard"))
                .findFirst()
                .orElseThrow();
        assertEquals(2, standardDTO.getRemainingRooms(), "2 rooms should be available after cancellation");
    }

    // P4 - Cancellation: Cancelling a booking whose check-in time has passed is rejected
    @Test
    void testP4CancellationAfterCheckInTimeIsRejected() {
        // Arrange: Create a room type with a check-in time in the past
        LocalDate night = LocalDate.now().minusDays(1);
        RoomType roomType = createRoomType("Standard", night, 10, LocalTime.of(14, 0));

        // Book a room
        BookingRequest request = createBookingRequest(roomType.getId(), night, "Past Checkin Devotee", "6666666666", 1);
        BookingDTO booking = bookingService.createBooking(request);

        // Act & Assert: Try to cancel - should throw exception because check-in time has passed
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.cancelBooking(booking.getId());
        });

        assertTrue(exception.getMessage().contains("check-in time has passed"),
                "Cancellation should be rejected when check-in time has passed");
    }

    // P4 - Cancellation: Cancelling an already-cancelled booking is idempotent (no-op, success)
    @Test
    void testP4CancellationOfAlreadyCancelledBookingIsIdempotent() {
        // Arrange: Create a room type with 10 total rooms for a future night
        LocalDate night = LocalDate.of(2027, 9, 5);
        RoomType roomType = createRoomType("Standard", night, 10, LocalTime.of(14, 0));

        // Book 3 rooms
        BookingRequest request = createBookingRequest(roomType.getId(), night, "Double Cancel Devotee", "5555555555", 3);
        BookingDTO booking = bookingService.createBooking(request);

        // Act: Cancel twice
        bookingService.cancelBooking(booking.getId());
        bookingService.cancelBooking(booking.getId()); // Should be idempotent - no error

        // Assert: Booking status is CANCELLED and rooms are freed
        List<RoomTypeDTO> roomTypes = roomTypeService.getRoomTypesByNight(night);
        RoomTypeDTO standardDTO = roomTypes.stream()
                .filter(rt -> rt.getName().equals("Standard"))
                .findFirst()
                .orElseThrow();
        assertEquals(3, standardDTO.getRemainingRooms(), "3 rooms should be available after cancellation");
    }
}