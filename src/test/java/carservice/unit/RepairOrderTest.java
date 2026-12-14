package carservice.unit;

import carservice.exception.BusinessException;
import carservice.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class RepairOrderTest {

    @Test
    @DisplayName("Should transit states correctly through full lifecycle")
    void shouldTransitStatesCorrectly() {
        Client client = new Client("C1", "Ivan");
        Car car = new Car("VIN123", "Toyota", "Camry", 2020, client);
        RepairOrder order = new RepairOrder("O1", car);

        assertEquals(OrderStatus.CREATED, order.getStatus());

        order.addWork(new Work("Oil Change", new BigDecimal("100.00"), new BigDecimal("50.00")));
        order.diagnose();
        assertEquals(OrderStatus.DIAGNOSED, order.getStatus());

        order.approve();
        assertEquals(OrderStatus.APPROVED, order.getStatus());

        Mechanic mechanic = new Mechanic("M1", "Petro", Specialization.ENGINE);
        order.assignMechanic(mechanic);
        order.start();
        assertEquals(OrderStatus.IN_PROGRESS, order.getStatus());
        assertTrue(mechanic.isBusy());

        order.completeWork(0);
        order.completeOrder();
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertFalse(mechanic.isBusy());
    }

    @Test
    @DisplayName("Should calculate base cost")
    void shouldCalculateBaseCost() {
        Client client = new Client("C1", "Ivan");
        Car car = new Car("VIN123", "Toyota", "Camry", 2020, client);
        RepairOrder order = new RepairOrder("O1", car);

        order.addWork(new Work("Oil Change", new BigDecimal("100.00"), new BigDecimal("50.00")));
        order.addWork(new Work("Brake Replacement", new BigDecimal("200.00"), new BigDecimal("100.00")));

        assertEquals(new BigDecimal("450.00"), order.calculateBaseCost());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    @DisplayName("Should reject blank or null VIN")
    void shouldRejectInvalidVin(String invalidVin) {
        Client client = new Client("C1", "Ivan");
        assertThrows(BusinessException.class, () -> new Car(invalidVin, "Toyota", "Camry", 2020, client));
    }

    @ParameterizedTest
    @ValueSource(ints = {1800, 1885, 0, -2020})
    @DisplayName("Should reject invalid manufacturing year")
    void shouldRejectInvalidYear(int invalidYear) {
        Client client = new Client("C1", "Ivan");
        assertThrows(BusinessException.class, () -> new Car("VIN123", "Toyota", "Camry", invalidYear, client));
    }

    @ParameterizedTest
    @CsvSource({
            "-10.00, 50.00",
            "50.00, -1.00",
            "-0.01, -0.01"
    })
    @DisplayName("Should reject negative work costs")
    void shouldRejectNegativeWorkCosts(BigDecimal partsCost, BigDecimal laborCost) {
        assertThrows(BusinessException.class, () -> new Work("Repair", partsCost, laborCost));
    }
}