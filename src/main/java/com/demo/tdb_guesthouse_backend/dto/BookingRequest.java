package com.demo.tdb_guesthouse_backend.dto;

import java.time.LocalDate;

public class BookingRequest {

    private Long roomTypeId;
    private LocalDate night;
    private String devoteeName;
    private String devoteePhone;
    private Integer numberOfRooms;
    private String idempotencyKey;

    public BookingRequest() {
    }

    public BookingRequest(Long roomTypeId, LocalDate night, String devoteeName,
                          String devoteePhone, Integer numberOfRooms) {
        this.roomTypeId = roomTypeId;
        this.night = night;
        this.devoteeName = devoteeName;
        this.devoteePhone = devoteePhone;
        this.numberOfRooms = numberOfRooms;
    }

    public BookingRequest(Long roomTypeId, LocalDate night, String devoteeName,
                          String devoteePhone, Integer numberOfRooms, String idempotencyKey) {
        this.roomTypeId = roomTypeId;
        this.night = night;
        this.devoteeName = devoteeName;
        this.devoteePhone = devoteePhone;
        this.numberOfRooms = numberOfRooms;
        this.idempotencyKey = idempotencyKey;
    }

    public Long getRoomTypeId() {
        return roomTypeId;
    }

    public void setRoomTypeId(Long roomTypeId) {
        this.roomTypeId = roomTypeId;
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

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }
}