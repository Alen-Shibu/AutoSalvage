package com.autosalvage;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class AutoSalvageApplication {
    public static void main(String[] args) {
        SpringApplication.run(AutoSalvageApplication.class, args);
    }

    @Bean
    CommandLineRunner activeBookingSlotConstraint(JdbcTemplate jdbc) {
        return args -> {
            // The partial index lets buyers reuse a time after the old booking is cancelled.
            jdbc.execute("""
                    CREATE UNIQUE INDEX IF NOT EXISTS uq_active_car_slot
                    ON inspection_bookings (car_id, inspection_date, time_slot)
                    WHERE status <> 'CANCELLED'
                    """);
        };
    }
}
