package com.demo.tdb_guesthouse_backend.service;

import com.demo.tdb_guesthouse_backend.dto.RoomTypeDTO;
import com.demo.tdb_guesthouse_backend.entity.RoomType;
import com.demo.tdb_guesthouse_backend.repository.BookingRepository;
import com.demo.tdb_guesthouse_backend.repository.RoomTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RoomTypeService {

    @Autowired
    private RoomTypeRepository roomTypeRepository;

    @Autowired
    private BookingRepository bookingRepository;

    public List<RoomTypeDTO> getAllRoomTypes() {
        List<RoomType> roomTypes = roomTypeRepository.findAll();
        return roomTypes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<RoomTypeDTO> getRoomTypesByNight(LocalDate night) {
        List<RoomType> roomTypes = roomTypeRepository.findByNight(night);
        return roomTypes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public RoomTypeDTO getRoomTypeById(Long id) {
        RoomType roomType = roomTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room type not found with id: " + id));
        return convertToDTO(roomType);
    }

    public RoomTypeDTO createRoomType(RoomTypeDTO roomTypeDTO) {
        if (roomTypeRepository.existsByNameAndNight(roomTypeDTO.getName(), roomTypeDTO.getNight())) {
            throw new RuntimeException("Room type with name '" + roomTypeDTO.getName() +
                    "' already exists for night " + roomTypeDTO.getNight());
        }

        RoomType roomType = new RoomType();
        roomType.setName(roomTypeDTO.getName());
        roomType.setNight(roomTypeDTO.getNight());
        roomType.setCheckInTime(roomTypeDTO.getCheckInTime());
        roomType.setTotalRooms(roomTypeDTO.getTotalRooms());
        roomType.setBasePrice(roomTypeDTO.getBasePrice());
        roomType.setDescription(roomTypeDTO.getDescription());

        RoomType saved = roomTypeRepository.save(roomType);
        return convertToDTO(saved);
    }

    public RoomTypeDTO updateRoomType(Long id, RoomTypeDTO roomTypeDTO) {
        RoomType roomType = roomTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room type not found with id: " + id));

        roomType.setName(roomTypeDTO.getName());
        roomType.setNight(roomTypeDTO.getNight());
        roomType.setCheckInTime(roomTypeDTO.getCheckInTime());
        roomType.setTotalRooms(roomTypeDTO.getTotalRooms());
        roomType.setBasePrice(roomTypeDTO.getBasePrice());
        roomType.setDescription(roomTypeDTO.getDescription());

        RoomType saved = roomTypeRepository.save(roomType);
        return convertToDTO(saved);
    }

    public void deleteRoomType(Long id) {
        if (!roomTypeRepository.existsById(id)) {
            throw new RuntimeException("Room type not found with id: " + id);
        }
        roomTypeRepository.deleteById(id);
    }

    private RoomTypeDTO convertToDTO(RoomType roomType) {
        Integer bookedRooms = calculateBookedRooms(roomType.getId(), roomType.getNight());
        Integer remainingRooms = roomType.getTotalRooms() - bookedRooms;
        return new RoomTypeDTO(
                roomType.getId(),
                roomType.getName(),
                roomType.getNight(),
                roomType.getCheckInTime(),
                roomType.getTotalRooms(),
                remainingRooms,
                roomType.getBasePrice(),
                roomType.getDescription()
        );
    }

    private Integer calculateBookedRooms(Long roomTypeId, LocalDate night) {
        Integer booked = bookingRepository.sumNumberOfRoomsByRoomTypeAndNight(roomTypeId, night);
        return booked == null ? 0 : booked;
    }
}