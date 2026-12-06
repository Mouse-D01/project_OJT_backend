package ra.project_ojt_backend.model.dto.response;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserSignInResponse {
    private String username;
    private String fullName;
    private String address;
}
