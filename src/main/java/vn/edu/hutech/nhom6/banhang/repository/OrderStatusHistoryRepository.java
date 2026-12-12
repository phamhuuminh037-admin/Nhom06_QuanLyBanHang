package vn.edu.hutech.nhom6.banhang.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.hutech.nhom6.banhang.entity.OrderStatusHistory;

import java.util.List;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {

    List<OrderStatusHistory> findByOrderIdOrderByChangedAtAscIdAsc(Long orderId);
}
