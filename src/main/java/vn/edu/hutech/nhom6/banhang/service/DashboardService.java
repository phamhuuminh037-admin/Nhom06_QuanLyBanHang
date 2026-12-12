package vn.edu.hutech.nhom6.banhang.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import vn.edu.hutech.nhom6.banhang.entity.Order;
import vn.edu.hutech.nhom6.banhang.entity.OrderStatus;
import vn.edu.hutech.nhom6.banhang.entity.PaymentStatus;
import vn.edu.hutech.nhom6.banhang.repository.InvoiceRepository;
import vn.edu.hutech.nhom6.banhang.repository.OrderRepository;
import vn.edu.hutech.nhom6.banhang.repository.ProductRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Số liệu tổng quan cho trang chủ: doanh thu, số đơn theo trạng thái, hàng sắp hết */
@Service
public class DashboardService {

    private final OrderRepository orderRepository;
    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;

    public DashboardService(OrderRepository orderRepository, InvoiceRepository invoiceRepository,
                            ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.invoiceRepository = invoiceRepository;
        this.productRepository = productRepository;
    }

    public Map<OrderStatus, Long> orderCountByStatus() {
        Map<OrderStatus, Long> result = new EnumMap<>(OrderStatus.class);
        for (OrderStatus s : OrderStatus.values()) {
            result.put(s, orderRepository.countByStatus(s));
        }
        return result;
    }

    public BigDecimal revenueToday() {
        LocalDateTime from = LocalDate.now().atStartOfDay();
        return invoiceRepository.sumRevenue(PaymentStatus.PAID, from, from.plusDays(1));
    }

    public BigDecimal revenueThisMonth() {
        LocalDateTime from = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        return invoiceRepository.sumRevenue(PaymentStatus.PAID, from, from.plusMonths(1));
    }

    /** 6 đơn mới nhất */
    public List<Order> recentOrders() {
        return orderRepository.search(null, "", PageRequest.of(0, 6, Sort.by(Sort.Direction.DESC, "createdAt", "id")))
                .getContent();
    }

    public long lowStockCount() {
        return productRepository.countLowStock();
    }
}
