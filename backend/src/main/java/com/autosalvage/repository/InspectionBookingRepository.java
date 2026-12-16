package com.autosalvage.repository;
import com.autosalvage.entity.InspectionBooking;import org.springframework.data.jpa.repository.JpaRepository;import java.time.LocalDate;import java.util.*;
public interface InspectionBookingRepository extends JpaRepository<InspectionBooking,Long>{boolean existsByCarIdAndInspectionDateAndTimeSlotAndStatusNot(Long carId,LocalDate date,String slot,InspectionBooking.Status status);List<InspectionBooking> findByBuyerId(Long id);List<InspectionBooking> findByCarSellerId(Long id);}
