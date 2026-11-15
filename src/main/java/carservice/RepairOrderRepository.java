package carservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RepairOrderRepository extends JpaRepository<RepairOrder, String> {
    List<RepairOrder> findByCarVinIgnoreCase(String vin);
}