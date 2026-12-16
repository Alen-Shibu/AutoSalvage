package com.autosalvage.service;

import com.autosalvage.entity.Car;
import com.autosalvage.entity.InspectionBooking;
import com.autosalvage.entity.User;
import com.autosalvage.repository.CarRepository;
import com.autosalvage.repository.InspectionBookingRepository;
import com.autosalvage.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InspectionServiceTest {
    @Mock
    private InspectionBookingRepository bookings;

    @Mock
    private CarRepository cars;

    @Mock
    private UserRepository users;

    @InjectMocks
    private InspectionService inspections;

    @Test
    void sellerCannotBookTheirOwnCar() {
        User seller = userWithId(1L, "Sam");
        Car car = carFor(seller);
        when(cars.findById(1L)).thenReturn(Optional.of(car));

        assertThrows(
                SecurityException.class,
                () -> inspections.book(1L, 1L, tomorrow(), "09:00"));
        verify(bookings, never()).save(any());
    }

    @Test
    void rejectsAnAlreadyBookedActiveSlot() {
        User seller = userWithId(1L, "Sam");
        when(cars.findById(1L)).thenReturn(Optional.of(carFor(seller)));
        when(bookings.existsByCarIdAndInspectionDateAndTimeSlotAndStatusNot(
                1L, tomorrow(), "09:00", InspectionBooking.Status.CANCELLED))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> inspections.book(1L, 2L, tomorrow(), "09:00"));
        verify(bookings, never()).save(any());
    }

    @Test
    void anotherSellerCannotDecideARequest() {
        User carSeller = userWithId(4L, "Sam");
        User buyer = userWithId(5L, "Lee");
        Car car = carFor(carSeller);
        InspectionBooking booking = new InspectionBooking(car, buyer, tomorrow(), "09:00");
        when(bookings.findById(3L)).thenReturn(Optional.of(booking));

        assertThrows(
                SecurityException.class,
                () -> inspections.decide(3L, 9L, InspectionBooking.Status.CONFIRMED));
        assertEquals(InspectionBooking.Status.PENDING, booking.getStatus());
    }

    private User userWithId(Long id, String name) {
        User user = new User(name, name.toLowerCase() + "@example.com", "password-hash");
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private Car carFor(User seller) {
        return new Car(
                "Civic",
                "Honda",
                2020,
                10000,
                "Petrol",
                "Manual",
                5000,
                "Kochi",
                "Clean car",
                "",
                seller);
    }

    private LocalDate tomorrow() {
        return LocalDate.now().plusDays(1);
    }
}
