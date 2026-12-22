package com.demo.tdb_guesthouse_backend.controller;

import com.demo.tdb_guesthouse_backend.dto.ApiResponse;
import com.demo.tdb_guesthouse_backend.dto.RoomTypeDTO;
import com.demo.tdb_guesthouse_backend.service.RoomTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/room-types")
public class RoomTypeController {

    @Autowired
    private RoomTypeService roomTypeService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<RoomTypeDTO>>> getAllRoomTypes() {
        List<RoomTypeDTO> roomTypes = roomTypeService.getAllRoomTypes();
        return ResponseEntity.ok(ApiResponse.success("Room types retrieved successfully", roomTypes));
    }

    @GetMapping("/night/{night}")
    public ResponseEntity<ApiResponse<List<RoomTypeDTO>>> getRoomTypesByNight(@PathVariable LocalDate night) {
        List<RoomTypeDTO> roomTypes = roomTypeService.getRoomTypesByNight(night);
        return ResponseEntity.ok(ApiResponse.success("Room types for night " + night + " retrieved successfully", roomTypes));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RoomTypeDTO>> getRoomTypeById(@PathVariable Long id) {
        RoomTypeDTO roomType = roomTypeService.getRoomTypeById(id);
        return ResponseEntity.ok(ApiResponse.success("Room type retrieved successfully", roomType));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RoomTypeDTO>> createRoomType(@RequestBody RoomTypeDTO roomTypeDTO) {
        RoomTypeDTO created = roomTypeService.createRoomType(roomTypeDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Room type created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RoomTypeDTO>> updateRoomType(@PathVariable Long id,
                                                                    @RequestBody RoomTypeDTO roomTypeDTO) {
        RoomTypeDTO updated = roomTypeService.updateRoomType(id, roomTypeDTO);
        return ResponseEntity.ok(ApiResponse.success("Room type updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRoomType(@PathVariable Long id) {
        roomTypeService.deleteRoomType(id);
        return ResponseEntity.ok(ApiResponse.success("Room type deleted successfully", null));
    }
}