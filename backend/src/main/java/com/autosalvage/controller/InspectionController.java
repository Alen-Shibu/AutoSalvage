package com.autosalvage.controller;
import com.autosalvage.dto.BookingRequest;import com.autosalvage.entity.InspectionBooking;import com.autosalvage.service.InspectionService;import jakarta.validation.Valid;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/inspections") public class InspectionController{
 private final InspectionService service;public InspectionController(InspectionService service){this.service=service;}
 @GetMapping("/slots") public List<String> slots(){return InspectionService.SLOTS;}
 @PostMapping public InspectionBooking book(@Valid @RequestBody BookingRequest r){return service.book(r.carId(),AuthController.currentId(),r.inspectionDate(),r.timeSlot());}
 @GetMapping("/my") public List<InspectionBooking> mine(){return service.mine(AuthController.currentId());}
 @GetMapping("/seller") public List<InspectionBooking> seller(){return service.sellerRequests(AuthController.currentId());}
 @PatchMapping("/{id}/cancel") public InspectionBooking cancel(@PathVariable Long id){return service.cancelByBuyer(id,AuthController.currentId());}
 @PatchMapping("/{id}/decision") public InspectionBooking decision(@PathVariable Long id,@RequestBody Map<String,String> body){InspectionBooking.Status status=InspectionBooking.Status.valueOf(body.getOrDefault("status",""));return service.decide(id,AuthController.currentId(),status);}
}
