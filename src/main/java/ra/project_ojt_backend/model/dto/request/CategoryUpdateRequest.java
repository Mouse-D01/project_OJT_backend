package ra.project_ojt_backend.model.dto.request;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CategoryUpdateRequest {
    private String categoryName;
    private String description;
    private boolean status;
}
