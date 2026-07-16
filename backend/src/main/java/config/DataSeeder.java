package com.savoria.food.config;

import com.savoria.food.entity.Category;
import com.savoria.food.entity.FoodItem;
import com.savoria.food.entity.User;
import com.savoria.food.enums.FoodStatus;
import com.savoria.food.enums.UserRole;
import com.savoria.food.repository.CategoryRepository;
import com.savoria.food.repository.FoodItemRepository;
import com.savoria.food.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Data seeder — runs on startup to create a default ADMIN account,
 * default categories, and sample food items if they don't already exist.
 *
 * Default credentials:
 *   Email:    admin@savoria.com
 *   Password: admin123
 *
 * Change these immediately in a production environment!
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final FoodItemRepository foodItemRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedAdmin();
        seedCategories();
        seedFoodItems();
    }

    private void seedAdmin() {
        if (!userRepository.existsByEmail("admin@savoria.com")) {
            User admin = User.builder()
                    .name("Savoria Admin")
                    .email("admin@savoria.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(UserRole.ADMIN)
                    .phone("+94 11 000 0000")
                    .build();

            userRepository.save(admin);
            log.info("Default ADMIN created: admin@savoria.com / admin123");
        } else {
            log.info("Admin account already exists — skipping admin seed.");
        }
    }

    private void seedCategories() {
        if (categoryRepository.count() > 0) {
            log.info("Categories already exist — skipping category seed.");
            return;
        }

        Category riceAndCurry = Category.builder()
                .name("Rice & Curry")
                .description("Traditional Sri Lankan rice dishes.")
                .imageUrl("https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=1200&q=80")
                .build();
        Category shortEats = Category.builder()
                .name("Short Eats")
                .description("Snacks and appetizers for anytime cravings.")
                .imageUrl("https://images.unsplash.com/photo-1514516870929-1c59f3041e78?auto=format&fit=crop&w=1200&q=80")
                .build();
        Category beverages = Category.builder()
                .name("Beverages")
                .description("Cold and hot drinks to refresh your meal.")
                .imageUrl("https://images.unsplash.com/photo-1505253215895-7e6b9db75c97?auto=format&fit=crop&w=1200&q=80")
                .build();
        Category desserts = Category.builder()
                .name("Desserts")
                .description("Sweet local treats and desserts.")
                .imageUrl("https://images.unsplash.com/photo-1540189549336-e6e99c3679fe?auto=format&fit=crop&w=1200&q=80")
                .build();

        categoryRepository.saveAll(java.util.List.of(riceAndCurry, shortEats, beverages, desserts));
        log.info("Seeded default categories.");
    }

    private void seedFoodItems() {
        if (foodItemRepository.count() > 0) {
            log.info("Food items already exist — skipping food seed.");
            return;
        }

        java.util.List<Category> categories = categoryRepository.findAll();
        Category riceAndCurry = categories.stream().filter(c -> c.getName().equals("Rice & Curry")).findFirst().orElse(null);
        Category shortEats = categories.stream().filter(c -> c.getName().equals("Short Eats")).findFirst().orElse(null);
        Category beverages = categories.stream().filter(c -> c.getName().equals("Beverages")).findFirst().orElse(null);
        Category desserts = categories.stream().filter(c -> c.getName().equals("Desserts")).findFirst().orElse(null);

        if (riceAndCurry == null || shortEats == null || beverages == null || desserts == null) {
            log.warn("Unable to seed food items because required categories were not found.");
            return;
        }

        FoodItem item1 = FoodItem.builder()
                .name("Ceylon Chicken Rice & Curry")
                .description("Succulent chicken curry served with fragrant rice, pol sambol, and dhal.")
                .price(520.0)
                .imageUrl("https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=1200&q=80")
                .status(FoodStatus.AVAILABLE)
                .category(riceAndCurry)
                .build();

        FoodItem item2 = FoodItem.builder()
                .name("Polos Curry Rice")
                .description("Young jackfruit curry with fragrant rice and coconut sambol.")
                .price(450.0)
                .imageUrl("https://images.unsplash.com/photo-1490645935967-10de6ba17061?auto=format&fit=crop&w=1200&q=80")
                .status(FoodStatus.AVAILABLE)
                .category(riceAndCurry)
                .build();

        FoodItem item3 = FoodItem.builder()
                .name("Lamprais Bowl")
                .description("Baked rice parcel with meat curry, eggplant, and seeni sambol.")
                .price(620.0)
                .imageUrl("https://images.unsplash.com/photo-1504674900247-0877df9cc836?auto=format&fit=crop&w=1200&q=80")
                .status(FoodStatus.AVAILABLE)
                .category(riceAndCurry)
                .build();

        FoodItem item4 = FoodItem.builder()
                .name("Fish Cutlets")
                .description("Crispy fish cutlets served with tangy sauce.")
                .price(140.0)
                .imageUrl("https://images.unsplash.com/photo-1617196034954-0b36becb96f2?auto=format&fit=crop&w=1200&q=80")
                .status(FoodStatus.AVAILABLE)
                .category(shortEats)
                .build();

        FoodItem item5 = FoodItem.builder()
                .name("Vegetable Rolls")
                .description("Crispy spring rolls filled with seasoned vegetables.")
                .price(110.0)
                .imageUrl("https://images.unsplash.com/photo-1603035488214-4dd78489d798?auto=format&fit=crop&w=1200&q=80")
                .status(FoodStatus.AVAILABLE)
                .category(shortEats)
                .build();

        FoodItem item6 = FoodItem.builder()
                .name("Egg Hopper with Lunu Miris")
                .description("Crispy egg hopper topped with spicy onion sambol.")
                .price(170.0)
                .imageUrl("https://images.unsplash.com/photo-1511690743698-d9d85f2fbf38?auto=format&fit=crop&w=1200&q=80")
                .status(FoodStatus.AVAILABLE)
                .category(shortEats)
                .build();

        FoodItem item7 = FoodItem.builder()
                .name("King Coconut")
                .description("Fresh king coconut water served chilled.")
                .price(150.0)
                .imageUrl("https://images.unsplash.com/photo-1490645935967-10de6ba17061?auto=format&fit=crop&w=1200&q=80")
                .status(FoodStatus.AVAILABLE)
                .category(beverages)
                .build();

        FoodItem item8 = FoodItem.builder()
                .name("Iced Ceylon Tea")
                .description("Refreshing iced tea brewed from premium Ceylon leaves.")
                .price(220.0)
                .imageUrl("https://images.unsplash.com/photo-1505253215895-7e6b9db75c97?auto=format&fit=crop&w=1200&q=80")
                .status(FoodStatus.AVAILABLE)
                .category(beverages)
                .build();

        FoodItem item9 = FoodItem.builder()
                .name("Watalappam")
                .description("Creamy coconut custard dessert flavored with jaggery and cardamom.")
                .price(180.0)
                .imageUrl("https://images.unsplash.com/photo-1540189549336-e6e99c3679fe?auto=format&fit=crop&w=1200&q=80")
                .status(FoodStatus.AVAILABLE)
                .category(desserts)
                .build();

        FoodItem item10 = FoodItem.builder()
                .name("Curd & Treacle")
                .description("Traditional curd served with golden kithul treacle.")
                .price(140.0)
                .imageUrl("https://images.unsplash.com/photo-1532635249-1E0B07D6E2E8?auto=format&fit=crop&w=1200&q=80")
                .status(FoodStatus.AVAILABLE)
                .category(desserts)
                .build();

        foodItemRepository.saveAll(java.util.List.of(item1, item2, item3, item4, item5, item6, item7, item8, item9, item10));
        log.info("Seeded sample food items.");
    }
}
