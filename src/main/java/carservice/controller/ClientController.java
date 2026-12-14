package carservice.controller;

import carservice.dto.ClientResponse;
import carservice.dto.CreateClientRequest;
import carservice.mapper.ClientMapper;
import carservice.model.Client;
import carservice.services.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;
    private final ClientMapper clientMapper;

    @PostMapping
    public ResponseEntity<ClientResponse> registerClient(@Valid @RequestBody CreateClientRequest request) {
        Client saved = clientService.registerClient(clientMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();
        return ResponseEntity.created(location).body(clientMapper.toResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> getClient(@PathVariable String id) {
        return ResponseEntity.ok(clientMapper.toResponse(clientService.getClientById(id)));
    }

    @GetMapping
    public ResponseEntity<List<ClientResponse>> getAllClients() {
        List<ClientResponse> clients = clientService.getAllClients().stream()
                .map(clientMapper::toResponse)
                .toList();
        return ResponseEntity.ok(clients);
    }
}