package ru.kolotushkin.northline.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.kolotushkin.northline.model.entity.Booking;
import ru.kolotushkin.northline.model.entity.Client;
import ru.kolotushkin.northline.model.entity.Hotel;
import ru.kolotushkin.northline.model.entity.Room;
import ru.kolotushkin.northline.model.entity.RoomType;
import ru.kolotushkin.northline.repository.BookingRepository;
import ru.kolotushkin.northline.repository.ClientRepository;
import ru.kolotushkin.northline.repository.HotelRepository;
import ru.kolotushkin.northline.repository.RoomRepository;
import ru.kolotushkin.northline.repository.RoomTypeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class DemoDataLoader {

    @Bean
    @ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true", matchIfMissing = true)
    CommandLineRunner addDemoData(HotelRepository hotelRepository,
                                  RoomTypeRepository roomTypeRepository,
                                  RoomRepository roomRepository,
                                  ClientRepository clientRepository,
                                  BookingRepository bookingRepository) {
        return args -> {
            boolean databaseIsEmpty = hotelRepository.count() == 0
                    && roomTypeRepository.count() == 0
                    && roomRepository.count() == 0
                    && clientRepository.count() == 0
                    && bookingRepository.count() == 0;
            if (!databaseIsEmpty) return;

            RoomType standard = roomTypeRepository.save(
                    new RoomType("Базовый", "Практичный номер на одного или двоих"));
            RoomType comfort = roomTypeRepository.save(
                    new RoomType("Комфорт+", "Дополнительное пространство для отдыха"));
            RoomType family = roomTypeRepository.save(
                    new RoomType("Семейный", "Просторный номер для семьи или компании"));

            Client ilya = clientRepository.save(new Client("Илья Соколов", "ilya@example.com"));
            Client maxim = clientRepository.save(new Client("Максим Лебедев", "maxim@example.com"));
            Client alex = clientRepository.save(new Client("Алексей Морозов", "alex@example.com"));

            Hotel dock = hotelRepository.save(new Hotel(
                    "Dock 17 Hotel", "Санкт-Петербург", "Кожевенная линия, 17"));
            Hotel foundry = hotelRepository.save(new Hotel(
                    "Foundry City Hotel", "Москва", "Ленинградский проспект, 24"));
            Hotel ridge = hotelRepository.save(new Hotel(
                    "Ridge Park Inn", "Казань", "Улица Петербургская, 55"));

            Room dock101 = saveRoom(roomRepository, dock, standard, "101", 2, "3900.00");
            Room dock204 = saveRoom(roomRepository, dock, comfort, "204", 2, "6100.00");
            Room dock305 = saveRoom(roomRepository, dock, family, "305", 4, "8400.00");
            Room foundry12 = saveRoom(roomRepository, foundry, standard, "12", 2, "4700.00");
            saveRoom(roomRepository, foundry, comfort, "24", 3, "7200.00");
            saveRoom(roomRepository, foundry, family, "31", 4, "9100.00");
            saveRoom(roomRepository, ridge, standard, "7", 2, "3300.00");
            saveRoom(roomRepository, ridge, comfort, "15", 2, "5200.00");
            saveRoom(roomRepository, ridge, family, "23", 4, "6800.00");

            LocalDate today = LocalDate.now();
            Booking completed = new Booking(dock101, ilya, today.minusDays(8), today.minusDays(5),
                    2, dock101.getPricePerNight());
            completed.confirm();
            completed.complete();
            bookingRepository.save(completed);

            Booking cancelled = new Booking(dock204, maxim, today.minusDays(4), today.minusDays(2),
                    2, dock204.getPricePerNight());
            cancelled.cancel();
            bookingRepository.save(cancelled);

            Booking created = new Booking(dock305, alex, today.plusDays(30), today.plusDays(33),
                    3, dock305.getPricePerNight());
            bookingRepository.save(created);

            Booking confirmed = new Booking(foundry12, maxim, today.plusDays(14), today.plusDays(16),
                    2, foundry12.getPricePerNight());
            confirmed.confirm();
            bookingRepository.save(confirmed);
        };
    }

    private Room saveRoom(RoomRepository repository, Hotel hotel, RoomType type,
                          String number, int capacity, String price) {
        Room room = new Room(number, type, capacity, new BigDecimal(price));
        room.assignHotel(hotel);
        return repository.save(room);
    }
}
