-- Các CSDL tạo trước khi application.properties chuyển sang \uXXXX đã lưu họ tên admin bị lỗi font.
-- Chỉ sửa đúng giá trị hỏng đó (so khớp từng byte); họ tên đã đổi hoặc vốn đã đúng thì giữ nguyên.
UPDATE users
SET full_name = 'Quản trị viên'
WHERE HEX(full_name) = '5175C3A1C2BAC2A36E207472C3A1C2BBC28B207669C383C2AA6E';
