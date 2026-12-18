-- =====================================================================
-- Hệ thống quản lý bán hàng - Nhóm 6 (COS141)
-- Script tạo cơ sở dữ liệu salesdb: cấu trúc 10 bảng và dữ liệu mẫu.
-- Cách dùng: phpMyAdmin > Import > chọn file này, hoặc
--   mysql -u root --default-character-set=utf8mb4 < database/salesdb.sql
-- Tài khoản quản lý: admin / admin123 (bắt đổi mật khẩu ở lần đăng nhập đầu).
-- Script XÓA và tạo lại các bảng trong database salesdb nếu đã có.
-- Bảng flyway_schema_history ghi các phiên bản cấu trúc đã áp dụng; giữ bảng này
-- để ứng dụng nhận CSDL, không tạo lại. Nguồn gốc: src/main/resources/db.
-- =====================================================================

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `salesdb` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;

USE `salesdb`;
DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `active` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES
(1,'Điện thoại','Điện thoại di động các hãng',1),
(2,'Laptop','Máy tính xách tay',1),
(3,'Phụ kiện','Tai nghe, sạc, cáp, ốp lưng',1),
(4,'Thiết bị mạng','Router, switch, bộ phát wifi',1),
(5,'Màn hình','Màn hình máy tính',1);
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `customers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `customers` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `full_name` varchar(100) NOT NULL,
  `phone` varchar(15) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `note` varchar(255) DEFAULT NULL,
  `active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `customers` WRITE;
