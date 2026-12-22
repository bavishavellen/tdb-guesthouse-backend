package com.demo.tdb_guesthouse_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class RoomTypeDTO {

    private Long id;
    private String name;
    private LocalDate night;
    private LocalTime checkInTime;
    private Integer totalRooms;
    private Integer remainingRooms;
    private BigDecimal basePrice;
    private String description;

    public RoomTypeDTO() {
    }

    public RoomTypeDTO(Long id, String name, LocalDate night, LocalTime checkInTime,
                       Integer totalRooms, Integer remainingRooms, BigDecimal basePrice, String description) {
        this.id = id;
        this.name = name;
        this.night = night;
        this.checkInTime = checkInTime;
        this.totalRooms = totalRooms;
        this.remainingRooms = remainingRooms;
        this.basePrice = basePrice;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getNight() {
        return night;
    }

    public void setNight(LocalDate night) {
        this.night = night;
    }

    public LocalTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    public Integer getTotalRooms() {
        return totalRooms;
    }

    public void setTotalRooms(Integer totalRooms) {
        this.totalRooms = totalRooms;
    }

    public Integer getRemainingRooms() {
        return remainingRooms;
    }

    public void setRemainingRooms(Integer remainingRooms) {
        this.remainingRooms = remainingRooms;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}