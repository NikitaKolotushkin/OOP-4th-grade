package ru.kolotushkin.northline.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kolotushkin.northline.model.entity.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
