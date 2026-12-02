package ru.kolotushkin.northline.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.kolotushkin.northline.model.dto.HotelPatchRequest;
import ru.kolotushkin.northline.model.dto.HotelRequest;
import ru.kolotushkin.northline.model.dto.HotelResponse;
import ru.kolotushkin.northline.model.dto.RoomCreateRequest;
import ru.kolotushkin.northline.model.dto.RoomResponse;
import ru.kolotushkin.northline.service.HotelService;
import ru.kolotushkin.northline.service.RoomService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {
    private final HotelService hotelService;
    private final RoomService roomService;

    public HotelController(HotelService hotelService, RoomService roomService) {
        this.hotelService = hotelService;
        this.roomService = roomService;
    }

    @GetMapping
    public List<HotelResponse> findHotels(@RequestParam(required = false) String city,
                                          @RequestParam(required = false) String name) {
        return hotelService.findHotels(city, name);
    }

    @GetMapping("/{id}")
    public HotelResponse getHotel(@PathVariable Long id) {
        return hotelService.getHotel(id);
    }

    @PostMapping
    public ResponseEntity<HotelResponse> createHotel(@Valid @RequestBody HotelRequest request) {
        return ResponseEntity.status(201).body(hotelService.createHotel(request));
    }

    @PutMapping("/{id}")
    public HotelResponse updateHotel(@PathVariable Long id, @Valid @RequestBody HotelRequest request) {
        return hotelService.updateHotel(id, request);
    }

    @PatchMapping("/{id}")
    public HotelResponse patchHotel(@PathVariable Long id, @RequestBody HotelPatchRequest request) {
        return hotelService.patchHotel(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHotel(@PathVariable Long id) {
        hotelService.deleteHotel(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/rooms")
    public List<RoomResponse> findHotelRooms(@PathVariable Long id,
                                             @RequestParam(required = false) Integer capacity,
                                             @RequestParam(required = false) BigDecimal minPrice,
                                             @RequestParam(required = false) BigDecimal maxPrice) {
        return roomService.findHotelRooms(id, capacity, minPrice, maxPrice);
    }

    @PostMapping("/{id}/rooms")
    public ResponseEntity<RoomResponse> createRoom(@PathVariable Long id,
                                                    @Valid @RequestBody RoomCreateRequest request) {
        return ResponseEntity.status(201).body(roomService.createRoom(id, request));
    }
}
