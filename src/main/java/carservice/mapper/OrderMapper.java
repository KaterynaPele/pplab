package carservice.mapper;

import carservice.dto.OrderResponse;
import carservice.dto.WorkResponse;
import carservice.model.RepairOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderMapper {

    private final WorkMapper workMapper;

    public OrderResponse toResponse(RepairOrder order) {
        List<WorkResponse> workResponses = order.getWorks().stream()
                .map(workMapper::toResponse)
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCar().getVin(),
                order.getCar().getMake(),
                order.getCar().getModel(),
                order.getMechanic() != null ? order.getMechanic().getId() : null,
                order.getMechanic() != null ? order.getMechanic().getName() : null,
                order.getStatus(),
                workResponses,
                order.calculateBaseCost(),
                order.getFinalPrice(),
                order.getCompletedAt()
        );
    }
}