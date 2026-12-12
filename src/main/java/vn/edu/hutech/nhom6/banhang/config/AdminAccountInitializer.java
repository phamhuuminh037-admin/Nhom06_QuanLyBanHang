package vn.edu.hutech.nhom6.banhang.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hutech.nhom6.banhang.entity.Role;
import vn.edu.hutech.nhom6.banhang.entity.User;
import vn.edu.hutech.nhom6.banhang.repository.RoleRepository;
import vn.edu.hutech.nhom6.banhang.repository.UserRepository;

/**
 * Lần chạy đầu tiên (CSDL chưa có tài khoản nào): tạo tài khoản Quản lý từ cấu hình
 * app.admin.* (đọc từ biến môi trường ADMIN_USERNAME, ADMIN_PASSWORD).
 * Tài khoản này bị buộc đổi mật khẩu ở lần đăng nhập đầu.
 */
@Component
public class AdminAccountInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminAccountInitializer.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username}")
    private String username;

    @Value("${app.admin.password:}")
    private String password;

    @Value("${app.admin.full-name}")
    private String fullName;

    public AdminAccountInitializer(UserRepository userRepository, RoleRepository roleRepository,
                                   PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "CSDL chưa có tài khoản nào. Hãy đặt biến môi trường ADMIN_PASSWORD để tạo tài khoản quản lý đầu tiên.");
        }
        Role adminRole = roleRepository.findByName(Role.ADMIN)
                .orElseThrow(() -> new IllegalStateException("Thiếu vai trò ROLE_ADMIN - kiểm tra script Flyway V1"));

        User admin = new User();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setFullName(fullName);
        admin.setMustChangePassword(true);
        admin.getRoles().add(adminRole);
        userRepository.save(admin);

        log.warn("Đã tạo tài khoản quản lý đầu tiên '{}'. Hệ thống sẽ yêu cầu đổi mật khẩu ở lần đăng nhập đầu.", username);
    }
}
