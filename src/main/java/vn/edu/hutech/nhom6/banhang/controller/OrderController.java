package vn.edu.hutech.nhom6.banhang.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.hutech.nhom6.banhang.cart.OrderDraft;
import vn.edu.hutech.nhom6.banhang.cart.OrderDraftService;
import vn.edu.hutech.nhom6.banhang.dto.InvoiceForm;
import vn.edu.hutech.nhom6.banhang.dto.OrderForm;
import vn.edu.hutech.nhom6.banhang.entity.Order;
import vn.edu.hutech.nhom6.banhang.entity.OrderChannel;
import vn.edu.hutech.nhom6.banhang.entity.OrderStatus;
import vn.edu.hutech.nhom6.banhang.entity.PaymentMethod;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.service.*;

import java.security.Principal;

@Controller
@RequestMapping("/orders")
public class OrderController {

    /** Số sản phẩm mỗi trang trên lưới bán hàng */
    private static final int GRID_SIZE = 12;

    private final OrderService orderService;
    private final OrderDraftService draftService;
    private final CustomerService customerService;
    private final ProductService productService;
    private final InvoiceService invoiceService;
    private final UserService userService;
    private final CategoryService categoryService;

    public OrderController(OrderService orderService, OrderDraftService draftService, CustomerService customerService,
                           ProductService productService, InvoiceService invoiceService, UserService userService,
                           CategoryService categoryService) {
        this.orderService = orderService;
        this.draftService = draftService;
        this.customerService = customerService;
        this.productService = productService;
        this.invoiceService = invoiceService;
        this.userService = userService;
        this.categoryService = categoryService;
    }

    // ===================== Danh sách và chi tiết =====================

    @GetMapping
    public String list(@RequestParam(required = false) OrderStatus status,
                       @RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("orders", orderService.search(status, keyword, page));
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("status", status);
        model.addAttribute("keyword", keyword);
        return "orders/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Order order = orderService.getById(id);
        model.addAttribute("order", order);
        model.addAttribute("history", orderService.history(id));
        model.addAttribute("invoice", invoiceService.findByOrderId(id).orElse(null));
        model.addAttribute("invoiceForm", new InvoiceForm());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        model.addAttribute("vatRate", invoiceService.getVatRate());
        return "orders/detail";
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam OrderStatus target,
                               @RequestParam(required = false) String note,
                               Principal principal, RedirectAttributes ra) {
        Order order = orderService.changeStatus(id, target, userService.getByUsername(principal.getName()), note);
        ra.addFlashAttribute("success", "Đơn " + order.getCode() + " chuyển sang: " + target.getLabel());
        return "redirect:/orders/" + id;
    }

    // ===================== Lập đơn mới (giỏ tạm trong session) =====================

    @GetMapping("/new")
    public String newOrder(@RequestParam(defaultValue = "") String customerKeyword,
                           @RequestParam(defaultValue = "") String productKeyword,
                           @RequestParam(required = false) Long categoryId,
                           @RequestParam(defaultValue = "0") int page,
                           HttpSession session, Model model) {
        OrderDraft draft = draftService.get(session);
        model.addAttribute("draft", draft);
        if (!customerKeyword.isBlank()) {
            model.addAttribute("customerResults", customerService.search(customerKeyword, true, 0, 8).getContent());
        }
        // Lưới sản phẩm luôn hiển thị để nhân viên bấm chọn ngay, không bắt buộc phải tìm
        model.addAttribute("products",
                productService.search(productKeyword, categoryId, true, "name", page, GRID_SIZE));
        model.addAttribute("categories", categoryService.findActive());
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("customerKeyword", customerKeyword);
        model.addAttribute("productKeyword", productKeyword);
        if (!model.containsAttribute("orderForm")) {
            OrderForm form = new OrderForm();
            form.setShippingAddress(draft.getCustomerAddress());
            model.addAttribute("orderForm", form);
        }
        model.addAttribute("channels", OrderChannel.values());
        return "orders/new";
    }

    @PostMapping("/new/customer")
    public String selectCustomer(@RequestParam Long customerId,
                          @RequestParam(defaultValue = "") String productKeyword,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(defaultValue = "0") int page,
                          HttpSession session, RedirectAttributes ra) {
        draftService.selectCustomer(session, customerId);
        keepFilter(ra, productKeyword, categoryId, page);
        return "redirect:/orders/new";
    }

    @PostMapping("/new/items")
    public String addItem(@RequestParam Long productId, @RequestParam(defaultValue = "1") int quantity,
                          @RequestParam(defaultValue = "") String productKeyword,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(defaultValue = "0") int page,
                          HttpSession session, RedirectAttributes ra) {
        draftService.addProduct(session, productId, quantity);
        keepFilter(ra, productKeyword, categoryId, page);
        return "redirect:/orders/new";
    }

    @PostMapping("/new/items/{productId}/update")
    public String updateItem(@PathVariable Long productId, @RequestParam int quantity,
                          @RequestParam(defaultValue = "") String productKeyword,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(defaultValue = "0") int page,
                          HttpSession session, RedirectAttributes ra) {
        draftService.updateQuantity(session, productId, quantity);
        keepFilter(ra, productKeyword, categoryId, page);
        return "redirect:/orders/new";
    }

    @PostMapping("/new/items/{productId}/remove")
    public String removeItem(@PathVariable Long productId,
                          @RequestParam(defaultValue = "") String productKeyword,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(defaultValue = "0") int page,
                          HttpSession session, RedirectAttributes ra) {
        draftService.removeProduct(session, productId);
        keepFilter(ra, productKeyword, categoryId, page);
        return "redirect:/orders/new";
    }

    /** Giữ nguyên bộ lọc và trang của lưới sản phẩm để nhân viên chọn tiếp sau mỗi thao tác */
    private static void keepFilter(RedirectAttributes ra, String productKeyword, Long categoryId, int page) {
        if (!productKeyword.isBlank()) {
            ra.addAttribute("productKeyword", productKeyword);
        }
        if (categoryId != null) {
            ra.addAttribute("categoryId", categoryId);
        }
        if (page > 0) {
            ra.addAttribute("page", page);
        }
    }

    @PostMapping("/new/clear")
    public String clearDraft(HttpSession session, RedirectAttributes ra) {
        draftService.clear(session);
        ra.addFlashAttribute("success", "Đã hủy đơn đang lập");
        return "redirect:/orders/new";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("orderForm") OrderForm form, BindingResult result,
                         HttpSession session, Principal principal, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.orderForm", result);
            ra.addFlashAttribute("orderForm", form);
            return "redirect:/orders/new";
        }
        OrderDraft draft = draftService.get(session);
        Order order;
        try {
            order = orderService.create(draft, form, userService.getByUsername(principal.getName()));
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("orderForm", form);
            return "redirect:/orders/new";
        }
        draftService.clear(session);
        ra.addFlashAttribute("success", "Đã lập đơn " + order.getCode() + ". Kiểm tra lại và bấm 'Xác nhận đơn' để trừ kho.");
        return "redirect:/orders/" + order.getId();
    }
}
