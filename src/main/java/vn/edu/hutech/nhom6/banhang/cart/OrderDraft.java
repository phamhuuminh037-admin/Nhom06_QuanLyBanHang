package vn.edu.hutech.nhom6.banhang.cart;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * "Giỏ tạm" khi nhân viên lập đơn, lưu trong HttpSession nên mỗi nhân viên có giỏ riêng.
 * Đơn giá ở đây CHỈ để hiển thị tạm tính; khi chốt đơn, giá được lấy lại từ CSDL.
 */
public class OrderDraft implements Serializable {

    private Long customerId;
    private String customerName;
    private String customerPhone;
    private String customerAddress;
    private final Map<Long, DraftLine> lines = new LinkedHashMap<>();

    public boolean hasCustomer() {
        return customerId != null;
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public List<DraftLine> getLines() {
        return new ArrayList<>(lines.values());
    }

    Map<Long, DraftLine> linesMap() {
        return lines;
    }

    /** Số lượng của một sản phẩm đang có trong đơn, 0 nếu chưa có */
    public int quantityOf(Long productId) {
        DraftLine line = lines.get(productId);
        return line == null ? 0 : line.getQuantity();
    }

    public int getTotalQuantity() {
        return lines.values().stream().mapToInt(DraftLine::getQuantity).sum();
    }

    public BigDecimal getEstimatedTotal() {
        return lines.values().stream().map(DraftLine::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void clear() {
        customerId = null;
        customerName = null;
        customerPhone = null;
        customerAddress = null;
        lines.clear();
    }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public String getCustomerAddress() { return customerAddress; }
    public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }

    /** Một dòng hàng trong giỏ tạm */
    public static class DraftLine implements Serializable {
        private final Long productId;
        private final String sku;
        private final String name;
        private final String unit;
        private BigDecimal unitPrice;
        private int quantity;
        private int stock;

        public DraftLine(Long productId, String sku, String name, String unit, BigDecimal unitPrice, int quantity, int stock) {
            this.productId = productId;
            this.sku = sku;
            this.name = name;
            this.unit = unit;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
            this.stock = stock;
        }

        public BigDecimal getLineTotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }

        public Long getProductId() { return productId; }
        public String getSku() { return sku; }
        public String getName() { return name; }
        public String getUnit() { return unit; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public int getStock() { return stock; }
        public void setStock(int stock) { this.stock = stock; }
    }
}
