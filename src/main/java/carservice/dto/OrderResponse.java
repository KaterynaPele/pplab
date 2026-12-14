package carservice.dto;

import carservice.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        String id,
        String carVin,
        String carMake,
        String carModel,
        String mechanicId,
        String mechanicName,
        OrderStatus status,
        List<WorkResponse> works,
        BigDecimal baseTotal,
        BigDecimal finalPrice,
        LocalDateTime completedAt
) {}