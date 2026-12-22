package com.demo.tdb_guesthouse_backend;

import com.demo.tdb_guesthouse_backend.entity.Booking;
import com.demo.tdb_guesthouse_backend.entity.RoomType;
import com.demo.tdb_guesthouse_backend.repository.BookingRepository;
import com.demo.tdb_guesthouse_backend.repository.RoomTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoomTypeRepository roomTypeRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Override
    public void run(String... args) throws Exception {
        // Create room types for a specific night
        LocalDate night = LocalDate.of(2026, 12, 25);

        RoomType standard = new RoomType();
        standard.setName("Standard");
        standard.setNight(night);
        standard.setCheckInTime(LocalTime.of(14, 0));
        standard.setTotalRooms(8);
        standard.setBasePrice(new BigDecimal("75.00"));
        standard.setDescription("Comfortable standard room with essential amenities");
        roomTypeRepository.save(standard);

        RoomType deluxe = new RoomType();
        deluxe.setName("Deluxe");
        deluxe.setNight(night);
        deluxe.setCheckInTime(LocalTime.of(14, 0));
        deluxe.setTotalRooms(5);
        deluxe.setBasePrice(new BigDecimal("125.00"));
        deluxe.setDescription("Spacious deluxe room with premium amenities and city view");
        roomTypeRepository.save(deluxe);
    }
}