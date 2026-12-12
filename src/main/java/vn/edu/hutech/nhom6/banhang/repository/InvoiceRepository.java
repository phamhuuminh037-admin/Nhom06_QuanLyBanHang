package vn.edu.hutech.nhom6.banhang.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.hutech.nhom6.banhang.entity.Invoice;
import vn.edu.hutech.nhom6.banhang.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByOrderId(Long orderId);

    boolean existsByOrderId(Long orderId);

    @Query(value = """
            SELECT i FROM Invoice i JOIN FETCH i.order o JOIN FETCH o.customer c
            WHERE (:status IS NULL OR i.paymentStatus = :status)
              AND (:kw = '' OR LOWER(i.invoiceNo) LIKE LOWER(CONCAT('%', :kw, '%'))
                            OR LOWER(o.code) LIKE LOWER(CONCAT('%', :kw, '%'))
                            OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :kw, '%')))
            """,
            countQuery = """
            SELECT COUNT(i) FROM Invoice i JOIN i.order o JOIN o.customer c
            WHERE (:status IS NULL OR i.paymentStatus = :status)
              AND (:kw = '' OR LOWER(i.invoiceNo) LIKE LOWER(CONCAT('%', :kw, '%'))
                            OR LOWER(o.code) LIKE LOWER(CONCAT('%', :kw, '%'))
                            OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :kw, '%')))
            """)
    Page<Invoice> search(@Param("status") PaymentStatus status,
                         @Param("kw") String keyword,
                         Pageable pageable);

    /** Doanh thu = tổng hóa đơn ĐÃ THANH TOÁN trong khoảng thời gian */
    @Query("""
            SELECT COALESCE(SUM(i.total), 0) FROM Invoice i
            WHERE i.paymentStatus = :paid AND i.paidAt >= :from AND i.paidAt < :to
            """)
    BigDecimal sumRevenue(@Param("paid") PaymentStatus paid,
                          @Param("from") LocalDateTime from,
                          @Param("to") LocalDateTime to);
}
