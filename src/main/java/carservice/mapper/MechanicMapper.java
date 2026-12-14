package carservice.mapper;

import carservice.dto.CreateMechanicRequest;
import carservice.dto.MechanicResponse;
import carservice.model.Mechanic;
import org.springframework.stereotype.Component;

@Component
public class MechanicMapper {

    public Mechanic toEntity(CreateMechanicRequest request) {
        return new Mechanic(request.id(), request.name(), request.specialization());
    }

    public MechanicResponse toResponse(Mechanic mechanic) {
        return new MechanicResponse(
                mechanic.getId(),
                mechanic.getName(),
                mechanic.getSpecialization(),
                mechanic.isBusy()
        );
    }
}