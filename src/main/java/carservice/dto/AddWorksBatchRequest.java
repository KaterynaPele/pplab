package carservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record AddWorksBatchRequest(
        @NotEmpty(message = "Works list cannot be empty")
        List<@Valid CreateWorkRequest> works
) {}