package ra.project_ojt_backend.model.dto.request;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CategoryCreateRequest {
    private String categoryName;
    private String description;
}
