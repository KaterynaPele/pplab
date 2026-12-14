package carservice.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record CreateClientRequest(
        @NotBlank(message = "Client ID is required")
        String id,

        @NotBlank(message = "Client name is required")
        String name,

        @DecimalMin(value = "0.00", message = "Parts discount cannot be negative")
        @DecimalMax(value = "100.00", message = "Parts discount cannot exceed 100%")
        BigDecimal partsDiscount,

        @DecimalMin(value = "0.00", message = "Labor discount cannot be negative")
        @DecimalMax(value = "100.00", message = "Labor discount cannot exceed 100%")
        BigDecimal laborDiscount
) {}