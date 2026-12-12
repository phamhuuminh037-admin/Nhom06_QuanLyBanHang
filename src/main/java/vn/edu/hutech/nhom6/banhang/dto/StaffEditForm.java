package vn.edu.hutech.nhom6.banhang.dto;

import jakarta.validation.constraints.*;
import vn.edu.hutech.nhom6.banhang.entity.User;

/** Form sửa thông tin nhân viên (chỉ Quản lý). Không đổi tên đăng nhập; mật khẩu có chức năng riêng */
public class StaffEditForm {

    @NotBlank(message = "Vui lòng nhập họ tên")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String fullName;

    @Email(message = "Email không hợp lệ")
    @Size(max = 100, message = "Email tối đa 100 ký tự")
    private String email;

    @Pattern(regexp = "^$|^0\\d{9,10}$", message = "Số điện thoại gồm 10–11 chữ số, bắt đầu bằng 0")
    private String phone;

    /** true = Quản lý, false = Nhân viên */
    private boolean admin;

    public static StaffEditForm from(User u) {
        StaffEditForm f = new StaffEditForm();
        f.fullName = u.getFullName();
        f.email = u.getEmail();
        f.phone = u.getPhone();
        f.admin = u.isAdmin();
        return f;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }
}
