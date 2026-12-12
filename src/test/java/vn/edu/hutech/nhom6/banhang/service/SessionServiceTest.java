package vn.edu.hutech.nhom6.banhang.service;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;

/** Kết thúc phiên của đúng tài khoản được chỉ định */
class SessionServiceTest {

    private static UserDetails user(String name) {
        return User.withUsername(name).password("x").authorities("ROLE_STAFF").build();
    }

    @Test
    void ketThucMoiPhienCuaTaiKhoan_khongAnhHuongNguoiKhac() {
        SessionRegistry registry = new SessionRegistryImpl();
        registry.registerNewSession("may-quay", user("nhanvien01"));
        registry.registerNewSession("dien-thoai", user("nhanvien01"));
        registry.registerNewSession("quan-ly", user("admin"));

        int count = new SessionService(registry).expireSessionsOf("nhanvien01");

        assertEquals(2, count);
        assertTrue(registry.getSessionInformation("may-quay").isExpired());
        assertTrue(registry.getSessionInformation("dien-thoai").isExpired());
        assertFalse(registry.getSessionInformation("quan-ly").isExpired());
    }
}
