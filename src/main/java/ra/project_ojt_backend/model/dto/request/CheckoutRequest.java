package ra.project_ojt_backend.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckoutRequest {
    @NotBlank(message = "Tên người nhận không được để trống")
    @Size(max = 100, message = "Tên người nhận không được quá 100 ký tự")
    private String receiveName;

    @NotBlank(message = "Địa chỉ không được để trống")
    private String receiveAddress;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(?:\\+?84|0)(?:3[2-9]|5[25689]|7[06-9]|8[1-9]|9[0-46-9])\\d{7}$",
            message = "Số điện thoại không đúng định dạng")
    private String receivePhone;

    @Size(max = 100, message = "Ghi chú không quá 100 ký tự")
    private String note;
}
