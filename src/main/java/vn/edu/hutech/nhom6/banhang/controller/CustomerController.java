package vn.edu.hutech.nhom6.banhang.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.hutech.nhom6.banhang.cart.OrderDraftService;
import vn.edu.hutech.nhom6.banhang.dto.CustomerForm;
import vn.edu.hutech.nhom6.banhang.entity.Customer;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.service.CustomerService;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final OrderDraftService orderDraftService;

    public CustomerController(CustomerService customerService, OrderDraftService orderDraftService) {
        this.customerService = customerService;
        this.orderDraftService = orderDraftService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "active") String status,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Boolean active = switch (status) {
            case "inactive" -> Boolean.FALSE;
            case "all" -> null;
            default -> Boolean.TRUE;
        };
        model.addAttribute("customers", customerService.search(keyword, active, page, CustomerService.PAGE_SIZE));
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        return "customers/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("customer", customerService.getById(id));
        model.addAttribute("orders", customerService.findOrders(id));
        model.addAttribute("orderCount", customerService.countOrders(id));
        model.addAttribute("totalSpent", customerService.totalSpent(id));
        return "customers/detail";
    }

    /** @param returnTo "order" = đang lập đơn, lưu xong thì chọn luôn khách này vào giỏ tạm */
    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) String returnTo,
                             @RequestParam(required = false) String phone, Model model) {
        CustomerForm form = new CustomerForm();
        form.setPhone(phone);
        model.addAttribute("form", form);
        model.addAttribute("returnTo", returnTo);
        return "customers/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", CustomerForm.from(customerService.getById(id)));
        return "customers/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") CustomerForm form, BindingResult result,
                       @RequestParam(required = false) String returnTo,
                       HttpSession session, Model model, RedirectAttributes ra) {
        model.addAttribute("returnTo", returnTo);
        if (result.hasErrors()) {
            return "customers/form";
        }
        Customer saved;
        try {
            saved = customerService.save(form);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "customers/form";
        }
        ra.addFlashAttribute("success", "Đã lưu khách hàng '" + saved.getFullName() + "'");
        if ("order".equals(returnTo)) {
            orderDraftService.selectCustomer(session, saved.getId());
            return "redirect:/orders/new";
        }
        return "redirect:/customers/" + saved.getId();
    }

    @PostMapping("/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        Customer c = customerService.toggleActive(id);
        ra.addFlashAttribute("success", (c.isActive() ? "Đã hiện lại" : "Đã ẩn") + " khách hàng '" + c.getFullName() + "'");
        return "redirect:/customers/" + id;
    }
}
