package vn.edu.hutech.nhom6.banhang.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import vn.edu.hutech.nhom6.banhang.entity.OrderStatus;
import vn.edu.hutech.nhom6.banhang.service.DashboardService;
import vn.edu.hutech.nhom6.banhang.service.ProductService;

@Controller
public class HomeController {

    private final DashboardService dashboardService;
    private final ProductService productService;

    public HomeController(DashboardService dashboardService, ProductService productService) {
        this.dashboardService = dashboardService;
        this.productService = productService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    /** Nhận mọi phương thức HTTP: yêu cầu POST bị từ chối quyền cũng được chuyển (forward) tới đây */
    @RequestMapping("/403")
    public String accessDenied() {
        return "error/403";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        var statusCounts = dashboardService.orderCountByStatus();
        model.addAttribute("statusCounts", statusCounts);
        model.addAttribute("pendingCount", statusCounts.get(OrderStatus.PENDING));
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("revenueToday", dashboardService.revenueToday());
        model.addAttribute("revenueMonth", dashboardService.revenueThisMonth());
        model.addAttribute("lowStock", productService.findLowStock());
        model.addAttribute("recentOrders", dashboardService.recentOrders());
        return "dashboard";
    }
}
