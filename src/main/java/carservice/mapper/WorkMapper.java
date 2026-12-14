package carservice.mapper;

import carservice.dto.CreateWorkRequest;
import carservice.dto.WorkResponse;
import carservice.model.Work;
import org.springframework.stereotype.Component;

@Component
public class WorkMapper {

    public Work toEntity(CreateWorkRequest request) {
        return new Work(request.description(), request.partsCost(), request.laborCost());
    }

    public WorkResponse toResponse(Work work) {
        return new WorkResponse(
                work.getId(),
                work.getDescription(),
                work.getPartsCost(),
                work.getLaborCost(),
                work.isDone()
        );
    }
}