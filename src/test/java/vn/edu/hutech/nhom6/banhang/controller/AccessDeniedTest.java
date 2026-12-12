package vn.edu.hutech.nhom6.banhang.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import vn.edu.hutech.nhom6.banhang.config.SecurityConfig;
import vn.edu.hutech.nhom6.banhang.repository.UserRepository;
import vn.edu.hutech.nhom6.banhang.service.CategoryService;
import vn.edu.hutech.nhom6.banhang.service.DashboardService;
import vn.edu.hutech.nhom6.banhang.service.ProductService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Yêu cầu POST bị từ chối phải trả 403 và hiện đúng trang từ chối truy cập */
@WebMvcTest({HomeController.class, ProductController.class})
@Import(SecurityConfig.class)
class AccessDeniedTest {

    @Autowired MockMvc mvc;
    @MockBean ProductService productService;
    @MockBean CategoryService categoryService;
    @MockBean DashboardService dashboardService;
    @MockBean UserRepository userRepository;

    @Test
    @WithMockUser(roles = "STAFF")
    void nhanVienNhapKho_biTuChoi403() throws Exception {
        mvc.perform(post("/products/1/stock-in").param("quantity", "5").with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/403"));
        verify(productService, never()).stockIn(any(), anyInt());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void thieuMaCsrf_biTuChoi403() throws Exception {
        mvc.perform(post("/products/1/stock-in").param("quantity", "5"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/403"));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void trang403_nhanCaPhuongThucPost() throws Exception {
        mvc.perform(post("/403").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("error/403"));
    }
}
