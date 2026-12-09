package ra.project_ojt_backend.model.dto.response;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CategoryResponse {
    private Long categoryId;
    private String categoryName;
    private String description;
    private boolean status;
}
