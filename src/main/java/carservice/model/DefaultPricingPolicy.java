package carservice.model;

import carservice.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class DefaultPricingPolicy implements PricingPolicy {
    private final BigDecimal minimumFee;

    public DefaultPricingPolicy(@Value("${carservice.pricing.minimum-fee:100.00}") BigDecimal minimumFee) {
        if (minimumFee == null || minimumFee.compareTo(BigDecimal.ZERO) < 0) {
            this.minimumFee = BigDecimal.ZERO;
        } else {
            this.minimumFee = minimumFee;
        }
    }

    @Override
    public BigDecimal calculateCommercialPrice(RepairOrder order) {
        if (order == null) {
            throw new BusinessException("Order is null");
        }

        Client client = order.getCar().getOwner();

        BigDecimal totalPrice = order.getWorks()
                .stream()
                .map(work -> calculateWorkPrice(work, client))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalPrice.compareTo(minimumFee) < 0) {
            totalPrice = minimumFee;
        }

        return totalPrice.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateWorkPrice(Work work, Client client) {
        BigDecimal partsCost = work.getPartsCost();
        BigDecimal laborCost = work.getLaborCost();

        if (client instanceof CorporateClient corporateClient) {
            BigDecimal partsDiscount = corporateClient.getPartsDiscount();
            BigDecimal laborDiscount = corporateClient.getLaborDiscount();

            if (partsDiscount != null && partsDiscount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal discountedParts = partsCost.multiply(partsDiscount)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                partsCost = partsCost.subtract(discountedParts);
            }

            if (laborDiscount != null && laborDiscount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal discountedLabor = laborCost.multiply(laborDiscount)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                laborCost = laborCost.subtract(discountedLabor);
            }
        }

        return partsCost.add(laborCost);
    }
}