/*!40000 ALTER TABLE `customers` DISABLE KEYS */;
INSERT INTO `customers` VALUES
(1,'Nguyễn Văn An','0901234567','an.nguyen@example.com','12 Nguyễn Huệ, Q.1, TP.HCM','Khách quen',1,'2026-12-18 10:43:38'),
(2,'Trần Thị Bình','0912345678','binh.tran@example.com','45 Lê Lợi, Q.3, TP.HCM',NULL,1,'2026-12-18 10:43:38'),
(3,'Lê Hoàng Cường','0923456789',NULL,'78 Phan Xích Long, Q.Phú Nhuận, TP.HCM',NULL,1,'2026-12-18 10:43:38'),
(4,'Phạm Thu Dung','0934567890','dung.pham@example.com','9 Võ Văn Ngân, TP.Thủ Đức','Giao giờ hành chính',1,'2026-12-18 10:43:38'),
(5,'Công ty TNHH Minh Phát','0283456789','muahang@minhphat.example.com','200 Cộng Hòa, Q.Tân Bình, TP.HCM','Khách doanh nghiệp',1,'2026-12-18 10:43:38'),
(6,'Khách lẻ','0000000000',NULL,NULL,'Dùng cho khách mua tại quầy không để lại thông tin',1,'2026-12-18 10:43:38');
/*!40000 ALTER TABLE `customers` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `flyway_schema_history` (
  `installed_rank` int(11) NOT NULL,
  `version` varchar(50) DEFAULT NULL,
  `description` varchar(200) NOT NULL,
  `type` varchar(20) NOT NULL,
  `script` varchar(1000) NOT NULL,
  `checksum` int(11) DEFAULT NULL,
  `installed_by` varchar(100) NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT current_timestamp(),
  `execution_time` int(11) NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`),
  KEY `flyway_schema_history_s_idx` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `flyway_schema_history` WRITE;
/*!40000 ALTER TABLE `flyway_schema_history` DISABLE KEYS */;
INSERT INTO `flyway_schema_history` VALUES
(1,'1','init schema','SQL','V1__init_schema.sql',2039675766,'root','2026-12-18 03:43:38',476,1),
(2,'1.1','sample data','SQL','V1_1__sample_data.sql',-61069597,'root','2026-12-18 03:43:38',15,1),
(3,'2','sua ho ten admin loi font','SQL','V2__sua_ho_ten_admin_loi_font.sql',-16496148,'root','2026-12-18 03:43:38',2,1);
/*!40000 ALTER TABLE `flyway_schema_history` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `invoices`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `invoices` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `invoice_no` varchar(20) DEFAULT NULL COMMENT 'So hoa don, vd HD-2026-000001',
  `order_id` bigint(20) NOT NULL COMMENT 'Moi don chi co 1 hoa don',
  `issued_by` bigint(20) NOT NULL,
  `issued_at` datetime NOT NULL,
  `payment_method` varchar(20) NOT NULL,
  `subtotal` decimal(15,2) NOT NULL,
  `discount` decimal(15,2) NOT NULL DEFAULT 0.00,
  `vat_rate` decimal(5,2) NOT NULL DEFAULT 0.00,
  `vat_amount` decimal(15,2) NOT NULL DEFAULT 0.00,
  `total` decimal(15,2) NOT NULL,
  `payment_status` varchar(20) NOT NULL,
  `paid_at` datetime DEFAULT NULL,
  `note` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `order_id` (`order_id`),
  UNIQUE KEY `invoice_no` (`invoice_no`),
  KEY `fk_invoices_user` (`issued_by`),
  CONSTRAINT `fk_invoices_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  CONSTRAINT `fk_invoices_user` FOREIGN KEY (`issued_by`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `invoices` WRITE;
/*!40000 ALTER TABLE `invoices` DISABLE KEYS */;
/*!40000 ALTER TABLE `invoices` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `order_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_details` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `order_id` bigint(20) NOT NULL,
  `product_id` bigint(20) NOT NULL,
  `quantity` int(11) NOT NULL,
  `unit_price` decimal(15,2) NOT NULL COMMENT 'Don gia tai thoi diem ban',
  `line_total` decimal(15,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_details_order` (`order_id`),
  KEY `fk_details_product` (`product_id`),
  CONSTRAINT `fk_details_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  CONSTRAINT `fk_details_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `ck_details_quantity` CHECK (`quantity` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `order_details` WRITE;
/*!40000 ALTER TABLE `order_details` DISABLE KEYS */;
/*!40000 ALTER TABLE `order_details` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `order_status_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_status_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `order_id` bigint(20) NOT NULL,
  `from_status` varchar(20) DEFAULT NULL,
  `to_status` varchar(20) NOT NULL,
  `changed_by` bigint(20) NOT NULL,
  `changed_at` datetime NOT NULL,
  `note` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_history_order` (`order_id`),
  KEY `fk_history_user` (`changed_by`),
  CONSTRAINT `fk_history_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  CONSTRAINT `fk_history_user` FOREIGN KEY (`changed_by`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `order_status_history` WRITE;
/*!40000 ALTER TABLE `order_status_history` DISABLE KEYS */;
/*!40000 ALTER TABLE `order_status_history` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `code` varchar(20) DEFAULT NULL COMMENT 'Ma don, vd DH-2026-000001',
  `customer_id` bigint(20) NOT NULL,
  `created_by` bigint(20) NOT NULL,
  `status` varchar(20) NOT NULL,
  `channel` varchar(20) NOT NULL,
  `shipping_address` varchar(255) DEFAULT NULL,
  `note` varchar(500) DEFAULT NULL,
  `total_amount` decimal(15,2) NOT NULL DEFAULT 0.00,
  `created_at` datetime NOT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`),
  KEY `fk_orders_customer` (`customer_id`),
  KEY `fk_orders_user` (`created_by`),
  KEY `idx_orders_status` (`status`),
  KEY `idx_orders_created_at` (`created_at`),
  CONSTRAINT `fk_orders_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`),
  CONSTRAINT `fk_orders_user` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sku` varchar(30) NOT NULL COMMENT 'Ma hang',
  `name` varchar(200) NOT NULL,
  `category_id` bigint(20) NOT NULL,
  `price` decimal(15,2) NOT NULL,
  `stock` int(11) NOT NULL DEFAULT 0 COMMENT 'Ton kho hien tai',
  `min_stock` int(11) NOT NULL DEFAULT 5 COMMENT 'Nguong canh bao sap het',
  `unit` varchar(20) NOT NULL DEFAULT 'cái',
  `image` varchar(255) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `active` tinyint(1) NOT NULL DEFAULT 1 COMMENT 'FALSE = ngung kinh doanh (xoa mem)',
  `version` bigint(20) NOT NULL DEFAULT 0 COMMENT 'Khoa lac quan (@Version)',
  `created_at` datetime NOT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `sku` (`sku`),
  KEY `fk_products_category` (`category_id`),
  CONSTRAINT `fk_products_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`),
  CONSTRAINT `ck_products_stock` CHECK (`stock` >= 0)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES
(1,'DT-SS-A15','Samsung Galaxy A15 128GB',1,4490000.00,25,5,'cái',NULL,'Màn hình 6.5 inch, pin 5000mAh',1,0,'2026-12-18 10:43:38',NULL),
(2,'DT-SS-A55','Samsung Galaxy A55 256GB',1,9990000.00,12,3,'cái',NULL,'Camera 50MP, chống nước IP67',1,0,'2026-12-18 10:43:38',NULL),
(3,'DT-IP-15','iPhone 15 128GB',1,19990000.00,8,3,'cái',NULL,'Chip A16 Bionic',1,0,'2026-12-18 10:43:38',NULL),
(4,'DT-XM-RN13','Xiaomi Redmi Note 13 128GB',1,4890000.00,4,5,'cái',NULL,'Màn hình AMOLED 120Hz',1,0,'2026-12-18 10:43:38',NULL),
(5,'DT-OP-A79','OPPO A79 5G 128GB',1,6490000.00,15,5,'cái',NULL,'Sạc nhanh 33W',1,0,'2026-12-18 10:43:38',NULL),
(6,'LT-AS-VB15','ASUS Vivobook 15 i5',2,14990000.00,10,3,'cái',NULL,'Core i5, RAM 16GB, SSD 512GB',1,0,'2026-12-18 10:43:38',NULL),
(7,'LT-DE-IN15','Dell Inspiron 15 3530 i5',2,16490000.00,6,3,'cái',NULL,'Core i5 Gen 13, RAM 8GB',1,0,'2026-12-18 10:43:38',NULL),
(8,'LT-LN-IP3','Lenovo IdeaPad Slim 3 R5',2,12990000.00,2,3,'cái',NULL,'Ryzen 5, RAM 16GB',1,0,'2026-12-18 10:43:38',NULL),
(9,'LT-AP-MBA','MacBook Air M2 13 inch',2,24990000.00,5,2,'cái',NULL,'Chip Apple M2, RAM 8GB',1,0,'2026-12-18 10:43:38',NULL),
(10,'PK-TN-AP2','Tai nghe Bluetooth AirPods 2',3,2690000.00,30,10,'cái',NULL,'Kết nối Bluetooth 5.0',1,0,'2026-12-18 10:43:38',NULL),
(11,'PK-SAC-20W','Củ sạc nhanh 20W USB-C',3,390000.00,60,15,'cái',NULL,'Hỗ trợ Power Delivery',1,0,'2026-12-18 10:43:38',NULL),
(12,'PK-CAP-C1M','Cáp USB-C 1m',3,120000.00,100,20,'sợi',NULL,'Dây dù chống đứt',1,0,'2026-12-18 10:43:38',NULL),
(13,'PK-OP-A15','Ốp lưng Galaxy A15',3,90000.00,8,10,'cái',NULL,'Silicon trong suốt',1,0,'2026-12-18 10:43:38',NULL),
(14,'PK-CHUOT-M','Chuột không dây Logitech M331',3,350000.00,40,10,'cái',NULL,'Click giảm ồn',1,0,'2026-12-18 10:43:38',NULL),
(15,'MG-TP-C6','Router Wi-Fi TP-Link Archer C6',4,690000.00,20,5,'cái',NULL,'Băng tần kép AC1200',1,0,'2026-12-18 10:43:38',NULL),
(16,'MG-TP-SW8','Switch TP-Link 8 cổng Gigabit',4,450000.00,15,5,'cái',NULL,'Vỏ kim loại',1,0,'2026-12-18 10:43:38',NULL),
(17,'MG-MESH-X20','Bộ phát Mesh Deco X20 (2 pack)',4,3290000.00,3,2,'bộ',NULL,'Wi-Fi 6',1,0,'2026-12-18 10:43:38',NULL),
(18,'MH-LG-24','Màn hình LG 24 inch IPS',5,2790000.00,9,3,'cái',NULL,'Full HD 75Hz',1,0,'2026-12-18 10:43:38',NULL),
(19,'MH-SS-27','Màn hình Samsung 27 inch',5,3990000.00,7,3,'cái',NULL,'Full HD 100Hz',1,0,'2026-12-18 10:43:38',NULL),
(20,'MH-DE-27Q','Màn hình Dell 27 inch 2K',5,6490000.00,4,2,'cái',NULL,'QHD IPS USB-C',1,0,'2026-12-18 10:43:38',NULL);
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(30) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES
(1,'ROLE_ADMIN'),
(2,'ROLE_STAFF');
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `user_roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_roles` (
  `user_id` bigint(20) NOT NULL,
  `role_id` bigint(20) NOT NULL,
  PRIMARY KEY (`user_id`,`role_id`),
  KEY `fk_user_roles_role` (`role_id`),
  CONSTRAINT `fk_user_roles_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`),
  CONSTRAINT `fk_user_roles_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `user_roles` WRITE;
/*!40000 ALTER TABLE `user_roles` DISABLE KEYS */;
INSERT INTO `user_roles` VALUES
(1,1);
/*!40000 ALTER TABLE `user_roles` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL COMMENT 'BCrypt hash',
  `full_name` varchar(100) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `phone` varchar(15) DEFAULT NULL,
  `enabled` tinyint(1) NOT NULL DEFAULT 1,
  `must_change_password` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES
(1,'admin','$2a$10$oqi3lunpwoOVXAaDBlkc3ulVth0OzGy7SefYYgUKKDdf0MyZSzZY2','Quản trị viên',NULL,NULL,1,1,'2026-12-18 10:43:41');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

