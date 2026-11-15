package carservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CarServiceTest {

    private RepairOrderRepository orderRepository;
    private ClientRepository clientRepository;
    private CarRepository carRepository;
    private MechanicRepository mechanicRepository;
    private PricingPolicy pricingPolicy;
    private CarService carService;

    @BeforeEach
    void setUp() {
        orderRepository = mock(RepairOrderRepository.class);
        clientRepository = mock(ClientRepository.class);
        carRepository = mock(CarRepository.class);
        mechanicRepository = mock(MechanicRepository.class);
        pricingPolicy = mock(PricingPolicy.class);

        carService = new CarService(
                orderRepository,
                clientRepository,
                carRepository,
                mechanicRepository,
                pricingPolicy
        );
    }

    @Test
    @DisplayName("Should initialize CarService correctly")
    void shouldInitializeCarService() {
        assertNotNull(carService);
    }

    @Test
    @DisplayName("Should create order for registered car")
    void shouldCreateOrderForRegisteredCar() {
        Client client = new Client("c1", "Ivan");
        Car car = new Car("VIN1", "Toyota", "Camry", 2020, client);

        when(carRepository.findById("VIN1")).thenReturn(Optional.of(car));
        when(orderRepository.existsById("o1")).thenReturn(false);
        when(orderRepository.save(any(RepairOrder.class))).thenAnswer(inv -> inv.getArgument(0));

        RepairOrder created = carService.createOrderFor("o1", "VIN1");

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

        RepairOrder completed = carService.completeOrder("o1");

        assertEquals(OrderStatus.COMPLETED, completed.getStatus());
        assertEquals(new BigDecimal("120.00"), completed.getFinalPrice());
        assertNotNull(completed.getCompletedAt());
        assertFalse(mechanic.isBusy());
    }

    @Test
    @DisplayName("Should throw exception when batch contains null work")
    void shouldThrowWhenBatchHasInvalidWork() {
        Client client = new Client("c1", "Ivan");
        Car car = new Car("VIN1", "Toyota", "Camry", 2020, client);
        RepairOrder order = new RepairOrder("o1", car);

        when(orderRepository.findById("o1")).thenReturn(Optional.of(order));

        List<Work> invalidBatch = java.util.Arrays.asList(
                new Work("Valid work", BigDecimal.TEN, BigDecimal.TEN),
                null
        );

        assertThrows(BusinessException.class, () -> carService.addWorksBatch("o1", invalidBatch));
        verify(orderRepository, never()).save(any());
    }
}