package vn.edu.hutech.nhom6.banhang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.support.RequestContextUtils;
import vn.edu.hutech.nhom6.banhang.cart.OrderDraft;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;

import java.net.URI;

/**
 * - Đưa dữ liệu dùng chung vào mọi trang (đường dẫn hiện tại để tô sáng menu, số dòng trong giỏ tạm)
 * - Lỗi nghiệp vụ không được xử lý riêng: quay lại trang trước và hiện thông báo
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    private static final Logger log = LoggerFactory.getLogger(GlobalControllerAdvice.class);

    @Value("${app.shop.name}")
    private String shopName;

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }

    /**
     * Đường dẫn trang hiện tại giữ nguyên các tham số lọc, bỏ tham số page,
     * dùng cho thanh phân trang: th:href="@{${pageBase + i}}"
     */
    @ModelAttribute("pageBase")
    public String pageBase(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        StringBuilder query = new StringBuilder();
        String raw = request.getQueryString();
        if (raw != null) {
            for (String part : raw.split("&")) {
                if (!part.isEmpty() && !part.startsWith("page=")) {
                    query.append(part).append('&');
                }
            }
        }
        return path + "?" + query + "page=";
    }

    @ModelAttribute("shopName")
    public String shopName() {
        return shopName;
    }

    @ModelAttribute("draftCount")
    public int draftCount(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return 0;
        }
        Object draft = session.getAttribute("ORDER_DRAFT");
        return draft instanceof OrderDraft d ? d.getLines().size() : 0;
    }

    @ExceptionHandler(BusinessException.class)
    public String handleBusiness(BusinessException ex, HttpServletRequest request) {
        return redirectBack(request, ex.getMessage());
    }

    /** Hai người cùng sửa một bản ghi (khóa lạc quan @Version) */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public String handleOptimisticLock(ObjectOptimisticLockingFailureException ex, HttpServletRequest request) {
        log.warn("Xung đột cập nhật đồng thời: {}", ex.getMessage());
        return redirectBack(request, "Dữ liệu vừa được người khác cập nhật. Vui lòng kiểm tra lại và thực hiện lại thao tác.");
    }

    private String redirectBack(HttpServletRequest request, String message) {
        RequestContextUtils.getOutputFlashMap(request).put("error", message);
        String target = "/dashboard";
        String referer = request.getHeader("Referer");
        if (referer != null) {
            try {
                URI uri = URI.create(referer);
                // Chỉ quay lại trang trong cùng ứng dụng (tránh chuyển hướng ra ngoài)
                if (uri.getPath() != null && uri.getPath().startsWith(request.getContextPath() + "/")) {
                    target = uri.getPath().substring(request.getContextPath().length())
                            + (uri.getRawQuery() != null ? "?" + uri.getRawQuery() : "");
                }
            } catch (IllegalArgumentException ignored) {
                // Referer không hợp lệ -> về trang chủ
            }
        }
        return "redirect:" + target;
    }
}
