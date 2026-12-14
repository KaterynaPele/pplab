package carservice.dto;

import carservice.model.Specialization;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateMechanicRequest(
        @NotBlank(message = "Mechanic ID is required")
        String id,

        @NotBlank(message = "Mechanic name is required")
        String name,

        @NotNull(message = "Specialization is required")
        Specialization specialization
) {}