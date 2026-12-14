package carservice.unit;

import carservice.exception.BusinessException;
import carservice.model.*;
import carservice.repositories.RepairOrderRepository;
import carservice.repositories.WorkRepository;
import carservice.services.CarService;
import carservice.services.MechanicService;
import carservice.services.RepairOrderService;
import carservice.services.WorkService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Tag("unit")
class RepairOrderServiceTest {

    private RepairOrderRepository orderRepository;
    private WorkRepository workRepository;
    private CarService carService;
    private MechanicService mechanicService;
    private PricingPolicy pricingPolicy;
    private RepairOrderService orderService;
    private WorkService workService;

    @BeforeEach
    void setUp() {
        orderRepository = mock(RepairOrderRepository.class);
        workRepository = mock(WorkRepository.class);
        carService = mock(CarService.class);
        mechanicService = mock(MechanicService.class);
        pricingPolicy = mock(PricingPolicy.class);

        orderService = new RepairOrderService(orderRepository, carService, mechanicService, pricingPolicy);
        workService = new WorkService(workRepository, orderRepository, orderService);
    }

    @Test
    @DisplayName("Should create order for registered car")
    void shouldCreateOrderForRegisteredCar() {
        Client client = new Client("c1", "Ivan");
        Car car = new Car("VIN1", "Toyota", "Camry", 2020, client);

        when(carService.getCarByVin("VIN1")).thenReturn(car);
        when(orderRepository.existsById("o1")).thenReturn(false);
        when(orderRepository.save(any(RepairOrder.class))).thenAnswer(inv -> inv.getArgument(0));

        RepairOrder created = orderService.createOrderFor("o1", "VIN1");

        assertEquals("o1", created.getId());
        assertEquals(OrderStatus.CREATED, created.getStatus());
        verify(orderRepository).save(any(RepairOrder.class));
    }

    @Test
    @DisplayName("Should complete order and save final commercial price")
    void shouldCompleteOrderWithCommercialPrice() {
        Client client = new Client("c1", "Ivan");
        Car car = new Car("VIN1", "Toyota", "Camry", 2020, client);
        Mechanic mechanic = new Mechanic("m1", "Petro", Specialization.ENGINE);

        RepairOrder order = new RepairOrder("o1", car);
        order.addWork(new Work("Oil change", new BigDecimal("50.00"), new BigDecimal("50.00")));
        order.approve();
        order.assignMechanic(mechanic);
        order.start();
        order.completeWork(0);

        when(orderRepository.findById("o1")).thenReturn(Optional.of(order));
        when(pricingPolicy.calculateCommercialPrice(order)).thenReturn(new BigDecimal("120.00"));
        when(orderRepository.save(any(RepairOrder.class))).thenAnswer(inv -> inv.getArgument(0));

        RepairOrder completed = orderService.completeOrder("o1");

        assertEquals(OrderStatus.COMPLETED, completed.getStatus());
        assertEquals(new BigDecimal("120.00"), completed.getFinalPrice());
        assertNotNull(completed.getCompletedAt());
        assertFalse(mechanic.isBusy());
        verify(mechanicService).saveMechanic(mechanic);
    }

    @Test
    @DisplayName("Should throw exception when batch contains null work")
    void shouldThrowWhenBatchHasInvalidWork() {
        Client client = new Client("c1", "Ivan");
        Car car = new Car("VIN1", "Toyota", "Camry", 2020, client);
        RepairOrder order = new RepairOrder("o1", car);

        when(orderRepository.findById("o1")).thenReturn(Optional.of(order));

        List<Work> invalidBatch = Arrays.asList(
                new Work("Valid work", BigDecimal.TEN, BigDecimal.TEN),
                null
        );

        assertThrows(BusinessException.class, () -> workService.addWorksBatch("o1", invalidBatch));
        verify(orderRepository, never()).save(any());
    }
}