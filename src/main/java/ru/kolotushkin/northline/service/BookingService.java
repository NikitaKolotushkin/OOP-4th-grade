package ru.kolotushkin.northline.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kolotushkin.northline.exception.BookingNotFoundException;
import ru.kolotushkin.northline.exception.ClientNotFoundException;
import ru.kolotushkin.northline.exception.InvalidBookingDatesException;
import ru.kolotushkin.northline.exception.InvalidBookingStateException;
import ru.kolotushkin.northline.exception.RoomCapacityExceededException;
import ru.kolotushkin.northline.exception.RoomNotAvailableException;
import ru.kolotushkin.northline.exception.RoomNotFoundException;
import ru.kolotushkin.northline.model.dto.BookingRequest;
import ru.kolotushkin.northline.model.dto.BookingResponse;
import ru.kolotushkin.northline.model.dto.BookingStatisticsResponse;
import ru.kolotushkin.northline.model.entity.Booking;
import ru.kolotushkin.northline.model.entity.BookingStatus;
import ru.kolotushkin.northline.model.entity.Client;
import ru.kolotushkin.northline.model.entity.Room;
import ru.kolotushkin.northline.repository.BookingRepository;
import ru.kolotushkin.northline.repository.ClientRepository;
import ru.kolotushkin.northline.repository.RoomRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingService {
    private final BookingRepository bookingRepository;
    private final ClientRepository clientRepository;
    private final RoomRepository roomRepository;

    public BookingService(BookingRepository bookingRepository, ClientRepository clientRepository,
                          RoomRepository roomRepository) {
        this.bookingRepository = bookingRepository;
        this.clientRepository = clientRepository;
        this.roomRepository = roomRepository;
    }

    public BookingResponse createBooking(BookingRequest request) {
        validateDates(request.checkIn(), request.checkOut());
        if (request.guestCount() <= 0) {
            throw new IllegalArgumentException("Количество гостей должно быть больше нуля");
        }

        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new ClientNotFoundException(request.clientId()));
        Room room = roomRepository.findById(request.roomId())
                .orElseThrow(() -> new RoomNotFoundException(request.roomId()));

        if (!room.canAccommodate(request.guestCount())) {
            throw new RoomCapacityExceededException(room.getCapacity(), request.guestCount());
        }

        boolean hasOverlap = bookingRepository.findByRoom_Id(room.getId()).stream()
                .filter(booking -> booking.getStatus() != BookingStatus.CANCELLED)
                .anyMatch(booking -> booking.overlaps(request.checkIn(), request.checkOut()));
        if (hasOverlap) throw new RoomNotAvailableException();

        Booking booking = new Booking(room, client, request.checkIn(), request.checkOut(),
                request.guestCount(), room.getPricePerNight());
        return toResponse(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long id) {
        return toResponse(findEntity(id));
    }

    public BookingResponse updateBooking(Long id, BookingRequest request) {
        validateDates(request.checkIn(), request.checkOut());
        Booking booking = findEntity(id);
        if (booking.getStatus() != BookingStatus.CREATED) {
            throw new InvalidBookingStateException("Редактировать можно только новое бронирование со статусом CREATED");
        }
        if (request.guestCount() <= 0) {
            throw new IllegalArgumentException("Количество гостей должно быть больше нуля");
        }
        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new ClientNotFoundException(request.clientId()));
        Room room = roomRepository.findById(request.roomId())
                .orElseThrow(() -> new RoomNotFoundException(request.roomId()));
        if (!room.canAccommodate(request.guestCount())) {
            throw new RoomCapacityExceededException(room.getCapacity(), request.guestCount());
        }
        boolean hasOverlap = bookingRepository.findByRoom_Id(room.getId()).stream()
                .filter(other -> !other.getId().equals(id))
                .filter(other -> other.getStatus() != BookingStatus.CANCELLED)
                .anyMatch(other -> other.overlaps(request.checkIn(), request.checkOut()));
        if (hasOverlap) throw new RoomNotAvailableException();

        try {
            booking.updateDetails(room, client, request.checkIn(), request.checkOut(), request.guestCount());
        } catch (IllegalStateException exception) {
            throw new InvalidBookingStateException(exception.getMessage());
        }
        return toResponse(bookingRepository.save(booking));
    }

    public void deleteBooking(Long id) {
        Booking booking = findEntity(id);
        if (booking.getStatus() != BookingStatus.CREATED) {
            throw new InvalidBookingStateException("Физически удалить можно только новое бронирование; подтверждённые брони отменяют");
        }
        booking.getClient().removeBooking(booking);
        bookingRepository.delete(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> findBookings(Long clientId, Long hotelId, BookingStatus status) {
        return bookingRepository.findAll().stream()
                .filter(booking -> clientId == null || booking.getClient().getId().equals(clientId))
                .filter(booking -> hotelId == null || booking.getRoom().getHotel().getId().equals(hotelId))
                .filter(booking -> status == null || booking.getStatus() == status)
                .sorted(Comparator.comparing(Booking::getCreatedAt).reversed())
                .map(this::toResponse)
                .toList();
    }

    public BookingResponse confirmBooking(Long id) {
        Booking booking = findEntity(id);
        try {
            booking.confirm();
        } catch (IllegalStateException exception) {
            throw new InvalidBookingStateException(exception.getMessage());
        }
        return toResponse(bookingRepository.save(booking));
    }

    public BookingResponse cancelBooking(Long id) {
        Booking booking = findEntity(id);
        try {
            booking.cancel();
        } catch (IllegalStateException exception) {
            throw new InvalidBookingStateException(exception.getMessage());
        }
        return toResponse(bookingRepository.save(booking));
    }

    public BookingResponse completeBooking(Long id) {
        Booking booking = findEntity(id);
        try {
            booking.complete();
        } catch (IllegalStateException exception) {
            throw new InvalidBookingStateException(exception.getMessage());
        }
        return toResponse(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public BookingStatisticsResponse getStatistics(Long hotelId, LocalDate from, LocalDate to) {
        if (from != null && to != null && to.isBefore(from)) {
            throw new IllegalArgumentException("Дата окончания периода не может быть раньше начала");
        }
        List<Booking> selected = bookingRepository.findAll().stream()
                .filter(booking -> hotelId == null || booking.getRoom().getHotel().getId().equals(hotelId))
                .filter(booking -> from == null || !booking.getCheckIn().isBefore(from))
                .filter(booking -> to == null || !booking.getCheckIn().isAfter(to))
                .toList();

        Map<String, Long> byStatus = selected.stream()
                .collect(Collectors.groupingBy(booking -> booking.getStatus().name(), Collectors.counting()));

        BigDecimal totalAmount = selected.stream()
                .filter(booking -> booking.getStatus() != BookingStatus.CANCELLED)
                .map(Booking::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new BookingStatisticsResponse(selected.size(), totalAmount, byStatus);
    }

    private Booking findEntity(Long id) {
        return bookingRepository.findById(id).orElseThrow(() -> new BookingNotFoundException(id));
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new InvalidBookingDatesException("Дата выезда должна быть позже даты заезда");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new InvalidBookingDatesException("Дата заезда не может быть в прошлом");
        }
    }

    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(booking.getId(), booking.getClient().getId(),
                booking.getClient().getFullName(), booking.getRoom().getId(), booking.getRoom().getNumber(),
                booking.getRoom().getHotel().getName(), booking.getCheckIn(), booking.getCheckOut(),
                booking.getNights(), booking.getGuestCount(), booking.getPricePerNight(), booking.getTotal(),
                booking.getStatus(), booking.getCreatedAt());
    }
}
