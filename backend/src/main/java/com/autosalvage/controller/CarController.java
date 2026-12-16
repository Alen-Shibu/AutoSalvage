package com.autosalvage.controller;

import com.autosalvage.dto.CarRequest;
import com.autosalvage.entity.Car;
import com.autosalvage.service.CarService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {
    private final CarService cars;

    public CarController(CarService cars) {
        this.cars = cars;
    }

    @GetMapping
    public List<Car> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String fuel,
            @RequestParam(required = false) String transmission,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice,
            @RequestParam(required = false) String sort) {
        return cars.search(search, fuel, transmission, minPrice, maxPrice, sort);
    }

    @GetMapping("/{id}")
    public Car get(@PathVariable Long id) {
        return cars.get(id);
    }

    @GetMapping("/my")
    public List<Car> mine() {
        return cars.mine(AuthController.currentId());
    }

    @PostMapping
    public Car create(@Valid @RequestBody CarRequest request) {
        return cars.create(request, AuthController.currentId());
    }

    @PutMapping("/{id}")
    public Car update(@PathVariable Long id, @Valid @RequestBody CarRequest request) {
        return cars.update(id, request, AuthController.currentId());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        cars.delete(id, AuthController.currentId());
    }

    @PatchMapping("/{id}/sold")
    public Car markSold(@PathVariable Long id) {
        return cars.markSold(id, AuthController.currentId());
    }
}
