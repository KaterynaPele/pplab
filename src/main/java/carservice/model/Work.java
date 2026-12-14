package carservice.model;

import carservice.exception.BusinessException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "works")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Work {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter(AccessLevel.PACKAGE)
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

    public Work(String description, BigDecimal partsCost, BigDecimal laborCost) {
        if (description == null || description.isBlank()) throw new BusinessException("Work description required");
        if (partsCost == null || partsCost.signum() < 0) throw new BusinessException("Parts cost cannot be negative");
        if (laborCost == null || laborCost.signum() < 0) throw new BusinessException("Labor cost cannot be negative");
        this.description = description;
        this.partsCost = partsCost;
        this.laborCost = laborCost;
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