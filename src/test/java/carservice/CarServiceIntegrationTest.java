package carservice;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CarServiceIntegrationTest {

    @Autowired
    private CarService carService;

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

        Client client = carService.registerClient(new Client(clientId, "Test Client"));
        carService.registerCar(new Car(vin, "Toyota", "Corolla", 2022, client));
        carService.registerMechanic(new Mechanic(mechId, "Max", Specialization.ENGINE));

        carService.createOrderFor(orderId, vin);
        carService.addWorksBatch(orderId, List.of(
                new Work("Oil change", new BigDecimal("60.00"), new BigDecimal("40.00")),
                new Work("Filter replacement", new BigDecimal("30.00"), new BigDecimal("20.00"))
        ));

        carService.diagnoseOrder(orderId);
        carService.approveOrder(orderId);
        carService.assignMechanic(orderId, mechId);
        carService.startOrder(orderId);
        carService.completeWork(orderId, 0);
        carService.completeWork(orderId, 1);

        RepairOrder completed = carService.completeOrder(orderId);

        assertEquals(OrderStatus.COMPLETED, completed.getStatus());
        assertEquals(new BigDecimal("150.00"), completed.getFinalPrice());
        assertNotNull(completed.getCompletedAt());

        // Reload from DB to verify persistence
        RepairOrder reloaded = orderRepository.findById(orderId).orElseThrow();
        assertEquals(2, reloaded.getWorks().size());
        assertEquals(OrderStatus.COMPLETED, reloaded.getStatus());
    }

    @Test
    @DisplayName("Should rollback entire batch when one work fails")
    void shouldRollbackBatchOnError() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Client client = carService.registerClient(new Client("C-" + suffix, "Rollback Client"));
        carService.registerCar(new Car("VIN-" + suffix, "Ford", "Focus", 2018, client));
        String orderId = "O-RB-" + suffix;

        carService.createOrderFor(orderId, "VIN-" + suffix);

        List<Work> faultyBatch = Arrays.asList(
                new Work("First valid work", new BigDecimal("50.00"), new BigDecimal("25.00")),
                null
        );

        assertThrows(BusinessException.class, () -> carService.addWorksBatch(orderId, faultyBatch));

        RepairOrder fromDb = orderRepository.findById(orderId).orElseThrow();
        assertTrue(fromDb.getWorks().isEmpty(), "No works from failed batch should be persisted");
    }

    @Test
    @DisplayName("Should detect optimistic locking conflict on concurrent updates")
    void shouldDetectOptimisticLockingConflict() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Client client = carService.registerClient(new Client("C-" + suffix, "Lock Client"));
        carService.registerCar(new Car("VIN-" + suffix, "BMW", "X5", 2020, client));
        String orderId = "O-LOCK-" + suffix;

        carService.createOrderFor(orderId, "VIN-" + suffix);

        RepairOrder copy1 = orderRepository.findById(orderId).orElseThrow();
        RepairOrder copy2 = orderRepository.findById(orderId).orElseThrow();

        copy1.diagnose();
        orderRepository.save(copy1);

        copy2.addWork(new Work("Conflicting work", BigDecimal.TEN, BigDecimal.TEN));
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> orderRepository.save(copy2));
    }
}