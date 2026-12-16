package com.autosalvage.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.time.LocalDate;

@Entity
@Table(name = "inspection_bookings")
public class InspectionBooking {
    public enum Status {
        PENDING,
        CONFIRMED,
        CANCELLED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Car car;

    @ManyToOne(optional = false)
    private User buyer;

    @Column(name = "inspection_date", nullable = false)
    private LocalDate inspectionDate;

    @Column(name = "time_slot", nullable = false)
    private String timeSlot;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    protected InspectionBooking() {
    }

    public InspectionBooking(Car car, User buyer, LocalDate inspectionDate, String timeSlot) {
        this.car = car;
        this.buyer = buyer;
        this.inspectionDate = inspectionDate;
        this.timeSlot = timeSlot;
    }

    public Long getId() {
        return id;
    }

    public Car getCar() {
        return car;
    }

    public User getBuyer() {
        return buyer;
    }

    public LocalDate getInspectionDate() {
        return inspectionDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
