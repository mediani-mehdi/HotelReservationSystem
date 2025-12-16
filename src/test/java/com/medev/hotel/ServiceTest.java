package com.medev.hotel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ServiceTest {

    private Service service;

    @BeforeEach
    void setUp() {
        service = new Service();
    }

    @Test
    void successfulBookingReducesBalance() {
        service.setRoom(101, RoomType.STANDARD_SUITE, 100);
        service.setUser(1, 500);

        LocalDate checkIn = LocalDate.of(2025, 12, 1);
        LocalDate checkOut = LocalDate.of(2025, 12, 4);

        service.bookRoom(1, 101, checkIn, checkOut);

        assertEquals(200, service.findUserById(1).orElseThrow(() -> new AssertionError("User 1 not found")).getBalance());
    }

    @Test
    void insufficientBalanceDoesNotChangeBalance() {
        service.setRoom(102, RoomType.JUNIOR_SUITE, 100);
        service.setUser(2, 100);

        LocalDate checkIn = LocalDate.of(2025, 12, 1);
        LocalDate checkOut = LocalDate.of(2025, 12, 6);

        service.bookRoom(2, 102, checkIn, checkOut);

        assertEquals(100, service.findUserById(2).orElseThrow(() -> new AssertionError("User 2 not found")).getBalance());
    }

    @Test
    void overlappingBookingPreventsSecondBooking() {
        service.setRoom(103, RoomType.MASTER_SUITE, 100);
        service.setUser(3, 500);
        service.setUser(4, 500);

        LocalDate checkIn1 = LocalDate.of(2025, 12, 10);
        LocalDate checkOut1 = LocalDate.of(2025, 12, 13);

        LocalDate checkIn2 = LocalDate.of(2025, 12, 12);
        LocalDate checkOut2 = LocalDate.of(2025, 12, 15);

        service.bookRoom(3, 103, checkIn1, checkOut1);
        service.bookRoom(4, 103, checkIn2, checkOut2);

        assertEquals(200, service.findUserById(3).orElseThrow(() -> new AssertionError("User 3 not found")).getBalance());
        assertEquals(500, service.findUserById(4).orElseThrow(() -> new AssertionError("User 4 not found")).getBalance());
    }

    @Test
    void invalidDatesRejected() {
        service.setRoom(104, RoomType.STANDARD_SUITE, 100);
        service.setUser(5, 300);

        LocalDate checkIn = LocalDate.of(2025, 12, 5);
        LocalDate checkOut = LocalDate.of(2025, 12, 5);

        service.bookRoom(5, 104, checkIn, checkOut);

        assertEquals(300, service.findUserById(5).orElseThrow(() -> new AssertionError("User 5 not found")).getBalance());
    }
}
