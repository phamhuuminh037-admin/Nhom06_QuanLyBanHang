package vn.edu.hutech.nhom6.banhang.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import vn.edu.hutech.nhom6.banhang.entity.Category;

public class CategoryForm {

    private Long id;

    @NotBlank(message = "Vui lòng nhập tên loại")
    @Size(max = 100, message = "Tên loại tối đa 100 ký tự")
    private String name;

    @Size(max = 255, message = "Mô tả tối đa 255 ký tự")
    private String description;

    public static CategoryForm from(Category c) {
        CategoryForm f = new CategoryForm();
        f.id = c.getId();
        f.name = c.getName();
        f.description = c.getDescription();
        return f;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
