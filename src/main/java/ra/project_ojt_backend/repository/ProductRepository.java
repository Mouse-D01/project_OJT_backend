package ra.project_ojt_backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ra.project_ojt_backend.model.dto.response.ProductResponse;
import ra.project_ojt_backend.model.entity.Product;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByProductName(String productName);

    boolean existsByCategory_CategoryId(Long categoryId);

    boolean existsProductByProductNameAndProductIdNot(String productName, Long productId);

    Page<Product> findAllByStatus(Boolean status, Pageable pageable);
}
