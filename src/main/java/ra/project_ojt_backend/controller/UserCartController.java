package ra.project_ojt_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ra.project_ojt_backend.model.dto.request.AddProductToCartDTO;
import ra.project_ojt_backend.model.dto.request.CartItemQuantityChangeDTO;
import ra.project_ojt_backend.model.dto.request.CheckoutRequest;
import ra.project_ojt_backend.model.dto.response.ApiResponse;
import ra.project_ojt_backend.model.dto.response.CartItemResponse;
import ra.project_ojt_backend.model.dto.response.OrderResponse;
import ra.project_ojt_backend.security.UserDetailCustom;
import ra.project_ojt_backend.service.UserCartService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/user/cart")
@RequiredArgsConstructor
public class UserCartController {
    private final UserCartService userCartService;

    // Danh sách sản phẩm trong giỏ hàng
    @GetMapping("/list")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<List<CartItemResponse>> findAllCartItems(@AuthenticationPrincipal UserDetailCustom userDetailCustom) {
        Long userId = userDetailCustom.getUser().getUserId();
        return ApiResponse.<List<CartItemResponse>>builder()
                .status(200)
                .message("Lấy danh sách sản phẩm trong giỏ hàng thành công")
                .data(userCartService.findAllCartItems(userId))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Thêm mới sản phẩm vào giỏ hàng (payload: productId and quantity)
    @PostMapping("/add")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CartItemResponse> addProductToCart(
            @AuthenticationPrincipal UserDetailCustom userDetailCustom,
            @Valid @RequestBody AddProductToCartDTO addProductToCartDTO
            ) {
        Long userId = userDetailCustom.getUser().getUserId();
        return ApiResponse.<CartItemResponse>builder()
                .status(201)
                .message("Thêm sản phẩm vào giỏ thành công")
                .data(userCartService.addProductToCart(userId, addProductToCartDTO.getProductId(), addProductToCartDTO.getQuantity()))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Thay đổi số lượng đặt hàng của 1 sản phẩm  (payload :quantity)
    @PutMapping("/items/{cartItemId}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<CartItemResponse> updateItemQuantityFromCart(
            @AuthenticationPrincipal UserDetailCustom userDetailCustom,
            @PathVariable Long cartItemId,
            @Valid @RequestBody CartItemQuantityChangeDTO cart
            ) {
        Long userId = userDetailCustom.getUser().getUserId();
        return ApiResponse.<CartItemResponse>builder()
                .status(201)
                .message("Sửa số lượng đặt hàng của sản phẩm thành công")
                .data(userCartService.updateItemQuantityFromCart(userId, cartItemId, cart.getQuantity()))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Xóa 1 sản phẩm trong giỏ hàng (trả về những sp còn lại trong giỏ của user)
    @DeleteMapping("/items/{cartItemId}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<List<CartItemResponse>> deleteItemFromCart(
            @AuthenticationPrincipal UserDetailCustom userDetailCustom,
            @PathVariable Long cartItemId
    ) {
        Long userId = userDetailCustom.getUser().getUserId();
        return ApiResponse.<List<CartItemResponse>>builder()
                .status(200)
                .message("Xóa sản phẩm thành công")
                .data(userCartService.deleteItemFromCart(userId, cartItemId))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Đặt hàng
    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<OrderResponse> checkout(
            @AuthenticationPrincipal UserDetailCustom userDetailCustom,
            @Valid @RequestBody CheckoutRequest checkoutRequest
    ) {
        Long userId = userDetailCustom.getUser().getUserId();
        return ApiResponse.<OrderResponse>builder()
                .status(200)
                .message("Đặt hàng thành công")
                .data(userCartService.checkout(userId, checkoutRequest))
                .timestamp(LocalDateTime.now())
                .build();
    }
}
