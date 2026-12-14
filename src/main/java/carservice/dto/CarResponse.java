package carservice.dto;

public record CarResponse(
        String vin,
        String make,
        String model,
        int year,
        String ownerId,
        String ownerName
) {}