package carservice.model;

import carservice.exception.BusinessException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "clients")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "dtype", discriminatorType = DiscriminatorType.STRING)
@DiscriminatorValue("Client")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Client {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    public Client(String id, String name) {
        if (id == null || id.isBlank()) throw new BusinessException("Client id cannot be empty");
        if (name == null || name.isBlank()) throw new BusinessException("Client name cannot be empty");
        this.id = id;
        this.name = name;
    }

    @Override
    public String toString() {
        return "Client{" + id + " - " + name + "}";
    }
}