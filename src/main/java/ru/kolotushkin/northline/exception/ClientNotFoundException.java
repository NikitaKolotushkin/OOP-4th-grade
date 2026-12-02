package ru.kolotushkin.northline.exception;

public class ClientNotFoundException extends RuntimeException {
    public ClientNotFoundException(Long id) {
        super("Клиент с идентификатором " + id + " не найден");
    }
}
