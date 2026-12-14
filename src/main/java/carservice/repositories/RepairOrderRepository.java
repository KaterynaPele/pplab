package carservice.repositories;

import carservice.model.OrderStatus;
import carservice.model.RepairOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RepairOrderRepository extends JpaRepository<RepairOrder, String> {
    List<RepairOrder> findByCarVinIgnoreCase(String vin);
    List<RepairOrder> findByStatus(OrderStatus status);
}