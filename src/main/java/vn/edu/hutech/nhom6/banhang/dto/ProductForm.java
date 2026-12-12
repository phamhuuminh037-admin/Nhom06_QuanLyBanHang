package vn.edu.hutech.nhom6.banhang.dto;

import jakarta.validation.constraints.*;
import vn.edu.hutech.nhom6.banhang.entity.Product;

import java.math.BigDecimal;

public class ProductForm {

    private Long id;

    @NotBlank(message = "Vui lòng nhập mã hàng")
    @Size(max = 30, message = "Mã hàng tối đa 30 ký tự")
    @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Mã hàng chỉ gồm chữ không dấu, số, '-' hoặc '_'")
    private String sku;

    @NotBlank(message = "Vui lòng nhập tên sản phẩm")
    @Size(max = 200, message = "Tên sản phẩm tối đa 200 ký tự")
    private String name;

    @NotNull(message = "Vui lòng chọn loại sản phẩm")
    private Long categoryId;

    @NotNull(message = "Vui lòng nhập giá bán")
    @DecimalMin(value = "1000", message = "Giá bán tối thiểu 1.000 ₫")
    @Digits(integer = 13, fraction = 0, message = "Giá bán là số nguyên (đồng)")
    private BigDecimal price;

    /** Chỉ dùng khi tạo mới; sau đó tồn kho chỉ thay đổi qua nhập kho / đơn hàng */
    @NotNull(message = "Vui lòng nhập tồn kho ban đầu")
    @Min(value = 0, message = "Tồn kho không được âm")
    private Integer stock = 0;

    @NotNull(message = "Vui lòng nhập ngưỡng cảnh báo")
    @Min(value = 0, message = "Ngưỡng cảnh báo không được âm")
    private Integer minStock = 5;

    @NotBlank(message = "Vui lòng nhập đơn vị tính")
    @Size(max = 20)
    private String unit = "cái";

    @Size(max = 2000, message = "Mô tả tối đa 2000 ký tự")
    private String description;

    private boolean active = true;

    /** Ảnh hiện tại (khi sửa) */
    private String image;

    public static ProductForm from(Product p) {
        ProductForm f = new ProductForm();
        f.id = p.getId();
        f.sku = p.getSku();
        f.name = p.getName();
        f.categoryId = p.getCategory().getId();
        f.price = p.getPrice().stripTrailingZeros();
        if (f.price.scale() < 0) {
            f.price = f.price.setScale(0);
        }
        f.stock = p.getStock();
        f.minStock = p.getMinStock();
        f.unit = p.getUnit();
        f.description = p.getDescription();
        f.active = p.isActive();
        f.image = p.getImage();
        return f;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Integer getMinStock() { return minStock; }
    public void setMinStock(Integer minStock) { this.minStock = minStock; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
}
