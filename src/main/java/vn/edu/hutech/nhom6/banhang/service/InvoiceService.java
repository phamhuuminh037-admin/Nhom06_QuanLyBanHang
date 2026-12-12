package vn.edu.hutech.nhom6.banhang.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hutech.nhom6.banhang.dto.InvoiceForm;
import vn.edu.hutech.nhom6.banhang.entity.*;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.exception.NotFoundException;
import vn.edu.hutech.nhom6.banhang.repository.InvoiceRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Nghiệp vụ hóa đơn:
 *  - Chỉ lập cho đơn đã xác nhận (đã trừ kho), không lập cho đơn hủy
 *  - Mỗi đơn tối đa 1 hóa đơn
 *  - Tổng thanh toán = (tiền hàng - giảm giá) + VAT, làm tròn đến đồng
 */
@Service
public class InvoiceService {

    public static final int PAGE_SIZE = 15;

    private final InvoiceRepository invoiceRepository;
    private final OrderService orderService;
    private final BigDecimal vatRate;

    public InvoiceService(InvoiceRepository invoiceRepository, OrderService orderService,
                          @Value("${app.invoice.vat-rate:0}") BigDecimal vatRate) {
        this.invoiceRepository = invoiceRepository;
        this.orderService = orderService;
        this.vatRate = vatRate;
    }

    public BigDecimal getVatRate() {
        return vatRate;
    }

    public Page<Invoice> search(PaymentStatus status, String keyword, int page) {
        return invoiceRepository.search(status, ProductService.normalize(keyword),
                PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by(Sort.Direction.DESC, "issuedAt")));
    }

    public Invoice getById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy hóa đơn #" + id));
    }

    public Optional<Invoice> findByOrderId(Long orderId) {
        return invoiceRepository.findByOrderId(orderId);
    }

    @Transactional
    public Invoice createForOrder(Long orderId, InvoiceForm form, User issuer) {
        Order order = orderService.getById(orderId);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("Không lập hóa đơn cho đơn đã hủy");
        }
        if (!order.getStatus().isInvoiceable()) {
            throw new BusinessException("Cần xác nhận đơn (trừ kho) trước khi lập hóa đơn");
        }
        if (invoiceRepository.existsByOrderId(orderId)) {
            throw new BusinessException("Đơn " + order.getCode() + " đã có hóa đơn");
        }

        Amounts a = calculate(order.getTotalAmount(), form.getDiscount(), vatRate);

        Invoice invoice = new Invoice();
        invoice.setOrder(order);
        invoice.setIssuedBy(issuer);
        invoice.setPaymentMethod(form.getPaymentMethod());
        invoice.setSubtotal(a.subtotal());
        invoice.setDiscount(a.discount());
        invoice.setVatRate(vatRate);
        invoice.setVatAmount(a.vatAmount());
        invoice.setTotal(a.total());
        invoice.setPaymentStatus(PaymentStatus.UNPAID);
        invoice.setNote(form.getNote() == null || form.getNote().isBlank() ? null : form.getNote().trim());

        Invoice saved = invoiceRepository.save(invoice);
        saved.setInvoiceNo(OrderService.formatCode("HD", saved.getIssuedAt(), saved.getId()));
        return saved;
    }

    @Transactional
    public Invoice markPaid(Long invoiceId) {
        Invoice invoice = getById(invoiceId);
        if (invoice.isPaid()) {
            throw new BusinessException("Hóa đơn " + invoice.getInvoiceNo() + " đã được thanh toán trước đó");
        }
        if (invoice.getOrder().getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("Đơn hàng đã hủy");
        }
        invoice.setPaymentStatus(PaymentStatus.PAID);
        invoice.setPaidAt(LocalDateTime.now());
        return invoice;
    }

    /** Kết quả tính tiền hóa đơn */
    public record Amounts(BigDecimal subtotal, BigDecimal discount, BigDecimal vatAmount, BigDecimal total) {
    }

    /**
     * Tính tiền hóa đơn - hàm thuần, dễ viết unit test.
     * @throws BusinessException nếu giảm giá âm hoặc lớn hơn tiền hàng
     */
    public static Amounts calculate(BigDecimal subtotal, BigDecimal discount, BigDecimal vatRatePercent) {
        BigDecimal sub = subtotal.setScale(0, RoundingMode.HALF_UP);
        BigDecimal disc = (discount == null ? BigDecimal.ZERO : discount).setScale(0, RoundingMode.HALF_UP);
        if (disc.signum() < 0) {
            throw new BusinessException("Giảm giá không được âm");
        }
        if (disc.compareTo(sub) > 0) {
            throw new BusinessException("Giảm giá không được lớn hơn tiền hàng");
        }
        BigDecimal rate = vatRatePercent == null ? BigDecimal.ZERO : vatRatePercent;
        BigDecimal taxable = sub.subtract(disc);
        BigDecimal vat = taxable.multiply(rate).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        return new Amounts(sub, disc, vat, taxable.add(vat));
    }
}
