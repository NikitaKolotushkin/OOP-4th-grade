package ru.kolotushkin.northline.exception;

public class RoomCapacityExceededException extends RuntimeException {
    public RoomCapacityExceededException(int capacity, int guestCount) {
        super("Вместимость номера — " + capacity + ", гостей указано: " + guestCount);
    }
}
