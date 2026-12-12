package vn.edu.hutech.nhom6.banhang.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.hutech.nhom6.banhang.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /** Tìm khách theo tên hoặc số điện thoại */
    @Query("""
            SELECT c FROM Customer c
            WHERE (:kw = '' OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :kw, '%'))
                            OR c.phone LIKE CONCAT('%', :kw, '%'))
              AND (:active IS NULL OR c.active = :active)
            """)
    Page<Customer> search(@Param("kw") String keyword,
                          @Param("active") Boolean active,
                          Pageable pageable);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);
}
