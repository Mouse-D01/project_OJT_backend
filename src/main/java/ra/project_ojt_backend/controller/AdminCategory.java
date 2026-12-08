package ra.project_ojt_backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ra.project_ojt_backend.model.dto.response.ApiResponse;
import ra.project_ojt_backend.model.entity.Category;
import ra.project_ojt_backend.service.CategoryService;

@RestController
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategory {
    private final CategoryService categoryService;

    // Lấy về danh sách tất cả danh mục (sắp xếp và phân trang)
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Page<Category>> findPageCategories(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "5") int size,
            @RequestParam(name = "sort", defaultValue = "categoryId") String sort
    ) {
        if(page < 0) {
            page = 0;
        }
        if(size <= 0 || size > 50) {
            size = 10;
        }

        Sort sortBy = Sort.by(sort).descending();
        Pageable pageable = PageRequest.of(page, size, sortBy);


        return ApiResponse.<Page<Category>>builder()
                .status(200)
                .message("Lấy danh sách danh mục thành công")
                .data(categoryService.findPageCategories(pageable))
                .build();
    }

    // Lấy về thông tin danh mục theo id

    // Thêm mới danh mục

    // Chỉnh sửa thông tin danh mục

    // Xóa danh mục
}
