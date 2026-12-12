package vn.edu.hutech.nhom6.banhang.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.hutech.nhom6.banhang.dto.InvoiceForm;
import vn.edu.hutech.nhom6.banhang.entity.Invoice;
import vn.edu.hutech.nhom6.banhang.entity.PaymentStatus;
import vn.edu.hutech.nhom6.banhang.service.InvoiceService;
import vn.edu.hutech.nhom6.banhang.service.UserService;

import java.security.Principal;

@Controller
@RequestMapping("/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final UserService userService;

    @Value("${app.shop.address}")
    private String shopAddress;

    @Value("${app.shop.phone}")
    private String shopPhone;

    public InvoiceController(InvoiceService invoiceService, UserService userService) {
        this.invoiceService = invoiceService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) PaymentStatus status,
                       @RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("invoices", invoiceService.search(status, keyword, page));
        model.addAttribute("paymentStatuses", PaymentStatus.values());
        model.addAttribute("status", status);
        model.addAttribute("keyword", keyword);
        return "invoices/list";
    }

    /** Lập hóa đơn cho đơn hàng */
    @PostMapping("/order/{orderId}")
    public String create(@PathVariable Long orderId,
                         @Valid @ModelAttribute("invoiceForm") InvoiceForm form, BindingResult result,
                         Principal principal, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/orders/" + orderId;
        }
        Invoice invoice = invoiceService.createForOrder(orderId, form, userService.getByUsername(principal.getName()));
        ra.addFlashAttribute("success", "Đã lập hóa đơn " + invoice.getInvoiceNo());
        return "redirect:/orders/" + orderId;
    }

    @PostMapping("/{id}/pay")
    public String markPaid(@PathVariable Long id, RedirectAttributes ra) {
        Invoice invoice = invoiceService.markPaid(id);
        ra.addFlashAttribute("success", "Hóa đơn " + invoice.getInvoiceNo() + " đã thanh toán");
        return "redirect:/orders/" + invoice.getOrder().getId();
    }

    /** Trang in hóa đơn (mở tab mới, bấm Ctrl+P) */
    @GetMapping("/{id}/print")
    public String print(@PathVariable Long id, Model model) {
        model.addAttribute("invoice", invoiceService.getById(id));
        model.addAttribute("shopAddress", shopAddress);
        model.addAttribute("shopPhone", shopPhone);
        return "invoices/print";
    }
}
