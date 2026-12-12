package vn.edu.hutech.nhom6.banhang.entity;

public enum PaymentStatus {
    UNPAID("Chưa thanh toán", "danger"),
    PAID("Đã thanh toán", "success");

    private final String label;
    private final String badge;

    PaymentStatus(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }

    public String getLabel() { return label; }
    public String getBadge() { return badge; }
}
