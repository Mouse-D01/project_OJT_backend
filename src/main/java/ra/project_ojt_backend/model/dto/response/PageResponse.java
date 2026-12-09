package ra.project_ojt_backend.model.dto.response;

import lombok.*;
import org.springframework.data.domain.Page;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class PageResponse<T> {
    private int pageNumber;
    private int size;
    private List<T> content;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
}
