package vn.edu.hutech.nhom6.banhang.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.hutech.nhom6.banhang.dto.ProductForm;
import vn.edu.hutech.nhom6.banhang.entity.Product;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.service.CategoryService;
import vn.edu.hutech.nhom6.banhang.service.ProductService;

/**
 * Nhân viên: xem, tìm kiếm sản phẩm.
 * Quản lý: thêm, sửa, nhập kho, ngừng/mở lại kinh doanh.
 */
@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    /**
     * @param status active (đang bán) | inactive (ngừng bán) | all
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "active") String status,
                       @RequestParam(defaultValue = "newest") String sort,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Boolean active = switch (status) {
            case "inactive" -> Boolean.FALSE;
            case "all" -> null;
            default -> Boolean.TRUE;
        };
        Page<Product> products = productService.search(keyword, categoryId, active, sort, page, ProductService.PAGE_SIZE);
        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("status", status);
        model.addAttribute("sort", sort);
        return "products/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getById(id));
        return "products/detail";
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createForm(Model model) {
        model.addAttribute("form", new ProductForm());
        model.addAttribute("categories", categoryService.findActive());
        return "products/form";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", ProductForm.from(productService.getById(id)));
        model.addAttribute("categories", categoryService.findActive());
        return "products/form";
    }

    @PostMapping("/save")
    @PreAuthorize("hasRole('ADMIN')")
    public String save(@Valid @ModelAttribute("form") ProductForm form, BindingResult result,
                       @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                       Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findActive());
            return "products/form";
        }
        try {
            Product saved = productService.save(form, imageFile);
            ra.addFlashAttribute("success", "Đã lưu sản phẩm '" + saved.getName() + "'");
            return "redirect:/products/" + saved.getId();
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("categories", categoryService.findActive());
            return "products/form";
        }
    }

    @PostMapping("/{id}/stock-in")
    @PreAuthorize("hasRole('ADMIN')")
    public String stockIn(@PathVariable Long id, @RequestParam int quantity, RedirectAttributes ra) {
        Product p = productService.stockIn(id, quantity);
        ra.addFlashAttribute("success", "Đã nhập thêm " + quantity + " " + p.getUnit()
                + ". Tồn kho hiện tại: " + p.getStock());
        return "redirect:/products/" + id;
    }

    @PostMapping("/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        Product p = productService.toggleActive(id);
        ra.addFlashAttribute("success", (p.isActive() ? "Đã mở bán lại" : "Đã ngừng kinh doanh") + " '" + p.getName() + "'");
        return "redirect:/products/" + id;
    }
}
