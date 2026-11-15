package carservice;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "repair_orders")
public class RepairOrder {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "car_vin", nullable = false)
    private Car car;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<Work> works = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private OrderStatus status;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "mechanic_id")
    private Mechanic mechanic;

    @Column(name = "final_price", precision = 19, scale = 2)
    private BigDecimal finalPrice;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Version
    private Long version;

    protected RepairOrder() {
    }

    public RepairOrder(String id, Car car) {
        if (id == null || id.isBlank()) {
            throw new BusinessException("Order id is required");
        }
        if (car == null) {
            throw new BusinessException("Car is required");
        }

        this.id = id;
        this.car = car;
        this.works = new ArrayList<>();
        this.status = OrderStatus.CREATED;
    }

    public String getId() {
        return id;
    }

    public Car getCar() {
        return car;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Mechanic getMechanic() {
        return mechanic;
    }

    public List<Work> getWorks() {
        return Collections.unmodifiableList(works);
    }

    public BigDecimal getFinalPrice() {
        return finalPrice;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public Long getVersion() {
        return version;
    }

    public void addWork(Work work) {
        checkIfEditable();
        if (work == null) {
            throw new BusinessException("Work cannot be null");
        }
        work.setOrder(this);
        works.add(work);
    }

    public void diagnose() {
        checkIfEditable();
        if (status != OrderStatus.CREATED) {
            throw new BusinessException("Order can be diagnosed only after creation");
        }
        status = OrderStatus.DIAGNOSED;
    }

    public void approve() {
        checkIfEditable();
        if (works.isEmpty()) {
            throw new BusinessException("Add at least one work before approval");
        }
        if (status != OrderStatus.CREATED && status != OrderStatus.DIAGNOSED) {
            throw new BusinessException("Order cannot be approved in current status");
        }
        status = OrderStatus.APPROVED;
    }

    public void assignMechanic(Mechanic mechanic) {
        checkIfEditable();
        if (mechanic == null) {
            throw new BusinessException("Mechanic is required");
        }
        if (mechanic.isBusy()) {
            throw new BusinessException("Mechanic is already busy");
        }
        if (status != OrderStatus.APPROVED) {
            throw new BusinessException("Assign mechanic only after approval");
        }
        this.mechanic = mechanic;
        mechanic.setBusy(true);
    }

    public void start() {
        checkIfEditable();
        if (status != OrderStatus.APPROVED) {
            throw new BusinessException("Order must be approved before start");
        }
        if (mechanic == null) {
            throw new BusinessException("Assign mechanic before starting work");
        }
        status = OrderStatus.IN_PROGRESS;
    }

    public void completeWork(int index) {
        checkIfEditable();
        if (status != OrderStatus.IN_PROGRESS) {
            throw new BusinessException("Works can be completed only during repair");
        }
        if (index < 0 || index >= works.size()) {
            throw new BusinessException("Wrong work index");
        }
        works.get(index).markDone();
    }

    public void completeOrder() {
        completeOrder(null);
    }

    public void completeOrder(BigDecimal commercialFinalPrice) {
        checkIfEditable();
        if (status != OrderStatus.IN_PROGRESS) {
            throw new BusinessException("Order is not in progress");
        }
        boolean allFinished = works.stream().allMatch(Work::isDone);
        if (!allFinished) {
            throw new BusinessException("Finish all works first");
        }

        status = OrderStatus.COMPLETED;
        this.finalPrice = commercialFinalPrice != null ? commercialFinalPrice : calculateBaseCost();
        this.completedAt = LocalDateTime.now();
        if (mechanic != null) {
            mechanic.setBusy(false);
        }
    }

    public void cancel() {
        checkIfEditable();
        boolean canCancel = status == OrderStatus.CREATED
                || status == OrderStatus.DIAGNOSED
                || status == OrderStatus.APPROVED;
        if (!canCancel) {
            throw new BusinessException("This order cannot be cancelled");
        }

        status = OrderStatus.CANCELLED;
        if (mechanic != null) {
            mechanic.setBusy(false);
        }
    }

    public BigDecimal calculateBaseCost() {
        return works.stream()
                .map(work -> work.getPartsCost().add(work.getLaborCost()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void checkIfEditable() {
        if (status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED) {
            throw new BusinessException("Completed or cancelled order cannot be changed");
        }
    }

    @Override
    public String toString() {
        String mechanicName = mechanic != null ? mechanic.getName() : "No mechanic";
        return "Order #" + id
                + " | Status: " + status
                + " | VIN: " + car.getVin()
                + " | Mechanic: " + mechanicName;
    }
}