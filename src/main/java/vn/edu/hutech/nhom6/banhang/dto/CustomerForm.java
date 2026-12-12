package vn.edu.hutech.nhom6.banhang.dto;

import jakarta.validation.constraints.*;
import vn.edu.hutech.nhom6.banhang.entity.Customer;

public class CustomerForm {

    private Long id;

    @NotBlank(message = "Vui lòng nhập họ tên khách hàng")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String fullName;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "^0\\d{9,10}$", message = "Số điện thoại gồm 10–11 chữ số, bắt đầu bằng 0")
    private String phone;

    @Email(message = "Email không hợp lệ")
    @Size(max = 100)
    private String email;

    @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
    private String address;

    @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
    private String note;

    public static CustomerForm from(Customer c) {
        CustomerForm f = new CustomerForm();
        f.id = c.getId();
        f.fullName = c.getFullName();
        f.phone = c.getPhone();
        f.email = c.getEmail();
        f.address = c.getAddress();
        f.note = c.getNote();
        return f;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
