package carservice.dto;

import jakarta.validation.constraints.NotBlank;

public record AssignMechanicRequest(
        @NotBlank(message = "Mechanic ID is required")
        String mechanicId
) {}