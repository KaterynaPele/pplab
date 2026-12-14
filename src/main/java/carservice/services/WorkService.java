package carservice.services;

import carservice.model.RepairOrder;
import carservice.model.Work;
import carservice.repositories.RepairOrderRepository;
import carservice.repositories.WorkRepository;
import carservice.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkService {

    private final WorkRepository workRepository;
    private final RepairOrderRepository orderRepository;
    private final RepairOrderService orderService;

    @Transactional
    public RepairOrder addWork(String orderId, Work work) {
        RepairOrder order = orderService.findOrderById(orderId);
        order.addWork(work);
        return orderRepository.save(order);
    }

    @Transactional
    public RepairOrder addWorksBatch(String orderId, List<Work> works) {
        if (works == null || works.isEmpty()) {
            throw new BusinessException("Works batch cannot be null or empty");
        }
        RepairOrder order = orderService.findOrderById(orderId);
        works.forEach(order::addWork);
        return orderRepository.save(order);
    }

    @Transactional
    public RepairOrder completeWork(String orderId, int workIndex) {
        RepairOrder order = orderService.findOrderById(orderId);
        order.completeWork(workIndex);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<Work> getWorksByOrderId(String orderId) {
        orderService.findOrderById(orderId); // перевірка, що замовлення існує (404 якщо ні)
        return workRepository.findByOrderIdOrderByIdAsc(orderId);
    }
}