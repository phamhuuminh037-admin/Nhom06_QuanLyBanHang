package vn.edu.hutech.nhom6.banhang.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.hutech.nhom6.banhang.dto.ProductForm;
import vn.edu.hutech.nhom6.banhang.entity.Category;
import vn.edu.hutech.nhom6.banhang.entity.Product;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.exception.NotFoundException;
import vn.edu.hutech.nhom6.banhang.repository.ProductRepository;

import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    public static final int PAGE_SIZE = 10;

    /** Các kiểu sắp xếp cho phép - không nhận tên cột tùy ý từ URL */
    public static final Map<String, Sort> SORTS = Map.of(
            "newest", Sort.by(Sort.Direction.DESC, "id"),
            "name", Sort.by("name"),
            "price_asc", Sort.by("price"),
            "price_desc", Sort.by(Sort.Direction.DESC, "price"),
            "stock_asc", Sort.by("stock"));

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final FileStorageService fileStorageService;

    public ProductService(ProductRepository productRepository, CategoryService categoryService,
                          FileStorageService fileStorageService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.fileStorageService = fileStorageService;
    }

    public Page<Product> search(String keyword, Long categoryId, Boolean active, String sort, int page, int size) {
        Sort s = SORTS.getOrDefault(sort, SORTS.get("newest"));
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        return productRepository.search(normalize(keyword), categoryId, active, PageRequest.of(safePage, safeSize, s));
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy sản phẩm #" + id));
    }

    public List<Product> findLowStock() {
        return productRepository.findLowStock();
    }

    @Transactional
    public Product save(ProductForm form, MultipartFile imageFile) {
        String sku = form.getSku().trim().toUpperCase();
        boolean duplicated = form.getId() == null
                ? productRepository.existsBySkuIgnoreCase(sku)
                : productRepository.existsBySkuIgnoreCaseAndIdNot(sku, form.getId());
        if (duplicated) {
            throw new BusinessException("Mã hàng '" + sku + "' đã tồn tại");
        }
        Category category = categoryService.getById(form.getCategoryId());
        if (!category.isActive()) {
            throw new BusinessException("Loại sản phẩm '" + category.getName() + "' đã ngừng sử dụng");
        }

        boolean isNew = form.getId() == null;
        Product product = isNew ? new Product() : getById(form.getId());
        product.setSku(sku);
        product.setName(form.getName().trim());
        product.setCategory(category);
        product.setPrice(form.getPrice());
        product.setMinStock(form.getMinStock());
        product.setUnit(form.getUnit().trim());
        product.setDescription(UserService.blankToNull(form.getDescription()));
        product.setActive(form.isActive());
        if (isNew) {
            // Tồn kho chỉ nhập khi tạo mới; về sau thay đổi qua "Nhập kho" hoặc đơn hàng
            product.setStock(form.getStock());
        }

        String newImage = fileStorageService.storeImage(imageFile);
        if (newImage != null) {
            fileStorageService.delete(product.getImage());
            product.setImage(newImage);
        }
        return productRepository.save(product);
    }

    /** Nhập thêm hàng vào kho */
    @Transactional
    public Product stockIn(Long id, int quantity) {
        if (quantity <= 0 || quantity > 100_000) {
            throw new BusinessException("Số lượng nhập phải từ 1 đến 100.000");
        }
        Product product = getById(id);
        product.setStock(product.getStock() + quantity);
        return product;
    }

    /** Ngừng / mở lại kinh doanh (xóa mềm) */
    @Transactional
    public Product toggleActive(Long id) {
        Product product = getById(id);
        product.setActive(!product.isActive());
        return product;
    }

    static String normalize(String keyword) {
        return keyword == null ? "" : keyword.trim();
    }
}
