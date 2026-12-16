package com.autosalvage.config;

import com.autosalvage.entity.Car;
import com.autosalvage.entity.User;
import com.autosalvage.repository.CarRepository;
import com.autosalvage.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SampleData {
    @Bean
    @Order(2)
    CommandLineRunner addSampleCars(
            UserRepository users,
            CarRepository cars,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (cars.count() > 0) {
                return;
            }

            User demoSeller = users.findByEmail("seller@autosalvage.in")
                    .orElseGet(() -> users.save(new User(
                            "AutoSalvage Demo Seller",
                            "seller@autosalvage.in",
                            passwordEncoder.encode("DriveSafe123"))));

            cars.save(new Car(
                    "City ZX", "Honda", 2019, 850000, "Petrol", "Manual", 42000,
                    "Kochi", "Reliable sedan with service records and a clean interior.",
                    "https://images.unsplash.com/photo-1590362891991-f776e747a588?auto=format&fit=crop&w=1000&q=80",
                    demoSeller));
            cars.save(new Car(
                    "Creta SX", "Hyundai", 2021, 1390000, "Diesel", "Automatic", 31000,
                    "Thrissur", "One owner, regularly maintained, and ready for a test drive.",
                    "https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=1000&q=80",
                    demoSeller));
            cars.save(new Car(
                    "Nexon EV XZ+", "Tata", 2022, 1240000, "Electric", "Automatic", 18000,
                    "Kozhikode", "Electric SUV with home charger and remaining battery warranty.",
                    "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?auto=format&fit=crop&w=1000&q=80",
                    demoSeller));
        };
    }
}
