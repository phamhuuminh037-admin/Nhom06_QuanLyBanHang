-- =====================================================================
-- V1: Cau truc CSDL he thong quan ly ban hang (MySQL 8 / MariaDB 10.4+)
-- Flyway tu chay file nay mot lan va ghi lai vao bang flyway_schema_history
-- =====================================================================

CREATE TABLE roles (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE users (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    username             VARCHAR(50)  NOT NULL UNIQUE,
    password             VARCHAR(100) NOT NULL COMMENT 'BCrypt hash',
    full_name            VARCHAR(100) NOT NULL,
    email                VARCHAR(100) NULL UNIQUE,
    phone                VARCHAR(15)  NULL,
    enabled              BOOLEAN      NOT NULL DEFAULT TRUE,
    must_change_password BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at           DATETIME     NOT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255) NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE products (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku         VARCHAR(30)   NOT NULL UNIQUE COMMENT 'Ma hang',
    name        VARCHAR(200)  NOT NULL,
    category_id BIGINT        NOT NULL,
    price       DECIMAL(15,2) NOT NULL,
    stock       INT           NOT NULL DEFAULT 0 COMMENT 'Ton kho hien tai',
    min_stock   INT           NOT NULL DEFAULT 5 COMMENT 'Nguong canh bao sap het',
    unit        VARCHAR(20)   NOT NULL DEFAULT 'cái',
    image       VARCHAR(255)  NULL,
    description TEXT          NULL,
    active      BOOLEAN       NOT NULL DEFAULT TRUE COMMENT 'FALSE = ngung kinh doanh (xoa mem)',
    version     BIGINT        NOT NULL DEFAULT 0 COMMENT 'Khoa lac quan (@Version)',
    created_at  DATETIME      NOT NULL,
    updated_at  DATETIME      NULL,
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT ck_products_stock CHECK (stock >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE customers (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name  VARCHAR(100) NOT NULL,
    phone      VARCHAR(15)  NOT NULL UNIQUE,
    email      VARCHAR(100) NULL,
    address    VARCHAR(255) NULL,
    note       VARCHAR(255) NULL,
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at DATETIME     NOT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE orders (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    code             VARCHAR(20)   NULL UNIQUE COMMENT 'Ma don, vd DH-2026-000001',
    customer_id      BIGINT        NOT NULL,
    created_by       BIGINT        NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    channel          VARCHAR(20)   NOT NULL,
    shipping_address VARCHAR(255)  NULL,
    note             VARCHAR(500)  NULL,
    total_amount     DECIMAL(15,2) NOT NULL DEFAULT 0,
    created_at       DATETIME      NOT NULL,
    updated_at       DATETIME      NULL,
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers (id),
    CONSTRAINT fk_orders_user FOREIGN KEY (created_by) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX idx_orders_status ON orders (status);
CREATE INDEX idx_orders_created_at ON orders (created_at);

CREATE TABLE order_details (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id   BIGINT        NOT NULL,
    product_id BIGINT        NOT NULL,
    quantity   INT           NOT NULL,
    unit_price DECIMAL(15,2) NOT NULL COMMENT 'Don gia tai thoi diem ban',
    line_total DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_details_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_details_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT ck_details_quantity CHECK (quantity > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE order_status_history (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id    BIGINT       NOT NULL,
    from_status VARCHAR(20)  NULL,
    to_status   VARCHAR(20)  NOT NULL,
    changed_by  BIGINT       NOT NULL,
    changed_at  DATETIME     NOT NULL,
    note        VARCHAR(255) NULL,
    CONSTRAINT fk_history_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_history_user FOREIGN KEY (changed_by) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE invoices (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_no     VARCHAR(20)   NULL UNIQUE COMMENT 'So hoa don, vd HD-2026-000001',
    order_id       BIGINT        NOT NULL UNIQUE COMMENT 'Moi don chi co 1 hoa don',
    issued_by      BIGINT        NOT NULL,
    issued_at      DATETIME      NOT NULL,
    payment_method VARCHAR(20)   NOT NULL,
    subtotal       DECIMAL(15,2) NOT NULL,
    discount       DECIMAL(15,2) NOT NULL DEFAULT 0,
    vat_rate       DECIMAL(5,2)  NOT NULL DEFAULT 0,
    vat_amount     DECIMAL(15,2) NOT NULL DEFAULT 0,
    total          DECIMAL(15,2) NOT NULL,
    payment_status VARCHAR(20)   NOT NULL,
    paid_at        DATETIME      NULL,
    note           VARCHAR(255)  NULL,
    CONSTRAINT fk_invoices_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_invoices_user FOREIGN KEY (issued_by) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Vai tro co dinh cua he thong
INSERT INTO roles (name) VALUES ('ROLE_ADMIN'), ('ROLE_STAFF');
