package com.autosalvage.service;

import com.autosalvage.dto.CarRequest;
import com.autosalvage.entity.Car;
import com.autosalvage.repository.CarRepository;
import com.autosalvage.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CarService {
    private final CarRepository cars;
    private final UserRepository users;
    private final InspectionService inspections;

    public CarService(CarRepository cars, UserRepository users, InspectionService inspections) {
        this.cars = cars;
        this.users = users;
        this.inspections = inspections;
    }

    public List<Car> search(
            String searchTerm,
            String fuelType,
            String transmission,
            Long minimumPrice,
            Long maximumPrice,
            String sortOrder) {
        Sort sort = switch (sortOrder == null ? "" : sortOrder) {
            case "price-asc" -> Sort.by("price").ascending();
            case "price-desc" -> Sort.by("price").descending();
            default -> Sort.by("id").descending();
        };

        return cars.search(
                blankToNull(searchTerm),
                blankToNull(fuelType),
                blankToNull(transmission),
                minimumPrice,
                maximumPrice,
                Car.Status.AVAILABLE,
                sort);
    }

    public Car get(Long carId) {
        return cars.findById(carId)
                .filter(car -> !car.isArchived())
                .orElseThrow(() -> new IllegalArgumentException("Car not found"));
    }

    public List<Car> mine(Long sellerId) {
        return cars.findBySellerIdAndArchivedFalse(sellerId);
    }

    public Car create(CarRequest request, Long sellerId) {
        var seller = users.findById(sellerId)
                .orElseThrow(() -> new IllegalArgumentException("Seller not found"));
        Car car = new Car(
                request.title(),
                request.brand(),
                request.year(),
                request.price(),
                request.fuelType(),
                request.transmission(),
                request.kilometersDriven(),
                request.location(),
                request.description(),
                request.imageUrl(),
                seller);
        return cars.save(car);
    }

    @Transactional
    public Car update(Long carId, CarRequest request, Long userId) {
        Car car = get(carId);
        requireSeller(car, userId, "edit");
        car.update(
                request.title(),
                request.brand(),
                request.year(),
                request.price(),
                request.fuelType(),
                request.transmission(),
                request.kilometersDriven(),
                request.location(),
                request.description(),
                request.imageUrl());
        return car;
    }

    @Transactional
    public void delete(Long carId, Long userId) {
        Car car = get(carId);
        requireSeller(car, userId, "delete");
        car.archive();
    }

    @Transactional
    public Car markSold(Long carId, Long userId) {
        Car car = get(carId);
        requireSeller(car, userId, "update");
        car.setStatus(Car.Status.SOLD);
        inspections.cancelForSoldCar(carId);
        return car;
    }

    private void requireSeller(Car car, Long userId, String action) {
        if (!car.getSeller().getId().equals(userId)) {
            throw new SecurityException("Only the seller can " + action + " this car");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
