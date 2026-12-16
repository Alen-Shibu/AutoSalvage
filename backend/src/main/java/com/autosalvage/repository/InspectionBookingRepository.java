package com.autosalvage.repository;

import com.autosalvage.entity.InspectionBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface InspectionBookingRepository extends JpaRepository<InspectionBooking, Long> {
    boolean existsByCarIdAndInspectionDateAndTimeSlotAndStatusNot(
            Long carId,
            LocalDate inspectionDate,
            String timeSlot,
            InspectionBooking.Status excludedStatus);

    List<InspectionBooking> findByBuyerId(Long buyerId);

    List<InspectionBooking> findByCarSellerId(Long sellerId);

    List<InspectionBooking> findByCarIdAndStatusNot(
            Long carId,
            InspectionBooking.Status excludedStatus);
}
