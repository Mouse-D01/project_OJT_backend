package ra.project_ojt_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.project_ojt_backend.exception.InsufficientStockException;
import ra.project_ojt_backend.exception.ResourceNotFoundException;
import ra.project_ojt_backend.model.dto.request.CheckoutRequest;
import ra.project_ojt_backend.model.dto.response.CartItemResponse;
import ra.project_ojt_backend.model.dto.response.OrderDetailResponse;
import ra.project_ojt_backend.model.dto.response.OrderResponse;
import ra.project_ojt_backend.model.entity.*;
import ra.project_ojt_backend.repository.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserCartService {
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;

    // 1.Danh sách sản phẩm trong giỏ hàng
    public List<CartItemResponse> findAllCartItems(Long userId) {
        return shoppingCartRepository.findAllByUser_UserId(userId).stream().map(this::toCartItemResponse).toList();
    }

    // 2.Thêm mới sản phẩm vào giỏ hàng (payload: productId and quantity)
    public CartItemResponse addProductToCart(Long userId, Long productId, int quantity) {
        Product product = productRepository.findById(productId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + productId));

        User user = userRepository.findById(userId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy người dùng với id " + userId));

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

    // 3.Thay đổi số lượng đặt hàng của 1 sản phẩm  (payload :quantity)
    public CartItemResponse updateItemQuantityFromCart(Long userId, Long cartItemId, int quantity) {
        ShoppingCart cart = shoppingCartRepository.findByUser_UserIdAndShoppingCartId(userId, cartItemId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy sản phẩm trong giỏ hàng, cardItemId: " + cartItemId));
        cart.setOrderQuantity(quantity);
        return toCartItemResponse(shoppingCartRepository.save(cart));
    }

    // 4.Xóa 1 sản phẩm trong giỏ hàng (trả về những sp còn lại trong giỏ của user)
    public List<CartItemResponse> deleteItemFromCart(Long userId, Long cartItemId) {
        ShoppingCart cart = shoppingCartRepository.findByUser_UserIdAndShoppingCartId(userId, cartItemId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy sản phẩm trong giỏ hàng, cardItemId: " + cartItemId));
        shoppingCartRepository.delete(cart);
        return findAllCartItems(userId);
    }

    // 5.Đặt hàng
    @Transactional
    public OrderResponse checkout(Long userId, CheckoutRequest checkoutRequest) {
        User user = userRepository.findById(userId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy người dùng với id " + userId));
        BigDecimal totalPrice = BigDecimal.ZERO;

        // lấy giỏ hàng của người dùng, kiểm tra có sp trong giỏ không
        List<ShoppingCart> userCart = shoppingCartRepository.findAllByUser_UserId(userId);
        if(userCart.isEmpty()) {
            throw new ResourceNotFoundException("Không có sản phẩm nào trong giỏ hàng");
        }

        // kiểm tra sp có tồn tại, số lượng, trừ kho, tính tổng tiền đơn hàng
        for (ShoppingCart cart : userCart) {
            Product product = productRepository.findById(cart.getProduct().getProductId()).orElseThrow(() ->
                    new ResourceNotFoundException("Không tìm thấy sản phẩm với id " + cart.getProduct().getProductId()));

            if(cart.getOrderQuantity() > product.getStockQuantity()) {
                throw new InsufficientStockException("Số lượng sản phẩm có id " + product.getProductId() + " trong kho không đủ");
            }
            product.setStockQuantity(product.getStockQuantity() - cart.getOrderQuantity());
            productRepository.save(product);
            BigDecimal unitPrice = product.getUnitPrice() != null ? product.getUnitPrice() : BigDecimal.ZERO;
            totalPrice = totalPrice.add(unitPrice.multiply(BigDecimal.valueOf(cart.getOrderQuantity())));
        }

        // lưu order
        LocalDateTime now = LocalDateTime.now();
        Order order = Order.builder()
                .serialNumber(UUID.randomUUID().toString())
                .user(user)
                .totalPrice(totalPrice)
                .status("WAITING")
                .note(checkoutRequest.getNote())
                .receiveName(checkoutRequest.getReceiveName())
                .receiveAddress(checkoutRequest.getReceiveAddress())
                .receivePhone(checkoutRequest.getReceivePhone())
                .createdAt(now)
                .receivedAt(now.toLocalDate().plusDays(4))
                .build();
        Order savedOrder = orderRepository.save(order);

        // lưu orderDetails
        List<OrderDetail> orderDetailList = new ArrayList<>();
        for (ShoppingCart cart : userCart) {
            OrderDetail orderDetail = OrderDetail.builder()
                    .id(new OrderDetailId())
                    .order(savedOrder)
                    .product(cart.getProduct())
                    .name(cart.getProduct().getProductName())
                    .unitPrice(cart.getProduct().getUnitPrice())
                    .quantity(cart.getOrderQuantity())
                    .build();
            OrderDetail newOrderDetail = orderDetailRepository.save(orderDetail);
            orderDetailList.add(newOrderDetail);
        }

        // xóa sp trong giỏ
        shoppingCartRepository.deleteAll(userCart);

        return OrderResponse.builder()
                .orderId(savedOrder.getOrderId())
                .serialNumber(savedOrder.getSerialNumber())
                .userName(savedOrder.getUser().getUsername())
                .totalPrice(savedOrder.getTotalPrice())
                .status(savedOrder.getStatus())
                .note(savedOrder.getNote())
                .receiveName(savedOrder.getReceiveName())
                .receiveAddress(savedOrder.getReceiveAddress())
                .receivePhone(savedOrder.getReceivePhone())
                .createdAt(savedOrder.getCreatedAt())
                .receivedAt(savedOrder.getReceivedAt())
                .orderDetails(orderDetailList.stream().map(this::toOrderDetailResponse).toList())
                .build();
    }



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

    // map orderDetail sang orderDetailResponse
    private OrderDetailResponse toOrderDetailResponse(OrderDetail orderDetail) {
        return OrderDetailResponse.builder()
                .orderId(orderDetail.getOrder().getOrderId())
                .productId(orderDetail.getProduct().getProductId())
                .productName(orderDetail.getName())
                .unitPrice(orderDetail.getUnitPrice())
                .orderQuantity(orderDetail.getQuantity())
                .build();
    }
}
