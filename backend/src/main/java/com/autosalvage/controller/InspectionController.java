package com.autosalvage.controller;

import com.autosalvage.dto.BookingRequest;
import com.autosalvage.entity.InspectionBooking;
import com.autosalvage.service.InspectionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inspections")
public class InspectionController {
    private final InspectionService inspections;

    public InspectionController(InspectionService inspections) {
        this.inspections = inspections;
    }

    @GetMapping("/slots")
    public List<String> availableTimeSlots() {
        return InspectionService.TIME_SLOTS;
    }

    @PostMapping
    public InspectionBooking book(@Valid @RequestBody BookingRequest request) {
        return inspections.book(
                request.carId(),
                AuthController.currentId(),
                request.inspectionDate(),
                request.timeSlot());
    }

    @GetMapping("/my")
    public List<InspectionBooking> myBookings() {
        return inspections.mine(AuthController.currentId());
    }

    @GetMapping("/seller")
    public List<InspectionBooking> sellerRequests() {
        return inspections.sellerRequests(AuthController.currentId());
    }

    @PatchMapping("/{id}/cancel")
    public InspectionBooking cancel(@PathVariable Long id) {
        return inspections.cancelByBuyer(id, AuthController.currentId());
    }

    @PatchMapping("/{id}/decision")
    public InspectionBooking decide(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        InspectionBooking.Status decision = InspectionBooking.Status.valueOf(
                request.getOrDefault("status", ""));
        return inspections.decide(id, AuthController.currentId(), decision);
    }
}
