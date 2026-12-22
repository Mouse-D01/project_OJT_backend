package ra.project_ojt_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ra.project_ojt_backend.exception.ResourceNotFoundException;
import ra.project_ojt_backend.model.dto.response.PageResponse;
import ra.project_ojt_backend.model.dto.response.ProductResponse;
import ra.project_ojt_backend.model.entity.Product;
import ra.project_ojt_backend.repository.ProductRepository;

@Service
@RequiredArgsConstructor
public class PublicProductService {
    private final ProductRepository productRepository;

    // Danh sách sản phẩm được bán(có phân trang và sắp xếp)
    public PageResponse<ProductResponse> findPageProducts(int page, int size, String sort, String direction) {
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sortBy =  Sort.by(sortDirection, sort);
        Pageable pageable = PageRequest.of(page, size, sortBy);

        Page<ProductResponse> productPage = productRepository.findAllByStatus(true, pageable).map(this::mapToProductResponse);
        return PageResponse.<ProductResponse>builder()
                .content(productPage.getContent())
                .pageNumber(productPage.getNumber())
                .size(productPage.getSize())
                .totalElements(productPage.getTotalElements())
                .totalPages(productPage.getTotalPages())
                .first(productPage.isFirst())
                .last(productPage.isLast())
                .build();
    }

    // Chi tiết thông tin sản phẩm theo id
    public ProductResponse findProductById(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + productId));
        return mapToProductResponse(product);
    }

    // map product sang productResponse
    private ProductResponse mapToProductResponse(Product product) {
        return ProductResponse.builder()
                .productId(product.getProductId())
                .sku(product.getSku())
                .productName(product.getProductName())
                .description(product.getDescription())
                .unitPrice(product.getUnitPrice())
                .stockQuantity(product.getStockQuantity())
                .image(product.getImage())
                .category(product.getCategory().getCategoryName())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .status(product.getStatus())
                .build();
    }
}
