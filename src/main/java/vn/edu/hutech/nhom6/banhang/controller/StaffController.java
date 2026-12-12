package vn.edu.hutech.nhom6.banhang.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.hutech.nhom6.banhang.dto.StaffEditForm;
import vn.edu.hutech.nhom6.banhang.dto.StaffForm;
import vn.edu.hutech.nhom6.banhang.entity.User;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.service.UserService;

import java.security.Principal;

/** Quản lý tài khoản nhân viên - chỉ Quản lý (chặn cả ở SecurityConfig: /staff/**) */
@Controller
@RequestMapping("/staff")
@PreAuthorize("hasRole('ADMIN')")
public class StaffController {

    private final UserService userService;

    public StaffController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userService.findAll());
        return "staff/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new StaffForm());
        return "staff/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") StaffForm form, BindingResult result,
                         Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "staff/form";
        }
        try {
            User user = userService.createStaff(form);
            ra.addFlashAttribute("success", "Đã tạo tài khoản '" + user.getUsername()
                    + "'. Nhân viên sẽ phải đổi mật khẩu ở lần đăng nhập đầu.");
            return "redirect:/staff";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "staff/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        User user = userService.getById(id);
        model.addAttribute("user", user);
        model.addAttribute("form", StaffEditForm.from(user));
        return "staff/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") StaffEditForm form, BindingResult result,
                         Principal principal, Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                User user = userService.updateStaff(id, form, principal.getName());
                ra.addFlashAttribute("success", "Đã cập nhật thông tin '" + user.getFullName() + "'");
                return "redirect:/staff";
            } catch (BusinessException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        model.addAttribute("user", userService.getById(id));
        return "staff/edit";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        User user = userService.toggleEnabled(id, principal.getName());
        ra.addFlashAttribute("success", (user.isEnabled() ? "Đã mở khóa" : "Đã khóa") + " tài khoản " + user.getUsername());
        return "redirect:/staff";
    }

    @PostMapping("/{id}/reset-password")
    public String resetPassword(@PathVariable Long id, @RequestParam String newPassword, RedirectAttributes ra) {
        userService.resetPassword(id, newPassword);
        ra.addFlashAttribute("success", "Đã đặt lại mật khẩu tạm. Nhân viên phải đổi mật khẩu ở lần đăng nhập sau.");
        return "redirect:/staff";
    }
}
