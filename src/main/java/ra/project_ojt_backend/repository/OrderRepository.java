package ra.project_ojt_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ra.project_ojt_backend.model.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
}
