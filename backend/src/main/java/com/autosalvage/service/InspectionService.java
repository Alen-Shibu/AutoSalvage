package com.autosalvage.service;

import com.autosalvage.entity.Car;
import com.autosalvage.entity.InspectionBooking;
import com.autosalvage.entity.User;
import com.autosalvage.repository.CarRepository;
import com.autosalvage.repository.InspectionBookingRepository;
import com.autosalvage.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class InspectionService {
    public static final List<String> TIME_SLOTS = List.of("09:00", "11:00", "14:00", "16:00");

    private final InspectionBookingRepository bookings;
    private final CarRepository cars;
    private final UserRepository users;

    public InspectionService(
            InspectionBookingRepository bookings,
            CarRepository cars,
            UserRepository users) {
        this.bookings = bookings;
        this.cars = cars;
        this.users = users;
    }

    @Transactional
    public InspectionBooking book(Long carId, Long buyerId, LocalDate inspectionDate, String timeSlot) {
        Car car = cars.findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Car not found"));

        if (car.isArchived() || car.getStatus() != Car.Status.AVAILABLE) {
            throw new IllegalArgumentException("Car is unavailable");
        }
        if (car.getSeller().getId().equals(buyerId)) {
            throw new SecurityException("Sellers cannot book their own cars");
        }
        if (inspectionDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Inspection date must not be in the past");
        }
        if (!TIME_SLOTS.contains(timeSlot)) {
            throw new IllegalArgumentException("Choose one of the listed time slots");
        }

        boolean slotIsBooked = bookings.existsByCarIdAndInspectionDateAndTimeSlotAndStatusNot(
                carId, inspectionDate, timeSlot, InspectionBooking.Status.CANCELLED);
        if (slotIsBooked) {
            throw new IllegalStateException("That inspection slot is already booked");
        }

        User buyer = users.findById(buyerId)
                .orElseThrow(() -> new IllegalArgumentException("Buyer not found"));
        return bookings.save(new InspectionBooking(car, buyer, inspectionDate, timeSlot));
    }

    public List<InspectionBooking> mine(Long buyerId) {
        return bookings.findByBuyerId(buyerId);
    }

    public List<InspectionBooking> sellerRequests(Long sellerId) {
        return bookings.findByCarSellerId(sellerId);
    }

    @Transactional
    public InspectionBooking cancelByBuyer(Long bookingId, Long buyerId) {
        InspectionBooking booking = findBooking(bookingId);
        if (!booking.getBuyer().getId().equals(buyerId)) {
            throw new SecurityException("Only the buyer can cancel this request");
        }
        if (booking.getStatus() != InspectionBooking.Status.PENDING) {
            throw new IllegalStateException("Only pending requests can be cancelled");
        }

        booking.setStatus(InspectionBooking.Status.CANCELLED);
        return booking;
    }

    @Transactional
    public void cancelForSoldCar(Long carId) {
        List<InspectionBooking> activeBookings = bookings.findByCarIdAndStatusNot(
                carId, InspectionBooking.Status.CANCELLED);
        activeBookings.forEach(booking -> booking.setStatus(InspectionBooking.Status.CANCELLED));
    }

    @Transactional
    public InspectionBooking decide(Long bookingId, Long sellerId, InspectionBooking.Status decision) {
        InspectionBooking booking = findBooking(bookingId);
        if (!booking.getCar().getSeller().getId().equals(sellerId)) {
            throw new SecurityException("Only this car's seller can manage the request");
        }
        if (decision != InspectionBooking.Status.CANCELLED
                && decision != InspectionBooking.Status.CONFIRMED) {
            throw new IllegalArgumentException("Choose CONFIRMED or CANCELLED");
        }

        booking.setStatus(decision);
        return booking;
    }

    private InspectionBooking findBooking(Long bookingId) {
        return bookings.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Inspection request not found"));
    }
}
