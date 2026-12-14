package carservice.dto;

import java.math.BigDecimal;

public record ClientResponse(
        String id,
        String name,
        String type,
        BigDecimal partsDiscount,
        BigDecimal laborDiscount
) {}