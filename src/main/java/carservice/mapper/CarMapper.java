package carservice.mapper;

import carservice.dto.CarResponse;
import carservice.model.Car;
import org.springframework.stereotype.Component;

@Component
public class CarMapper {

    public CarResponse toResponse(Car car) {
        return new CarResponse(
                car.getVin(),
                car.getMake(),
                car.getModel(),
                car.getYear(),
                car.getOwner().getId(),
                car.getOwner().getName()
        );
    }
}