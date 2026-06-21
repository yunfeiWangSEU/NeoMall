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
  (1, 1, 'Aurora Wireless Headphones', 'aurora-wireless-headphones', 'Low latency, high comfort, city commute ready.', 'A comfortable wireless headset with active noise reduction and clear calls.', '/product-images/aurora-wireless-headphones.jpg', 1680, 'ACTIVE'),
  (2, 2, 'Cloud Cotton Sheet Set', 'cloud-cotton-sheet-set', 'Soft hotel-grade cotton for everyday sleep.', 'Four-piece breathable cotton bedding set with a crisp touch.', '/product-images/cloud-cotton-sheet-set.jpg', 935, 'ACTIVE'),
  (3, 3, 'Everyday Canvas Tote', 'everyday-canvas-tote', 'Roomy, durable, and easy to match.', 'Minimal canvas tote with reinforced seams and inner pocket.', '/product-images/everyday-canvas-tote.jpg', 2042, 'ACTIVE'),
  (4, 4, 'Roasted Nut Gift Box', 'roasted-nut-gift-box', 'A balanced snack box for sharing.', 'Mixed roasted nuts packed in individual fresh portions.', '/product-images/roasted-nut-gift-box.jpg', 721, 'ACTIVE'),
  (5, 1, '星河轻薄笔记本', 'starlight-ultrabook', '轻薄机身搭配高色域屏幕，适合学习与办公。', '13.5 英寸轻薄本，内置高速固态硬盘和长续航电池，满足文档处理、在线课程和移动办公等高频场景。', '/product-images/starlight-ultrabook.jpg', 842, 'ACTIVE'),
  (6, 1, '曜石智能手表', 'obsidian-smart-watch', '健康监测、运动记录与消息提醒一屏完成。', '支持心率、睡眠和多种运动模式记录，轻巧表身适合日常佩戴，连接手机后可查看通知和日程提醒。', '/product-images/obsidian-smart-watch.jpg', 1264, 'ACTIVE'),
  (7, 1, '青轴机械键盘', 'clicky-mechanical-keyboard', '清脆段落手感，兼顾编程、写作和游戏。', '87 键紧凑布局，支持热插拔轴体和白色背光，桌面空间更清爽，长时间输入也保持稳定反馈。', '/product-images/clicky-mechanical-keyboard.jpg', 693, 'ACTIVE'),
  (8, 1, '云台运动相机', 'gimbal-action-camera', '小巧防抖，记录旅行、骑行和日常 vlog。', '内置三轴防抖与广角镜头，支持高清拍摄和快速导出，适合户外运动、探店记录和短视频创作。', '/product-images/gimbal-action-camera.jpg', 517, 'ACTIVE'),
  (9, 2, '暖光床头台灯', 'warm-bedside-lamp', '三档暖光调节，让卧室阅读更柔和。', '金属底座搭配织物灯罩，光线柔和不刺眼，适合床头、书桌和客厅边几等多种空间。', '/product-images/warm-bedside-lamp.jpg', 746, 'ACTIVE'),
  (10, 2, '北欧单人休闲椅', 'nordic-lounge-chair', '舒适包裹坐感，给客厅一个放松角落。', '高回弹坐垫搭配木质椅脚，线条简洁，适合客厅、卧室和阅读区，提升空间质感。', '/product-images/nordic-lounge-chair.jpg', 412, 'ACTIVE'),
  (11, 2, '香薰无火扩香套装', 'reed-diffuser-set', '木质香调，营造干净放松的居家氛围。', '藤条自然挥发香气，无需点火，适合卧室、玄关和办公桌，香味克制清爽。', '/product-images/reed-diffuser-set.jpg', 1088, 'ACTIVE'),
  (12, 2, '陶瓷餐盘四件组', 'ceramic-dinner-plate-set', '哑光釉面与浅色系，日常摆盘更耐看。', '四件套陶瓷餐盘，适合早餐、轻食和家庭正餐，边缘加厚更耐用，支持洗碗机清洗。', '/product-images/ceramic-dinner-plate-set.jpg', 635, 'ACTIVE'),
  (13, 3, '城市通勤卫衣', 'city-commute-hoodie', '柔软抓绒内里，适合早晚温差和日常叠穿。', '宽松版型搭配细腻抓绒面料，帽绳和袖口细节利落，兼顾通勤、校园和周末休闲。', '/product-images/city-commute-hoodie.jpg', 1520, 'ACTIVE'),
  (14, 3, '复古圆框太阳镜', 'retro-round-sunglasses', '轻量镜架与防眩镜片，夏日出行更有型。', '圆框设计修饰脸型，镜片具备基础防眩能力，适合旅行、通勤和户外活动。', '/product-images/retro-round-sunglasses.jpg', 1198, 'ACTIVE'),
  (15, 3, '轻跑缓震运动鞋', 'cushion-running-sneakers', '轻量缓震中底，适合日常慢跑和城市步行。', '透气鞋面搭配稳定后跟结构，长时间行走也保持舒适，配色简洁易搭。', '/product-images/cushion-running-sneakers.jpg', 866, 'ACTIVE'),
  (16, 3, '羊毛混纺围巾', 'wool-blend-scarf', '细腻亲肤，秋冬通勤和旅行都好搭。', '羊毛混纺材质兼顾保暖和柔软度，经典格纹设计适配大衣、羽绒服和针织衫。', '/product-images/wool-blend-scarf.jpg', 774, 'ACTIVE'),
  (17, 4, '冷萃咖啡豆', 'cold-brew-coffee-beans', '中深烘焙，低酸顺滑，适合冷萃和手冲。', '精选阿拉比卡咖啡豆，中深烘焙带来坚果与可可风味，研磨后可用于冷萃、法压和手冲。', '/product-images/cold-brew-coffee-beans.jpg', 953, 'ACTIVE'),
  (18, 4, '花果茶礼盒', 'fruit-herbal-tea-box', '多种果香茶包组合，下午茶更清爽。', '包含莓果、蜜桃、柠檬草等多种风味，独立茶包方便冲泡，适合办公室和居家囤货。', '/product-images/fruit-herbal-tea-box.jpg', 688, 'ACTIVE'),
  (19, 4, '黑巧燕麦能量棒', 'dark-chocolate-oat-bars', '黑巧、燕麦和坚果搭配，运动前后轻补给。', '独立包装便于携带，口感扎实不甜腻，适合作为早餐加餐、健身补给或下午茶小食。', '/product-images/dark-chocolate-oat-bars.jpg', 1325, 'ACTIVE'),
  (20, 4, '高山蜂蜜小罐组', 'mountain-honey-mini-jars', '便携小罐包装，搭配面包、酸奶和茶饮。', '来自高山花源的蜂蜜小罐组，口感清甜，适合早餐、烘焙和日常饮品调味。', '/product-images/mountain-honey-mini-jars.jpg', 586, 'ACTIVE')
