package carservice.dto;

import carservice.model.Specialization;

public record MechanicResponse(
        String id,
        String name,
        Specialization specialization,
        boolean busy
) {}