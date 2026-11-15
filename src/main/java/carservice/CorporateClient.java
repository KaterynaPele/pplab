package carservice;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("CorporateClient")
public class CorporateClient extends Client {

    @Column(name = "parts_discount", precision = 5, scale = 2)
    private BigDecimal partsDiscount;

    @Column(name = "labor_discount", precision = 5, scale = 2)
    private BigDecimal laborDiscount;

    protected CorporateClient() {
    }

    public CorporateClient(String id, String name, BigDecimal partsDiscount, BigDecimal laborDiscount) {
        super(id, name);
        this.partsDiscount = partsDiscount;
        this.laborDiscount = laborDiscount;
    }

    public BigDecimal getPartsDiscount() {
        return partsDiscount;
    }

    public BigDecimal getLaborDiscount() {
        return laborDiscount;
    }
}