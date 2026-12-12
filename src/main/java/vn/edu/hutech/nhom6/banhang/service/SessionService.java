package vn.edu.hutech.nhom6.banhang.service;

import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/**
 * Quản lý phiên đăng nhập. Dùng khi khóa tài khoản hoặc đặt lại mật khẩu:
 * mọi phiên đang mở của tài khoản đó bị kết thúc ngay ở yêu cầu kế tiếp.
 */
@Service
public class SessionService {

    private final SessionRegistry sessionRegistry;

    public SessionService(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    /** @return số phiên đã kết thúc */
    public int expireSessionsOf(String username) {
        int count = 0;
        for (Object principal : sessionRegistry.getAllPrincipals()) {
            if (principal instanceof UserDetails u && u.getUsername().equals(username)) {
                for (SessionInformation session : sessionRegistry.getAllSessions(principal, false)) {
                    session.expireNow();
                    count++;
                }
            }
        }
        return count;
    }
}
