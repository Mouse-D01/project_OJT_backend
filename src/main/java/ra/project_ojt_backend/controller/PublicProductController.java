package ra.project_ojt_backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ra.project_ojt_backend.model.dto.response.ApiResponse;
import ra.project_ojt_backend.model.dto.response.PageResponse;
import ra.project_ojt_backend.model.dto.response.ProductResponse;
import ra.project_ojt_backend.service.PublicProductService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class PublicProductController {
    private final PublicProductService publicProductService;

    // Danh sách sản phẩm được bán(có phân trang và sắp xếp)
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<PageResponse<ProductResponse>> findPageProducts(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sort", defaultValue = "unitPrice") String sort,
            @RequestParam(name = "direction", defaultValue = "asc") String direction
    ) {
        if(page < 0) page = 0;
        if(size < 1 || size > 100) size = 10;

        List<String> allowedSortFields = List.of("productId","sku", "productName", "description",
                "unitPrice", "stockQuantity", "category", "createdAt", "updatedAt", "status");

        if(!allowedSortFields.contains(sort)) sort = "unitPrice";

        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ?
                Sort.Direction.ASC : Sort.Direction.DESC;

        Sort sortBy = Sort.by(sortDirection, sort);
        Pageable pageable = PageRequest.of(page, size, sortBy);

        return ApiResponse.<PageResponse<ProductResponse>>builder()
                .status(200)
                .message("Lấy danh sách sản phẩm thành công")
                .data(publicProductService.findPageProducts(pageable))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Chi tiết thông tin sản phẩm theo id
    @GetMapping("/{productId}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<ProductResponse> findProductById(@PathVariable Long productId) {
        return ApiResponse.<ProductResponse>builder()
                .status(200)
                .message("Lấy thông tin sản phẩm thành công")
                .data(publicProductService.findProductById(productId))
                .timestamp(LocalDateTime.now())
                .build();
    }
}
