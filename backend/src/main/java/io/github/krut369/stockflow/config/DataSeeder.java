package io.github.krut369.stockflow.config;

import io.github.krut369.stockflow.category.Category;
import io.github.krut369.stockflow.category.CategoryRepository;
import io.github.krut369.stockflow.product.Product;
import io.github.krut369.stockflow.product.ProductRepository;
import io.github.krut369.stockflow.user.Role;
import io.github.krut369.stockflow.user.User;
import io.github.krut369.stockflow.user.UserRepository;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Creates the first admin account and, optionally, a small demo catalogue on an empty database. */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final StockflowProperties properties;
    private final UserRepository users;
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(StockflowProperties properties, UserRepository users, CategoryRepository categories,
                      ProductRepository products, PasswordEncoder passwordEncoder) {
        this.properties = properties;
        this.users = users;
        this.categories = categories;
        this.products = products;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        var seed = properties.seed();
        if (users.count() == 0) {
            users.save(new User(seed.adminEmail(), passwordEncoder.encode(seed.adminPassword()), "Admin", Role.ADMIN));
            log.info("Created admin account {}", seed.adminEmail());
        }
        if (seed.demoData() && products.count() == 0) {
            Category electronics = categories.save(new Category("Electronics"));
            Category office = categories.save(new Category("Office Supplies"));
            Category furniture = categories.save(new Category("Furniture"));
            products.save(new Product("EL-1001", "Wireless Mouse", "2.4 GHz, USB receiver", electronics,
                    new BigDecimal("19.99"), 120, 25));
            products.save(new Product("EL-1002", "Mechanical Keyboard", "Hot-swappable switches", electronics,
                    new BigDecimal("74.50"), 18, 20));
            products.save(new Product("EL-1003", "27\" Monitor", "1440p IPS panel", electronics,
                    new BigDecimal("229.00"), 9, 5));
            products.save(new Product("OF-2001", "A4 Paper (500 sheets)", null, office,
                    new BigDecimal("5.25"), 340, 100));
            products.save(new Product("OF-2002", "Gel Pens (pack of 10)", null, office,
                    new BigDecimal("3.80"), 40, 50));
            products.save(new Product("FU-3001", "Ergonomic Chair", "Adjustable lumbar support", furniture,
                    new BigDecimal("189.00"), 6, 4));
            log.info("Seeded demo catalogue");
        }
    }
}
