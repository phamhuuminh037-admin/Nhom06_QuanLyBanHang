package vn.edu.hutech.nhom6.banhang.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Định dạng hiển thị dùng trong Thymeleaf: ${@fmt.money(x)}, ${@fmt.dateTime(t)}
 */
@Component("fmt")
public class Fmt {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** 1250000 -> "1.250.000 ₫" */
    public String money(BigDecimal value) {
        if (value == null) {
            return "0 ₫";
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.of("vi", "VN"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        return df.format(value) + " ₫";
    }

    /** Biểu tượng minh họa theo loại sản phẩm, dùng khi sản phẩm chưa có ảnh */
    public String categoryIcon(String categoryName) {
        String n = categoryName == null ? "" : categoryName.toLowerCase(Locale.ROOT);
        if (n.contains("điện thoại")) return "bi-phone";
        if (n.contains("laptop") || n.contains("máy tính")) return "bi-laptop";
        if (n.contains("màn hình")) return "bi-display";
        if (n.contains("mạng")) return "bi-router";
        if (n.contains("phụ kiện")) return "bi-headphones";
        return "bi-box-seam";
    }

    /** Số không kèm ký hiệu tiền, dùng cho ô nhập liệu */
    public String plain(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }

    public String dateTime(LocalDateTime value) {
        return value == null ? "" : value.format(DATE_TIME);
    }

    public String date(LocalDateTime value) {
        return value == null ? "" : value.format(DATE);
    }
}
