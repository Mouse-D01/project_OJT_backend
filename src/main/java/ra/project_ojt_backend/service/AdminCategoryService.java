package ra.project_ojt_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ra.project_ojt_backend.exception.ConflictException;
import ra.project_ojt_backend.exception.ResourceNotFoundException;
import ra.project_ojt_backend.model.dto.request.CategoryCreateRequest;
import ra.project_ojt_backend.model.dto.request.CategoryUpdateRequest;
import ra.project_ojt_backend.model.dto.response.CategoryResponse;
import ra.project_ojt_backend.model.dto.response.PageResponse;
import ra.project_ojt_backend.model.entity.Category;
import ra.project_ojt_backend.repository.CategoryRepository;
import ra.project_ojt_backend.repository.ProductRepository;

@Service
@RequiredArgsConstructor
public class AdminCategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    // lấy danh sách categories có phân trang và sắp xếp
    public PageResponse<CategoryResponse> findPageCategories(int page, int size, String sort, String direction) {
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sortBy =  Sort.by(sortDirection, sort);
        Pageable pageable = PageRequest.of(page, size, sortBy);

        Page<CategoryResponse> pageCategories = categoryRepository.findAll(pageable).map(this::toCategoryResponse);
        return PageResponse.<CategoryResponse>builder()
                .content(pageCategories.getContent())
                .pageNumber(pageCategories.getNumber())
                .size(pageCategories.getSize())
                .totalElements(pageCategories.getTotalElements())
                .totalPages(pageCategories.getTotalPages())
                .first(pageCategories.isFirst())
                .last(pageCategories.isLast())
                .build();
    }

    // Lấy về thông tin danh mục theo id
    public CategoryResponse findCategoryById(Long categoryId) {
        return categoryRepository.findById(categoryId).map(this::toCategoryResponse).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy danh mục với id " + categoryId));
    }

    // Thêm mới danh mục
    public CategoryResponse createCategory(CategoryCreateRequest categoryCreate) {
        if(categoryRepository.existsByCategoryName(categoryCreate.getCategoryName())) {
            throw new ConflictException("Danh mục đã tồn tại");
        }
        Category category = Category.builder()
                .categoryName(categoryCreate.getCategoryName())
                .description(categoryCreate.getDescription())
                .status(true)
                .build();
        Category savedCategory = categoryRepository.save(category);
        return toCategoryResponse(savedCategory);
    }

    // Chỉnh sửa thông tin danh mục
    public CategoryResponse updateCategory(Long categoryId, CategoryUpdateRequest categoryUpdateRequest) {
        Category category = categoryRepository.findById(categoryId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy danh mục với id " + categoryId));
        if(categoryRepository.existsByCategoryNameAndCategoryIdNot(categoryUpdateRequest.getCategoryName(), categoryId)) {
            throw new ConflictException("Tên danh mục đã tồn tại");
        }
        category.setCategoryName(categoryUpdateRequest.getCategoryName());
        category.setDescription(categoryUpdateRequest.getDescription());
        category.setStatus(categoryUpdateRequest.getStatus());
        Category savedCategory = categoryRepository.save(category);
        return toCategoryResponse(savedCategory);
    }

    // Xóa danh mục
    public void deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy danh mục với id " + categoryId));
        if(productRepository.existsByCategory_CategoryId(categoryId)) {
            throw new ConflictException("Không thể xóa vì vẫn còn sản phẩm trong danh mục này");
        }
        categoryRepository.delete(category);
    }

    // map category sang categoryResponse
    private CategoryResponse toCategoryResponse(Category category) {
        return CategoryResponse.builder()
                .categoryId(category.getCategoryId())
                .categoryName(category.getCategoryName())
                .description(category.getDescription())
                .status(category.isStatus())
                .build();
    }
}
