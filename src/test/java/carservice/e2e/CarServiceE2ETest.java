package carservice.e2e;

import carservice.dto.*;
import carservice.integration.AbstractPostgresIntegrationTest;
import carservice.model.OrderStatus;
import carservice.model.Specialization;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Tag("e2e")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CarServiceE2ETest extends AbstractPostgresIntegrationTest {

    @LocalServerPort
    private int port;

    private RestClient restClient;

    @BeforeEach
    void setUp() {
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    @DisplayName("E2E: Full repair order lifecycle with corporate discount calculation")
    void shouldExecuteFullOrderLifecycleOverHttp() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String clientId = "CL-" + suffix;
        String vin = "VIN-" + suffix;
        String mechId = "MECH-" + suffix;
        String orderId = "ORD-" + suffix;

        // 1. Реєстрація корпоративного клієнта (10% на запчастини, 20% на роботу)
        ResponseEntity<ClientResponse> clientRes = restClient.post()
                .uri("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CreateClientRequest(clientId, "Corporate Fleet", new BigDecimal("10.00"), new BigDecimal("20.00")))
                .retrieve()
                .toEntity(ClientResponse.class);
        assertEquals(HttpStatus.CREATED, clientRes.getStatusCode());

        // 2. Реєстрація автомобіля
        ResponseEntity<CarResponse> carRes = restClient.post()
                .uri("/api/cars")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CreateCarRequest(vin, "Volkswagen", "Passat", 2021, clientId))
                .retrieve()
                .toEntity(CarResponse.class);
        assertEquals(HttpStatus.CREATED, carRes.getStatusCode());

        // 3. Реєстрація механіка
        ResponseEntity<MechanicResponse> mechRes = restClient.post()
                .uri("/api/mechanics")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CreateMechanicRequest(mechId, "Oleh Koval", Specialization.ENGINE))
                .retrieve()
                .toEntity(MechanicResponse.class);
        assertEquals(HttpStatus.CREATED, mechRes.getStatusCode());

        // 4. Створення замовлення
        ResponseEntity<OrderResponse> orderRes = restClient.post()
                .uri("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CreateOrderRequest(orderId, vin))
                .retrieve()
                .toEntity(OrderResponse.class);
        assertEquals(HttpStatus.CREATED, orderRes.getStatusCode());
        assertNotNull(orderRes.getBody());
        assertEquals(OrderStatus.CREATED, orderRes.getBody().status());

        // 5. Пакетне додавання робіт (запчастини: 100 + 200 = 300; робота: 100 + 100 = 200)
        AddWorksBatchRequest batch = new AddWorksBatchRequest(List.of(
                new CreateWorkRequest("Oil & filter", new BigDecimal("100.00"), new BigDecimal("100.00")),
                new CreateWorkRequest("Timing belt", new BigDecimal("200.00"), new BigDecimal("100.00"))
        ));
        OrderResponse afterWorks = restClient.post()
                .uri("/api/orders/{id}/works/batch", orderId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(batch)
                .retrieve()
                .body(OrderResponse.class);
        assertNotNull(afterWorks);
        assertEquals(2, afterWorks.works().size());

        // 6. Діагностика -> Погодження -> Призначення механіка -> Початок виконання
        restClient.post().uri("/api/orders/{id}/diagnose", orderId).retrieve().toBodilessEntity();
        restClient.post().uri("/api/orders/{id}/approve", orderId).retrieve().toBodilessEntity();
        restClient.post()
                .uri("/api/orders/{id}/assign-mechanic", orderId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new AssignMechanicRequest(mechId))
                .retrieve()
                .toBodilessEntity();
        restClient.post().uri("/api/orders/{id}/start", orderId).retrieve().toBodilessEntity();

        // 7. Виконання обох робіт
        restClient.post().uri("/api/orders/{id}/works/0/complete", orderId).retrieve().toBodilessEntity();
        restClient.post().uri("/api/orders/{id}/works/1/complete", orderId).retrieve().toBodilessEntity();

        // 8. Завершення замовлення та перевірка розрахунку ціни через GET
        // Очікувано: запчастини 300 - 10% = 270; робота 200 - 20% = 160; разом = 430.00
        restClient.post().uri("/api/orders/{id}/complete", orderId).retrieve().toBodilessEntity();

        OrderResponse finalOrder = restClient.get()
                .uri("/api/orders/{id}", orderId)
                .retrieve()
                .body(OrderResponse.class);

        assertNotNull(finalOrder);
        assertEquals(OrderStatus.COMPLETED, finalOrder.status());
        assertEquals(new BigDecimal("500.00"), finalOrder.baseTotal());
        assertEquals(new BigDecimal("430.00"), finalOrder.finalPrice());
        assertNotNull(finalOrder.completedAt());
    }

    @Test
    @DisplayName("E2E: Assigning busy mechanic returns 422 ProblemDetail and keeps both orders unchanged")
    void shouldRejectBusyMechanicAndLeaveOrdersUnchanged() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String clientId = "CL-" + suffix;
        String vin = "VIN-" + suffix;
        String mechId = "MECH-" + suffix;
        String order1 = "ORD1-" + suffix;
        String order2 = "ORD2-" + suffix;

        restClient.post().uri("/api/clients").contentType(MediaType.APPLICATION_JSON)
                .body(new CreateClientRequest(clientId, "Client", null, null)).retrieve().toBodilessEntity();
        restClient.post().uri("/api/cars").contentType(MediaType.APPLICATION_JSON)
                .body(new CreateCarRequest(vin, "Toyota", "RAV4", 2022, clientId)).retrieve().toBodilessEntity();
        restClient.post().uri("/api/mechanics").contentType(MediaType.APPLICATION_JSON)
                .body(new CreateMechanicRequest(mechId, "Taras", Specialization.TIRES)).retrieve().toBodilessEntity();

        // Підготовка першого замовлення та призначення механіка
        restClient.post().uri("/api/orders").contentType(MediaType.APPLICATION_JSON)
                .body(new CreateOrderRequest(order1, vin)).retrieve().toBodilessEntity();
        restClient.post().uri("/api/orders/{id}/works", order1).contentType(MediaType.APPLICATION_JSON)
                .body(new CreateWorkRequest("Tire swap", new BigDecimal("50.00"), new BigDecimal("100.00"))).retrieve().toBodilessEntity();
        restClient.post().uri("/api/orders/{id}/approve", order1).retrieve().toBodilessEntity();
        restClient.post().uri("/api/orders/{id}/assign-mechanic", order1).contentType(MediaType.APPLICATION_JSON)
                .body(new AssignMechanicRequest(mechId)).retrieve().toBodilessEntity();

        // Підготовка другого погодженого замовлення
        restClient.post().uri("/api/orders").contentType(MediaType.APPLICATION_JSON)
                .body(new CreateOrderRequest(order2, vin)).retrieve().toBodilessEntity();
        restClient.post().uri("/api/orders/{id}/works", order2).contentType(MediaType.APPLICATION_JSON)
                .body(new CreateWorkRequest("Alignment", new BigDecimal("20.00"), new BigDecimal("120.00"))).retrieve().toBodilessEntity();
        restClient.post().uri("/api/orders/{id}/approve", order2).retrieve().toBodilessEntity();

        // Спроба призначити зайнятого механіка на друге замовлення
        HttpClientErrorException exception = assertThrows(HttpClientErrorException.class, () ->
                restClient.post()
                        .uri("/api/orders/{id}/assign-mechanic", order2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(new AssignMechanicRequest(mechId))
                        .retrieve()
                        .toBodilessEntity()
        );

        assertEquals(422, exception.getStatusCode().value());
        ProblemDetail problem = exception.getResponseBodyAs(ProblemDetail.class);
        assertNotNull(problem);
        assertEquals("Mechanic is already busy", problem.getDetail());

        // Перевіряємо через GET, що стан обох замовлень не змінився
        OrderResponse firstState = restClient.get().uri("/api/orders/{id}", order1).retrieve().body(OrderResponse.class);
        OrderResponse secondState = restClient.get().uri("/api/orders/{id}", order2).retrieve().body(OrderResponse.class);

        assertNotNull(firstState);
        assertEquals(OrderStatus.APPROVED, firstState.status());
        assertEquals(mechId, firstState.mechanicId());

        assertNotNull(secondState);
        assertEquals(OrderStatus.APPROVED, secondState.status());
        assertNull(secondState.mechanicId());
    }
}