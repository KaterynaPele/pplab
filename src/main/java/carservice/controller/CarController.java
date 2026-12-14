package carservice.controller;

import carservice.dto.CarResponse;
import carservice.dto.CreateCarRequest;
import carservice.mapper.CarMapper;
import carservice.model.Car;
import carservice.services.CarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;
    private final CarMapper carMapper;

    @PostMapping
    public ResponseEntity<CarResponse> registerCar(@Valid @RequestBody CreateCarRequest request) {
        Car saved = carService.registerCarForClient(
                request.vin(),
                request.make(),
                request.model(),
                request.year(),
                request.ownerId()
        );
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{vin}")
                .buildAndExpand(saved.getVin())
                .toUri();
        return ResponseEntity.created(location).body(carMapper.toResponse(saved));
    }

    @GetMapping("/{vin}")
    public ResponseEntity<CarResponse> getCar(@PathVariable String vin) {
        return ResponseEntity.ok(carMapper.toResponse(carService.getCarByVin(vin)));
    }

    @GetMapping
    public ResponseEntity<List<CarResponse>> getAllCars() {
        List<CarResponse> cars = carService.getAllCars().stream()
                .map(carMapper::toResponse)
                .toList();
        return ResponseEntity.ok(cars);
    }
}