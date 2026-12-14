package carservice.dto;

import java.math.BigDecimal;

public record WorkResponse(
        Long id,
        String description,
        BigDecimal partsCost,
        BigDecimal laborCost,
        boolean done
) {}