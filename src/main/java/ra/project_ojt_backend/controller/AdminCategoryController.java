package ra.project_ojt_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ra.project_ojt_backend.model.dto.request.CategoryCreateRequest;
import ra.project_ojt_backend.model.dto.request.CategoryUpdateRequest;
import ra.project_ojt_backend.model.dto.response.ApiResponse;
import ra.project_ojt_backend.model.dto.response.CategoryResponse;
import ra.project_ojt_backend.model.dto.response.PageResponse;
import ra.project_ojt_backend.service.AdminCategoryService;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {
    private final AdminCategoryService categoryService;

    // Lấy về danh sách tất cả danh mục (sắp xếp và phân trang)
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<PageResponse<CategoryResponse>> findPageCategories(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sort", defaultValue = "categoryId") String sort,
            @RequestParam(name = "direction", defaultValue = "asc") String direction
    ) {
        if(page < 0) {
            page = 0;
        }
        if(size <= 0 || size > 100) {
            size = 10;
        }

        List<String> allowedSortFields = Arrays.asList("categoryId", "categoryName", "status");
        if(!allowedSortFields.contains(sort)) {
            sort = "categoryId";
        }

        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction)
                ? Sort.Direction.ASC : Sort.Direction.DESC;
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
    @GetMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<CategoryResponse> findCategoryById(@PathVariable Long categoryId) {
        return ApiResponse.<CategoryResponse>builder()
                .status(200)
                .message("Tìm thấy danh mục")
                .data(categoryService.findCategoryById(categoryId))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Thêm mới danh mục
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CategoryResponse> createCategory(@Valid @RequestBody CategoryCreateRequest categoryCreateRequest) {
        return ApiResponse.<CategoryResponse>builder()
                .status(201)
                .message("Thêm mới danh mục thành công")
                .data(categoryService.createCategory(categoryCreateRequest))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Chỉnh sửa thông tin danh mục
    @PutMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<CategoryResponse> updateCategory(@PathVariable Long categoryId, @Valid @RequestBody CategoryUpdateRequest categoryUpdateRequest) {
        return ApiResponse.<CategoryResponse>builder()
                .status(200)
                .message("Sửa thông tin danh mục thành công")
                .data(categoryService.updateCategory(categoryId, categoryUpdateRequest))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Xóa danh mục
    @DeleteMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Void> deleteCategory(@PathVariable Long categoryId) {
        categoryService.deleteCategory(categoryId);
        return ApiResponse.<Void>builder()
                .status(200)
                .message("Xóa danh mục thành công")
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
