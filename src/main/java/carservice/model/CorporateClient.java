package carservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("CorporateClient")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CorporateClient extends Client {

    @Column(name = "parts_discount", precision = 5, scale = 2)
    private BigDecimal partsDiscount;

    @Column(name = "labor_discount", precision = 5, scale = 2)
    private BigDecimal laborDiscount;

    public CorporateClient(String id, String name, BigDecimal partsDiscount, BigDecimal laborDiscount) {
        super(id, name);
        this.partsDiscount = partsDiscount;
        this.laborDiscount = laborDiscount;
    }
}