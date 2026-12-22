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
import java.time.LocalTime;
import java.util.List;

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

    @Test
    void testBookingTwoOfEightLeavesSixRemaining() {
        // Arrange: Create a room type with 8 total rooms for a specific night
        LocalDate night = LocalDate.of(2026, 12, 25);
        RoomType roomType = new RoomType();
        roomType.setName("Standard");
        roomType.setNight(night);
        roomType.setCheckInTime(LocalTime.of(14, 0));
        roomType.setTotalRooms(Integer.valueOf(8));
        roomType.setBasePrice(new BigDecimal("75.00"));
        roomType.setDescription("Standard room");
        roomType = roomTypeRepository.save(roomType);

        // Act: Book 2 rooms
        BookingRequest request = new BookingRequest();
        request.setRoomTypeId(roomType.getId());
        request.setNight(night);
        request.setDevoteeName("John Devotee");
        request.setDevoteePhone("1234567890");
        request.setNumberOfRooms(Integer.valueOf(2));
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
        RoomType roomType = new RoomType();
        roomType.setName("Deluxe");
        roomType.setNight(night);
        roomType.setCheckInTime(LocalTime.of(14, 0));
        roomType.setTotalRooms(Integer.valueOf(8));
        roomType.setBasePrice(new BigDecimal("125.00"));
        roomType.setDescription("Deluxe room");
        roomType = roomTypeRepository.save(roomType);

        // Act & Assert: Try to book 9 rooms (more than 8 available) - should throw exception
        BookingRequest request = new BookingRequest();
        request.setRoomTypeId(roomType.getId());
        request.setNight(night);
        request.setDevoteeName("John Devotee");
        request.setDevoteePhone("1234567890");
        request.setNumberOfRooms(Integer.valueOf(9));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.createBooking(request);
        });

        assertTrue(exception.getMessage().contains("Not enough rooms available"));
    }

    @Test
    void testMultipleBookingsAccumulateCorrectly() {
        // Arrange: Create a room type with 10 total rooms
        LocalDate night = LocalDate.of(2026, 12, 26);
        RoomType roomType = new RoomType();
        roomType.setName("Standard");
        roomType.setNight(night);
        roomType.setCheckInTime(LocalTime.of(14, 0));
        roomType.setTotalRooms(Integer.valueOf(10));
        roomType.setBasePrice(new BigDecimal("75.00"));
        roomType.setDescription("Standard room");
        roomType = roomTypeRepository.save(roomType);

        // Act: Book 3 rooms, then book 2 more rooms
        BookingRequest request1 = new BookingRequest();
        request1.setRoomTypeId(roomType.getId());
        request1.setNight(night);
        request1.setDevoteeName("Devotee One");
        request1.setDevoteePhone("1111111111");
        request1.setNumberOfRooms(Integer.valueOf(3));
        bookingService.createBooking(request1);

        BookingRequest request2 = new BookingRequest();
        request2.setRoomTypeId(roomType.getId());
        request2.setNight(night);
        request2.setDevoteeName("Devotee Two");
        request2.setDevoteePhone("2222222222");
        request2.setNumberOfRooms(Integer.valueOf(2));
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
}