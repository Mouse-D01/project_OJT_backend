package ra.project_ojt_backend.model.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserInformationResponse {
    private Long userId;
    private String userName;
    private String email;
    private String fullName;
    private String status;
    private String avatar;
    private String phone;
    private String address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
