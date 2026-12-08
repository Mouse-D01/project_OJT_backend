package ra.project_ojt_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ra.project_ojt_backend.exception.ConflictException;
import ra.project_ojt_backend.exception.ResourceNotFoundException;
import ra.project_ojt_backend.model.dto.request.CategoryCreate;
import ra.project_ojt_backend.model.entity.Category;
import ra.project_ojt_backend.repository.CategoryRepository;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;

    // lấy danh sách categories có phân trang và sắp xếp
    public Page<Category> findPageCategories(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    // Lấy về thông tin danh mục theo id
    public Category findCategoryById(Long id) {
        return categoryRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy danh mục với id: " + id));
    }

    // Thêm mới danh mục
    public Category createCategory(CategoryCreate categoryCreate) {
        if(categoryRepository.existsByCategoryName(categoryCreate.getCategoryName())) {
            throw new ConflictException("Danh mục đã tồn tại");
        }
        Category category = Category.builder()
                .categoryName(categoryCreate.getCategoryName())
                .description(categoryCreate.getDescription())
                .status(categoryCreate.getStatus())
                .build();
        return categoryRepository.save(category);
    }

    // Chỉnh sửa thông tin danh mục
    public Category updateCategory(Long id, CategoryCreate categoryCreate) {
        Category category = categoryRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy danh mục với id: " + id));
        Category editCategory = Category.builder()
                .categoryId(category.getCategoryId())
                .description(category.getDescription())
                .status(category.getStatus())
                .build();
        return categoryRepository.save(editCategory);
    }

    // Xóa danh mục
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy danh mục với id: " + id));
        categoryRepository.delete(category);
    }
}
