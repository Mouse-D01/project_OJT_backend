package ra.project_ojt_backend.model.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserChangePasswordRequest {
    private String oldPassword;
    private String newPassword;
}
