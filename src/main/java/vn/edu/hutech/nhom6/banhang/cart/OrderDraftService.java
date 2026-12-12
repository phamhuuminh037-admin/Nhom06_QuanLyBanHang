package vn.edu.hutech.nhom6.banhang.cart;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import vn.edu.hutech.nhom6.banhang.entity.Customer;
import vn.edu.hutech.nhom6.banhang.entity.Product;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.service.CustomerService;
import vn.edu.hutech.nhom6.banhang.service.ProductService;

/** Thao tác với giỏ tạm lưu trong session */
@Service
public class OrderDraftService {

    static final String SESSION_KEY = "ORDER_DRAFT";

    private final ProductService productService;
    private final CustomerService customerService;

    public OrderDraftService(ProductService productService, CustomerService customerService) {
        this.productService = productService;
        this.customerService = customerService;
    }

    public OrderDraft get(HttpSession session) {
        OrderDraft draft = (OrderDraft) session.getAttribute(SESSION_KEY);
        if (draft == null) {
            draft = new OrderDraft();
            session.setAttribute(SESSION_KEY, draft);
        }
        return draft;
    }

    public void selectCustomer(HttpSession session, Long customerId) {
        Customer c = customerService.getById(customerId);
        if (!c.isActive()) {
            throw new BusinessException("Khách hàng này đã bị ẩn, không thể lập đơn");
        }
        OrderDraft draft = get(session);
        draft.setCustomerId(c.getId());
        draft.setCustomerName(c.getFullName());
        draft.setCustomerPhone(c.getPhone());
        draft.setCustomerAddress(c.getAddress());
    }

    /** Thêm sản phẩm; kiểm tra sớm tồn kho để nhân viên biết ngay (kiểm tra lại khi chốt đơn) */
    public void addProduct(HttpSession session, Long productId, int quantity) {
        if (quantity <= 0) {
            throw new BusinessException("Số lượng phải lớn hơn 0");
        }
        Product p = productService.getById(productId);
        if (!p.isActive()) {
            throw new BusinessException("Sản phẩm '" + p.getName() + "' đã ngừng kinh doanh");
        }
        OrderDraft draft = get(session);
        OrderDraft.DraftLine line = draft.linesMap().get(productId);
        int newQuantity = (line == null ? 0 : line.getQuantity()) + quantity;
        checkStock(p, newQuantity);

        if (line == null) {
            draft.linesMap().put(productId, new OrderDraft.DraftLine(
                    p.getId(), p.getSku(), p.getName(), p.getUnit(), p.getPrice(), newQuantity, p.getStock()));
        } else {
            line.setQuantity(newQuantity);
            line.setUnitPrice(p.getPrice());
            line.setStock(p.getStock());
        }
    }

    public void updateQuantity(HttpSession session, Long productId, int quantity) {
        OrderDraft draft = get(session);
        OrderDraft.DraftLine line = draft.linesMap().get(productId);
        if (line == null) {
            return;
        }
        if (quantity <= 0) {
            draft.linesMap().remove(productId);
            return;
        }
        Product p = productService.getById(productId);
        checkStock(p, quantity);
        line.setQuantity(quantity);
        line.setUnitPrice(p.getPrice());
        line.setStock(p.getStock());
    }

    public void removeProduct(HttpSession session, Long productId) {
        get(session).linesMap().remove(productId);
    }

    public void clear(HttpSession session) {
        get(session).clear();
    }

    private static void checkStock(Product p, int quantity) {
        if (quantity > p.getStock()) {
            throw new BusinessException("Không đủ hàng: '" + p.getName() + "' chỉ còn "
                    + p.getStock() + " " + p.getUnit());
        }
    }
}
