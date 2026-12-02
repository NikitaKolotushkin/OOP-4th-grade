package ru.kolotushkin.northline.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kolotushkin.northline.model.entity.Booking;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByRoom_Id(Long roomId);
    List<Booking> findByClient_Id(Long clientId);
    List<Booking> findByRoom_Hotel_Id(Long hotelId);
}
