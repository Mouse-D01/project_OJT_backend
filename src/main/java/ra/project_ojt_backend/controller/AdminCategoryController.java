package ra.project_ojt_backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ra.project_ojt_backend.model.dto.response.ApiResponse;
import ra.project_ojt_backend.model.dto.response.CategoryResponse;
import ra.project_ojt_backend.model.dto.response.PageResponse;
import ra.project_ojt_backend.service.CategoryService;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {
    private final CategoryService categoryService;

    // Lấy về danh sách tất cả danh mục (sắp xếp và phân trang)
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<PageResponse<CategoryResponse>> findPageCategories(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "5") int size,
            @RequestParam(name = "sort", defaultValue = "categoryId") String sort,
            @RequestParam(name = "direction", defaultValue = "desc") String direction
    ) {
        if(page < 0) {
            page = 0;
        }
        if(size <= 0 || size > 50) {
            size = 10;
        }

        List<String> allowedSortFields = Arrays.asList("categoryId", "categoryName", "status");
        if(!allowedSortFields.contains(sort)) {
            sort = "categoryId";
        }
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;

        Sort sortBy = Sort.by(sortDirection, sort);
        Pageable pageable = PageRequest.of(page, size, sortBy);

        return ApiResponse.<PageResponse<CategoryResponse>>builder()
                .status(200)
                .message("Lấy danh sách danh mục thành công")
                .data(categoryService.findPageCategories(pageable))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Lấy về thông tin danh mục theo id

    // Thêm mới danh mục

    // Chỉnh sửa thông tin danh mục

    // Xóa danh mục
}
