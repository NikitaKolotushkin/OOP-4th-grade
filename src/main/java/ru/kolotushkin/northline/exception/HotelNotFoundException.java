package ru.kolotushkin.northline.exception;

public class HotelNotFoundException extends RuntimeException {
    public HotelNotFoundException(Long id) {
        super("Отель с идентификатором " + id + " не найден");
    }
}
