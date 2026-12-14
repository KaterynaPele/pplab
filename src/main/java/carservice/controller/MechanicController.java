package carservice.controller;

import carservice.dto.CreateMechanicRequest;
import carservice.dto.MechanicResponse;
import carservice.mapper.MechanicMapper;
import carservice.model.Mechanic;
import carservice.services.MechanicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/mechanics")
@RequiredArgsConstructor
public class MechanicController {

    private final MechanicService mechanicService;
    private final MechanicMapper mechanicMapper;

    @PostMapping
    public ResponseEntity<MechanicResponse> registerMechanic(@Valid @RequestBody CreateMechanicRequest request) {
        Mechanic saved = mechanicService.registerMechanic(mechanicMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();
        return ResponseEntity.created(location).body(mechanicMapper.toResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MechanicResponse> getMechanic(@PathVariable String id) {
        return ResponseEntity.ok(mechanicMapper.toResponse(mechanicService.getMechanicById(id)));
    }

    @GetMapping
    public ResponseEntity<List<MechanicResponse>> getAllMechanics() {
        List<MechanicResponse> mechanics = mechanicService.getAllMechanics().stream()
                .map(mechanicMapper::toResponse)
                .toList();
        return ResponseEntity.ok(mechanics);
    }
}