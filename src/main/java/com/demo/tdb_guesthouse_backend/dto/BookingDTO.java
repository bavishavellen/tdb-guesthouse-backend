package com.demo.tdb_guesthouse_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class BookingDTO {

    private Long id;
    private Long roomTypeId;
    private String roomTypeName;
    private LocalDate night;
    private String devoteeName;
    private String devoteePhone;
    private Integer numberOfRooms;
    private BigDecimal totalPrice;
    private LocalDateTime bookingDate;
    private String status;

    public BookingDTO() {
    }

    public BookingDTO(Long id, Long roomTypeId, String roomTypeName, LocalDate night,
                      String devoteeName, String devoteePhone, Integer numberOfRooms,
                      BigDecimal totalPrice, LocalDateTime bookingDate, String status) {
        this.id = id;
        this.roomTypeId = roomTypeId;
        this.roomTypeName = roomTypeName;
        this.night = night;
        this.devoteeName = devoteeName;
        this.devoteePhone = devoteePhone;
        this.numberOfRooms = numberOfRooms;
        this.totalPrice = totalPrice;
        this.bookingDate = bookingDate;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRoomTypeId() {
        return roomTypeId;
    }

    public void setRoomTypeId(Long roomTypeId) {
        this.roomTypeId = roomTypeId;
    }

    public String getRoomTypeName() {
        return roomTypeName;
    }

    public void setRoomTypeName(String roomTypeName) {
        this.roomTypeName = roomTypeName;
    }

    public LocalDate getNight() {
        return night;
    }

    public void setNight(LocalDate night) {
        this.night = night;
    }

    public String getDevoteeName() {
        return devoteeName;
    }

    public void setDevoteeName(String devoteeName) {
        this.devoteeName = devoteeName;
    }

    public String getDevoteePhone() {
        return devoteePhone;
    }

    public void setDevoteePhone(String devoteePhone) {
        this.devoteePhone = devoteePhone;
    }

    public Integer getNumberOfRooms() {
        return numberOfRooms;
    }

    public void setNumberOfRooms(Integer numberOfRooms) {
        this.numberOfRooms = numberOfRooms;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}