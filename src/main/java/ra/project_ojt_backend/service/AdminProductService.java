package ra.project_ojt_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.project_ojt_backend.exception.ConflictException;
import ra.project_ojt_backend.exception.ResourceNotFoundException;
import ra.project_ojt_backend.model.dto.request.ProductRequestDTO;
import ra.project_ojt_backend.model.dto.response.PageResponse;
import ra.project_ojt_backend.model.dto.response.ProductResponse;
import ra.project_ojt_backend.model.entity.Category;
import ra.project_ojt_backend.model.entity.Product;
import ra.project_ojt_backend.repository.CategoryRepository;
import ra.project_ojt_backend.repository.ProductRepository;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    // Lấy về danh sách tất cả sản phẩm (sắp xếp và phân trang)
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> findPageProducts(int page, int size, String sort, String direction) {
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sortBy =  Sort.by(sortDirection, sort);
        Pageable pageable = PageRequest.of(page, size, sortBy);

        Page<ProductResponse> pageProducts = productRepository.findAll(pageable).map(this::mapToProductResponse);
        return PageResponse.<ProductResponse>builder()
                .content(pageProducts.getContent())
                .pageNumber(pageProducts.getNumber())
                .size(pageProducts.getSize())
                .totalElements(pageProducts.getTotalElements())
                .totalPages(pageProducts.getTotalPages())
                .first(pageProducts.isFirst())
                .last(pageProducts.isLast())
                .build();
    }

    // Lấy về thông tin sản phẩm theo id
    @Transactional(readOnly = true)
    public ProductResponse findProductById(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + productId));
        return mapToProductResponse(product);
    }

    // Thêm mới sản phẩm
    @Transactional
    public ProductResponse createProduct(ProductRequestDTO productRequestDTO) {
        if(productRepository.existsByProductName(productRequestDTO.getProductName())) {
            throw new ConflictException("Tên sản phẩm đã tồn tại");
        }
        Category category = categoryRepository.findById(productRequestDTO.getCategoryId()).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy danh mục với id: " + productRequestDTO.getCategoryId()));
        Product product = Product.builder()
                .sku(UUID.randomUUID().toString())
                .productName(productRequestDTO.getProductName())
                .description(productRequestDTO.getDescription())
                .unitPrice(productRequestDTO.getUnitPrice())
                .stockQuantity(productRequestDTO.getStockQuantity())
                .image(productRequestDTO.getImage())
                .category(category)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .status(productRequestDTO.getStatus())
                .build();
        Product savedProduct = productRepository.save(product);
        return mapToProductResponse(savedProduct);
    }

    // Chỉnh sửa thông tin sản phẩm
    @Transactional
    public ProductResponse updateProduct(Long productId, ProductRequestDTO productRequestDTO) {
        Product product = productRepository.findById(productId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + productId));
        if(productRepository.existsProductByProductNameAndProductIdNot(productRequestDTO.getProductName(), productId)) {
            throw new ConflictException("Tên sản phẩm đã tồn tại");
        }
        Category category = categoryRepository.findById(productRequestDTO.getCategoryId()).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy danh mục với id: " + productRequestDTO.getCategoryId()));
        product.setProductName(productRequestDTO.getProductName());
        product.setDescription(productRequestDTO.getDescription());
        product.setUnitPrice(productRequestDTO.getUnitPrice());
        product.setStockQuantity(productRequestDTO.getStockQuantity());
        product.setImage(productRequestDTO.getImage());
        product.setCategory(category);
        product.setUpdatedAt(LocalDateTime.now());
        product.setStatus(productRequestDTO.getStatus());
        Product savedProduct = productRepository.save(product);
        return mapToProductResponse(savedProduct);
    }

    // Xóa sản phẩm
    @Transactional
    public void deleteProduct(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + productId));
        productRepository.delete(product);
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
