package vn.edu.hutech.nhom6.banhang.entity;

public enum PaymentMethod {
    CASH("Tiền mặt"),
    TRANSFER("Chuyển khoản"),
    CARD("Thẻ ngân hàng");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }
}
