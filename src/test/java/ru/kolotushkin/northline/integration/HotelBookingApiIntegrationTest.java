package ru.kolotushkin.northline.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;
import ru.kolotushkin.northline.model.dto.BookingRequest;
import ru.kolotushkin.northline.model.dto.BookingResponse;
import ru.kolotushkin.northline.model.dto.ClientRequest;
import ru.kolotushkin.northline.model.dto.ClientResponse;
import ru.kolotushkin.northline.model.dto.HotelRequest;
import ru.kolotushkin.northline.model.dto.HotelResponse;
import ru.kolotushkin.northline.model.dto.RoomCreateRequest;
import ru.kolotushkin.northline.model.dto.RoomResponse;
import ru.kolotushkin.northline.model.dto.RoomTypeRequest;
import ru.kolotushkin.northline.model.dto.RoomTypeResponse;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:northline-api-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "app.demo-data.enabled=false",
        "spring.h2.console.enabled=false"
})
class HotelBookingApiIntegrationTest {
    @Autowired private TestRestTemplate http;

    @Test
    void createsHotelRoomAndBookingAndRejectsInvalidScenarios() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        HotelRequest hotelRequest = new HotelRequest("Test hotel " + suffix, "Казань", "Улица тестовая, 1");
        ResponseEntity<HotelResponse> hotelResponse = http.postForEntity("/api/hotels", hotelRequest, HotelResponse.class);
        assertEquals(HttpStatus.CREATED, hotelResponse.getStatusCode());
        assertNotNull(hotelResponse.getBody());
        Long hotelId = hotelResponse.getBody().id();

        RoomTypeRequest typeRequest = new RoomTypeRequest("Type " + suffix, "Для интеграционного теста");
        ResponseEntity<RoomTypeResponse> typeResponse = http.postForEntity("/api/room-types", typeRequest, RoomTypeResponse.class);
        assertEquals(HttpStatus.CREATED, typeResponse.getStatusCode());
        Long typeId = typeResponse.getBody().id();

        ClientRequest clientRequest = new ClientRequest("Тестовый клиент " + suffix, suffix + "@example.com");
        ResponseEntity<ClientResponse> clientResponse = http.postForEntity("/api/clients", clientRequest, ClientResponse.class);
        assertEquals(HttpStatus.CREATED, clientResponse.getStatusCode());
        Long clientId = clientResponse.getBody().id();

        RoomCreateRequest roomRequest = new RoomCreateRequest("T-" + suffix, typeId, 2, new java.math.BigDecimal("4200.00"));
        ResponseEntity<RoomResponse> roomResponse = http.postForEntity("/api/hotels/" + hotelId + "/rooms", roomRequest, RoomResponse.class);
        assertEquals(HttpStatus.CREATED, roomResponse.getStatusCode());
        Long roomId = roomResponse.getBody().id();

        LocalDate checkIn = LocalDate.now().plusDays(12);
        BookingRequest bookingRequest = new BookingRequest(clientId, roomId, checkIn, checkIn.plusDays(2), 2);
        ResponseEntity<BookingResponse> bookingResponse = http.postForEntity("/api/bookings", bookingRequest, BookingResponse.class);
        assertEquals(HttpStatus.CREATED, bookingResponse.getStatusCode());
        assertEquals(new java.math.BigDecimal("8400.00"), bookingResponse.getBody().total());

        ResponseEntity<String> overlapResponse = http.postForEntity("/api/bookings", bookingRequest, String.class);
        assertEquals(HttpStatus.CONFLICT, overlapResponse.getStatusCode());

        BookingRequest tooManyGuests = new BookingRequest(clientId, roomId, checkIn.plusDays(5), checkIn.plusDays(6), 3);
        ResponseEntity<String> capacityResponse = http.postForEntity("/api/bookings", tooManyGuests, String.class);
        assertEquals(HttpStatus.CONFLICT, capacityResponse.getStatusCode());

        ResponseEntity<HotelResponse> getHotel = http.getForEntity("/api/hotels/" + hotelId, HotelResponse.class);
        assertEquals(HttpStatus.OK, getHotel.getStatusCode());
        assertEquals(hotelRequest.name(), getHotel.getBody().name());
    }

    @Test
    void missingHotelReturnsNotFound() {
        ResponseEntity<String> response = http.getForEntity("/api/hotels/99999999", String.class);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
