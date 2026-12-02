package ru.kolotushkin.northline.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kolotushkin.northline.exception.BusinessRuleException;
import ru.kolotushkin.northline.exception.HotelNotFoundException;
import ru.kolotushkin.northline.exception.InvalidBookingDatesException;
import ru.kolotushkin.northline.exception.RoomCapacityExceededException;
import ru.kolotushkin.northline.exception.RoomNotFoundException;
import ru.kolotushkin.northline.exception.RoomTypeNotFoundException;
import ru.kolotushkin.northline.model.dto.RoomCreateRequest;
import ru.kolotushkin.northline.model.dto.RoomRequest;
import ru.kolotushkin.northline.model.dto.RoomResponse;
import ru.kolotushkin.northline.model.entity.BookingStatus;
import ru.kolotushkin.northline.model.entity.Hotel;
import ru.kolotushkin.northline.model.entity.Room;
import ru.kolotushkin.northline.model.entity.RoomType;
import ru.kolotushkin.northline.repository.BookingRepository;
import ru.kolotushkin.northline.repository.HotelRepository;
import ru.kolotushkin.northline.repository.RoomRepository;
import ru.kolotushkin.northline.repository.RoomTypeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class RoomService {
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final BookingRepository bookingRepository;

    public RoomService(RoomRepository roomRepository, HotelRepository hotelRepository,
                       RoomTypeRepository roomTypeRepository, BookingRepository bookingRepository) {
        this.roomRepository = roomRepository;
        this.hotelRepository = hotelRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> findAllRooms() {
        return roomRepository.findAll().stream()
                .sorted(Comparator.comparing((Room room) -> room.getHotel().getName())
                        .thenComparing(Room::getNumber))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoomResponse getRoom(Long id) {
        Room room = roomRepository.findById(id).orElseThrow(() -> new RoomNotFoundException(id));
        return toResponse(room);
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> findHotelRooms(Long hotelId, Integer capacity,
                                             BigDecimal minPrice, BigDecimal maxPrice) {
        if (!hotelRepository.existsById(hotelId)) throw new HotelNotFoundException(hotelId);
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("Минимальная цена не может быть больше максимальной");
        }
        return roomRepository.findByHotel_Id(hotelId).stream()
                .filter(room -> capacity == null || room.getCapacity() >= capacity)
                .filter(room -> minPrice == null || room.getPricePerNight().compareTo(minPrice) >= 0)
                .filter(room -> maxPrice == null || room.getPricePerNight().compareTo(maxPrice) <= 0)
                .sorted(Comparator.comparing(Room::getPricePerNight))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> findAvailableRooms(Long hotelId, LocalDate checkIn, LocalDate checkOut,
                                                  int guestCount) {
        validateSearchDates(checkIn, checkOut);
        if (guestCount <= 0) throw new IllegalArgumentException("Количество гостей должно быть больше нуля");
        if (hotelId != null && !hotelRepository.existsById(hotelId)) {
            throw new HotelNotFoundException(hotelId);
        }

        Set<Long> occupiedRoomIds = bookingRepository.findAll().stream()
                .filter(booking -> booking.getStatus() != BookingStatus.CANCELLED)
                .filter(booking -> booking.overlaps(checkIn, checkOut))
                .map(booking -> booking.getRoom().getId())
                .collect(Collectors.toSet());

        return roomRepository.findAll().stream()
                .filter(room -> hotelId == null || room.getHotel().getId().equals(hotelId))
                .filter(room -> room.canAccommodate(guestCount))
                .filter(room -> !occupiedRoomIds.contains(room.getId()))
                .sorted(Comparator.comparing(Room::getPricePerNight))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoomResponse findCheapestAvailableRoom(Long hotelId, LocalDate checkIn,
                                                   LocalDate checkOut, int guestCount) {
        return findAvailableRooms(hotelId, checkIn, checkOut, guestCount).stream()
                .min(Comparator.comparing(RoomResponse::pricePerNight))
                .orElseThrow(() -> new BusinessRuleException("На эти даты свободных номеров нет"));
    }

    public RoomResponse createRoom(Long hotelId, RoomCreateRequest request) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException(hotelId));
        RoomType type = roomTypeRepository.findById(request.roomTypeId())
                .orElseThrow(() -> new RoomTypeNotFoundException(request.roomTypeId()));
        if (roomRepository.existsByHotel_IdAndNumberIgnoreCase(hotel.getId(), request.number())) {
            throw new BusinessRuleException("В этом отеле уже есть номер с таким номером");
        }
        Room room = new Room(request.number(), type, request.capacity(), request.pricePerNight());
        room.assignHotel(hotel);
        return toResponse(roomRepository.save(room));
    }

    public RoomResponse updateRoom(Long id, RoomRequest request) {
        Room room = roomRepository.findById(id).orElseThrow(() -> new RoomNotFoundException(id));
        Hotel hotel = hotelRepository.findById(request.hotelId())
                .orElseThrow(() -> new HotelNotFoundException(request.hotelId()));
        RoomType type = roomTypeRepository.findById(request.roomTypeId())
                .orElseThrow(() -> new RoomTypeNotFoundException(request.roomTypeId()));
        if (roomRepository.existsByHotel_IdAndNumberIgnoreCaseAndIdNot(
                hotel.getId(), request.number(), id)) {
            throw new BusinessRuleException("В этом отеле уже есть номер с таким номером");
        }
        if (!bookingRepository.findByRoom_Id(id).isEmpty()) {
            throw new BusinessRuleException("Нельзя менять номер комнаты, у которой есть история бронирований");
        }
        room.updateDetails(request.number(), type, request.capacity(), request.pricePerNight());
        room.assignHotel(hotel);
        return toResponse(roomRepository.save(room));
    }

    public void deleteRoom(Long id) {
        Room room = roomRepository.findById(id).orElseThrow(() -> new RoomNotFoundException(id));
        if (!bookingRepository.findByRoom_Id(id).isEmpty()) {
            throw new BusinessRuleException("Нельзя удалить номер, у которого есть история бронирований");
        }
        room.detach();
        roomRepository.delete(room);
    }

    private void validateSearchDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new InvalidBookingDatesException("Дата выезда должна быть позже даты заезда");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new InvalidBookingDatesException("Дата заезда не может быть в прошлом");
        }
    }

    private RoomResponse toResponse(Room room) {
        return new RoomResponse(room.getId(), room.getHotel().getId(), room.getHotel().getName(),
                room.getNumber(), room.getRoomType().getId(), room.getRoomType().getName(),
                room.getCapacity(), room.getPricePerNight());
    }
}
