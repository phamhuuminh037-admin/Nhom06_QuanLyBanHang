package vn.edu.hutech.nhom6.banhang.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import vn.edu.hutech.nhom6.banhang.repository.UserRepository;

/**
 * Nếu tài khoản đang bị đánh dấu "phải đổi mật khẩu" (tài khoản mới tạo hoặc vừa được
 * quản lý đặt lại mật khẩu) thì mọi trang đều chuyển hướng về /account/password.
 */
@Component
public class PasswordChangeInterceptor implements HandlerInterceptor {

    /** Đánh dấu trong session: đã kiểm tra, không cần đổi mật khẩu */
    public static final String SESSION_OK = "PASSWORD_OK";

    private final UserRepository userRepository;

    public PasswordChangeInterceptor(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return true;
        }
        HttpSession session = request.getSession();
        if (Boolean.TRUE.equals(session.getAttribute(SESSION_OK))) {
            return true;
        }
        boolean mustChange = userRepository.findByUsername(auth.getName())
                .map(u -> u.isMustChangePassword())
                .orElse(false);
        if (mustChange) {
            response.sendRedirect(request.getContextPath() + "/account/password");
            return false;
        }
        session.setAttribute(SESSION_OK, Boolean.TRUE);
        return true;
    }
}
