package carservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CarService {
    private final RepairOrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final CarRepository carRepository;
    private final MechanicRepository mechanicRepository;
    private final PricingPolicy pricingPolicy;

    public CarService(RepairOrderRepository orderRepository,
                      ClientRepository clientRepository,
                      CarRepository carRepository,
                      MechanicRepository mechanicRepository,
                      PricingPolicy pricingPolicy) {
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
        this.carRepository = carRepository;
        this.mechanicRepository = mechanicRepository;
        this.pricingPolicy = pricingPolicy;
    }

    @Transactional
    public Client registerClient(Client client) {
        if (client == null) throw new BusinessException("Client is null");
        if (clientRepository.existsById(client.getId())) {
            throw new BusinessException("Client id already exists");
        }
        return clientRepository.save(client);
    }

    @Transactional
    public Car registerCar(Car car) {
        if (car == null) throw new BusinessException("Car is null");
        if (carRepository.existsById(car.getVin())) {
            throw new BusinessException("VIN already registered");
        }
        return carRepository.save(car);
    }

    @Transactional
    public Mechanic registerMechanic(Mechanic mechanic) {
        if (mechanic == null) throw new BusinessException("Mechanic is null");
        if (mechanicRepository.existsById(mechanic.getId())) {
            throw new BusinessException("Mechanic id exists");
        }
        return mechanicRepository.save(mechanic);
    }

    @Transactional
    public RepairOrder createOrderFor(String orderId, String vin) {
        Car car = carRepository.findById(vin)
                .orElseThrow(() -> new BusinessException("Car not registered"));

        if (orderId == null || orderId.isBlank()) {
            throw new BusinessException("Order id cannot be null or blank");
        }

        if (orderRepository.existsById(orderId)) {
            throw new BusinessException("Order id already exists");
        }

        RepairOrder order = new RepairOrder(orderId, car);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public RepairOrder findOrderById(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Order not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public RepairOrder getOrderOrThrow(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Order not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public BigDecimal getCommercialPrice(String orderId) {
        RepairOrder order = findOrderById(orderId);
        return pricingPolicy.calculateCommercialPrice(order);
    }

    @Transactional
    public RepairOrder addWork(String orderId, Work work) {
        RepairOrder order = getOrderOrThrow(orderId);
        order.addWork(work);
        return orderRepository.save(order);
    }

    /**
     * Batch addition of works in a single transaction.
     * If any work fails validation or causes an error, the entire transaction rolls back.
     */
    @Transactional
    public RepairOrder addWorksBatch(String orderId, List<Work> works) {
        if (works == null || works.isEmpty()) {
            throw new BusinessException("Works batch cannot be null or empty");
        }
        RepairOrder order = getOrderOrThrow(orderId);
        works.stream().forEach(order::addWork);
        return orderRepository.save(order);
    }

    @Transactional
    public RepairOrder diagnoseOrder(String orderId) {
        RepairOrder order = getOrderOrThrow(orderId);
        order.diagnose();
        return orderRepository.save(order);
    }

    @Transactional
    public RepairOrder approveOrder(String orderId) {
        RepairOrder order = getOrderOrThrow(orderId);
        order.approve();
        return orderRepository.save(order);
    }

    @Transactional
    public RepairOrder assignMechanic(String orderId, String mechanicId) {
        RepairOrder order = getOrderOrThrow(orderId);
        Mechanic mechanic = mechanicRepository.findById(mechanicId)
                .orElseThrow(() -> new BusinessException("Mechanic not found with id: " + mechanicId));
        order.assignMechanic(mechanic);
        mechanicRepository.save(mechanic);
        return orderRepository.save(order);
    }

    @Transactional
    public RepairOrder startOrder(String orderId) {
        RepairOrder order = getOrderOrThrow(orderId);
        order.start();
        return orderRepository.save(order);
    }

    @Transactional
    public RepairOrder completeWork(String orderId, int workIndex) {
        RepairOrder order = getOrderOrThrow(orderId);
        order.completeWork(workIndex);
        return orderRepository.save(order);
    }

    /**
     * Transactional completion of an order: verifies works, calculates commercial price,
     * saves final price, status, and completion timestamp.
     */
    @Transactional
    public RepairOrder completeOrder(String orderId) {
        RepairOrder order = getOrderOrThrow(orderId);
        BigDecimal finalCommercialPrice = pricingPolicy.calculateCommercialPrice(order);
        order.completeOrder(finalCommercialPrice);
        if (order.getMechanic() != null) {
            mechanicRepository.save(order.getMechanic());
        }
        return orderRepository.save(order);
    }

    @Transactional
    public RepairOrder cancelOrder(String orderId) {
        RepairOrder order = getOrderOrThrow(orderId);
        order.cancel();
        if (order.getMechanic() != null) {
            mechanicRepository.save(order.getMechanic());
        }
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<RepairOrder> findOrdersByVin(String vin) {
        return orderRepository.findByCarVinIgnoreCase(vin);
    }

    @Transactional(readOnly = true)
    public List<RepairOrder> getAllOrders() {
        return orderRepository.findAll();
    }
}