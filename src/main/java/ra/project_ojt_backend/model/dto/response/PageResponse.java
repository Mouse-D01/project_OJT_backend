package ra.project_ojt_backend.model.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public class PageResponse<T> {
    private int pageNumber;
    private int size;
    private Page<T> content;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
}
