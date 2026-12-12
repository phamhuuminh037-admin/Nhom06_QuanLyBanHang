package vn.edu.hutech.nhom6.banhang.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.hutech.nhom6.banhang.entity.Order;
import vn.edu.hutech.nhom6.banhang.entity.OrderStatus;

import java.math.BigDecimal;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    /** Tìm đơn theo mã đơn, tên hoặc SĐT khách; lọc theo trạng thái */
    @Query(value = """
            SELECT o FROM Order o JOIN FETCH o.customer c JOIN FETCH o.createdBy
            WHERE (:status IS NULL OR o.status = :status)
              AND (:kw = '' OR LOWER(o.code) LIKE LOWER(CONCAT('%', :kw, '%'))
                            OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :kw, '%'))
                            OR c.phone LIKE CONCAT('%', :kw, '%'))
            """,
            countQuery = """
            SELECT COUNT(o) FROM Order o JOIN o.customer c
            WHERE (:status IS NULL OR o.status = :status)
              AND (:kw = '' OR LOWER(o.code) LIKE LOWER(CONCAT('%', :kw, '%'))
                            OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :kw, '%'))
                            OR c.phone LIKE CONCAT('%', :kw, '%'))
            """)
    Page<Order> search(@Param("status") OrderStatus status,
                       @Param("kw") String keyword,
                       Pageable pageable);

    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    long countByStatus(OrderStatus status);

    long countByCustomerIdAndStatusNot(Long customerId, OrderStatus status);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.customer.id = :customerId AND o.status <> :excluded")
    BigDecimal sumTotalByCustomer(@Param("customerId") Long customerId,
                                  @Param("excluded") OrderStatus excluded);
}
