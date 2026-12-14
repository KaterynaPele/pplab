package carservice.services;

import carservice.exception.BusinessException;
import carservice.exception.DuplicateResourceException;
import carservice.exception.ResourceNotFoundException;
import carservice.model.Client;
import carservice.model.Car;
import carservice.repositories.CarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;
    private final ClientService clientService;

    @Transactional
    public Car registerCar(Car car) {
        if (car == null) throw new BusinessException("Car is null");
        if (carRepository.existsById(car.getVin())) {
            throw new DuplicateResourceException("Car already registered with VIN: " + car.getVin());
        }
        return carRepository.save(car);
    }

    @Transactional
    public Car registerCarForClient(String vin, String make, String model, int year, String clientId) {
        if (carRepository.existsById(vin)) {
            throw new DuplicateResourceException("Car already registered with VIN: " + vin);
        }
        Client owner = clientService.getClientById(clientId);
        Car car = new Car(vin, make, model, year, owner);
        return carRepository.save(car);
    }

    @Transactional(readOnly = true)
    public Car getCarByVin(String vin) {
        return carRepository.findById(vin)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with VIN: " + vin));
    }

    @Transactional(readOnly = true)
    public List<Car> getAllCars() {
        return carRepository.findAll();
    }
}