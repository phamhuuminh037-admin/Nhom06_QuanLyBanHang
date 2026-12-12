package vn.edu.hutech.nhom6.banhang.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import vn.edu.hutech.nhom6.banhang.entity.OrderChannel;

/** Thông tin chung khi chốt đơn (khách hàng và các dòng hàng nằm trong giỏ tạm) */
public class OrderForm {

    @NotNull(message = "Vui lòng chọn kênh bán")
    private OrderChannel channel = OrderChannel.STORE;

    @Size(max = 255, message = "Địa chỉ giao hàng tối đa 255 ký tự")
    private String shippingAddress;

    @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
    private String note;

    public OrderChannel getChannel() { return channel; }
    public void setChannel(OrderChannel channel) { this.channel = channel; }
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
