package carservice.integration;

import carservice.exception.BusinessException;
import carservice.model.*;
import carservice.repositories.RepairOrderRepository;
import carservice.services.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Tag("integration")
@SpringBootTest
class OrderTransactionIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private ClientService clientService;

    @Autowired
    private CarService carService;

    @Autowired
    private MechanicService mechanicService;

    @Autowired
    private RepairOrderService orderService;

    @Autowired
    private WorkService workService;

    @Autowired
    private RepairOrderRepository orderRepository;

    @Test
    @DisplayName("Should persist order with works and complete in single transaction")
    void shouldPersistAndCompleteOrderTransactionally() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String clientId = "C-" + suffix;
        String vin = "VIN-" + suffix;
        String mechId = "M-" + suffix;
        String orderId = "O-" + suffix;

        Client client = clientService.registerClient(new Client(clientId, "Test Client"));
        carService.registerCar(new Car(vin, "Toyota", "Corolla", 2022, client));
        mechanicService.registerMechanic(new Mechanic(mechId, "Max", Specialization.ENGINE));

        orderService.createOrderFor(orderId, vin);
        workService.addWorksBatch(orderId, List.of(
                new Work("Oil change", new BigDecimal("60.00"), new BigDecimal("40.00")),
                new Work("Filter replacement", new BigDecimal("30.00"), new BigDecimal("20.00"))
        ));

        orderService.diagnoseOrder(orderId);
        orderService.approveOrder(orderId);
        orderService.assignMechanic(orderId, mechId);
        orderService.startOrder(orderId);
        workService.completeWork(orderId, 0);
        workService.completeWork(orderId, 1);

        RepairOrder completed = orderService.completeOrder(orderId);

        assertEquals(OrderStatus.COMPLETED, completed.getStatus());
        assertEquals(new BigDecimal("150.00"), completed.getFinalPrice());
        assertNotNull(completed.getCompletedAt());

        RepairOrder reloaded = orderRepository.findById(orderId).orElseThrow();
        assertEquals(2, reloaded.getWorks().size());
        assertEquals(OrderStatus.COMPLETED, reloaded.getStatus());
        assertEquals(new BigDecimal("150.00"), reloaded.getFinalPrice());
        assertNotNull(reloaded.getCompletedAt());
    }

    @Test
    @DisplayName("Should rollback entire batch when one work fails")
    void shouldRollbackBatchOnError() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Client client = clientService.registerClient(new Client("C-" + suffix, "Rollback Client"));
        carService.registerCar(new Car("VIN-" + suffix, "Ford", "Focus", 2018, client));
        String orderId = "O-RB-" + suffix;

        orderService.createOrderFor(orderId, "VIN-" + suffix);

        List<Work> faultyBatch = Arrays.asList(
                new Work("First valid work", new BigDecimal("50.00"), new BigDecimal("25.00")),
                null
        );

        assertThrows(BusinessException.class, () -> workService.addWorksBatch(orderId, faultyBatch));

        RepairOrder fromDb = orderRepository.findById(orderId).orElseThrow();
        assertTrue(fromDb.getWorks().isEmpty(), "No works from failed batch should be persisted");
    }

    @Test
    @DisplayName("Should detect optimistic locking conflict on concurrent updates")
    void shouldDetectOptimisticLockingConflict() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Client client = clientService.registerClient(new Client("C-" + suffix, "Lock Client"));
        carService.registerCar(new Car("VIN-" + suffix, "BMW", "X5", 2020, client));
        String orderId = "O-LOCK-" + suffix;

        orderService.createOrderFor(orderId, "VIN-" + suffix);

        RepairOrder copy1 = orderRepository.findById(orderId).orElseThrow();
        RepairOrder copy2 = orderRepository.findById(orderId).orElseThrow();

        copy1.diagnose();
        orderRepository.save(copy1);

        copy2.addWork(new Work("Conflicting work", BigDecimal.TEN, BigDecimal.TEN));
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> orderRepository.save(copy2));
    }
}