package carservice.repositories;

import carservice.model.Work;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkRepository extends JpaRepository<Work, Long> {
    List<Work> findByOrderIdOrderByIdAsc(String orderId);
}