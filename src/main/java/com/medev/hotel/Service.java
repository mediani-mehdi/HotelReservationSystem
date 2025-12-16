package com.medev.hotel;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Service {

    private final List<Room> rooms = new ArrayList<>();
    private final List<User> users = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();

    public void setRoom(int roomNumber, RoomType roomType, int roomPricePerNight) {
        if (roomPricePerNight <= 0) {
            throw new IllegalArgumentException("Le prix par nuit doit être positif.");
        }

        Optional<Room> existingRoom = rooms.stream()
                .filter(r -> r.getRoomNumber() == roomNumber)
                .findFirst();

        if (existingRoom.isPresent()) {
            Room room = existingRoom.get();
            room.setRoomType(roomType);
            room.setPricePerNight(roomPricePerNight);
        } else {
            rooms.add(new Room(roomNumber, roomType, roomPricePerNight));
        }
    }

    public void setUser(int userId, int balance) {
        if (userId <= 0 || balance < 0) {
            throw new IllegalArgumentException("ID utilisateur ou solde initial invalide.");
        }

        boolean exists = users.stream().anyMatch(u -> u.getUserId() == userId);
        if (!exists) {
            users.add(new User(userId, balance));
        }
    }

    public void bookRoom(int userId, int roomNumber, LocalDate checkIn, LocalDate checkOut) {
        if (checkIn.isAfter(checkOut) || checkIn.isEqual(checkOut)) {
            System.err.println("Erreur de Réservation: Les dates sont invalides (Check-In doit être avant Check-Out).");
            return;
        }

        User user = users.stream().filter(u -> u.getUserId() == userId).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Erreur de Réservation: Utilisateur non trouvé."));
        Room room = rooms.stream().filter(r -> r.getRoomNumber() == roomNumber).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Erreur de Réservation: Chambre non trouvée."));

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        int totalPrice = room.getPricePerNight() * (int) nights;

        if (user.getBalance() < totalPrice) {
            System.err.printf("Erreur de Réservation: Solde insuffisant pour l'utilisateur %d (Prix total: %d, Solde: %d).%n",
                    userId, totalPrice, user.getBalance());
            return;
        }

        boolean isAvailable = bookings.stream()
                .filter(b -> b.getRoomSnapshot().getRoomNumber() == roomNumber)
                .noneMatch(b -> b.overlaps(checkIn, checkOut));

        if (!isAvailable) {
            System.err.printf("Erreur de Réservation: La chambre %d est déjà réservée durant cette période (%s à %s).%n",
                    roomNumber, checkIn, checkOut);
            return;
        }

        Booking newBooking = new Booking(user, room, checkIn, checkOut, (int) nights);
        bookings.add(newBooking);
        user.updateBalance(-totalPrice);

        System.out.printf("Réservation réussie: Chambre %d par Utilisateur %d pour %d nuits (Coût: %d).%n",
                roomNumber, userId, nights, totalPrice);
    }

    public void printAll() {
        System.out.println("--- Toutes les Chambres (Ordre de Création) ---");
        rooms.forEach(room ->
                System.out.printf("Room %d: Type=%s, Prix/Nuit=%d%n",
                        room.getRoomNumber(), room.getRoomType(), room.getPricePerNight()));

        System.out.println("\n--- Toutes les Réservations (Récemment Créées en premier) ---");
        for (int i = bookings.size() - 1; i >= 0; i--) {
            Booking b = bookings.get(i);
            Room snapshot = b.getRoomSnapshot();
            System.out.printf("Booking (ID User: %d): Room %d (%s, %d/Nuit) du %s au %s. Prix Total: %d%n",
                    b.getUser().getUserId(),
                    snapshot.getRoomNumber(), snapshot.getRoomType(), snapshot.getPricePerNight(),
                    b.getCheckIn(), b.getCheckOut(), b.getTotalPrice());
        }
    }

    public void printAllUsers() {
        System.out.println("--- Tous les Utilisateurs (Récemment Créés en premier) ---");
        for (int i = users.size() - 1; i >= 0; i--) {
            User user = users.get(i);
            System.out.printf("User ID: %d, Solde: %d%n", user.getUserId(), user.getBalance());
        }
    }

    public Optional<User> findUserById(int userId) {
        return users.stream().filter(u -> u.getUserId() == userId).findFirst();
    }
}
