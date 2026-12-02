package ru.kolotushkin.northline.exception;

public class BookingNotFoundException extends RuntimeException {
    public BookingNotFoundException(Long id) {
        super("Бронирование с идентификатором " + id + " не найдено");
    }
}
