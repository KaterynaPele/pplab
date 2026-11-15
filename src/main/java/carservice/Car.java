package carservice;

import jakarta.persistence.*;

@Entity
@Table(name = "cars")
public class Car {

    @Id
    private String vin;

    @Column(nullable = false)
    private String make;

    @Column(nullable = false)
    private String model;

    @Column(name = "car_year", nullable = false)
    private int year;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client owner;

    protected Car() {
    }

    public Car(String vin, String make, String model, int year, Client owner) {
        if (vin == null || vin.isBlank()) throw new BusinessException("VIN cannot be empty");
        if (owner == null) throw new BusinessException("Car must have an owner");
        if (year < 1886) throw new BusinessException("Year is invalid");
        this.vin = vin;
        this.make = make;
        this.model = model;
        this.year = year;
        this.owner = owner;
    }

    public String getVin() {
        return vin;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }

    public Client getOwner() {
        return owner;
    }

    @Override
    public String toString() {
        return "Car{" + vin + " " + make + " " + model + " " + year + " owner=" + owner.getName() + "}";
    }
}