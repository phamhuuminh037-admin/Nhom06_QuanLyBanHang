package vn.edu.hutech.nhom6.banhang.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hutech.nhom6.banhang.dto.ChangePasswordForm;
import vn.edu.hutech.nhom6.banhang.dto.StaffEditForm;
import vn.edu.hutech.nhom6.banhang.dto.StaffForm;
import vn.edu.hutech.nhom6.banhang.entity.Role;
import vn.edu.hutech.nhom6.banhang.entity.User;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.exception.NotFoundException;
import vn.edu.hutech.nhom6.banhang.repository.RoleRepository;
import vn.edu.hutech.nhom6.banhang.repository.UserRepository;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionService sessionService;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder,
                       SessionService sessionService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionService = sessionService;
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài khoản " + username));
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài khoản #" + id));
    }

    public List<User> findAll() {
        return userRepository.findAllByOrderByEnabledDescFullNameAsc();
    }

    /** Quản lý tạo tài khoản nhân viên với mật khẩu tạm; nhân viên phải đổi ở lần đăng nhập đầu */
    @Transactional
    public User createStaff(StaffForm form) {
        String username = form.getUsername().trim();
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new BusinessException("Tên đăng nhập '" + username + "' đã tồn tại");
        }
        String email = blankToNull(form.getEmail());
        if (email != null && userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("Email '" + email + "' đã được dùng cho tài khoản khác");
        }
        Role role = roleOf(form.isAdmin());

        User user = new User();
        user.setUsername(username);
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        user.setPhone(blankToNull(form.getPhone()));
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setMustChangePassword(true);
        user.getRoles().add(role);
        return userRepository.save(user);
    }

    /**
     * Quản lý sửa họ tên, email, số điện thoại, vai trò.
     * Không cho tự bỏ quyền Quản lý của mình, nhờ vậy hệ thống luôn còn ít nhất một quản lý.
     * Đổi vai trò thì kết thúc phiên đang đăng nhập để quyền mới có hiệu lực ngay.
     */
    @Transactional
    public User updateStaff(Long id, StaffEditForm form, String currentUsername) {
        User user = getById(id);
        boolean roleChanged = user.isAdmin() != form.isAdmin();
        if (roleChanged && user.getUsername().equals(currentUsername)) {
            throw new BusinessException("Không thể tự thay đổi vai trò của tài khoản đang đăng nhập");
        }
        String email = blankToNull(form.getEmail());
        if (email != null && userRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new BusinessException("Email '" + email + "' đã được dùng cho tài khoản khác");
        }
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        user.setPhone(blankToNull(form.getPhone()));
        if (roleChanged) {
            Role role = roleOf(form.isAdmin());
            user.getRoles().clear();
            user.getRoles().add(role);
            sessionService.expireSessionsOf(user.getUsername());
        }
        return user;
    }

    private Role roleOf(boolean admin) {
        return roleRepository.findByName(admin ? Role.ADMIN : Role.STAFF)
                .orElseThrow(() -> new IllegalStateException("Thiếu dữ liệu vai trò"));
    }

    /** Khóa / mở khóa tài khoản. Không xóa để giữ lịch sử. Khi khóa, phiên đang đăng nhập bị kết thúc ngay */
    @Transactional
    public User toggleEnabled(Long id, String currentUsername) {
        User user = getById(id);
        if (user.getUsername().equals(currentUsername)) {
            throw new BusinessException("Không thể tự khóa tài khoản đang đăng nhập");
        }
        user.setEnabled(!user.isEnabled());
        if (!user.isEnabled()) {
            sessionService.expireSessionsOf(user.getUsername());
        }
        return user;
    }

    /** Quản lý đặt lại mật khẩu khi nhân viên quên; nhân viên phải đổi lại ở lần đăng nhập sau */
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 64) {
            throw new BusinessException("Mật khẩu tạm phải từ 6 đến 64 ký tự");
        }
        User user = getById(id);
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(true);
        sessionService.expireSessionsOf(user.getUsername());
    }

    @Transactional
    public void changePassword(String username, ChangePasswordForm form) {
        User user = getByUsername(username);
        if (!passwordEncoder.matches(form.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException("Mật khẩu hiện tại không đúng");
        }
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            throw new BusinessException("Mật khẩu nhập lại không khớp");
        }
        if (passwordEncoder.matches(form.getNewPassword(), user.getPassword())) {
            throw new BusinessException("Mật khẩu mới phải khác mật khẩu hiện tại");
        }
        user.setPassword(passwordEncoder.encode(form.getNewPassword()));
        user.setMustChangePassword(false);
    }

    static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
