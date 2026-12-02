package ru.kolotushkin.northline.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kolotushkin.northline.model.entity.RoomType;

import java.util.Optional;

public interface RoomTypeRepository extends JpaRepository<RoomType, Long> {
    Optional<RoomType> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}

