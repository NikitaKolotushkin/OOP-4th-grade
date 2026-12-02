package ru.kolotushkin.northline.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kolotushkin.northline.exception.InvalidBookingDatesException;
import ru.kolotushkin.northline.exception.RoomCapacityExceededException;
import ru.kolotushkin.northline.exception.RoomNotAvailableException;
import ru.kolotushkin.northline.model.dto.BookingRequest;
import ru.kolotushkin.northline.model.dto.BookingResponse;
import ru.kolotushkin.northline.model.entity.Booking;
import ru.kolotushkin.northline.model.entity.Client;
import ru.kolotushkin.northline.model.entity.Hotel;
import ru.kolotushkin.northline.model.entity.Room;
import ru.kolotushkin.northline.model.entity.RoomType;
import ru.kolotushkin.northline.repository.BookingRepository;
import ru.kolotushkin.northline.repository.ClientRepository;
import ru.kolotushkin.northline.repository.RoomRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BookingServiceTest {
    @Mock private BookingRepository bookingRepository;
    @Mock private ClientRepository clientRepository;
    @Mock private RoomRepository roomRepository;

    private BookingService service;
    private Client client;
    private Room room;

    @BeforeEach
    void setUp() {
        service = new BookingService(bookingRepository, clientRepository, roomRepository);
        client = new Client("Иван Петров", "ivan@example.com");
        room = new Room("101", new RoomType("Стандарт", "Базовый номер"),
                2, new BigDecimal("4200.00"));
        room.assignHotel(new Hotel("North Hotel", "Казань", "Улица 1"));
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(roomRepository.findById(10L)).thenReturn(Optional.of(room));
        when(bookingRepository.findByRoom_Id(nullable(Long.class))).thenReturn(List.of());
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createsBookingAndCalculatesTotal() {
        LocalDate checkIn = LocalDate.now().plusDays(3);
        BookingRequest request = new BookingRequest(1L, 10L, checkIn, checkIn.plusDays(2), 2);
        BookingResponse response = service.createBooking(request);
        assertEquals(2, response.nights());
        assertEquals(new BigDecimal("8400.00"), response.total());
    }

    @Test
    void rejectsBookingWhenGuestsExceedCapacity() {
        LocalDate checkIn = LocalDate.now().plusDays(3);
        BookingRequest request = new BookingRequest(1L, 10L, checkIn, checkIn.plusDays(1), 3);
        assertThrows(RoomCapacityExceededException.class, () -> service.createBooking(request));
    }

    @Test
    void rejectsPastCheckInDate() {
        LocalDate checkIn = LocalDate.now().minusDays(1);
        BookingRequest request = new BookingRequest(1L, 10L, checkIn, checkIn.plusDays(2), 2);
        assertThrows(InvalidBookingDatesException.class, () -> service.createBooking(request));
    }

    @Test
    void rejectsOverlappingReservation() {
        LocalDate existingCheckIn = LocalDate.now().plusDays(4);
        Booking existing = new Booking(room, client, existingCheckIn, existingCheckIn.plusDays(3),
                2, room.getPricePerNight());
        when(bookingRepository.findByRoom_Id(nullable(Long.class))).thenReturn(List.of(existing));
        LocalDate requestedCheckIn = LocalDate.now().plusDays(5);
        BookingRequest request = new BookingRequest(1L, 10L, requestedCheckIn, requestedCheckIn.plusDays(2), 2);
        assertThrows(RoomNotAvailableException.class, () -> service.createBooking(request));
    }
}
