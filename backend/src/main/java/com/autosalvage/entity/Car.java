package com.autosalvage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "cars")
public class Car {
    public enum Status {
        AVAILABLE,
        SOLD
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String brand;

    @Column(name = "model_year")
    private int year;

    private long price;

    @Column(name = "fuel_type")
    private String fuelType;

    private String transmission;
    private String location;
    private String description;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "kilometers_driven")
    private int kilometersDriven;

    @Enumerated(EnumType.STRING)
    private Status status = Status.AVAILABLE;

    private boolean archived = false;

    @ManyToOne(optional = false)
    private User seller;

    protected Car() {
    }

    public Car(
            String title,
            String brand,
            int year,
            long price,
            String fuelType,
            String transmission,
            int kilometersDriven,
            String location,
            String description,
            String imageUrl,
            User seller) {
        this.title = title;
        this.brand = brand;
        this.year = year;
        this.price = price;
        this.fuelType = fuelType;
        this.transmission = transmission;
        this.kilometersDriven = kilometersDriven;
        this.location = location;
        this.description = description;
        this.imageUrl = imageUrl;
        this.seller = seller;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getBrand() { return brand; }
    public int getYear() { return year; }
    public long getPrice() { return price; }
    public String getFuelType() { return fuelType; }
    public String getTransmission() { return transmission; }
    public int getKilometersDriven() { return kilometersDriven; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public Status getStatus() { return status; }
    public User getSeller() { return seller; }
    public boolean isArchived() { return archived; }

    public void update(
            String title,
            String brand,
            int year,
            long price,
            String fuelType,
            String transmission,
            int kilometersDriven,
            String location,
            String description,
            String imageUrl) {
        this.title = title;
        this.brand = brand;
        this.year = year;
        this.price = price;
        this.fuelType = fuelType;
        this.transmission = transmission;
        this.kilometersDriven = kilometersDriven;
        this.location = location;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void archive() {
        this.archived = true;
    }
}
