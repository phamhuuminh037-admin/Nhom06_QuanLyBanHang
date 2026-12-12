package vn.edu.hutech.nhom6.banhang.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.hutech.nhom6.banhang.config.PasswordChangeInterceptor;
import vn.edu.hutech.nhom6.banhang.dto.ChangePasswordForm;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.service.UserService;

import java.security.Principal;

@Controller
@RequestMapping("/account")
public class AccountController {

    private final UserService userService;

    public AccountController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/password")
    public String passwordForm(Model model, Principal principal) {
        model.addAttribute("form", new ChangePasswordForm());
        model.addAttribute("mustChange", userService.getByUsername(principal.getName()).isMustChangePassword());
        return "account/password";
    }

    @PostMapping("/password")
    public String changePassword(@Valid @ModelAttribute("form") ChangePasswordForm form, BindingResult result,
                                 Principal principal, HttpSession session, Model model, RedirectAttributes ra) {
        boolean mustChange = userService.getByUsername(principal.getName()).isMustChangePassword();
        model.addAttribute("mustChange", mustChange);
        if (result.hasErrors()) {
            return "account/password";
        }
        try {
            userService.changePassword(principal.getName(), form);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "account/password";
        }
        session.setAttribute(PasswordChangeInterceptor.SESSION_OK, Boolean.TRUE);
        ra.addFlashAttribute("success", "Đổi mật khẩu thành công");
        return "redirect:/dashboard";
    }
}
