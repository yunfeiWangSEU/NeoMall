package com.minimall.api.config;

import com.minimall.api.domain.AppUser;
import com.minimall.api.domain.Category;
import com.minimall.api.domain.Product;
import com.minimall.api.domain.ProductImage;
import com.minimall.api.domain.ProductSku;
import com.minimall.api.domain.ProductStatus;
import com.minimall.api.domain.Role;
import com.minimall.api.repository.CategoryRepository;
import com.minimall.api.repository.ProductRepository;
import com.minimall.api.repository.RoleRepository;
import com.minimall.api.repository.UserRepository;
import java.util.List;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("local")
public class LocalSeedDataInitializer {
  @Bean
  CommandLineRunner seedLocalData(
    RoleRepository roleRepository,
    UserRepository userRepository,
    CategoryRepository categoryRepository,
    ProductRepository productRepository,
    PasswordEncoder passwordEncoder
  ) {
    return args -> {
      Role customer = roleRepository.findByCode("CUSTOMER").orElseGet(() -> {
        Role role = new Role();
        role.setCode("CUSTOMER");
        role.setName("Customer");
        return roleRepository.save(role);
      });
      Role admin = roleRepository.findByCode("ADMIN").orElseGet(() -> {
        Role role = new Role();
        role.setCode("ADMIN");
        role.setName("Administrator");
        return roleRepository.save(role);
      });

      if (!userRepository.existsByEmail("customer@minimall.dev")) {
        AppUser user = new AppUser();
        user.setEmail("customer@minimall.dev");
        user.setNickname("Mini Customer");
        user.setPasswordHash(passwordEncoder.encode("password123"));
        user.setRoles(Set.of(customer));
        userRepository.save(user);
      }
      if (!userRepository.existsByEmail("admin@minimall.dev")) {
        AppUser user = new AppUser();
        user.setEmail("admin@minimall.dev");
        user.setNickname("Mini Admin");
        user.setPasswordHash(passwordEncoder.encode("admin123"));
        user.setRoles(Set.of(customer, admin));
        userRepository.save(user);
      }

      if (categoryRepository.count() == 0) {
        Category digital = category("Digital", "digital", 1);
        Category home = category("Home", "home", 2);
        Category fashion = category("Fashion", "fashion", 3);
        Category food = category("Food", "food", 4);
        categoryRepository.saveAll(java.util.List.of(digital, home, fashion, food));

        productRepository.saveAll(List.of(
        product(
          digital,
          "Aurora Wireless Headphones",
          "aurora-wireless-headphones",
          "Low latency, high comfort, city commute ready.",
          "A comfortable wireless headset with active noise reduction and clear calls.",
          "/product-images/aurora-wireless-headphones.jpg",
          "Black",
          29900L,
          120,
          1680
        ),
        product(
          digital,
          "星河轻薄笔记本",
          "starlight-ultrabook",
          "轻薄机身搭配高色域屏幕，适合学习与办公。",
          "13.5 英寸轻薄本，内置高速固态硬盘和长续航电池，满足文档处理、在线课程和移动办公等高频场景。",
          "/product-images/starlight-ultrabook.jpg",
          "16GB / 512GB",
          569900L,
          35,
          842
        ),
        product(
          digital,
          "曜石智能手表",
          "obsidian-smart-watch",
          "健康监测、运动记录与消息提醒一屏完成。",
          "支持心率、睡眠和多种运动模式记录，轻巧表身适合日常佩戴，连接手机后可查看通知和日程提醒。",
          "/product-images/obsidian-smart-watch.jpg",
          "曜石黑",
          89900L,
          90,
          1264
        ),
        product(
          digital,
          "青轴机械键盘",
          "clicky-mechanical-keyboard",
          "清脆段落手感，兼顾编程、写作和游戏。",
          "87 键紧凑布局，支持热插拔轴体和白色背光，桌面空间更清爽，长时间输入也保持稳定反馈。",
          "/product-images/clicky-mechanical-keyboard.jpg",
          "87 键 / 白光",
          36900L,
          110,
          693
        ),
        product(
          digital,
          "云台运动相机",
          "gimbal-action-camera",
          "小巧防抖，记录旅行、骑行和日常 vlog。",
          "内置三轴防抖与广角镜头，支持高清拍摄和快速导出，适合户外运动、探店记录和短视频创作。",
          "/product-images/gimbal-action-camera.jpg",
          "标准套装",
          159900L,
          48,
          517
        ),
        product(
          home,
          "Cloud Cotton Sheet Set",
          "cloud-cotton-sheet-set",
          "Soft hotel-grade cotton for everyday sleep.",
          "Four-piece breathable cotton bedding set with a crisp touch.",
          "/product-images/cloud-cotton-sheet-set.jpg",
          "Queen / White",
          45900L,
          60,
          935
        ),
        product(
          home,
          "暖光床头台灯",
          "warm-bedside-lamp",
          "三档暖光调节，让卧室阅读更柔和。",
          "金属底座搭配织物灯罩，光线柔和不刺眼，适合床头、书桌和客厅边几等多种空间。",
          "/product-images/warm-bedside-lamp.jpg",
          "米白色",
          12900L,
          140,
          746
        ),
        product(
          home,
          "北欧单人休闲椅",
          "nordic-lounge-chair",
          "舒适包裹坐感，给客厅一个放松角落。",
          "高回弹坐垫搭配木质椅脚，线条简洁，适合客厅、卧室和阅读区，提升空间质感。",
          "/product-images/nordic-lounge-chair.jpg",
          "灰色布艺",
          69900L,
          32,
          412
        ),
        product(
          home,
          "香薰无火扩香套装",
          "reed-diffuser-set",
          "木质香调，营造干净放松的居家氛围。",
          "藤条自然挥发香气，无需点火，适合卧室、玄关和办公桌，香味克制清爽。",
          "/product-images/reed-diffuser-set.jpg",
          "雪松香",
          9900L,
          160,
          1088
        ),
        product(
          home,
          "陶瓷餐盘四件组",
          "ceramic-dinner-plate-set",
          "哑光釉面与浅色系，日常摆盘更耐看。",
          "四件套陶瓷餐盘，适合早餐、轻食和家庭正餐，边缘加厚更耐用，支持洗碗机清洗。",
          "/product-images/ceramic-dinner-plate-set.jpg",
          "四件套",
          15900L,
          95,
          635
        ),
        product(
          fashion,
          "Everyday Canvas Tote",
          "everyday-canvas-tote",
          "Roomy, durable, and easy to match.",
          "Minimal canvas tote with reinforced seams and inner pocket.",
          "/product-images/everyday-canvas-tote.jpg",
          "Natural",
          8900L,
          240,
          2042
        ),
        product(
          fashion,
          "城市通勤卫衣",
          "city-commute-hoodie",
          "柔软抓绒内里，适合早晚温差和日常叠穿。",
          "宽松版型搭配细腻抓绒面料，帽绳和袖口细节利落，兼顾通勤、校园和周末休闲。",
          "/product-images/city-commute-hoodie.jpg",
          "雾灰色 / L",
          19900L,
          120,
          1520
        ),
        product(
          fashion,
          "复古圆框太阳镜",
          "retro-round-sunglasses",
          "轻量镜架与防眩镜片，夏日出行更有型。",
          "圆框设计修饰脸型，镜片具备基础防眩能力，适合旅行、通勤和户外活动。",
          "/product-images/retro-round-sunglasses.jpg",
          "茶色镜片",
          7900L,
          180,
          1198
        ),
        product(
          fashion,
          "轻跑缓震运动鞋",
          "cushion-running-sneakers",
          "轻量缓震中底，适合日常慢跑和城市步行。",
          "透气鞋面搭配稳定后跟结构，长时间行走也保持舒适，配色简洁易搭。",
          "/product-images/cushion-running-sneakers.jpg",
          "白橙 / 42",
          32900L,
          76,
          866
        ),
        product(
          fashion,
          "羊毛混纺围巾",
          "wool-blend-scarf",
          "细腻亲肤，秋冬通勤和旅行都好搭。",
          "羊毛混纺材质兼顾保暖和柔软度，经典格纹设计适配大衣、羽绒服和针织衫。",
          "/product-images/wool-blend-scarf.jpg",
          "驼色格纹",
          11900L,
          130,
          774
        ),
        product(
          food,
          "Roasted Nut Gift Box",
          "roasted-nut-gift-box",
          "A balanced snack box for sharing.",
          "Mixed roasted nuts packed in individual fresh portions.",
          "/product-images/roasted-nut-gift-box.jpg",
          "12 Packs",
          12900L,
          180,
          721
        ),
        product(
          food,
          "冷萃咖啡豆",
          "cold-brew-coffee-beans",
          "中深烘焙，低酸顺滑，适合冷萃和手冲。",
          "精选阿拉比卡咖啡豆，中深烘焙带来坚果与可可风味，研磨后可用于冷萃、法压和手冲。",
          "/product-images/cold-brew-coffee-beans.jpg",
          "500g",
          9900L,
          120,
          953
        ),
        product(
          food,
          "花果茶礼盒",
          "fruit-herbal-tea-box",
          "多种果香茶包组合，下午茶更清爽。",
          "包含莓果、蜜桃、柠檬草等多种风味，独立茶包方便冲泡，适合办公室和居家囤货。",
          "/product-images/fruit-herbal-tea-box.jpg",
          "24 包",
          8900L,
          150,
          688
        ),
        product(
          food,
          "黑巧燕麦能量棒",
          "dark-chocolate-oat-bars",
          "黑巧、燕麦和坚果搭配，运动前后轻补给。",
          "独立包装便于携带，口感扎实不甜腻，适合作为早餐加餐、健身补给或下午茶小食。",
          "/product-images/dark-chocolate-oat-bars.jpg",
          "10 支装",
          6900L,
          200,
          1325
        ),
        product(
          food,
          "高山蜂蜜小罐组",
          "mountain-honey-mini-jars",
          "便携小罐包装，搭配面包、酸奶和茶饮。",
          "来自高山花源的蜂蜜小罐组，口感清甜，适合早餐、烘焙和日常饮品调味。",
          "/product-images/mountain-honey-mini-jars.jpg",
          "6 罐装",
          10900L,
          100,
          586
        )
        ));
      }
    };
  }

  private Category category(String name, String slug, int sortOrder) {
    Category category = new Category();
    category.setName(name);
    category.setSlug(slug);
    category.setSortOrder(sortOrder);
    return category;
  }

  private Product product(
    Category category,
    String name,
    String slug,
    String subtitle,
    String description,
    String coverUrl,
    String skuName,
    Long priceCents,
    Integer stock,
    Integer sales
  ) {
    Product product = new Product();
    product.setCategory(category);
    product.setName(name);
    product.setSlug(slug);
    product.setSubtitle(subtitle);
    product.setDescription(description);
    product.setCoverUrl(coverUrl);
    product.setSales(sales);
    product.setStatus(ProductStatus.ACTIVE);

    ProductSku sku = new ProductSku();
    sku.setProduct(product);
    sku.setSkuName(skuName);
    sku.setPriceCents(priceCents);
    sku.setStock(stock);
    product.getSkus().add(sku);

    ProductImage image = new ProductImage();
    image.setProduct(product);
    image.setUrl(coverUrl);
    image.setAlt(name);
    image.setSortOrder(1);
    product.getImages().add(image);
    return product;
  }
}

