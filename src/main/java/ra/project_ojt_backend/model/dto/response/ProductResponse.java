package ra.project_ojt_backend.model.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ProductResponse {
    private Long productId;
    private String sku;
    private String productName;
    private String description;
    private BigDecimal unitPrice;
    private int stockQuantity;
    private String image;
    private String category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean status;
}
