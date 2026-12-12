package vn.edu.hutech.nhom6.banhang.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.hutech.nhom6.banhang.dto.CategoryForm;
import vn.edu.hutech.nhom6.banhang.entity.Category;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.service.CategoryService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        List<Category> categories = categoryService.findAll();
        Map<Long, Long> productCounts = new LinkedHashMap<>();
        categories.forEach(c -> productCounts.put(c.getId(), categoryService.countProducts(c.getId())));
        model.addAttribute("categories", categories);
        model.addAttribute("productCounts", productCounts);
        return "categories/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createForm(Model model) {
        model.addAttribute("form", new CategoryForm());
        return "categories/form";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", CategoryForm.from(categoryService.getById(id)));
        return "categories/form";
    }

    @PostMapping("/save")
    @PreAuthorize("hasRole('ADMIN')")
    public String save(@Valid @ModelAttribute("form") CategoryForm form, BindingResult result,
                       Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "categories/form";
        }
        try {
            Category saved = categoryService.save(form);
            ra.addFlashAttribute("success", "Đã lưu loại sản phẩm '" + saved.getName() + "'");
            return "redirect:/categories";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "categories/form";
        }
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        boolean deleted = categoryService.delete(id);
        ra.addFlashAttribute("success", deleted
                ? "Đã xóa loại sản phẩm"
                : "Loại này đã có sản phẩm nên chỉ chuyển sang trạng thái ngừng sử dụng");
        return "redirect:/categories";
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public String activate(@PathVariable Long id, RedirectAttributes ra) {
        categoryService.activate(id);
        ra.addFlashAttribute("success", "Đã sử dụng lại loại sản phẩm");
        return "redirect:/categories";
    }
}
