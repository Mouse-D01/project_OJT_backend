package ra.project_ojt_backend.model.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDetailResponse {
    private Long orderId;
    private Long productId;
    private String productName;
    private BigDecimal unitPrice;
    private int orderQuantity;
}
