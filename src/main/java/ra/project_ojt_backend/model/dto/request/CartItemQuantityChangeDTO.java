package ra.project_ojt_backend.model.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemQuantityChangeDTO {
    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng không thể nhỏ hơn 1")
    private int quantity;
}
