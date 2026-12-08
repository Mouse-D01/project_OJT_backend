package ra.project_ojt_backend.model.dto.request;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CategoryCreate {
    private String categoryName;
    private String description;
    private Byte status;
}
