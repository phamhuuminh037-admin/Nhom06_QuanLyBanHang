package vn.edu.hutech.nhom6.banhang.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hutech.nhom6.banhang.cart.OrderDraft;
import vn.edu.hutech.nhom6.banhang.dto.OrderForm;
import vn.edu.hutech.nhom6.banhang.entity.*;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.exception.NotFoundException;
import vn.edu.hutech.nhom6.banhang.repository.InvoiceRepository;
import vn.edu.hutech.nhom6.banhang.repository.OrderRepository;
import vn.edu.hutech.nhom6.banhang.repository.OrderStatusHistoryRepository;
import vn.edu.hutech.nhom6.banhang.repository.ProductRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Nghiệp vụ đơn hàng:
 *  1. Lập đơn từ giỏ tạm: đơn giá lấy từ CSDL, kiểm tra tồn kho, trạng thái PENDING (chưa trừ kho)
 *  2. Xác nhận đơn: TRỪ KHO trong 1 giao dịch; thiếu 1 mặt hàng thì rollback toàn bộ
 *  3. Hủy đơn: HOÀN KHO nếu đơn đã trừ kho; không hủy được nếu hóa đơn đã thanh toán
 *  4. Hoàn thành: yêu cầu hóa đơn đã thanh toán
 *  Mọi lần đổi trạng thái đều ghi vào order_status_history.
 */
@Service
public class OrderService {

    public static final int PAGE_SIZE = 15;

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final InvoiceRepository invoiceRepository;
    private final CustomerService customerService;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
                        OrderStatusHistoryRepository historyRepository, InvoiceRepository invoiceRepository,
                        CustomerService customerService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.historyRepository = historyRepository;
        this.invoiceRepository = invoiceRepository;
        this.customerService = customerService;
    }

    public Page<Order> search(OrderStatus status, String keyword, int page) {
        return orderRepository.search(status, ProductService.normalize(keyword),
                PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy đơn hàng #" + id));
    }

    public List<OrderStatusHistory> history(Long orderId) {
        return historyRepository.findByOrderIdOrderByChangedAtAscIdAsc(orderId);
    }

    public long countByStatus(OrderStatus status) {
        return orderRepository.countByStatus(status);
    }

    /** Lập đơn hàng mới từ giỏ tạm */
    @Transactional
    public Order create(OrderDraft draft, OrderForm form, User creator) {
        if (!draft.hasCustomer()) {
            throw new BusinessException("Vui lòng chọn khách hàng");
        }
        if (draft.isEmpty()) {
            throw new BusinessException("Đơn hàng chưa có sản phẩm nào");
        }
        String address = blankToNull(form.getShippingAddress());
        if (form.getChannel() != OrderChannel.STORE && address == null) {
            throw new BusinessException("Đơn giao hàng (điện thoại/online) phải có địa chỉ giao hàng");
        }
        Customer customer = customerService.getById(draft.getCustomerId());
        if (!customer.isActive()) {
            throw new BusinessException("Khách hàng này đã bị ẩn, không thể lập đơn");
        }

        Order order = new Order();
        order.setCustomer(customer);
        order.setCreatedBy(creator);
        order.setChannel(form.getChannel());
        order.setShippingAddress(address);
        order.setNote(blankToNull(form.getNote()));
        order.setStatus(OrderStatus.PENDING);

        for (OrderDraft.DraftLine line : draft.getLines()) {
            Product product = productRepository.findById(line.getProductId())
                    .orElseThrow(() -> new BusinessException("Sản phẩm '" + line.getName() + "' không còn tồn tại"));
            if (!product.isActive()) {
                throw new BusinessException("Sản phẩm '" + product.getName() + "' đã ngừng kinh doanh");
            }
            if (line.getQuantity() > product.getStock()) {
                throw new BusinessException("Không đủ hàng: '" + product.getName() + "' chỉ còn " + product.getStock());
            }
            // Đơn giá lấy từ CSDL, KHÔNG lấy từ giỏ tạm hay form
            order.addDetail(new OrderDetail(product, line.getQuantity()));
        }
        order.recalculateTotal();

        Order saved = orderRepository.save(order);
        saved.setCode(formatCode("DH", saved.getCreatedAt(), saved.getId()));
        historyRepository.save(new OrderStatusHistory(saved, null, OrderStatus.PENDING, creator, "Lập đơn"));
        return saved;
    }

    /** Chuyển trạng thái đơn theo quy tắc trong OrderStatus */
    @Transactional
    public Order changeStatus(Long orderId, OrderStatus target, User actor, String note) {
        Order order = getById(orderId);
        OrderStatus current = order.getStatus();
        if (!current.canTransitionTo(target)) {
            throw new BusinessException("Không thể chuyển đơn từ '" + current.getLabel() + "' sang '"
                    + (target == null ? "?" : target.getLabel()) + "'");
        }
        Optional<Invoice> invoice = invoiceRepository.findByOrderId(orderId);

        switch (target) {
            case CONFIRMED -> deductStock(order);
            case CANCELLED -> {
                if (invoice.isPresent() && invoice.get().isPaid()) {
                    throw new BusinessException("Đơn đã có hóa đơn ĐÃ THANH TOÁN, không thể hủy");
                }
                invoice.ifPresent(inv -> invoiceRepository.delete(inv));
                if (current.isStockDeducted()) {
                    restoreStock(order);
                }
            }
            case COMPLETED -> {
                if (invoice.isEmpty() || !invoice.get().isPaid()) {
                    throw new BusinessException("Cần lập hóa đơn và xác nhận thanh toán trước khi hoàn thành đơn");
                }
            }
            default -> { /* SHIPPING: không ảnh hưởng tồn kho */ }
        }

        order.setStatus(target);
        historyRepository.save(new OrderStatusHistory(order, current, target, actor, blankToNull(note)));
        return order;
    }

    /** Trừ kho cho mọi dòng hàng; thiếu một mặt hàng thì ném lỗi -> @Transactional rollback toàn bộ */
    private void deductStock(Order order) {
        for (OrderDetail d : order.getDetails()) {
            Product p = d.getProduct();
            if (!p.isActive()) {
                throw new BusinessException("Sản phẩm '" + p.getName() + "' đã ngừng kinh doanh");
            }
            if (p.getStock() < d.getQuantity()) {
                throw new BusinessException("Không đủ hàng để xác nhận: '" + p.getName() + "' cần "
                        + d.getQuantity() + ", tồn kho chỉ còn " + p.getStock());
            }
            p.setStock(p.getStock() - d.getQuantity());
        }
    }

    private void restoreStock(Order order) {
        for (OrderDetail d : order.getDetails()) {
            Product p = d.getProduct();
            p.setStock(p.getStock() + d.getQuantity());
        }
    }

    /** DH-2026-000123 */
    static String formatCode(String prefix, LocalDateTime time, Long id) {
        return String.format("%s-%d-%06d", prefix, time.getYear(), id);
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
