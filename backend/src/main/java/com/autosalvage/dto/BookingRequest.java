package com.autosalvage.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BookingRequest(
        @NotNull Long carId,
        @NotNull LocalDate inspectionDate,
        @NotBlank String timeSlot) {
}
