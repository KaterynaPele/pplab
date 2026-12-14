package carservice.mapper;

import carservice.dto.ClientResponse;
import carservice.dto.CreateClientRequest;
import carservice.model.Client;
import carservice.model.CorporateClient;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ClientMapper {

    public Client toEntity(CreateClientRequest request) {
        if (request.partsDiscount() != null || request.laborDiscount() != null) {
            BigDecimal parts = request.partsDiscount() != null ? request.partsDiscount() : BigDecimal.ZERO;
            BigDecimal labor = request.laborDiscount() != null ? request.laborDiscount() : BigDecimal.ZERO;
            return new CorporateClient(request.id(), request.name(), parts, labor);
        }
        return new Client(request.id(), request.name());
    }

    public ClientResponse toResponse(Client client) {
        if (client instanceof CorporateClient corporate) {
            return new ClientResponse(
                    corporate.getId(),
                    corporate.getName(),
                    "CORPORATE",
                    corporate.getPartsDiscount(),
                    corporate.getLaborDiscount()
            );
        }
        return new ClientResponse(
                client.getId(),
                client.getName(),
                "REGULAR",
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );
    }
}