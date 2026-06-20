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

        productRepository.save(product(
          digital,
          "Aurora Wireless Headphones",
          "aurora-wireless-headphones",
          "Low latency, high comfort, city commute ready.",
          "A comfortable wireless headset with active noise reduction and clear calls.",
          "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=900&q=80",
          "Black",
          29900L,
          120,
          1680
        ));
        productRepository.save(product(
          home,
          "Cloud Cotton Sheet Set",
          "cloud-cotton-sheet-set",
          "Soft hotel-grade cotton for everyday sleep.",
          "Four-piece breathable cotton bedding set with a crisp touch.",
          "https://images.unsplash.com/photo-1615873968403-89e068629265?auto=format&fit=crop&w=900&q=80",
          "Queen / White",
          45900L,
          60,
          935
        ));
        productRepository.save(product(
          fashion,
          "Everyday Canvas Tote",
          "everyday-canvas-tote",
          "Roomy, durable, and easy to match.",
          "Minimal canvas tote with reinforced seams and inner pocket.",
          "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80",
          "Natural",
          8900L,
          240,
          2042
        ));
        productRepository.save(product(
          food,
          "Roasted Nut Gift Box",
          "roasted-nut-gift-box",
          "A balanced snack box for sharing.",
          "Mixed roasted nuts packed in individual fresh portions.",
          "https://images.unsplash.com/photo-1508747703725-719777637510?auto=format&fit=crop&w=900&q=80",
          "12 Packs",
          12900L,
          180,
          721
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

