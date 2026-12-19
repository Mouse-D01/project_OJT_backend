package ra.project_ojt_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ra.project_ojt_backend.model.entity.ShoppingCart;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShoppingCartRepository extends JpaRepository<ShoppingCart, Long> {
    // lấy danh sách sản phẩm trong giỏ bằng UserId
    List<ShoppingCart> findAllByUser_UserId(Long userId);

    // lấy sản phẩm đã tồn tại trong giỏ của User
    Optional<ShoppingCart> findByUser_UserIdAndProduct_ProductId(Long userId, Long productId);

    // lấy đơn hàng bằng userid và shoppingCartId
    Optional<ShoppingCart> findByUser_UserIdAndShoppingCartId(Long userId, Long shoppingCartId);
}
