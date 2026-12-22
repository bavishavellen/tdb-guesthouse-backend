package com.demo.tdb_guesthouse_backend.repository;

import com.demo.tdb_guesthouse_backend.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByRoomTypeIdAndNight(Long roomTypeId, LocalDate night);

    @Query("SELECT COALESCE(SUM(b.numberOfRooms), 0) FROM Booking b WHERE b.roomType.id = :roomTypeId AND b.night = :night AND b.status = 'CONFIRMED'")
    Integer sumNumberOfRoomsByRoomTypeAndNight(@Param("roomTypeId") Long roomTypeId, @Param("night") LocalDate night);

    Optional<Booking> findByIdAndRoomTypeIdAndNight(Long id, Long roomTypeId, LocalDate night);

    Optional<Booking> findByIdempotencyKey(String idempotencyKey);
}