package vn.edu.hutech.nhom6.banhang.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import vn.edu.hutech.nhom6.banhang.entity.PaymentMethod;

import java.math.BigDecimal;

public class InvoiceForm {

    @NotNull(message = "Vui lòng chọn phương thức thanh toán")
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    @NotNull(message = "Vui lòng nhập số tiền giảm giá (0 nếu không giảm)")
    @DecimalMin(value = "0", message = "Giảm giá không được âm")
    @Digits(integer = 13, fraction = 0, message = "Giảm giá là số nguyên (đồng)")
    private BigDecimal discount = BigDecimal.ZERO;

    @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
    private String note;

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal discount) { this.discount = discount; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
