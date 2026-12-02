package ru.kolotushkin.northline.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kolotushkin.northline.model.entity.Room;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByHotel_Id(Long hotelId);
    boolean existsByHotel_IdAndNumberIgnoreCase(Long hotelId, String number);
    boolean existsByHotel_IdAndNumberIgnoreCaseAndIdNot(Long hotelId, String number, Long id);
    boolean existsByRoomType_Id(Long roomTypeId);
}
