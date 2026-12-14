package carservice.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateOrderRequest(
        @NotBlank(message = "Order ID is required")
        String orderId,

        @NotBlank(message = "Car VIN is required")
        String vin
) {}