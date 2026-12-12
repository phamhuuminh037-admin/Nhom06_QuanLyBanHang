package vn.edu.hutech.nhom6.banhang.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hutech.nhom6.banhang.dto.CategoryForm;
import vn.edu.hutech.nhom6.banhang.entity.Category;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.exception.NotFoundException;
import vn.edu.hutech.nhom6.banhang.repository.CategoryRepository;
import vn.edu.hutech.nhom6.banhang.repository.ProductRepository;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAllByOrderByActiveDescNameAsc();
    }

    /** Loại đang dùng - hiển thị trong ô chọn khi thêm/sửa sản phẩm */
    public List<Category> findActive() {
        return categoryRepository.findByActiveTrueOrderByNameAsc();
    }

    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy loại sản phẩm #" + id));
    }

    public long countProducts(Long categoryId) {
        return productRepository.countByCategoryId(categoryId);
    }

    @Transactional
    public Category save(CategoryForm form) {
        String name = form.getName().trim();
        boolean duplicated = form.getId() == null
                ? categoryRepository.existsByNameIgnoreCase(name)
                : categoryRepository.existsByNameIgnoreCaseAndIdNot(name, form.getId());
        if (duplicated) {
            throw new BusinessException("Loại sản phẩm '" + name + "' đã tồn tại");
        }
        Category category = form.getId() == null ? new Category() : getById(form.getId());
        category.setName(name);
        category.setDescription(UserService.blankToNull(form.getDescription()));
        return categoryRepository.save(category);
    }

    /**
     * Xóa loại: nếu chưa có sản phẩm nào thì xóa hẳn,
     * nếu đã có sản phẩm thì chỉ ngừng sử dụng (xóa mềm).
     * @return true nếu đã xóa hẳn, false nếu chỉ ngừng sử dụng
     */
    @Transactional
    public boolean delete(Long id) {
        Category category = getById(id);
        if (productRepository.countByCategoryId(id) == 0) {
            categoryRepository.delete(category);
            return true;
        }
        category.setActive(false);
        return false;
    }

    @Transactional
    public void activate(Long id) {
        getById(id).setActive(true);
    }
}
