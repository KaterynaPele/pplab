package carservice;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@SpringBootApplication
public class CarServiceDemo {

    public static void main(String[] args) {
        SpringApplication.run(CarServiceDemo.class, args);
    }

    @Bean
    public CommandLineRunner commandLineRunner(CarService svc, RepairOrderRepository orderRepository) {
        return args -> {
            // Check if data already exists in PostgreSQL from a previous run
            if (orderRepository.existsById("o1")) {
                System.out.println("\n=== Application Restarted: Loading persisted order 'o1' from PostgreSQL ===");
                RepairOrder persistedOrder = svc.findOrderById("o1");
                System.out.println("Loaded order: " + persistedOrder);
                System.out.println("Final price: " + persistedOrder.getFinalPrice());
                System.out.println("Completed at: " + persistedOrder.getCompletedAt());
                System.out.println("Persisted works (" + persistedOrder.getWorks().size() + "):");
                persistedOrder.getWorks().forEach(w -> System.out.println("  " + w));
            }

            // Use unique suffix for subsequent runs after initial "o1" exists, or clean IDs on first run
            String suffix = orderRepository.existsById("o1")
                    ? "-" + UUID.randomUUID().toString().substring(0, 4)
                    : "";

            String c1 = "c1" + suffix;
            String c2 = "c2" + suffix;
            String vin123 = "VIN123" + suffix;
            String vin777 = "VIN777" + suffix;
            String m1Id = "m1" + suffix;
            String m2Id = "m2" + suffix;
            String o1 = "o1" + suffix;
            String o2 = "o2" + suffix;
            String o3 = "o3" + suffix;
            String o4 = "o4" + suffix;
            String o5 = "o5" + suffix;
            String o6 = "o6" + suffix;
            String o7 = "o7" + suffix;
            String o8 = "o8" + suffix;
            String o9 = "o9" + suffix;
            String o10 = "o10" + suffix;
            String o11 = "o11" + suffix;

            System.out.println("\nScenario 1: Register client, car, and mechanics");
            Client alice = new Client(c1, "Alice");
            svc.registerClient(alice);
            Car car1 = new Car(vin123, "Toyota", "Corolla", 2015, alice);
            svc.registerCar(car1);
            System.out.println("Registered client and car: " + alice + " / " + car1);

            Mechanic m1 = new Mechanic(m1Id, "Ivan", Specialization.ENGINE);
            Mechanic m2 = new Mechanic(m2Id, "Petro", Specialization.ELECTRICS);
            svc.registerMechanic(m1);
            svc.registerMechanic(m2);
            System.out.println("Registered mechanics: " + m1 + ", " + m2);

            System.out.println("\nScenario 2: Full successful cycle for order " + o1 + " (Transactional)");
            try {
                svc.createOrderFor(o1, vin123);
                svc.addWorksBatch(o1, List.of(
                        new Work("Replace brake pads", new BigDecimal("50.00"), new BigDecimal("30.00")),
                        new Work("Oil change", new BigDecimal("20.00"), new BigDecimal("15.00"))
                ));
                System.out.println("Order created: " + svc.findOrderById(o1));

                svc.diagnoseOrder(o1);
                System.out.println("After diagnose: " + svc.findOrderById(o1).getStatus());

                svc.approveOrder(o1);
                System.out.println("After approve: " + svc.findOrderById(o1).getStatus());

                svc.assignMechanic(o1, m1Id);
                System.out.println("Mechanic assigned: " + svc.findOrderById(o1).getMechanic());

                svc.startOrder(o1);
                System.out.println("Order started: " + svc.findOrderById(o1).getStatus());

                svc.completeWork(o1, 0);
                svc.completeWork(o1, 1);
                System.out.println("Works completed:");
                svc.findOrderById(o1).getWorks().forEach(w -> System.out.println("  " + w));

                RepairOrder completedO1 = svc.completeOrder(o1);
                System.out.println("Final order status: " + completedO1.getStatus());
                System.out.println("Base cost (calculateBaseCost): " + completedO1.calculateBaseCost());
                System.out.println("Commercial price saved in DB (finalPrice): " + completedO1.getFinalPrice());
                System.out.println("Completed at: " + completedO1.getCompletedAt());
            } catch (BusinessException ex) {
                System.out.println("Unexpected error in Scenario 2: " + ex.getMessage());
            }

            System.out.println("\nScenario 3: Attempt to approve empty order " + o2);
            try {
                svc.createOrderFor(o2, vin123);
                System.out.println("Attempting to approve empty order " + o2 + "...");
                svc.approveOrder(o2);
            } catch (BusinessException ex) {
                System.out.println("Expected error: " + ex.getMessage());
            }

            System.out.println("\nScenario 4: Attempt to start " + o3 + " without mechanic");
            try {
                svc.createOrderFor(o3, vin123);
                svc.addWork(o3, new Work("Check lights", BigDecimal.ZERO, new BigDecimal("10.00")));
                svc.diagnoseOrder(o3);
                svc.approveOrder(o3);
                System.out.println("Attempting to start " + o3 + " without mechanic...");
                svc.startOrder(o3);
            } catch (BusinessException ex) {
                System.out.println("Expected error: " + ex.getMessage());
            }

            System.out.println("\nScenario 5: Attempt to assign busy mechanic m2");
            try {
                svc.createOrderFor(o4, vin123);
                svc.addWork(o4, new Work("Engine tune", BigDecimal.ZERO, new BigDecimal("100.00")));
                svc.diagnoseOrder(o4);
                svc.approveOrder(o4);
                svc.assignMechanic(o4, m2Id);
                svc.startOrder(o4);

                svc.createOrderFor(o5, vin123);
                svc.addWork(o5, new Work("Battery check", BigDecimal.ZERO, new BigDecimal("20.00")));
                svc.diagnoseOrder(o5);
                svc.approveOrder(o5);
                System.out.println("Attempting to assign busy mechanic m2 to " + o5 + "...");
                svc.assignMechanic(o5, m2Id);
            } catch (BusinessException ex) {
                System.out.println("Expected error: " + ex.getMessage());
            }

            System.out.println("\nScenario 6: Attempt to modify completed order " + o6);
            try {
                svc.createOrderFor(o6, vin123);
                svc.addWork(o6, new Work("Simple check", BigDecimal.ZERO, new BigDecimal("5.00")));
                svc.diagnoseOrder(o6);
                svc.approveOrder(o6);
                svc.assignMechanic(o6, m1Id);
                svc.startOrder(o6);
                svc.completeWork(o6, 0);
                svc.completeOrder(o6);

                System.out.println("Attempting to add work to completed order " + o6 + "...");
                svc.addWork(o6, new Work("Extra work", BigDecimal.ZERO, new BigDecimal("1.00")));
            } catch (BusinessException ex) {
                System.out.println("Expected error: " + ex.getMessage());
            }

            System.out.println("\nScenario 7: Forbidden transition (start directly from CREATED)");
            try {
                svc.createOrderFor(o7, vin123);
                System.out.println("Attempting to start " + o7 + " directly from CREATED...");
                svc.startOrder(o7);
            } catch (BusinessException ex) {
                System.out.println("Expected error: " + ex.getMessage());
            }

            System.out.println("\nScenario 8: Corporate client, discounts, and PricingPolicy");
            try {
                CorporateClient corpClient = new CorporateClient(c2, "Taxi Service", new BigDecimal("10"), new BigDecimal("20"));
                svc.registerClient(corpClient);
                Car corpCar = new Car(vin777, "Skoda", "Rapid", 2021, corpClient);
                svc.registerCar(corpCar);

                svc.createOrderFor(o8, vin777);
                svc.addWork(o8, new Work("Engine fix", new BigDecimal("100.00"), new BigDecimal("50.00")));
                svc.diagnoseOrder(o8);
                svc.approveOrder(o8);
                svc.assignMechanic(o8, m1Id);
                svc.startOrder(o8);
                svc.completeWork(o8, 0);
                RepairOrder completedO8 = svc.completeOrder(o8);

                System.out.println("Order " + o8 + " created for corporate client.");
                System.out.println("Base cost without discounts: " + completedO8.calculateBaseCost());
                System.out.println("Commercial price (Parts -10%, Labor -20%): " + completedO8.getFinalPrice());
            } catch (BusinessException ex) {
                System.out.println("Error: " + ex.getMessage());
            }

            System.out.println("\nScenario 9: Successful order cancellation via service");
            try {
                svc.createOrderFor(o9, vin123);
                svc.addWork(o9, new Work("Filter replacement", new BigDecimal("15.00"), new BigDecimal("10.00")));
                System.out.println("Order " + o9 + " status before cancel: " + svc.findOrderById(o9).getStatus());

                svc.cancelOrder(o9);
                System.out.println("Order " + o9 + " status after cancel via service: " + svc.findOrderById(o9).getStatus());
            } catch (BusinessException ex) {
                System.out.println("Unexpected error: " + ex.getMessage());
            }

            System.out.println("\nScenario 10: Attempt to add work to cancelled order " + o9);
            try {
                System.out.println("Attempting to add work to cancelled order " + o9 + "...");
                svc.addWork(o9, new Work("New work", BigDecimal.ZERO, new BigDecimal("20.00")));
            } catch (BusinessException ex) {
                System.out.println("Expected error: " + ex.getMessage());
            }

            System.out.println("\nScenario 11: Transactional batch rollback on invalid work (" + o10 + ")");
            try {
                svc.createOrderFor(o10, vin123);
                List<Work> faultyBatch = Arrays.asList(
                        new Work("Valid alignment", new BigDecimal("20.00"), new BigDecimal("30.00")),
                        null
                );
                svc.addWorksBatch(o10, faultyBatch);
            } catch (BusinessException ex) {
                System.out.println("Expected batch rollback error: " + ex.getMessage());
                System.out.println("Works persisted in " + o10 + " after rollback: " + svc.findOrderById(o10).getWorks().size());
            }

            System.out.println("\nScenario 12: Optimistic Locking (@Version) conflict simulation");
            try {
                svc.createOrderFor(o11, vin123);
                RepairOrder tx1 = orderRepository.findById(o11).orElseThrow();
                RepairOrder tx2 = orderRepository.findById(o11).orElseThrow();

                tx1.diagnose();
                orderRepository.save(tx1);

                tx2.addWork(new Work("Concurrent work", BigDecimal.TEN, BigDecimal.TEN));
                orderRepository.save(tx2);
            } catch (ObjectOptimisticLockingFailureException ex) {
                System.out.println("Expected optimistic locking conflict caught: " + ex.getClass().getSimpleName());
            }

            System.out.println("\n=== Demo run finished. Total orders in PostgreSQL: " + orderRepository.count() + " ===");
        };
    }
}