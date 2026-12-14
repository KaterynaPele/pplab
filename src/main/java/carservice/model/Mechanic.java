package carservice.model;

import carservice.exception.BusinessException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "mechanics")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Mechanic {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Specialization specialization;

    @Setter
    @Column(name = "is_busy", nullable = false)
    private boolean busy = false;

    public Mechanic(String id, String name, Specialization specialization) {
        if (id == null || id.isBlank()) throw new BusinessException("Mechanic ID cannot be empty");
        if (name == null || name.isBlank()) throw new BusinessException("Mechanic name cannot be empty");
        if (specialization == null) throw new BusinessException("Mechanic specialization required");
        this.id = id;
        this.name = name;
        this.specialization = specialization;
    }

    @Override
    public String toString() {
        return "Mechanic{" + id + " " + name + " spec=" + specialization + " busy=" + busy + "}";
    }
}