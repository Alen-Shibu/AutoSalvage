package com.autosalvage.config;

import com.autosalvage.entity.Car;
import com.autosalvage.entity.User;
import com.autosalvage.repository.CarRepository;
import com.autosalvage.repository.InspectionBookingRepository;
import com.autosalvage.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class SampleData {
    @Bean
    @Order(2)
    CommandLineRunner addSampleCars(
            UserRepository users,
            CarRepository cars,
            InspectionBookingRepository bookings,
            PasswordEncoder passwordEncoder,
            @Value("${app.reset-all-data:false}") boolean resetAllData) {
        return args -> {
            if (resetAllData) {
                bookings.deleteAllInBatch();
                cars.deleteAllInBatch();
                users.deleteAllInBatch();
            }
            if (cars.count() > 0) {
                return;
            }

            User demoSeller = users.findByEmail("seller@autosalvage.in")
                    .orElseGet(() -> users.save(new User(
                            "AutoSalvage Demo Seller",
                            "seller@autosalvage.in",
                            passwordEncoder.encode("DriveSafe123"))));

            cars.save(new Car(
                    "Yaris G", "Toyota", 2021, 875000, "Petrol", "Automatic", 28500,
                    "Kochi", "Neat, fuel-efficient hatchback with a reverse camera and service records.",
                    "https://images.unsplash.com/photo-1749058983469-11eaef8d7bc5?auto=format&fit=crop&w=1200&q=80",
                    demoSeller));
            cars.save(new Car(
                    "Camry Hybrid", "Toyota", 2020, 2390000, "Hybrid", "Automatic", 36500,
                    "Thrissur", "Comfortable hybrid sedan with a clean cabin and full service history.",
                    "https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?auto=format&fit=crop&w=1200&q=80",
                    demoSeller));
            cars.save(new Car(
                    "Ioniq 5", "Hyundai", 2023, 4250000, "Electric", "Automatic", 14500,
                    "Kozhikode", "Modern electric SUV with a spacious interior and low kilometres.",
                    "https://images.unsplash.com/photo-1770287872488-bda1592dcf5e?auto=format&fit=crop&w=1200&q=80",
                    demoSeller));
            cars.save(new Car(
                    "EV4", "Kia", 2024, 3190000, "Electric", "Automatic", 8200,
                    "Kochi", "Low-kilometre electric car with a clean body and quick charging.",
                    "https://images.unsplash.com/photo-1772683835915-5ed90f325f55?auto=format&fit=crop&w=1200&q=80",
                    demoSeller));
        };
    }
}
