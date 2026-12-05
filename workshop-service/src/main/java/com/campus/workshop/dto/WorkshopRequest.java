package com.campus.workshop.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record WorkshopRequest(
        @NotBlank(message = "Title is required") String title,
        @NotBlank(message = "Category is required") String category,
        @Size(max = 2000, message = "Description can have at most 2000 characters") String description,
        @NotBlank(message = "Duration is required") String duration,
        @NotBlank(message = "Trainer is required") String trainer,
        @NotNull(message = "Fee is required") @DecimalMin(value = "0.0", message = "Fee cannot be negative") BigDecimal fee,
        @NotNull(message = "Seats is required") @Min(value = 0, message = "Seats cannot be negative") Integer seats) {
}
