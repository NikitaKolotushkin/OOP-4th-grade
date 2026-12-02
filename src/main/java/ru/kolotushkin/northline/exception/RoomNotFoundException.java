package ru.kolotushkin.northline.exception;

public class RoomNotFoundException extends RuntimeException {
    public RoomNotFoundException(Long id) {
        super("Номер с идентификатором " + id + " не найден");
    }
}
