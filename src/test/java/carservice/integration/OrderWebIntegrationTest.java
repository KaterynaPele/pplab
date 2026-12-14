package carservice.integration;

import carservice.model.OrderStatus;
import carservice.model.RepairOrder;
import carservice.repositories.RepairOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("integration")
@SpringBootTest
class OrderWebIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private RepairOrderRepository orderRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    @DisplayName("Should return 422 ProblemDetail and leave DB unchanged when approving empty order")
    void shouldRejectEmptyOrderApprovalAndKeepDbUnchanged() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String clientId = "CL-" + suffix;
        String vin = "VIN-" + suffix;
        String orderId = "ORD-" + suffix;

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id": "%s", "name": "Web Test Client"}
                                """.formatted(clientId)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vin": "%s", "make": "Honda", "model": "Civic", "year": 2021, "ownerId": "%s"}
                                """.formatted(vin, clientId)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderId": "%s", "vin": "%s"}
                                """.formatted(orderId, vin)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CREATED"));

        // Спроба погодити порожнє замовлення
        mockMvc.perform(post("/api/orders/{id}/approve", orderId))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Unprocessable Content"))
                .andExpect(jsonPath("$.detail").value("Add at least one work before approval"));

        // Перевірка стану БД: статус залишився CREATED
        RepairOrder orderInDb = orderRepository.findById(orderId).orElseThrow();
        assertEquals(OrderStatus.CREATED, orderInDb.getStatus());
        assertTrue(orderInDb.getWorks().isEmpty());
    }
}