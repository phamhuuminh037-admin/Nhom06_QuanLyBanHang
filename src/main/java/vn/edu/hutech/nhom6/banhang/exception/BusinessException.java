package vn.edu.hutech.nhom6.banhang.exception;

/**
 * Vi phạm quy tắc nghiệp vụ (hết hàng, chuyển trạng thái sai, trùng dữ liệu...).
 * Thông điệp được hiển thị trực tiếp cho người dùng.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
