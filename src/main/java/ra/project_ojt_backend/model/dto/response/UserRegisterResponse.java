package ra.project_ojt_backend.model.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserRegisterResponse {
    private String username;
    private String fullName;
    private String address;
    private LocalDateTime createdAt;
}
