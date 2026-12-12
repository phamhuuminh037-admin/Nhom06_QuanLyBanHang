package vn.edu.hutech.nhom6.banhang.entity;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Trạng thái đơn hàng và quy tắc chuyển trạng thái hợp lệ.
 *
 * <pre>
 * PENDING ──► CONFIRMED ──► SHIPPING ──► COMPLETED
 *    │            │  └────────────────────►▲ (bán tại quầy: hoàn thành ngay)
 *    └──► CANCELLED ◄┘
 * </pre>
 */
public enum OrderStatus {
    PENDING("Chờ xác nhận", "warning"),
    CONFIRMED("Đã xác nhận", "info"),
    SHIPPING("Đang giao", "primary"),
    COMPLETED("Hoàn thành", "success"),
    CANCELLED("Đã hủy", "secondary");

    private final String label;
    private final String badge;

    OrderStatus(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }

    public String getLabel() { return label; }

    /** Màu Bootstrap dùng cho nhãn trạng thái */
    public String getBadge() { return badge; }

    /** Các trạng thái được phép chuyển tới từ trạng thái hiện tại */
    public Set<OrderStatus> nextStatuses() {
        return switch (this) {
            case PENDING -> EnumSet.of(CONFIRMED, CANCELLED);
            case CONFIRMED -> EnumSet.of(SHIPPING, COMPLETED, CANCELLED);
            case SHIPPING -> EnumSet.of(COMPLETED);
            case COMPLETED, CANCELLED -> EnumSet.noneOf(OrderStatus.class);
        };
    }

    public boolean canTransitionTo(OrderStatus target) {
        return target != null && nextStatuses().contains(target);
    }

    /** Đơn ở trạng thái này đã trừ tồn kho hay chưa */
    public boolean isStockDeducted() {
        return this == CONFIRMED || this == SHIPPING || this == COMPLETED;
    }

    /** Được phép lập hóa đơn ở trạng thái này hay không */
    public boolean isInvoiceable() {
        return isStockDeducted();
    }

    public List<OrderStatus> nextStatusList() {
        return List.copyOf(nextStatuses());
    }
}
