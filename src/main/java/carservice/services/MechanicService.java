package carservice.services;

import carservice.exception.BusinessException;
import carservice.exception.DuplicateResourceException;
import carservice.exception.ResourceNotFoundException;
import carservice.model.Mechanic;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import carservice.repositories.MechanicRepository;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MechanicService {

    private final MechanicRepository mechanicRepository;

    @Transactional
    public Mechanic registerMechanic(Mechanic mechanic) {
        if (mechanic == null) throw new BusinessException("Mechanic is null");
        if (mechanicRepository.existsById(mechanic.getId())) {
            throw new DuplicateResourceException("Mechanic already exists with id: " + mechanic.getId());
        }
        return mechanicRepository.save(mechanic);
    }

    @Transactional(readOnly = true)
    public Mechanic getMechanicById(String id) {
        return mechanicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Mechanic> getAllMechanics() {
        return mechanicRepository.findAll();
    }

    @Transactional
    public Mechanic saveMechanic(Mechanic mechanic) {
        return mechanicRepository.save(mechanic);
    }
}