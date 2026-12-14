package carservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateCarRequest(
        @NotBlank(message = "VIN is required")
        String vin,

        @NotBlank(message = "Make is required")
        String make,

        @NotBlank(message = "Model is required")
        String model,

        @Min(value = 1886, message = "Year must be 1886 or later")
        int year,

        @NotBlank(message = "Owner ID is required")
        String ownerId
) {}