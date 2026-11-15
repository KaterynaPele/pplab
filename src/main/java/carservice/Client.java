package carservice;

import jakarta.persistence.*;

@Entity
@Table(name = "clients")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "dtype", discriminatorType = DiscriminatorType.STRING)
@DiscriminatorValue("Client")
public class Client {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    protected Client() {
    }

    public Client(String id, String name) {
        if (id == null || id.isBlank()) throw new BusinessException("Client id cannot be empty");
        if (name == null || name.isBlank()) throw new BusinessException("Client name cannot be empty");
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "Client{" + id + " - " + name + "}";
    }
}