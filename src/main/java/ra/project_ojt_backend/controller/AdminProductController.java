package ra.project_ojt_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ra.project_ojt_backend.model.dto.request.ProductRequestDTO;
import ra.project_ojt_backend.model.dto.response.ApiResponse;
import ra.project_ojt_backend.model.dto.response.PageResponse;
import ra.project_ojt_backend.model.dto.response.ProductResponse;
import ra.project_ojt_backend.service.AdminProductService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {
    private final AdminProductService adminProductService;

    // Lấy về danh sách tất cả sản phẩm (sắp xếp và phân trang)
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<PageResponse<ProductResponse>> findPageProducts(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sort", defaultValue = "unitPrice") String sort,
            @RequestParam(name = "direction", defaultValue = "asc") String direction
    ) {
        if(page < 0) page = 0;
        if (size <= 0 || size > 100) size = 10;

        List<String> allowedSortFields = List.of("productId","sku", "productName", "description",
                "unitPrice", "stockQuantity", "category", "createdAt", "updatedAt", "status");

        if(!allowedSortFields.contains(sort)) sort = "unitPrice";
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction)
                ? Sort.Direction.ASC : Sort.Direction.DESC;

        Sort sortBy = Sort.by(sortDirection, sort);
        Pageable  pageable = PageRequest.of(page, size, sortBy);

        return ApiResponse.<PageResponse<ProductResponse>>builder()
                .status(200)
                .message("Lấy danh sách sản phẩm thành công")
                .data(adminProductService.findPageProducts(pageable))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Lấy về thông tin sản phẩm theo id
    @GetMapping("/{productId}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<ProductResponse> findProductById(@PathVariable Long productId) {
        return ApiResponse.<ProductResponse>builder()
                .status(200)
                .message("Lấy thông tin sản phẩm thành công")
                .data(adminProductService.findProductById(productId))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Thêm mới sản phẩm
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProductResponse> createProduct(@Valid @RequestBody ProductRequestDTO  productRequestDTO) {
        return ApiResponse.<ProductResponse>builder()
                .status(201)
                .message("Thêm mới sản phẩm thành công")
                .data(adminProductService.createProduct(productRequestDTO))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Chỉnh sửa thông tin sản phẩm
    @PutMapping("/{productId}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<ProductResponse> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductRequestDTO productRequestDTO) {
        return ApiResponse.<ProductResponse>builder()
                .status(200)
                .message("Sửa thông tin sản phẩm thành công")
                .data(adminProductService.updateProduct(productId, productRequestDTO))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Xóa sản phẩm
    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Void> deleteProduct(@PathVariable Long productId) {
        adminProductService.deleteProduct(productId);
        return ApiResponse.<Void>builder()
                .status(200)
                .message("Xóa sản phẩm thành công")
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
