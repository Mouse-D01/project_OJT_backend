package ra.project_ojt_backend.model.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddProductToCartDTO {
    @NotNull(message = "Id sản phẩm không được để trống")
    private Long productId;

    @Min(value = 1, message = "Số lượng không thể nhỏ hơn 1")
    private int orderQuantity;
}
