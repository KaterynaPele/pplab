package carservice;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "works")
public class Work {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private RepairOrder order;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "parts_cost", nullable = false, precision = 19, scale = 2)
    private BigDecimal partsCost;

    @Column(name = "labor_cost", nullable = false, precision = 19, scale = 2)
    private BigDecimal laborCost;

    @Column(name = "is_done", nullable = false)
    private boolean done;

    protected Work() {
    }

    public Work(String description, BigDecimal partsCost, BigDecimal laborCost) {
        if (description == null || description.isBlank()) throw new BusinessException("Work description required");
        if (partsCost == null || partsCost.signum() < 0) throw new BusinessException("Parts cost cannot be negative");
        if (laborCost == null || laborCost.signum() < 0) throw new BusinessException("Labor cost cannot be negative");
        this.description = description;
        this.partsCost = partsCost;
        this.laborCost = laborCost;
    }

    void setOrder(RepairOrder order) {
        this.order = order;
    }

    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPartsCost() {
        return partsCost;
    }

    public BigDecimal getLaborCost() {
        return laborCost;
    }

    public boolean isDone() {
        return done;
    }

    public void markDone() {
        if (done) throw new BusinessException("Work already marked as done");
        done = true;
    }

    @Override
    public String toString() {
        return "Work{" + description + " parts=" + partsCost + " labor=" + laborCost + " done=" + done + "}";
    }
}