package ra.project_ojt_backend.model.dto.response;

import lombok.*;

import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserSignInResponse {
    private String username;
    private Set<String> roles;
    private String token;
}
