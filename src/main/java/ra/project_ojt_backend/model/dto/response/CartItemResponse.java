package ra.project_ojt_backend.model.dto.response;

import lombok.*;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CartItemResponse {
    private Long shoppingCartId;
    private Long productId;
    private String productName;
    private String image;
    private BigDecimal unitPrice;
    private int orderQuantity;
    private BigDecimal totalPrice;
}
