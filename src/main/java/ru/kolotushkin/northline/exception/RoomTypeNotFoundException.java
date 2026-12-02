package ru.kolotushkin.northline.exception;

public class RoomTypeNotFoundException extends RuntimeException {
    public RoomTypeNotFoundException(Long id) {
        super("Тип номера с идентификатором " + id + " не найден");
    }
}
