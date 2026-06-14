DROP TABLE IF EXISTS `order`, review;

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    tenant_id BIGINT NOT NULL,
    hotel_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    check_in_time DATETIME NOT NULL,
    check_out_time DATETIME NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    deposit DECIMAL(10,2),
    status INT NOT NULL DEFAULT 0,
    guest_name VARCHAR(50),
    guest_phone VARCHAR(20),
    guest_id_card VARCHAR(50),
    notes TEXT,
    create_time DATETIME,
    update_time DATETIME,
    FOREIGN KEY (tenant_id) REFERENCES user(id),
    FOREIGN KEY (hotel_id) REFERENCES hotel(id),
    FOREIGN KEY (room_id) REFERENCES room(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    hotel_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    rating INT NOT NULL,
    content TEXT,
    images VARCHAR(1000),
    reply TEXT,
    status INT NOT NULL DEFAULT 1,
    create_time DATETIME,
    update_time DATETIME,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (hotel_id) REFERENCES hotel(id),
    FOREIGN KEY (tenant_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;