package com.demo.tdb_guesthouse_backend.repository;

import com.demo.tdb_guesthouse_backend.entity.RoomType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RoomTypeRepository extends JpaRepository<RoomType, Long> {

    List<RoomType> findByNight(LocalDate night);

    RoomType findByNameAndNight(String name, LocalDate night);

    boolean existsByNameAndNight(String name, LocalDate night);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT rt FROM RoomType rt WHERE rt.id = :id")
    RoomType findByIdForUpdate(@Param("id") Long id);
}