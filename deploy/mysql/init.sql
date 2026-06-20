CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(160) NOT NULL UNIQUE,
  password_hash VARCHAR(120) NOT NULL,
  nickname VARCHAR(80) NOT NULL,
  status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS roles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(40) NOT NULL UNIQUE,
  name VARCHAR(80) NOT NULL
);

CREATE TABLE IF NOT EXISTS user_roles (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id),
  CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE IF NOT EXISTS categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL,
  slug VARCHAR(100) NOT NULL UNIQUE,
  sort_order INT NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS products (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  category_id BIGINT NOT NULL,
  name VARCHAR(160) NOT NULL,
  slug VARCHAR(180) NOT NULL UNIQUE,
  subtitle VARCHAR(255) NOT NULL,
  description TEXT NOT NULL,
  cover_url VARCHAR(500) NOT NULL,
  sales INT NOT NULL DEFAULT 0,
  status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS product_images (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  url VARCHAR(500) NOT NULL,
  alt VARCHAR(160) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  CONSTRAINT fk_product_images_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE IF NOT EXISTS product_skus (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  sku_name VARCHAR(120) NOT NULL,
  price_cents BIGINT NOT NULL,
  stock INT NOT NULL,
  locked_stock INT NOT NULL DEFAULT 0,
  CONSTRAINT fk_product_skus_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE IF NOT EXISTS cart_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  sku_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  selected BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_cart_user_sku (user_id, sku_id),
  CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_cart_sku FOREIGN KEY (sku_id) REFERENCES product_skus(id)
);

CREATE TABLE IF NOT EXISTS orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(40) NOT NULL UNIQUE,
  user_id BIGINT NOT NULL,
  status VARCHAR(40) NOT NULL,
  total_cents BIGINT NOT NULL,
  shipping_name VARCHAR(80) NOT NULL,
  shipping_phone VARCHAR(40) NOT NULL,
  shipping_address VARCHAR(255) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  sku_id BIGINT NOT NULL,
  product_name VARCHAR(160) NOT NULL,
  sku_name VARCHAR(120) NOT NULL,
  image_url VARCHAR(500) NOT NULL,
  unit_price_cents BIGINT NOT NULL,
  quantity INT NOT NULL,
  subtotal_cents BIGINT NOT NULL,
  CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE TABLE IF NOT EXISTS payments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  payment_no VARCHAR(40) NOT NULL UNIQUE,
  channel VARCHAR(40) NOT NULL,
  amount_cents BIGINT NOT NULL,
  status VARCHAR(40) NOT NULL,
  paid_at TIMESTAMP NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE TABLE IF NOT EXISTS inventory_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  sku_id BIGINT NOT NULL,
  change_quantity INT NOT NULL,
  reason VARCHAR(80) NOT NULL,
  ref_no VARCHAR(80) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_inventory_logs_sku FOREIGN KEY (sku_id) REFERENCES product_skus(id)
);

INSERT INTO roles (id, code, name) VALUES
  (1, 'CUSTOMER', 'Customer'),
  (2, 'ADMIN', 'Administrator')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO users (id, email, password_hash, nickname, status) VALUES
  (1, 'customer@minimall.dev', '$2a$10$d1EE/UVjyp0zNcfIlrgn3OHnb9MZKR35m53pcD.8pFBOhIPD7b3aK', 'Mini Customer', 'ACTIVE'),
  (2, 'admin@minimall.dev', '$2a$10$0pef7rRWG0lNpiUyIr7pveoYB39T8bCp1em6SUc7kxGMkRQwHtmDO', 'Mini Admin', 'ACTIVE')
ON DUPLICATE KEY UPDATE nickname = VALUES(nickname);

INSERT IGNORE INTO user_roles (user_id, role_id) VALUES (1, 1), (2, 1), (2, 2);

INSERT INTO categories (id, name, slug, sort_order) VALUES
  (1, 'Digital', 'digital', 1),
  (2, 'Home', 'home', 2),
  (3, 'Fashion', 'fashion', 3),
  (4, 'Food', 'food', 4)
ON DUPLICATE KEY UPDATE name = VALUES(name), sort_order = VALUES(sort_order);

INSERT INTO products (id, category_id, name, slug, subtitle, description, cover_url, sales, status) VALUES
  (1, 1, 'Aurora Wireless Headphones', 'aurora-wireless-headphones', 'Low latency, high comfort, city commute ready.', 'A comfortable wireless headset with active noise reduction and clear calls.', 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=900&q=80', 1680, 'ACTIVE'),
  (2, 2, 'Cloud Cotton Sheet Set', 'cloud-cotton-sheet-set', 'Soft hotel-grade cotton for everyday sleep.', 'Four-piece breathable cotton bedding set with a crisp touch.', 'https://images.unsplash.com/photo-1615873968403-89e068629265?auto=format&fit=crop&w=900&q=80', 935, 'ACTIVE'),
  (3, 3, 'Everyday Canvas Tote', 'everyday-canvas-tote', 'Roomy, durable, and easy to match.', 'Minimal canvas tote with reinforced seams and inner pocket.', 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80', 2042, 'ACTIVE'),
  (4, 4, 'Roasted Nut Gift Box', 'roasted-nut-gift-box', 'A balanced snack box for sharing.', 'Mixed roasted nuts packed in individual fresh portions.', 'https://images.unsplash.com/photo-1508747703725-719777637510?auto=format&fit=crop&w=900&q=80', 721, 'ACTIVE')
ON DUPLICATE KEY UPDATE name = VALUES(name), subtitle = VALUES(subtitle), status = VALUES(status);

INSERT INTO product_skus (id, product_id, sku_name, price_cents, stock, locked_stock) VALUES
  (1, 1, 'Black', 29900, 120, 0),
  (2, 1, 'Cream', 30900, 80, 0),
  (3, 2, 'Queen / White', 45900, 60, 0),
  (4, 3, 'Natural', 8900, 240, 0),
  (5, 4, '12 Packs', 12900, 180, 0)
ON DUPLICATE KEY UPDATE price_cents = VALUES(price_cents), stock = VALUES(stock);

INSERT INTO product_images (product_id, url, alt, sort_order) VALUES
  (1, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=900&q=80', 'Wireless headphones', 1),
  (2, 'https://images.unsplash.com/photo-1615873968403-89e068629265?auto=format&fit=crop&w=900&q=80', 'Cotton bedding', 1),
  (3, 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80', 'Canvas tote', 1),
  (4, 'https://images.unsplash.com/photo-1508747703725-719777637510?auto=format&fit=crop&w=900&q=80', 'Nut gift box', 1);

