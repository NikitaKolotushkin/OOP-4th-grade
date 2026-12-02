package ru.kolotushkin.northline.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(name = "check_in", nullable = false)
    private LocalDate checkIn;

    @Column(name = "check_out", nullable = false)
    private LocalDate checkOut;

    @Column(name = "guest_count", nullable = false)
    private int guestCount;

    @Column(name = "price_per_night", nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePerNight;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.CREATED;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected Booking() {
    }

    public Booking(Room room, Client client, LocalDate checkIn, LocalDate checkOut,
                   int guestCount, BigDecimal pricePerNight) {
        if (room == null || client == null) {
            throw new IllegalArgumentException("Для бронирования нужны номер и клиент");
        }
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Дата выезда должна быть позже даты заезда");
        }
        if (guestCount <= 0 || !room.canAccommodate(guestCount)) {
            throw new IllegalArgumentException("Количество гостей не подходит для этого номера");
        }
        if (pricePerNight == null || pricePerNight.signum() <= 0) {
            throw new IllegalArgumentException("Цена за ночь должна быть больше нуля");
        }
        this.room = room;
        this.client = client;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guestCount = guestCount;
        this.pricePerNight = pricePerNight;
        this.total = calculateTotal();
        this.status = BookingStatus.CREATED;
        client.addBooking(this);
    }

    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public BigDecimal calculateTotal() {
        return pricePerNight.multiply(BigDecimal.valueOf(getNights()));
    }

    public boolean overlaps(LocalDate requestedCheckIn, LocalDate requestedCheckOut) {
        return requestedCheckIn.isBefore(checkOut) && requestedCheckOut.isAfter(checkIn);
    }

    public void updateDetails(Room newRoom, Client newClient, LocalDate newCheckIn,
                              LocalDate newCheckOut, int newGuestCount) {
        if (status != BookingStatus.CREATED) {
            throw new IllegalStateException("Изменять можно только новое бронирование");
        }
        if (newRoom == null || newClient == null) {
            throw new IllegalArgumentException("Для бронирования нужны номер и клиент");
        }
        if (newCheckIn == null || newCheckOut == null || !newCheckOut.isAfter(newCheckIn)) {
            throw new IllegalArgumentException("Дата выезда должна быть позже даты заезда");
        }
        if (newGuestCount <= 0 || !newRoom.canAccommodate(newGuestCount)) {
            throw new IllegalArgumentException("Количество гостей не подходит для этого номера");
        }
        boolean roomChanged = this.room != newRoom
                && (this.room.getId() == null || !this.room.getId().equals(newRoom.getId()));
        if (this.client != newClient) {
            this.client.removeBooking(this);
            newClient.addBooking(this);
            this.client = newClient;
        }
        this.room = newRoom;
        if (roomChanged) this.pricePerNight = newRoom.getPricePerNight();
        this.checkIn = newCheckIn;
        this.checkOut = newCheckOut;
        this.guestCount = newGuestCount;
        this.total = calculateTotal();
    }

    public void confirm() {
        if (status != BookingStatus.CREATED) {
            throw new IllegalStateException("Подтвердить можно только новое бронирование");
        }
        status = BookingStatus.CONFIRMED;
    }

    public void cancel() {
        if (status == BookingStatus.COMPLETED || status == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Это бронирование нельзя отменить");
        }
        status = BookingStatus.CANCELLED;
    }

    public void complete() {
        if (status != BookingStatus.CONFIRMED || LocalDate.now().isBefore(checkOut)) {
            throw new IllegalStateException("Завершить можно подтверждённое проживание после даты выезда");
        }
        status = BookingStatus.COMPLETED;
    }

    @PrePersist
    private void setCreatedAt() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Room getRoom() { return room; }
    public Client getClient() { return client; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public int getGuestCount() { return guestCount; }
    public BigDecimal getPricePerNight() { return pricePerNight; }
    public BigDecimal getTotal() { return total; }
    public BookingStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        Booking booking = (Booking) object;
        return id != null && id.equals(booking.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Booking{id=" + id + ", status=" + status + ", total=" + total + "}";
    }
}
