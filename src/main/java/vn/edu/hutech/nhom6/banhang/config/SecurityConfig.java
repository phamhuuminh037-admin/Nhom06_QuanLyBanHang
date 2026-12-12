package vn.edu.hutech.nhom6.banhang.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

/**
 * Phân quyền:
 *  - ADMIN (Quản lý): toàn quyền, quản lý nhân viên, thêm/sửa/ngừng kinh doanh sản phẩm
 *  - STAFF (Nhân viên): khách hàng, đơn hàng, hóa đơn; chỉ xem sản phẩm
 * Kiểm soát ở 2 lớp: theo URL (filter chain) và theo phương thức (@PreAuthorize).
 * Mọi phiên đăng nhập được ghi vào SessionRegistry để có thể kết thúc ngay khi tài khoản bị khóa
 * hoặc bị đặt lại mật khẩu (xem SessionService).
 * CSRF được giữ bật vì ứng dụng dùng form + session.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    /** Báo cho SessionRegistry biết khi phiên hết hạn hoặc đăng xuất */
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SessionRegistry sessionRegistry) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**", "/js/**", "/images/**", "/error", "/error/**").permitAll()
                .requestMatchers("/staff/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll())
            // -1 = không giới hạn số thiết bị, chỉ cần theo dõi để kết thúc phiên khi cần
            .sessionManagement(session -> session
                .maximumSessions(-1)
                .sessionRegistry(sessionRegistry)
                .expiredUrl("/login?expired"))
            .exceptionHandling(ex -> ex.accessDeniedPage("/403"));
        return http.build();
    }
}
