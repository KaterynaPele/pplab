package carservice.services;

import carservice.exception.BusinessException;
import carservice.exception.DuplicateResourceException;
import carservice.exception.ResourceNotFoundException;
import carservice.model.Car;
import carservice.model.Mechanic;
import carservice.model.OrderStatus;
import carservice.model.PricingPolicy;
import carservice.model.RepairOrder;
import carservice.repositories.RepairOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RepairOrderService {

    private final RepairOrderRepository orderRepository;
    private final CarService carService;
    private final MechanicService mechanicService;
    private final PricingPolicy pricingPolicy;

    @Transactional
    public RepairOrder createOrderFor(String orderId, String vin) {
        Car car = carService.getCarByVin(vin);
        if (orderId == null || orderId.isBlank()) {
            throw new BusinessException("Order id cannot be null or blank");
        }
        if (orderRepository.existsById(orderId)) {
            throw new DuplicateResourceException("Order already exists with id: " + orderId);
        }
        RepairOrder order = new RepairOrder(orderId, car);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public RepairOrder findOrderById(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<RepairOrder> getOrders(OrderStatus status) {
        if (status != null) {
            return orderRepository.findByStatus(status);
        }
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<RepairOrder> findOrdersByVin(String vin) {
        return orderRepository.findByCarVinIgnoreCase(vin);
    }

    @Transactional
    public RepairOrder diagnoseOrder(String orderId) {
        RepairOrder order = findOrderById(orderId);
        order.diagnose();
        return orderRepository.save(order);
    }

    @Transactional
    public RepairOrder approveOrder(String orderId) {
        RepairOrder order = findOrderById(orderId);
        order.approve();
        return orderRepository.save(order);
    }

    @Transactional
    public RepairOrder assignMechanic(String orderId, String mechanicId) {
        RepairOrder order = findOrderById(orderId);
        Mechanic mechanic = mechanicService.getMechanicById(mechanicId);
        order.assignMechanic(mechanic);
        mechanicService.saveMechanic(mechanic);
        return orderRepository.save(order);
    }

    @Transactional
    public RepairOrder startOrder(String orderId) {
        RepairOrder order = findOrderById(orderId);
        order.start();
        return orderRepository.save(order);
    }

    @Transactional
    public RepairOrder completeOrder(String orderId) {
        RepairOrder order = findOrderById(orderId);
        BigDecimal finalCommercialPrice = pricingPolicy.calculateCommercialPrice(order);
        order.completeOrder(finalCommercialPrice);
        if (order.getMechanic() != null) {
            mechanicService.saveMechanic(order.getMechanic());
        }
        return orderRepository.save(order);
    }

    @Transactional
    public RepairOrder cancelOrder(String orderId) {
        RepairOrder order = findOrderById(orderId);
        order.cancel();
        if (order.getMechanic() != null) {
            mechanicService.saveMechanic(order.getMechanic());
        }
        return orderRepository.save(order);
    }
}