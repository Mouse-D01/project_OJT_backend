package ra.project_ojt_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ra.project_ojt_backend.exception.ResourceNotFoundException;
import ra.project_ojt_backend.model.dto.response.CartItemResponse;
import ra.project_ojt_backend.model.entity.Product;
import ra.project_ojt_backend.model.entity.ShoppingCart;
import ra.project_ojt_backend.model.entity.User;
import ra.project_ojt_backend.repository.ProductRepository;
import ra.project_ojt_backend.repository.ShoppingCartRepository;
import ra.project_ojt_backend.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserCartService {
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // Danh sách sản phẩm trong giỏ hàng
    public List<CartItemResponse> findAllCartItems(Long userId) {
        return shoppingCartRepository.findAllByUser_UserId(userId).stream().map(this::toCartItemResponse).toList();
    }

    // Thêm mới sản phẩm vào giỏ hàng (payload: productId and quantity)
    public CartItemResponse addProductToCart(Long userId, Long productId, int quantity) {
        Product product = productRepository.findById(productId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + productId));

        User user = userRepository.findById(userId).get();

        ShoppingCart cartItem = shoppingCartRepository.findByUser_UserIdAndProduct_ProductId(userId, productId).orElse(null);
        if (cartItem == null) {
            ShoppingCart newItem = ShoppingCart.builder()
                    .product(product)
                    .user(user)
                    .orderQuantity(quantity)
                    .build();
            return toCartItemResponse(shoppingCartRepository.save(newItem));
        }

        cartItem.setOrderQuantity(cartItem.getOrderQuantity() + quantity);
        return toCartItemResponse(shoppingCartRepository.save(cartItem));
    }

    // Thay đổi số lượng đặt hàng của 1 sản phẩm  (payload :quantity)
    public CartItemResponse updateItemQuantityFromCart(Long userId, Long cartItemId, int quantity) {
        ShoppingCart cart = shoppingCartRepository.findByUser_UserIdAndShoppingCartId(userId, cartItemId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy sản phẩm có id " + cartItemId + " trong giỏ hàng"));
        cart.setOrderQuantity(quantity);
        return toCartItemResponse(shoppingCartRepository.save(cart));
    }

    // Xóa 1 sản phẩm trong giỏ hàng (trả về những sp còn lại trong giỏ của user)
    public List<CartItemResponse> deleteItemFromCart(Long userId, Long cartItemId) {
        ShoppingCart cart = shoppingCartRepository.findByUser_UserIdAndShoppingCartId(userId, cartItemId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy sản phẩm có id " + cartItemId + " trong giỏ hàng"));
        shoppingCartRepository.delete(cart);
        return findAllCartItems(userId);
    }

    // Đặt hàng

    // map shoppingCart sang CartItemResponse
    private CartItemResponse toCartItemResponse(ShoppingCart cart) {
        Product product = cart.getProduct();
        BigDecimal unitPrice = product.getUnitPrice() != null ? product.getUnitPrice() : BigDecimal.ZERO;
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(cart.getOrderQuantity()));
        return CartItemResponse.builder()
                .shoppingCartId(cart.getShoppingCartId())
                .productId(product.getProductId())
                .productName(product.getProductName())
                .image(product.getImage())
                .orderQuantity(cart.getOrderQuantity())
                .unitPrice(unitPrice)
                .totalPrice(totalPrice)
                .build();
    }
}
