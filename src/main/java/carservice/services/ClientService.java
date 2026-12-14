package carservice.services;

import carservice.exception.BusinessException;
import carservice.exception.DuplicateResourceException;
import carservice.exception.ResourceNotFoundException;
import carservice.model.Client;
import carservice.repositories.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;

    @Transactional
    public Client registerClient(Client client) {
        if (client == null) throw new BusinessException("Client is null");
        if (clientRepository.existsById(client.getId())) {
            throw new DuplicateResourceException("Client already exists with id: " + client.getId());
        }
        return clientRepository.save(client);
    }

    @Transactional(readOnly = true)
    public Client getClientById(String id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }
}