package vn.edu.hutech.nhom6.banhang.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Lưu ảnh sản phẩm vào thư mục app.upload-dir, đặt tên ngẫu nhiên để tránh trùng và tránh ghi đè */
@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    private final Path root;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    /** @return tên file đã lưu, hoặc null nếu không có file */
    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String contentType = file.getContentType();
        String extension = extensionOf(file.getOriginalFilename());
        if (contentType == null || !contentType.startsWith("image/") || !ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("Chỉ chấp nhận ảnh JPG, PNG, WEBP hoặc GIF");
        }
        String filename = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(root);
            Path target = root.resolve(filename).normalize();
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return filename;
        } catch (IOException e) {
            throw new BusinessException("Không lưu được ảnh: " + e.getMessage());
        }
    }

    public void delete(String filename) {
        if (filename == null || filename.isBlank()) {
            return;
        }
        try {
            Path target = root.resolve(filename).normalize();
            if (target.startsWith(root)) {
                Files.deleteIfExists(target);
            }
        } catch (IOException ignored) {
            // Ảnh cũ không xóa được thì bỏ qua, không ảnh hưởng nghiệp vụ
        }
    }

    private static String extensionOf(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
