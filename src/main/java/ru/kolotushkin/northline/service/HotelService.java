package ru.kolotushkin.northline.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kolotushkin.northline.exception.BusinessRuleException;
import ru.kolotushkin.northline.exception.HotelNotFoundException;
import ru.kolotushkin.northline.model.dto.HotelPatchRequest;
import ru.kolotushkin.northline.model.dto.HotelRequest;
import ru.kolotushkin.northline.model.dto.HotelResponse;
import ru.kolotushkin.northline.model.entity.Hotel;
import ru.kolotushkin.northline.model.entity.Room;
import ru.kolotushkin.northline.repository.HotelRepository;
import ru.kolotushkin.northline.repository.RoomRepository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class HotelService {
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;

    public HotelService(HotelRepository hotelRepository, RoomRepository roomRepository) {
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional(readOnly = true)
    public List<HotelResponse> findHotels(String city, String name) {
        return hotelRepository.findAll().stream()
                .filter(hotel -> containsIgnoreCase(hotel.getCity(), city))
                .filter(hotel -> containsIgnoreCase(hotel.getName(), name))
                .sorted(Comparator.comparing(Hotel::getName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public HotelResponse getHotel(Long id) {
        return toResponse(getEntity(id));
    }

    public HotelResponse createHotel(HotelRequest request) {
        Hotel hotel = new Hotel(request.name(), request.city(), request.address());
        return toResponse(hotelRepository.save(hotel));
    }

    public HotelResponse updateHotel(Long id, HotelRequest request) {
        Hotel hotel = getEntity(id);
        hotel.updateDetails(request.name(), request.city(), request.address());
        return toResponse(hotelRepository.save(hotel));
    }

    public HotelResponse patchHotel(Long id, HotelPatchRequest request) {
        Hotel hotel = getEntity(id);
        String name = request.name() == null ? hotel.getName() : request.name();
        String city = request.city() == null ? hotel.getCity() : request.city();
        String address = request.address() == null ? hotel.getAddress() : request.address();
        hotel.updateDetails(name, city, address);
        return toResponse(hotelRepository.save(hotel));
    }

    public void deleteHotel(Long id) {
        Hotel hotel = getEntity(id);
        if (!roomRepository.findByHotel_Id(id).isEmpty()) {
            throw new BusinessRuleException("Сначала удалите номера этого отеля");
        }
        hotelRepository.delete(hotel);
    }

    private Hotel getEntity(Long id) {
        return hotelRepository.findById(id).orElseThrow(() -> new HotelNotFoundException(id));
    }

    private HotelResponse toResponse(Hotel hotel) {
        List<Room> rooms = roomRepository.findByHotel_Id(hotel.getId());
        BigDecimal fromPrice = rooms.stream()
                .map(Room::getPricePerNight)
                .min(BigDecimal::compareTo)
                .orElse(null);
        return new HotelResponse(hotel.getId(), hotel.getName(), hotel.getCity(), hotel.getAddress(),
                rooms.size(), fromPrice);
    }

    private boolean containsIgnoreCase(String value, String filter) {
        return filter == null || filter.isBlank()
                || value.toLowerCase(Locale.ROOT).contains(filter.trim().toLowerCase(Locale.ROOT));
    }
}
