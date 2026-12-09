package ra.project_ojt_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ra.project_ojt_backend.exception.ConflictException;
import ra.project_ojt_backend.exception.ResourceNotFoundException;
import ra.project_ojt_backend.model.dto.request.CategoryCreateRequest;
import ra.project_ojt_backend.model.dto.request.CategoryUpdateRequest;
import ra.project_ojt_backend.model.dto.response.CategoryResponse;
import ra.project_ojt_backend.model.dto.response.PageResponse;
import ra.project_ojt_backend.model.entity.Category;
import ra.project_ojt_backend.repository.CategoryRepository;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;

    // lấy danh sách categories có phân trang và sắp xếp
    public PageResponse<CategoryResponse> findPageCategories(Pageable pageable) {
        Page<CategoryResponse> page = categoryRepository.findAll(pageable).map(this::toCategoryResponse);
        return PageResponse.<CategoryResponse>builder()
                .content(page.getContent())
                .pageNumber(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    // Lấy về thông tin danh mục theo id
    public CategoryResponse findCategoryById(Long id) {
        return categoryRepository.findById(id).map(this::toCategoryResponse).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy danh mục với id: " + id));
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
    public CategoryResponse updateCategory(Long id, CategoryUpdateRequest categoryUpdateRequest) {
        Category category = categoryRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy danh mục với id: " + id));
        if(categoryRepository.existsByCategoryName(categoryUpdateRequest.getCategoryName())) {
            throw new ConflictException("Tên danh mục đã tồn tại");
        }

        category.setCategoryName(categoryUpdateRequest.getCategoryName());
        category.setDescription(categoryUpdateRequest.getDescription());
        category.setStatus(categoryUpdateRequest.isStatus());
        Category savedCategory = categoryRepository.save(category);
        return toCategoryResponse(savedCategory);
    }

    // Xóa danh mục
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy danh mục với id: " + id));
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
