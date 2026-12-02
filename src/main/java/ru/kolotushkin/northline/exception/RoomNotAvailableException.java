package ru.kolotushkin.northline.exception;

public class RoomNotAvailableException extends RuntimeException {
    public RoomNotAvailableException() {
        super("Этот номер уже занят на выбранные даты");
    }
}
