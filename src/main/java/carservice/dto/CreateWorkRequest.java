package carservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CreateWorkRequest(
        @NotBlank(message = "Work description is required")
        String description,

        @NotNull(message = "Parts cost is required")
        @PositiveOrZero(message = "Parts cost cannot be negative")
        BigDecimal partsCost,

        @NotNull(message = "Labor cost is required")
        @PositiveOrZero(message = "Labor cost cannot be negative")
        BigDecimal laborCost
) {}