package vn.edu.hutech.nhom6.banhang.entity;

/** Kênh tiếp nhận đơn hàng */
public enum OrderChannel {
    STORE("Tại quầy"),
    PHONE("Điện thoại"),
    ONLINE("Online");

    private final String label;

    OrderChannel(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }
}
