package com.medev.hotel;

import java.time.LocalDate;

public class Booking {

    private final User user;
    private final Room roomSnapshot;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final int totalPrice;
    private final int nights;

    public Booking(User user, Room room, LocalDate checkIn, LocalDate checkOut, int nights) {
        this.user = user;
        this.roomSnapshot = new Room(room.getRoomNumber(), room.getRoomType(), room.getPricePerNight());
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.nights = nights;
        this.totalPrice = room.getPricePerNight() * nights;
    }

    public User getUser() {
        return user;
    }

    public Room getRoomSnapshot() {
        return roomSnapshot;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public int getNights() {
        return nights;
    }

    public boolean overlaps(LocalDate newCheckIn, LocalDate newCheckOut) {
        return newCheckIn.isBefore(checkOut) && checkOut.isBefore(newCheckOut.plusDays(1))
                || checkIn.isBefore(newCheckOut) && newCheckIn.isBefore(checkOut);
    }
}
