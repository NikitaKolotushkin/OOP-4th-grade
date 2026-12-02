package ru.kolotushkin.northline.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "hotels")
public class Hotel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 200)
    private String address;

    @OneToMany(mappedBy = "hotel")
    private List<Room> rooms = new ArrayList<>();

    protected Hotel() {
    }

    public Hotel(String name, String city, String address) {
        this.name = requireText(name, "Название отеля");
        this.city = requireText(city, "Город");
        this.address = requireText(address, "Адрес");
    }

    public void updateDetails(String name, String city, String address) {
        this.name = requireText(name, "Название отеля");
        this.city = requireText(city, "Город");
        this.address = requireText(address, "Адрес");
    }

    public void addRoom(Room room) {
        Objects.requireNonNull(room, "Номер не может быть пустым");
        room.assignHotel(this);
    }

    void addRoomReference(Room room) {
        if (rooms.stream().noneMatch(existing -> existing == room)) {
            rooms.add(room);
        }
    }

    void removeRoomReference(Room room) {
        rooms.removeIf(existing -> existing == room);
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " не должно быть пустым");
        }
        return value.trim();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public String getAddress() { return address; }
    public List<Room> getRooms() { return List.copyOf(rooms); }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        Hotel hotel = (Hotel) object;
        return id != null && id.equals(hotel.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Hotel{id=" + id + ", name='" + name + "', city='" + city + "'}";
    }
}
