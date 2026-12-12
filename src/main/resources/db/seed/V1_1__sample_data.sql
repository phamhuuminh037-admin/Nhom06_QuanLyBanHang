-- =====================================================================
-- V1.1: Du lieu mau - CHI nap o moi truong dev (xem application-dev.properties)
-- Tai khoan admin KHONG nam o day: duoc tao luc khoi dong tu cau hinh,
-- mat khau ma hoa BCrypt (xem AdminAccountInitializer)
-- =====================================================================

INSERT INTO categories (name, description, active) VALUES
('Điện thoại', 'Điện thoại di động các hãng', TRUE),
('Laptop', 'Máy tính xách tay', TRUE),
('Phụ kiện', 'Tai nghe, sạc, cáp, ốp lưng', TRUE),
('Thiết bị mạng', 'Router, switch, bộ phát wifi', TRUE),
('Màn hình', 'Màn hình máy tính', TRUE);

INSERT INTO products (sku, name, category_id, price, stock, min_stock, unit, description, active, version, created_at) VALUES
('DT-SS-A15', 'Samsung Galaxy A15 128GB', 1, 4490000, 25, 5, 'cái', 'Màn hình 6.5 inch, pin 5000mAh', TRUE, 0, NOW()),
('DT-SS-A55', 'Samsung Galaxy A55 256GB', 1, 9990000, 12, 3, 'cái', 'Camera 50MP, chống nước IP67', TRUE, 0, NOW()),
('DT-IP-15', 'iPhone 15 128GB', 1, 19990000, 8, 3, 'cái', 'Chip A16 Bionic', TRUE, 0, NOW()),
('DT-XM-RN13', 'Xiaomi Redmi Note 13 128GB', 1, 4890000, 4, 5, 'cái', 'Màn hình AMOLED 120Hz', TRUE, 0, NOW()),
('DT-OP-A79', 'OPPO A79 5G 128GB', 1, 6490000, 15, 5, 'cái', 'Sạc nhanh 33W', TRUE, 0, NOW()),
('LT-AS-VB15', 'ASUS Vivobook 15 i5', 2, 14990000, 10, 3, 'cái', 'Core i5, RAM 16GB, SSD 512GB', TRUE, 0, NOW()),
('LT-DE-IN15', 'Dell Inspiron 15 3530 i5', 2, 16490000, 6, 3, 'cái', 'Core i5 Gen 13, RAM 8GB', TRUE, 0, NOW()),
('LT-LN-IP3', 'Lenovo IdeaPad Slim 3 R5', 2, 12990000, 2, 3, 'cái', 'Ryzen 5, RAM 16GB', TRUE, 0, NOW()),
('LT-AP-MBA', 'MacBook Air M2 13 inch', 2, 24990000, 5, 2, 'cái', 'Chip Apple M2, RAM 8GB', TRUE, 0, NOW()),
('PK-TN-AP2', 'Tai nghe Bluetooth AirPods 2', 3, 2690000, 30, 10, 'cái', 'Kết nối Bluetooth 5.0', TRUE, 0, NOW()),
('PK-SAC-20W', 'Củ sạc nhanh 20W USB-C', 3, 390000, 60, 15, 'cái', 'Hỗ trợ Power Delivery', TRUE, 0, NOW()),
('PK-CAP-C1M', 'Cáp USB-C 1m', 3, 120000, 100, 20, 'sợi', 'Dây dù chống đứt', TRUE, 0, NOW()),
('PK-OP-A15', 'Ốp lưng Galaxy A15', 3, 90000, 8, 10, 'cái', 'Silicon trong suốt', TRUE, 0, NOW()),
('PK-CHUOT-M', 'Chuột không dây Logitech M331', 3, 350000, 40, 10, 'cái', 'Click giảm ồn', TRUE, 0, NOW()),
('MG-TP-C6', 'Router Wi-Fi TP-Link Archer C6', 4, 690000, 20, 5, 'cái', 'Băng tần kép AC1200', TRUE, 0, NOW()),
('MG-TP-SW8', 'Switch TP-Link 8 cổng Gigabit', 4, 450000, 15, 5, 'cái', 'Vỏ kim loại', TRUE, 0, NOW()),
('MG-MESH-X20', 'Bộ phát Mesh Deco X20 (2 pack)', 4, 3290000, 3, 2, 'bộ', 'Wi-Fi 6', TRUE, 0, NOW()),
('MH-LG-24', 'Màn hình LG 24 inch IPS', 5, 2790000, 9, 3, 'cái', 'Full HD 75Hz', TRUE, 0, NOW()),
('MH-SS-27', 'Màn hình Samsung 27 inch', 5, 3990000, 7, 3, 'cái', 'Full HD 100Hz', TRUE, 0, NOW()),
('MH-DE-27Q', 'Màn hình Dell 27 inch 2K', 5, 6490000, 4, 2, 'cái', 'QHD IPS USB-C', TRUE, 0, NOW());

INSERT INTO customers (full_name, phone, email, address, note, active, created_at) VALUES
('Nguyễn Văn An', '0901234567', 'an.nguyen@example.com', '12 Nguyễn Huệ, Q.1, TP.HCM', 'Khách quen', TRUE, NOW()),
('Trần Thị Bình', '0912345678', 'binh.tran@example.com', '45 Lê Lợi, Q.3, TP.HCM', NULL, TRUE, NOW()),
('Lê Hoàng Cường', '0923456789', NULL, '78 Phan Xích Long, Q.Phú Nhuận, TP.HCM', NULL, TRUE, NOW()),
('Phạm Thu Dung', '0934567890', 'dung.pham@example.com', '9 Võ Văn Ngân, TP.Thủ Đức', 'Giao giờ hành chính', TRUE, NOW()),
('Công ty TNHH Minh Phát', '0283456789', 'muahang@minhphat.example.com', '200 Cộng Hòa, Q.Tân Bình, TP.HCM', 'Khách doanh nghiệp', TRUE, NOW()),
('Khách lẻ', '0000000000', NULL, NULL, 'Dùng cho khách mua tại quầy không để lại thông tin', TRUE, NOW());