ON DUPLICATE KEY UPDATE name = VALUES(name), subtitle = VALUES(subtitle), description = VALUES(description), cover_url = VALUES(cover_url), sales = VALUES(sales), status = VALUES(status);

INSERT INTO product_skus (id, product_id, sku_name, price_cents, stock, locked_stock) VALUES
  (1, 1, 'Black', 29900, 120, 0),
  (2, 1, 'Cream', 30900, 80, 0),
  (3, 2, 'Queen / White', 45900, 60, 0),
  (4, 3, 'Natural', 8900, 240, 0),
  (5, 4, '12 Packs', 12900, 180, 0),
  (6, 5, '16GB / 512GB', 569900, 35, 0),
  (7, 6, '曜石黑', 89900, 90, 0),
  (8, 7, '87 键 / 白光', 36900, 110, 0),
  (9, 8, '标准套装', 159900, 48, 0),
  (10, 9, '米白色', 12900, 140, 0),
  (11, 10, '灰色布艺', 69900, 32, 0),
  (12, 11, '雪松香', 9900, 160, 0),
  (13, 12, '四件套', 15900, 95, 0),
  (14, 13, '雾灰色 / L', 19900, 120, 0),
  (15, 14, '茶色镜片', 7900, 180, 0),
  (16, 15, '白橙 / 42', 32900, 76, 0),
  (17, 16, '驼色格纹', 11900, 130, 0),
  (18, 17, '500g', 9900, 120, 0),
  (19, 18, '24 包', 8900, 150, 0),
  (20, 19, '10 支装', 6900, 200, 0),
  (21, 20, '6 罐装', 10900, 100, 0)
ON DUPLICATE KEY UPDATE price_cents = VALUES(price_cents), stock = VALUES(stock);

INSERT INTO product_images (product_id, url, alt, sort_order) VALUES
  (1, '/product-images/aurora-wireless-headphones.jpg', 'Wireless headphones', 1),
  (2, '/product-images/cloud-cotton-sheet-set.jpg', 'Cotton bedding', 1),
  (3, '/product-images/everyday-canvas-tote.jpg', 'Canvas tote', 1),
  (4, '/product-images/roasted-nut-gift-box.jpg', 'Nut gift box', 1),
  (5, '/product-images/starlight-ultrabook.jpg', '星河轻薄笔记本', 1),
  (6, '/product-images/obsidian-smart-watch.jpg', '曜石智能手表', 1),
  (7, '/product-images/clicky-mechanical-keyboard.jpg', '青轴机械键盘', 1),
  (8, '/product-images/gimbal-action-camera.jpg', '云台运动相机', 1),
  (9, '/product-images/warm-bedside-lamp.jpg', '暖光床头台灯', 1),
  (10, '/product-images/nordic-lounge-chair.jpg', '北欧单人休闲椅', 1),
  (11, '/product-images/reed-diffuser-set.jpg', '香薰无火扩香套装', 1),
  (12, '/product-images/ceramic-dinner-plate-set.jpg', '陶瓷餐盘四件组', 1),
  (13, '/product-images/city-commute-hoodie.jpg', '城市通勤卫衣', 1),
  (14, '/product-images/retro-round-sunglasses.jpg', '复古圆框太阳镜', 1),
  (15, '/product-images/cushion-running-sneakers.jpg', '轻跑缓震运动鞋', 1),
  (16, '/product-images/wool-blend-scarf.jpg', '羊毛混纺围巾', 1),
  (17, '/product-images/cold-brew-coffee-beans.jpg', '冷萃咖啡豆', 1),
  (18, '/product-images/fruit-herbal-tea-box.jpg', '花果茶礼盒', 1),
  (19, '/product-images/dark-chocolate-oat-bars.jpg', '黑巧燕麦能量棒', 1),
  (20, '/product-images/mountain-honey-mini-jars.jpg', '高山蜂蜜小罐组', 1);

