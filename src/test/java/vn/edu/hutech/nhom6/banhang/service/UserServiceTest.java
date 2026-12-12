package vn.edu.hutech.nhom6.banhang.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.edu.hutech.nhom6.banhang.dto.StaffEditForm;
import vn.edu.hutech.nhom6.banhang.entity.Role;
import vn.edu.hutech.nhom6.banhang.entity.User;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.repository.RoleRepository;
import vn.edu.hutech.nhom6.banhang.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/** Sửa thông tin nhân viên; khóa, đặt lại mật khẩu, đổi vai trò phải kết thúc phiên đang đăng nhập */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @Mock RoleRepository roleRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock SessionService sessionService;
    @InjectMocks UserService userService;

    private User staff;

    @BeforeEach
    void setUp() {
        staff = new User();
        staff.setUsername("nhanvien01");
        lenient().when(userRepository.findById(2L)).thenReturn(Optional.of(staff));
    }

    @Test
    void khoaTaiKhoan_ketThucPhien() {
        userService.toggleEnabled(2L, "admin");
        assertFalse(staff.isEnabled());
        verify(sessionService).expireSessionsOf("nhanvien01");
    }

    @Test
    void moKhoa_khongDungDenPhien() {
        staff.setEnabled(false);
        userService.toggleEnabled(2L, "admin");
        assertTrue(staff.isEnabled());
        verify(sessionService, never()).expireSessionsOf(anyString());
    }

    @Test
    void datLaiMatKhau_ketThucPhien_vaBatDoiMatKhau() {
        when(passwordEncoder.encode("tam12345")).thenReturn("hash");
        userService.resetPassword(2L, "tam12345");
        assertEquals("hash", staff.getPassword());
        assertTrue(staff.isMustChangePassword());
        verify(sessionService).expireSessionsOf("nhanvien01");
    }

    private static StaffEditForm form(String email, boolean admin) {
        StaffEditForm f = new StaffEditForm();
        f.setFullName("  Trần Thế Kiệt ");
        f.setEmail(email);
        f.setPhone("");
        f.setAdmin(admin);
        return f;
    }

    @Test
    void suaThongTin_giuNguyenVaiTro_khongKetThucPhien() {
        userService.updateStaff(2L, form("kiet@example.com", false), "admin");
        assertEquals("Trần Thế Kiệt", staff.getFullName());
        assertEquals("kiet@example.com", staff.getEmail());
        assertNull(staff.getPhone());
        verify(sessionService, never()).expireSessionsOf(anyString());
    }

    @Test
    void suaThongTin_trungEmail_biTuChoi() {
        when(userRepository.existsByEmailIgnoreCaseAndIdNot("trung@example.com", 2L)).thenReturn(true);
        assertThrows(BusinessException.class, () -> userService.updateStaff(2L, form("trung@example.com", false), "admin"));
        assertNull(staff.getEmail());
    }

    @Test
    void doiVaiTro_ketThucPhien() {
        Role role = mock(Role.class);
        when(role.getName()).thenReturn(Role.ADMIN);
        when(roleRepository.findByName(Role.ADMIN)).thenReturn(Optional.of(role));
        userService.updateStaff(2L, form(null, true), "admin");
        assertTrue(staff.isAdmin());
        verify(sessionService).expireSessionsOf("nhanvien01");
    }

    @Test
    void khongTuDoiVaiTroCuaMinh() {
        assertThrows(BusinessException.class, () -> userService.updateStaff(2L, form(null, true), "nhanvien01"));
        assertFalse(staff.isAdmin());
    }

    @Test
    void khongTuKhoaChinhMinh() {
        assertThrows(BusinessException.class, () -> userService.toggleEnabled(2L, "nhanvien01"));
        verify(sessionService, never()).expireSessionsOf(anyString());
    }
}
