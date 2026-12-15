package ra.project_ojt_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ra.project_ojt_backend.repository.ShoppingCartRepository;

@Service
@RequiredArgsConstructor
public class UserCartService {
    private final ShoppingCartRepository shoppingCartRepository;

    // Danh sách sản phẩm trong giỏ hàng


    // Thêm mới sản phẩm vào giỏ hàng (payload: productId and quantity)

    // Thay đổi số lượng đặt hàng của 1 sản phẩm  (payload :quantity)

    // Xóa 1 sản phẩm trong giỏ hàng

    // Đặt hàng

    // Thông tin tài khoản người dùng

    // Cập nhật thông tin người dùng

    // Thay đổi mật khẩu (payload : oldPass, newPass, confirmNewPass)
}
