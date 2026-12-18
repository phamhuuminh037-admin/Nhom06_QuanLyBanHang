# Hệ thống quản lý bán hàng

Đồ án học phần Phát triển ứng dụng với J2EE, Nhóm 6: Phạm Hữu Minh và Trần Thế Kiệt. Ứng dụng web cho cửa hàng bán lẻ nhỏ, viết bằng Java 21, Spring Boot 3.3.5, Thymeleaf và MySQL.

**Hướng dẫn chạy và sử dụng**

Dành cho người cài đặt lần đầu, quản lý cửa hàng và nhân viên bán hàng.

## 1. Chạy chương trình

### Cần có
- **JDK 21 trở lên**. Kiểm tra bằng lệnh `java -version`.
- **XAMPP** (MySQL cổng 3306, tài khoản `root` không mật khẩu).
- **Mã nguồn:** tải tại https://github.com/phamhuuminh037-admin/Nhom06_QuanLyBanHang (nút **Code → Download ZIP**) rồi giải nén, hoặc dùng lệnh `git clone`.
- **Internet**: lần đầu để tải thư viện, khi dùng để tải Bootstrap, biểu tượng và phông chữ.

### Các bước
1. Mở **XAMPP Control Panel**, bấm **Start** ở dòng **MySQL**. Không cần bật Apache, trừ khi muốn vào phpMyAdmin.
2. Chạy ứng dụng bằng **một** trong hai cách:
   - **IntelliJ IDEA:** mở thư mục `Nhom06_QuanLyBanHang`, chờ Maven tải xong, mở lớp `QuanLyBanHangApplication` rồi bấm Run.
   - **Dòng lệnh:** mở PowerShell tại thư mục `Nhom06_QuanLyBanHang` và chạy lệnh dưới đây. Không cần cài Maven.
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```
3. Chờ đến khi hiện dòng `Started QuanLyBanHangApplication`, rồi mở **http://localhost:8081**.
4. Muốn dừng: bấm nút Stop trong IntelliJ, hoặc `Ctrl + C` trong cửa sổ lệnh.

Không bắt buộc tạo database hay import file SQL: lần chạy đầu, ứng dụng tự tạo database `salesdb`, các bảng và dữ liệu mẫu.

### Script cơ sở dữ liệu
| File | Nội dung |
|---|---|
| `database/salesdb.sql` | Script đầy đủ: tạo database `salesdb`, 10 bảng và dữ liệu mẫu. Import được bằng phpMyAdmin |
| `src/main/resources/db/migration/` | Các script tạo bảng mà ứng dụng tự chạy khi khởi động (Flyway) |
| `src/main/resources/db/seed/V1_1__sample_data.sql` | Dữ liệu mẫu: 5 loại sản phẩm, 20 sản phẩm, 6 khách hàng |

Muốn tạo cơ sở dữ liệu trước bằng script: mở phpMyAdmin, chọn **Import**, chọn file `database/salesdb.sql` rồi bấm **Import**. Hoặc chạy lệnh sau tại thư mục dự án:
```powershell
cmd /c "C:\xampp\mysql\bin\mysql.exe -u root --default-character-set=utf8mb4 < database\salesdb.sql"
```
Script xóa và tạo lại các bảng nếu database `salesdb` đã có. Đã thử với MariaDB 10.11 (XAMPP) và MySQL 8.0. Sau khi import, chạy ứng dụng như bước 2 và đăng nhập bằng tài khoản ở mục dưới.

### Các cổng sử dụng
| Thành phần | Cổng | Ghi chú |
|---|---|---|
| Ứng dụng quản lý bán hàng | **8081** | Máy chủ Tomcat có sẵn trong ứng dụng, mở tại http://localhost:8081 |
| MySQL của XAMPP | 3306 | Ứng dụng kết nối đến cổng này |
| Apache của XAMPP | 80, hoặc cổng đã đổi trong XAMPP (ví dụ 8082) | Chỉ dùng để mở phpMyAdmin, ví dụ http://localhost:8082/phpmyadmin |

Cổng của Apache không ảnh hưởng đến ứng dụng.

### Đăng nhập lần đầu
Dùng `admin` / `admin123`. Hệ thống bắt đổi mật khẩu ngay, sau đó chỉ mật khẩu mới dùng được.

![Trang đăng nhập](docs/images/dang-nhap.png)

## 2. Bán một đơn hàng

Bấm **Lập đơn mới** ở đầu menu trái.

![Màn hình lập đơn](docs/images/lap-don.png)

1. **Chọn sản phẩm:** bấm vào ô sản phẩm để thêm 1 cái vào đơn, bấm tiếp để thêm nữa. Có thể lọc theo loại hoặc tìm theo tên, mã hàng.
2. **Sửa số lượng:** dùng nút − / + hoặc gõ số. Giảm về 0 hay bấm thùng rác thì bỏ sản phẩm khỏi đơn.
3. **Chọn khách:** gõ số điện thoại hoặc tên rồi bấm kính lúp. Khách không để lại thông tin thì bấm **Khách lẻ**; khách chưa có thì bấm **Thêm khách mới**.
4. **Chọn kênh bán:** *Tại quầy*, *Điện thoại* hoặc *Online*. Hai kênh sau bắt buộc có địa chỉ giao hàng.
5. Bấm **Lưu đơn hàng**.

Sau khi lưu, trang đơn hàng luôn có dòng **Bước tiếp theo** kèm một nút màu xanh. Cứ bấm nút đó cho đến khi đơn hoàn thành.

![Chi tiết đơn hàng](docs/images/chi-tiet-don.png)

| Bước | Nút bấm | Điều xảy ra |
|---|---|---|
| 1 | **Xác nhận đơn** | Trừ tồn kho. Nếu thiếu dù chỉ một mặt hàng, cả đơn không được xác nhận |
| 2 | **Lập hóa đơn** | Chọn cách thanh toán, nhập giảm giá nếu có |
| 3 | **Bắt đầu giao hàng** | Chỉ có ở đơn điện thoại, online |
| 4 | **Đã thu tiền** | Hóa đơn chuyển sang đã thanh toán, tính vào doanh thu |
| 5 | **Hoàn thành đơn** | Kết thúc đơn |

**In hóa đơn:** bấm **In hóa đơn** ở góc phải trang đơn hàng.

**Hủy đơn:** làm được khi đơn đang *Chờ xác nhận* hoặc *Đã xác nhận* và chưa thanh toán. Hàng đã trừ được cộng trả lại kho.

## 3. Tra cứu
- **Tìm đơn:** gõ mã đơn, tên hoặc số điện thoại khách vào ô tìm ở đầu mọi trang.
- **Đơn hàng, Hóa đơn:** bấm các thẻ phía trên bảng để lọc theo trạng thái.
- **Khách hàng:** bấm vào một khách để xem lịch sử mua và tổng tiền.
- **Tổng quan:** doanh thu hôm nay, tháng này, đơn chờ xác nhận và sản phẩm sắp hết.

![Trang tổng quan](docs/images/tong-quan.png)

## 4. Việc chỉ Quản lý làm được

**Sản phẩm**
- Thêm: **Sản phẩm → Thêm sản phẩm**. Nên tải ảnh lên (JPG, PNG, WEBP, tối đa 2 MB); chưa có ảnh thì hệ thống hiện biểu tượng theo loại.
- Nhập kho: mở sản phẩm, nhập số lượng ở khung **Nhập kho**. Không sửa trực tiếp được tồn kho.
- Không bán nữa: mở sản phẩm, bấm **Ngừng kinh doanh**. Đơn cũ vẫn giữ nguyên.

**Nhân viên**
- Thêm: **Nhân viên → Thêm tài khoản**, đặt mật khẩu tạm và đưa cho nhân viên. Họ phải đổi ở lần đăng nhập đầu.
- Sửa họ tên, email, số điện thoại, vai trò: bấm **Sửa** ở dòng nhân viên đó. Tên đăng nhập không đổi được. Khi đổi vai trò, người đó phải đăng nhập lại.
- Nhân viên nghỉ việc: bấm **Khóa**. Người đó bị đăng xuất ngay trên mọi máy.
- Nhân viên quên mật khẩu: bấm **Sửa**, nhập mật khẩu tạm mới ở khung bên dưới rồi bấm **Đặt lại mật khẩu**. Các phiên đang mở của người đó cũng kết thúc.

![Quản lý nhân viên](docs/images/nhan-vien.png)

## 5. Kiểm thử và đóng gói
Chạy tại thư mục `Nhom06_QuanLyBanHang`:

| Việc | Lệnh | Kết quả |
|---|---|---|
| Chạy kiểm thử | `.\mvnw.cmd test` | 22 trường hợp kiểm thử đơn vị |
| Đóng gói | `.\mvnw.cmd clean package` | Tệp `target/quan-ly-ban-hang.jar` |
| Chạy tệp đã đóng gói | `java -jar target/quan-ly-ban-hang.jar` | Ứng dụng chạy ở cổng 8081 |

## 6. Lỗi thường gặp

| Hiện tượng | Cách xử lý |
|---|---|
| `Communications link failure` hoặc `Connection refused` | MySQL chưa bật. Bấm Start MySQL trong XAMPP rồi chạy lại |
| `Access denied for user 'root'` | MySQL của máy có mật khẩu. Sửa `spring.datasource.password` trong `application-dev.properties` |
| `Port 8081 was already in use` | Ứng dụng đang chạy ở cửa sổ khác, hãy tắt nó. Hoặc đổi cổng: `$env:PORT="8090"` rồi chạy lại |
| `JAVA_HOME` sai hoặc `release version 21 not supported` | Máy đang dùng Java cũ. Cài JDK 21 trở lên; trong IntelliJ chọn lại ở *File → Project Structure → SDK* |
| Trang hiện chữ thô, không có màu | Máy mất Internet nên không tải được Bootstrap |
| Giao diện vẫn như cũ sau khi cập nhật | Bấm `Ctrl + F5` |
| Quên mật khẩu `admin` | Nếu có tài khoản Quản lý khác, nhờ người đó đặt lại. Nếu không, xóa database `salesdb` trong phpMyAdmin rồi chạy lại. **Cách này xóa toàn bộ dữ liệu** |
| Báo "Dữ liệu vừa được người khác cập nhật" | Hai người xử lý cùng lúc một mặt hàng. Tải lại trang, xem lại tồn kho rồi làm lại |

Chi tiết lỗi được ghi trong `logs/quan-ly-ban-hang.log`.
