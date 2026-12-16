package com.autosalvage.dto;
import jakarta.validation.constraints.*;
public record CarRequest(@NotBlank String title,@NotBlank String brand,@Min(1950) @Max(2035) int year,@Positive long price,@NotBlank String fuelType,@NotBlank String transmission,@PositiveOrZero int kilometersDriven,@NotBlank String location,@NotBlank String description,String imageUrl){}
