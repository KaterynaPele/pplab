package carservice.controller;

import carservice.dto.*;
import carservice.mapper.OrderMapper;
import carservice.mapper.WorkMapper;
import carservice.model.OrderStatus;
import carservice.model.RepairOrder;
import carservice.model.Work;
import carservice.services.RepairOrderService;
import carservice.services.WorkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final RepairOrderService orderService;
    private final WorkService workService;
    private final OrderMapper orderMapper;
    private final WorkMapper workMapper;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        RepairOrder created = orderService.createOrderFor(request.orderId(), request.vin());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(orderMapper.toResponse(created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable String id) {
        return ResponseEntity.ok(orderMapper.toResponse(orderService.findOrderById(id)));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String vin
    ) {
        List<RepairOrder> orders = (vin != null && !vin.isBlank())
                ? orderService.findOrdersByVin(vin)
                : orderService.getOrders(status);

        List<OrderResponse> response = orders.stream()
                .map(orderMapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/works")
    public ResponseEntity<OrderResponse> addWork(
            @PathVariable String id,
            @Valid @RequestBody CreateWorkRequest request
    ) {
        RepairOrder updated = workService.addWork(id, workMapper.toEntity(request));
        return ResponseEntity.ok(orderMapper.toResponse(updated));
    }

    @PostMapping("/{id}/works/batch")
    public ResponseEntity<OrderResponse> addWorksBatch(
            @PathVariable String id,
            @Valid @RequestBody AddWorksBatchRequest request
    ) {
        List<Work> works = request.works().stream()
                .map(workMapper::toEntity)
                .toList();
        RepairOrder updated = workService.addWorksBatch(id, works);
        return ResponseEntity.ok(orderMapper.toResponse(updated));
    }

    @GetMapping("/{id}/works")
    public ResponseEntity<List<WorkResponse>> getOrderWorks(@PathVariable String id) {
        List<WorkResponse> works = workService.getWorksByOrderId(id).stream()
                .map(workMapper::toResponse)
                .toList();
        return ResponseEntity.ok(works);
    }

    @PostMapping("/{id}/works/{workIndex}/complete")
    public ResponseEntity<OrderResponse> completeWork(
            @PathVariable String id,
            @PathVariable int workIndex
    ) {
        RepairOrder updated = workService.completeWork(id, workIndex);
        return ResponseEntity.ok(orderMapper.toResponse(updated));
    }

    @PostMapping("/{id}/diagnose")
    public ResponseEntity<OrderResponse> diagnoseOrder(@PathVariable String id) {
        return ResponseEntity.ok(orderMapper.toResponse(orderService.diagnoseOrder(id)));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<OrderResponse> approveOrder(@PathVariable String id) {
        return ResponseEntity.ok(orderMapper.toResponse(orderService.approveOrder(id)));
    }

    @PostMapping("/{id}/assign-mechanic")
    public ResponseEntity<OrderResponse> assignMechanic(
            @PathVariable String id,
            @Valid @RequestBody AssignMechanicRequest request
    ) {
        RepairOrder updated = orderService.assignMechanic(id, request.mechanicId());
        return ResponseEntity.ok(orderMapper.toResponse(updated));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<OrderResponse> startOrder(@PathVariable String id) {
        return ResponseEntity.ok(orderMapper.toResponse(orderService.startOrder(id)));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<OrderResponse> completeOrder(@PathVariable String id) {
        return ResponseEntity.ok(orderMapper.toResponse(orderService.completeOrder(id)));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable String id) {
        return ResponseEntity.ok(orderMapper.toResponse(orderService.cancelOrder(id)));
    }
}