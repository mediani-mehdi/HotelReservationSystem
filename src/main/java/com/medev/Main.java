package com.medev;

import com.medev.hotel.RoomType;
import com.medev.hotel.Service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Service service = new Service();
        Scanner in = new Scanner(System.in);

        System.out.println("Hotel Reservation System - Interactive Console");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Select option: ");
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addRoom(service, in);
                    case "2" -> addUser(service, in);
                    case "3" -> bookRoom(service, in);
                    case "4" -> service.printAllUsers();
                    case "5" -> service.printAll();
                    case "6" -> findUser(service, in);
                    case "0" -> running = false;
                    default -> System.out.println("Unknown option, please try again.");
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
            System.out.println();
        }

        System.out.println("Exiting. Goodbye.");
        in.close();
    }

    private static void printMenu() {
        System.out.println("\n--- Menu ---");
        System.out.println("1) Add Room");
        System.out.println("2) Add User");
        System.out.println("3) Book Room");
        System.out.println("4) List Users");
        System.out.println("5) List Rooms & Bookings");
        System.out.println("6) Find User by ID");
        System.out.println("0) Exit");
    }

    private static void addRoom(Service service, Scanner in) {
        System.out.print("Room number (int): ");
        int roomNumber = Integer.parseInt(in.nextLine().trim());
        System.out.print("Room type (STANDARD_SUITE, JUNIOR_SUITE, MASTER_SUITE): ");
        String typeStr = in.nextLine().trim().toUpperCase();
        RoomType type;
        try {
            type = RoomType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid room type.");
            return;
        }
        System.out.print("Price per night (int): ");
        int price = Integer.parseInt(in.nextLine().trim());
        service.setRoom(roomNumber, type, price);
        System.out.printf("Room %d added/updated.%n", roomNumber);
    }

    private static void addUser(Service service, Scanner in) {
        System.out.print("User id (int): ");
        int userId = Integer.parseInt(in.nextLine().trim());
        System.out.print("Initial balance (int): ");
        int balance = Integer.parseInt(in.nextLine().trim());
        service.setUser(userId, balance);
        System.out.printf("User %d added.%n", userId);
    }

    private static void bookRoom(Service service, Scanner in) {
        System.out.print("User id (int): ");
        int userId = Integer.parseInt(in.nextLine().trim());
        System.out.print("Room number (int): ");
        int roomNumber = Integer.parseInt(in.nextLine().trim());
        System.out.print("Check-in date (yyyy-MM-dd): ");
        String inStr = in.nextLine().trim();
        System.out.print("Check-out date (yyyy-MM-dd): ");
        String outStr = in.nextLine().trim();
        try {
            LocalDate checkIn = LocalDate.parse(inStr);
            LocalDate checkOut = LocalDate.parse(outStr);
            service.bookRoom(userId, roomNumber, checkIn, checkOut);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use yyyy-MM-dd.");
        }
    }

    private static void findUser(Service service, Scanner in) {
        System.out.print("User id (int): ");
        int userId = Integer.parseInt(in.nextLine().trim());
        Optional.ofNullable(service.findUserById(userId).orElse(null)).ifPresentOrElse(
                u -> System.out.printf("User %d - Balance: %d%n", u.getUserId(), u.getBalance()),
                () -> System.out.println("User not found")
        );
    }
}