package vn.edu.hutech.nhom6.banhang.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.hutech.nhom6.banhang.entity.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Tìm theo tên hoặc mã hàng, lọc theo loại và trạng thái kinh doanh.
     * Phân trang + sắp xếp thực hiện ở tầng CSDL qua Pageable.
     */
    @Query(value = """
            SELECT p FROM Product p JOIN FETCH p.category c
            WHERE (:kw = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :kw, '%'))
                            OR LOWER(p.sku)  LIKE LOWER(CONCAT('%', :kw, '%')))
              AND (:categoryId IS NULL OR c.id = :categoryId)
              AND (:active IS NULL OR p.active = :active)
            """,
            countQuery = """
            SELECT COUNT(p) FROM Product p
            WHERE (:kw = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :kw, '%'))
                            OR LOWER(p.sku)  LIKE LOWER(CONCAT('%', :kw, '%')))
              AND (:categoryId IS NULL OR p.category.id = :categoryId)
              AND (:active IS NULL OR p.active = :active)
            """)
    Page<Product> search(@Param("kw") String keyword,
                         @Param("categoryId") Long categoryId,
                         @Param("active") Boolean active,
                         Pageable pageable);

    /** Sản phẩm đang kinh doanh có tồn kho chạm ngưỡng cảnh báo */
    @Query("SELECT p FROM Product p WHERE p.active = true AND p.stock <= p.minStock ORDER BY p.stock ASC, p.name ASC")
    List<Product> findLowStock();

    @Query("SELECT COUNT(p) FROM Product p WHERE p.active = true AND p.stock <= p.minStock")
    long countLowStock();

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);

    long countByCategoryId(Long categoryId);
}
